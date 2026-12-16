package sh.corbie.mail;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import sh.corbie.mail.model.Envelope;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.Path;
import sh.corbie.mail.model.Recipient;

import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.SSLContext;

/**
 * A synchronous client for submitting raw RFC 822 messages over the Corbie
 * HTTPS submission endpoint ({@code POST /v1/messages}).
 *
 * <p>This is the compatibility path for environments that can make HTTP
 * requests but cannot speak SMTP. Authentication uses HTTP Basic with a
 * submission credential; the envelope is carried in the query string
 * ({@code from} and repeated {@code to}); the body is the complete RFC 5322
 * message with {@code Content-Type: message/rfc822}. A {@code 202} response
 * means Corbie durably queued the message.
 *
 * <pre>{@code
 * try (HttpMailClient client = HttpMailClient.builder()
 *         .baseUrl("https://smtp.corbie.mx")
 *         .credentials(username, secret)
 *         .build()) {
 *     SendResult result = client.send(mail);
 *     System.out.println(result.messageRef());
 * }
 * }</pre>
 *
 * <p>HTTPS submission supports raw messages only and a subset of SMTP: it
 * returns no per-recipient detail, and rejects {@code DELIVERBY} and
 * {@code REQUIRETLS} envelope extensions before sending. A refusal is a
 * {@link HttpSubmissionException} (an {@link HttpException}) with the stable
 * problem code, detail, and retry-after delay. The client is safe for
 * concurrent use.
 */
public class HttpMailClient implements AutoCloseable {
    private static final int MAX_RESPONSE_BYTES = 1 << 20;
    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpMailConfig config;
    private final HttpClient http;
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Creates a client from validated configuration.
     *
     * @param config the HTTPS submission configuration
     */
    protected HttpMailClient(HttpMailConfig config) {
        this.config = config;
        HttpClient configured = config.httpClient();
        this.http = configured != null ? configured : defaultHttpClient(config.sslContext());
    }

    /**
     * Creates a client from the given configuration.
     *
     * @param config the HTTPS submission configuration
     * @return a new client
     * @throws IllegalArgumentException when {@code config} is {@code null}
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
     * @param baseUrl  the HTTPS submission base URL, for example {@code https://smtp.corbie.mx}
     * @param username the submission credential username
     * @param secret   the submission credential secret
     * @return a new client
     */
    public static HttpMailClient connect(String baseUrl, String username, String secret) {
        return connect(HttpMailConfig.builder()
                .baseUrl(baseUrl)
                .credentials(username, secret)
                .build());
    }

    /**
     * Creates a client builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    private static HttpClient defaultHttpClient(SSLContext sslContext) {
        HttpClient.Builder builder = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .followRedirects(HttpClient.Redirect.NEVER);
        if (sslContext != null) {
            builder.sslContext(sslContext);
        }
        return builder.build();
    }

    /**
     * Returns the configuration backing this client.
     *
     * @return the configuration
     */
    public HttpMailConfig config() {
        return config;
    }

    /**
     * Returns the resolved HTTPS submission endpoint.
     *
     * @return the endpoint URL
     */
    public String endpoint() {
        return config.endpoint();
    }

    /**
     * Sends a built message as one HTTPS submission.
     *
     * @param mail the message to send
     * @return the send result with the Corbie message reference
     * @throws IOException               when the request or response fails
     * @throws IllegalArgumentException  when the message or envelope is invalid or uses
     *                                   SMTP-only envelope extensions
     * @throws HttpSubmissionException   when the endpoint refuses the submission
     */
    public SendResult send(Mail mail) throws IOException {
        return send(mail, SendOptions.defaults());
    }

