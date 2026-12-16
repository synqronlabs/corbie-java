package sh.corbie.mail;

import sh.corbie.mail.internal.Java8;
import sh.corbie.mail.model.Envelope;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.Path;
import sh.corbie.mail.model.Recipient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyStore;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import okhttp3.Call;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSink;

/**
 * A synchronous client for submitting raw RFC 822 messages over the Corbie
 * HTTPS submission endpoint ({@code POST /v1/messages}).
 */
public class HttpMailClient implements AutoCloseable {
    private static final int MAX_RESPONSE_BYTES = 1 << 20;
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final MediaType RFC822 = MediaType.get("message/rfc822");
    private static final ScheduledExecutorService CANCEL_MONITOR =
            Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "corbie-http-monitor");
                    thread.setDaemon(true);
                    return thread;
                }
            });

    private final HttpMailConfig config;
    private final OkHttpClient http;
    private final boolean ownsHttp;
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Creates a client from validated configuration.
     *
     * @param config the HTTPS submission configuration
     */
    protected HttpMailClient(HttpMailConfig config) {
        this.config = config;
        if (config.httpClient() != null) {
            this.http = config.httpClient();
            this.ownsHttp = false;
        } else {
            this.http = defaultHttpClient(config.sslContext());
            this.ownsHttp = true;
        }
    }

    /**
     * Creates a client from the given configuration.
     *
     * @param config the HTTPS submission configuration
     * @return a new client
     */
    public static HttpMailClient connect(HttpMailConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config is required");
        }
        return new HttpMailClient(config);
    }

    /**
     * Creates a client for the given base URL and credentials.
     *
     * @param baseUrl the HTTPS submission base URL
     * @param username the submission credential username
     * @param secret the submission credential secret
     * @return a new client
     */
    public static HttpMailClient connect(String baseUrl, String username, String secret) {
        return connect(HttpMailConfig.builder()
                .baseUrl(baseUrl)
                .credentials(username, secret)
                .build());
    }

    /** Creates a client builder. */
    public static Builder builder() {
        return new Builder();
    }

    private static OkHttpClient defaultHttpClient(SSLContext sslContext) {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false);
        if (sslContext != null) {
            builder.sslSocketFactory(sslContext.getSocketFactory(), trustManager());
        }
        return builder.build();
    }

    private static X509TrustManager trustManager() {
        try {
            TrustManagerFactory factory = TrustManagerFactory.getInstance(
                    TrustManagerFactory.getDefaultAlgorithm());
            factory.init((KeyStore) null);
            for (TrustManager manager : factory.getTrustManagers()) {
                if (manager instanceof X509TrustManager) {
                    return (X509TrustManager) manager;
                }
            }
            throw new IllegalStateException("no X509 trust manager available");
        } catch (Exception e) {
            throw new IllegalStateException("cannot initialize TLS trust manager", e);
        }
    }

    /** the configuration backing this client */
    public HttpMailConfig config() {
        return config;
    }

    /** the resolved HTTPS submission endpoint */
    public String endpoint() {
        return config.endpoint();
    }

    /**
     * Sends a built message as one HTTPS submission.
     *
     * @param mail the message to send
     * @return the send result with the Corbie message reference
     * @throws IOException when the request or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult send(Mail mail) throws IOException {
        return send(mail, SendOptions.defaults());
    }

    /**
     * Sends a built message with per-send options.
     *
     * @param mail the message to send
     * @param options the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException when the request or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult send(Mail mail, SendOptions options) throws IOException {
        ensureOpen();
        if (mail == null) {
            throw new IllegalArgumentException("mail is required");
        }
        Envelope envelope = mail.envelope();
        if (envelope == null) {
            throw new IllegalArgumentException("mail envelope is required");
        }
        rejectUnsupportedEnvelope(envelope);
        if (mail.content() == null) {
            throw new IllegalArgumentException("mail content is required");
        }
        byte[] body = normalizeCrlf(mail.content().toRaw());
        return submit(envelope, RequestBody.create(RFC822, body), options);
    }

    /**
     * Sends prebuilt RFC 5322 message bytes with an explicit envelope.
     *
     * @param envelope the envelope for the message
     * @param rawMessage the raw RFC 5322 message bytes
     * @return the send result with the Corbie message reference
     * @throws IOException when the request or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, byte[] rawMessage) throws IOException {
        return sendRaw(envelope, rawMessage, SendOptions.defaults());
    }

    /**
     * Sends prebuilt RFC 5322 message bytes with per-send options.
     *
     * @param envelope the envelope for the message
     * @param rawMessage the raw RFC 5322 message bytes
     * @param options the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException when the request or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, byte[] rawMessage, SendOptions options)
            throws IOException {
        if (rawMessage == null) {
            throw new IllegalArgumentException("rawMessage is required");
        }
        return submitChecked(envelope, RequestBody.create(RFC822, rawMessage), options);
    }

    /**
     * Streams a prebuilt RFC 5322 message from an input stream. The stream is
     * not closed by this method.
     *
     * @param envelope the envelope for the message
     * @param rawMessage the raw RFC 5322 message stream
     * @return the send result with the Corbie message reference
     * @throws IOException when the request, stream read, or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, InputStream rawMessage) throws IOException {
        return sendRaw(envelope, rawMessage, SendOptions.defaults());
    }

    /**
     * Streams a prebuilt RFC 5322 message with per-send options. The stream is
     * not closed by this method.
     *
     * @param envelope the envelope for the message
     * @param rawMessage the raw RFC 5322 message stream
     * @param options the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException when the request, stream read, or response fails
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, InputStream rawMessage, SendOptions options)
            throws IOException {
        if (rawMessage == null) {
            throw new IllegalArgumentException("rawMessage is required");
        }
        return submitChecked(envelope, new StreamRequestBody(rawMessage), options);
    }

    private SendResult submitChecked(Envelope envelope, RequestBody body, SendOptions options)
            throws IOException {
        ensureOpen();
        rejectUnsupportedEnvelope(envelope);
        return submit(envelope, body, options);
    }

    private SendResult submit(Envelope envelope, RequestBody body, SendOptions options)
            throws IOException {
        if (envelope == null) {
            throw new IllegalArgumentException("envelope is required");
        }
        List<Recipient> recipients = envelope.to();
        if (recipients == null || recipients.isEmpty()) {
            throw new IllegalArgumentException("envelope requires at least one recipient");
        }
        HttpUrl parsed = HttpUrl.parse(config.endpoint());
        if (parsed == null) {
            throw new IOException("invalid HTTP submission endpoint: " + config.endpoint());
        }
        HttpUrl.Builder urlBuilder = parsed.newBuilder();
        urlBuilder.removeAllQueryParameters("from");
        Path from = envelope.from();
        String fromAddress = from == null || from.isNull() ? "" : from.mailbox().toString();
        urlBuilder.addQueryParameter("from", fromAddress);
        for (Recipient recipient : recipients) {
            urlBuilder.addQueryParameter("to", recipient.address().mailbox().toString());
        }
        String basic = Base64.getEncoder().encodeToString(
                (config.username() + ":" + config.secret()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .header("Accept", "application/json")
                .header("Content-Type", "message/rfc822")
                .header("Authorization", "Basic " + basic)
                .post(body)
                .build();
        SendOptions effectiveOptions = options == null ? SendOptions.defaults() : options;
        Duration timeout = config.timeout();
        if (effectiveOptions.timeout().isPresent()
                && effectiveOptions.timeout().get().compareTo(timeout) < 0) {
            timeout = effectiveOptions.timeout().get();
        }
        OkHttpClient callClient = http.newBuilder()
                .callTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .build();
        Call call = callClient.newCall(request);
        Response response = execute(call, effectiveOptions);
        try {
            int status = response.code();
            String retryAfterHeader = response.header("Retry-After");
            byte[] raw;
            try {
                raw = readCapped(response.body());
            } catch (IOException e) {
                throw new IOException("read HTTP submission response: " + e.getMessage(), e);
            }
            if (status == 202) {
                String messageRef = parseAcceptedMessageRef(raw);
                return new SendResult(true, Java8.<RecipientResult>list(), statusLine(status),
                        messageRef, status);
            }
            throw error(status, retryAfterHeader, raw);
        } finally {
            response.close();
        }
    }

    private Response execute(Call call, SendOptions options) throws IOException {
        final Cancellation cancellation = options.cancellation().isPresent()
                ? options.cancellation().get() : null;
        if (cancellation != null && cancellation.isCancelled()) {
            throw new IOException("operation cancelled");
        }
        ScheduledFuture<?> monitor = null;
        if (cancellation != null) {
            final Call active = call;
            monitor = CANCEL_MONITOR.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    if (cancellation.isCancelled()) {
                        active.cancel();
                    }
                }
            }, 0, 50, TimeUnit.MILLISECONDS);
        }
        try {
            return call.execute();
        } catch (IOException e) {
            if (cancellation != null && cancellation.isCancelled()) {
                throw new IOException("operation cancelled", e);
            }
            throw new IOException("submit over HTTPS failed: " + e.getMessage(), e);
        } finally {
            if (monitor != null) {
                monitor.cancel(false);
            }
        }
    }

    private static void rejectUnsupportedEnvelope(Envelope envelope) {
        if (envelope == null) {
            throw new IllegalArgumentException("envelope is required");
        }
        if (envelope.requireTls() || envelope.deliveryBy() != null) {
            throw new IllegalArgumentException(
                    "HTTP submission does not support DELIVERBY or REQUIRETLS");
        }
    }

    private static byte[] readCapped(ResponseBody body) throws IOException {
        if (body == null) {
            return new byte[0];
        }
        try (InputStream in = body.byteStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            long total = 0;
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_RESPONSE_BYTES) {
                    throw new IOException("response exceeds " + MAX_RESPONSE_BYTES + " bytes");
                }
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        }
    }

    private static String parseAcceptedMessageRef(byte[] raw) throws IOException {
        if (raw == null || raw.length == 0) {
            return null;
        }
        String trimmed = new String(raw, java.nio.charset.StandardCharsets.UTF_8).trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        JsonNode root;
        try {
            root = JSON.readTree(raw);
        } catch (IOException e) {
            throw new IOException("decode HTTP submission response: " + e.getMessage(), e);
        }
        if (root == null || !root.isObject()) {
            throw new IOException("decode HTTP submission response: body is not a JSON object");
        }
        JsonNode ref = root.get("message_ref");
        if (ref == null || ref.isNull()) {
            return null;
        }
        if (!ref.isTextual()) {
            throw new IOException("decode HTTP submission response: message_ref is not a string");
        }
        String value = ref.asText().trim();
        return value.isEmpty() ? null : value;
    }

    private static HttpSubmissionException error(int status, String retryAfterHeader, byte[] raw) {
        String code = "";
        String detail = "";
        String error = "";
        boolean smtpPresent = false;
        int smtpCode = 0;
        String smtpEnhanced = null;
        String smtpMessage = "";
        if (raw != null && raw.length > 0) {
            try {
                JsonNode root = JSON.readTree(raw);
                if (root != null && root.isObject()) {
                    code = text(root, "code");
                    detail = text(root, "detail");
                    error = text(root, "error");
                    JsonNode smtp = root.get("smtp");
                    if (smtp != null && smtp.isObject()) {
                        smtpPresent = true;
                        JsonNode smtpCodeNode = smtp.get("code");
                        if (smtpCodeNode != null && smtpCodeNode.isNumber()) {
                            smtpCode = smtpCodeNode.asInt();
                        }
                        String enhanced = text(smtp, "enhanced_code");
                        if (!enhanced.isEmpty()) {
                            smtpEnhanced = enhanced;
                        }
                        smtpMessage = text(smtp, "message");
                    }
                }
            } catch (IOException ignored) {
                // Fall back to the HTTP status line.
            }
        }
        if (code.isEmpty() && detail.isEmpty() && error.isEmpty() && !smtpPresent) {
            detail = statusLine(status);
        }
        if (detail.isEmpty()) {
            detail = error;
        }
        SmtpResponse smtpResponse = smtpPresent ? new SmtpResponse(smtpCode, smtpMessage) : null;
        if (detail.isEmpty() && smtpResponse == null) {
            detail = statusLine(status);
        }
        Duration retryAfter = parseRetryAfter(retryAfterHeader);
        return new HttpSubmissionException(status, code, detail, retryAfter,
                smtpResponse, smtpEnhanced);
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || !value.isTextual()) {
            return "";
        }
        return value.asText().trim();
    }

    static Duration parseRetryAfter(String value) {
        if (value == null) {
            return Duration.ZERO;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return Duration.ZERO;
        }
        try {
            long seconds = Long.parseLong(trimmed);
            return seconds <= 0 ? Duration.ZERO : Duration.ofSeconds(seconds);
        } catch (NumberFormatException ignored) {
            // Fall through to HTTP-date parsing.
        }
        try {
            ZonedDateTime at = ZonedDateTime.parse(trimmed, DateTimeFormatter.RFC_1123_DATE_TIME);
            Duration delay = Duration.between(Instant.now(), at.toInstant());
            return delay.isNegative() ? Duration.ZERO : delay;
        } catch (DateTimeParseException ignored) {
            return Duration.ZERO;
        }
    }

    private static String statusLine(int status) {
        String reason;
        switch (status) {
            case 200: reason = "OK"; break;
            case 201: reason = "Created"; break;
            case 202: reason = "Accepted"; break;
            case 400: reason = "Bad Request"; break;
            case 401: reason = "Unauthorized"; break;
            case 403: reason = "Forbidden"; break;
            case 404: reason = "Not Found"; break;
            case 409: reason = "Conflict"; break;
            case 413: reason = "Request Entity Too Large"; break;
            case 415: reason = "Unsupported Media Type"; break;
            case 422: reason = "Unprocessable Content"; break;
            case 423: reason = "Locked"; break;
            case 429: reason = "Too Many Requests"; break;
            case 500: reason = "Internal Server Error"; break;
            case 503: reason = "Service Unavailable"; break;
            default: reason = ""; break;
        }
        return reason.isEmpty() ? String.valueOf(status) : status + " " + reason;
    }

    private static byte[] normalizeCrlf(byte[] data) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream(data.length + 16);
        for (int i = 0; i < data.length; i++) {
            byte b = data[i];
            if (b == '\r') {
                if (i + 1 < data.length && data[i + 1] == '\n') {
                    buffer.write('\r');
                    buffer.write('\n');
                    i++;
                } else {
                    buffer.write('\r');
                    buffer.write('\n');
                }
            } else if (b == '\n') {
                buffer.write('\r');
                buffer.write('\n');
            } else {
                buffer.write(b);
            }
        }
        return buffer.toByteArray();
    }

    private void ensureOpen() throws IOException {
        if (closed.get()) {
            throw new IOException("client is closed");
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true) && ownsHttp) {
            http.connectionPool().evictAll();
            http.dispatcher().executorService().shutdown();
        }
    }

    private static final class StreamRequestBody extends RequestBody {
        private final InputStream source;

        private StreamRequestBody(InputStream source) {
            this.source = source;
        }

        @Override
        public MediaType contentType() {
            return RFC822;
        }

        @Override
        public long contentLength() {
            return -1L;
        }

        @Override
        public boolean isOneShot() {
            return true;
        }

        @Override
        public void writeTo(BufferedSink sink) throws IOException {
            byte[] buffer = new byte[65536];
            int read;
            while ((read = source.read(buffer)) != -1) {
                sink.write(buffer, 0, read);
            }
        }
    }

    /** Builds {@link HttpMailClient} instances. */
    public static class Builder {
        /** The configuration builder wrapped by this builder. */
        protected final HttpMailConfig.Builder config = HttpMailConfig.builder();

        /** Creates a builder. */
        protected Builder() {
        }

        /** Sets the HTTPS submission base URL. */
        public Builder baseUrl(String baseUrl) {
            config.baseUrl(baseUrl);
            return this;
        }

        /** Sets the submission server host. */
        public Builder host(String host) {
            config.host(host);
            return this;
        }

        /** Sets the submission server port. */
        public Builder port(int port) {
            config.port(port);
            return this;
        }

        /** Sets the submission credential. */
        public Builder credentials(String username, String secret) {
            config.credentials(username, secret);
            return this;
        }

        /** Sets a custom HTTP client. */
        public Builder httpClient(OkHttpClient httpClient) {
            config.httpClient(httpClient);
            return this;
        }

        /** Sets the TLS context used for the default HTTP client. */
        public Builder sslContext(SSLContext sslContext) {
            config.sslContext(sslContext);
            return this;
        }

        /** Sets the overall request timeout. */
        public Builder timeout(Duration timeout) {
            config.timeout(timeout);
            return this;
        }

        /** Alias for {@link #timeout(Duration)}. */
        public Builder requestTimeout(Duration timeout) {
            config.requestTimeout(timeout);
            return this;
        }

        /**
         * Builds the client.
         *
         * @return the configured client
         */
        public HttpMailClient build() {
            return new HttpMailClient(config.build());
        }
    }
}