    /**
     * Sends a built message with per-send options.
     *
     * @param mail    the message to send
     * @param options the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException               when the request or response fails
     * @throws IllegalArgumentException  when the message or envelope is invalid or uses
     *                                   SMTP-only envelope extensions
     * @throws HttpSubmissionException   when the endpoint refuses the submission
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
        return submit(envelope, HttpRequest.BodyPublishers.ofByteArray(body), options);
    }

    /**
     * Sends prebuilt RFC 5322 message bytes with an explicit envelope.
     *
     * @param envelope   the envelope for the message
     * @param rawMessage the raw RFC 5322 message bytes
     * @return the send result with the Corbie message reference
     * @throws IOException             when the request or response fails
     * @throws IllegalArgumentException when the envelope or message is invalid
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, byte[] rawMessage) throws IOException {
        return sendRaw(envelope, rawMessage, SendOptions.defaults());
    }

    /**
     * Sends prebuilt RFC 5322 message bytes with per-send options.
     *
     * @param envelope   the envelope for the message
     * @param rawMessage the raw RFC 5322 message bytes
     * @param options    the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException             when the request or response fails
     * @throws IllegalArgumentException when the envelope or message is invalid
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, byte[] rawMessage, SendOptions options)
            throws IOException {
        if (rawMessage == null) {
            throw new IllegalArgumentException("rawMessage is required");
        }
        return submitChecked(envelope, HttpRequest.BodyPublishers.ofByteArray(rawMessage), options);
    }

    /**
     * Streams a prebuilt RFC 5322 message from an input stream. The stream is
     * not closed by this method.
     *
     * @param envelope   the envelope for the message
     * @param rawMessage the raw RFC 5322 message stream
     * @return the send result with the Corbie message reference
     * @throws IOException             when the request, stream read, or response fails
     * @throws IllegalArgumentException when the envelope or stream is invalid
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, InputStream rawMessage) throws IOException {
        return sendRaw(envelope, rawMessage, SendOptions.defaults());
    }

    /**
     * Streams a prebuilt RFC 5322 message with per-send options. The stream is
     * not closed by this method.
     *
     * @param envelope   the envelope for the message
     * @param rawMessage the raw RFC 5322 message stream
     * @param options    the deadline and/or cancellation, or {@code null} for none
     * @return the send result with the Corbie message reference
     * @throws IOException             when the request, stream read, or response fails
     * @throws IllegalArgumentException when the envelope or stream is invalid
     * @throws HttpSubmissionException when the endpoint refuses the submission
     */
    public SendResult sendRaw(Envelope envelope, InputStream rawMessage, SendOptions options)
            throws IOException {
        if (rawMessage == null) {
            throw new IllegalArgumentException("rawMessage is required");
        }
        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.ofInputStream(
                () -> new FilterInputStream(rawMessage) {
                    @Override
                    public void close() {
                        // The caller owns the raw message stream.
                    }
                });
        return submitChecked(envelope, publisher, options);
    }

    private SendResult submitChecked(Envelope envelope, HttpRequest.BodyPublisher body,
                                     SendOptions options) throws IOException {
        ensureOpen();
        rejectUnsupportedEnvelope(envelope);
        return submit(envelope, body, options);
    }

    private SendResult submit(Envelope envelope, HttpRequest.BodyPublisher body,
                              SendOptions options) throws IOException {
        if (envelope == null) {
            throw new IllegalArgumentException("envelope is required");
        }
        List<Recipient> recipients = envelope.to();
        if (recipients == null || recipients.isEmpty()) {
            throw new IllegalArgumentException("envelope requires at least one recipient");
        }
        URI target = URI.create(withEnvelopeQuery(config.endpoint(), envelope));
        SendOptions effectiveOptions = options == null ? SendOptions.defaults() : options;
        Duration timeout = config.timeout();
        if (effectiveOptions.timeout().isPresent()
                && effectiveOptions.timeout().get().compareTo(timeout) < 0) {
            timeout = effectiveOptions.timeout().get();
        }
        String basic = Base64.getEncoder().encodeToString(
                (config.username() + ":" + config.secret()).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(target)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("Content-Type", "message/rfc822")
                .header("Authorization", "Basic " + basic)
                .POST(body)
                .build();

        HttpResponse<InputStream> response = execute(request, effectiveOptions);
        byte[] raw;
        try {
            raw = readCapped(response.body());
        } catch (IOException e) {
            throw new IOException("read HTTP submission response: " + e.getMessage(), e);
        }
        int status = response.statusCode();
        if (status == 202) {
            String messageRef = parseAcceptedMessageRef(raw);
            return new SendResult(true, List.of(), statusLine(status), messageRef, status);
        }
        throw error(response, raw);
    }

    private HttpResponse<InputStream> execute(HttpRequest request, SendOptions options)
            throws IOException {
        Cancellation cancellation = options.cancellation().orElse(null);
        if (cancellation != null && cancellation.isCancelled()) {
            throw new IOException("operation cancelled");
        }
        if (cancellation == null) {
            try {
                return http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("interrupted while submitting over HTTPS", e);
            } catch (IOException e) {
                throw new IOException("submit over HTTPS failed: " + e.getMessage(), e);
            }
        }
        CompletableFuture<HttpResponse<InputStream>> future =
                http.sendAsync(request, HttpResponse.BodyHandlers.ofInputStream());
        while (true) {
            if (cancellation.isCancelled()) {
                future.cancel(true);
                throw new IOException("operation cancelled");
            }
            try {
                return future.get(50, TimeUnit.MILLISECONDS);
            } catch (TimeoutException ignored) {
                // Poll the cooperative cancellation signal.
            } catch (InterruptedException e) {
                future.cancel(true);
                Thread.currentThread().interrupt();
                throw new IOException("interrupted while submitting over HTTPS", e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof IOException io) {
                    throw new IOException("submit over HTTPS failed: " + io.getMessage(), io);
                }
                if (cause instanceof RuntimeException runtime) {
                    throw runtime;
                }
                throw new IOException("submit over HTTPS failed", cause);
            }
        }
    }

    private static String withEnvelopeQuery(String endpoint, Envelope envelope) {
        StringBuilder query = new StringBuilder(endpoint.contains("?") ? "&" : "?");
        Path from = envelope.from();
        String fromAddress = from == null || from.isNull() ? "" : from.mailbox().toString();
        query.append("from=").append(URLEncoder.encode(fromAddress, StandardCharsets.UTF_8));
        for (Recipient recipient : envelope.to()) {
            String address = recipient.address().mailbox().toString();
            query.append("&to=").append(URLEncoder.encode(address, StandardCharsets.UTF_8));
        }
        return endpoint + query;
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

    private static byte[] readCapped(InputStream body) throws IOException {
        if (body == null) {
            return new byte[0];
        }
        try (InputStream in = body) {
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
        String trimmed = new String(raw, StandardCharsets.UTF_8).trim();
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

    private static HttpSubmissionException error(HttpResponse<?> response, byte[] raw) {
        int status = response.statusCode();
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
        Duration retryAfter = parseRetryAfter(
                response.headers().firstValue("Retry-After").orElse(null));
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
        String reason = switch (status) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 202 -> "Accepted";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            case 413 -> "Request Entity Too Large";
            case 415 -> "Unsupported Media Type";
            case 422 -> "Unprocessable Content";
            case 423 -> "Locked";
            case 429 -> "Too Many Requests";
            case 500 -> "Internal Server Error";
            case 503 -> "Service Unavailable";
            default -> "";
        };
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

    /**
     * Closes the client. The underlying HTTP client is managed by the JVM or
     * supplied by the caller, so this marks the client closed and stops further
     * sends.
     */
    @Override
    public void close() {
        closed.set(true);
    }

    /** Builds {@link HttpMailClient} instances. */
    public static class Builder {
        /** The configuration builder wrapped by this builder. */
        protected final HttpMailConfig.Builder config = HttpMailConfig.builder();

        /** Creates a builder. */
        protected Builder() {
        }

        /**
         * Sets the HTTPS submission base URL.
         *
         * @param baseUrl the base URL
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            config.baseUrl(baseUrl);
            return this;
        }

        /**
         * Sets the submission server host.
         *
         * @param host the server host
         * @return this builder
         */
        public Builder host(String host) {
            config.host(host);
            return this;
        }

        /**
         * Sets the submission server port.
         *
         * @param port the port
         * @return this builder
         */
        public Builder port(int port) {
            config.port(port);
            return this;
        }

        /**
         * Sets the submission credential.
         *
         * @param username the credential username
         * @param secret   the credential secret
         * @return this builder
         */
        public Builder credentials(String username, String secret) {
            config.credentials(username, secret);
            return this;
        }

        /**
         * Sets a custom HTTP client.
         *
         * @param httpClient the HTTP client
         * @return this builder
         */
        public Builder httpClient(HttpClient httpClient) {
            config.httpClient(httpClient);
            return this;
        }

        /**
         * Sets the TLS context used for the default HTTP client.
         *
         * @param sslContext the TLS context
         * @return this builder
         */
        public Builder sslContext(SSLContext sslContext) {
            config.sslContext(sslContext);
            return this;
        }

        /**
         * Sets the overall request timeout.
         *
         * @param timeout the timeout
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            config.timeout(timeout);
            return this;
        }

        /**
         * Alias for {@link #timeout(Duration)}.
         *
         * @param timeout the timeout
         * @return this builder
         */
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
