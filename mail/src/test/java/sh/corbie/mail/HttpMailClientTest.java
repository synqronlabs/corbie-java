package sh.corbie.mail;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import sh.corbie.mail.model.Envelope;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpMailClientTest {
    private HttpServer server;

    @AfterEach
    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String start(ExchangeHandler handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> handler.handle(exchange));
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @FunctionalInterface
    private interface ExchangeHandler {
        void handle(HttpExchange exchange) throws IOException;
    }

    @Test
    void validatesConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .credentials("user", "secret")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .baseUrl("https://smtp.example.com")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .baseUrl("https://smtp.example.com")
                .credentials("", "secret")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .baseUrl("ftp://smtp.example.com")
                .credentials("user", "secret")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .baseUrl("https://smtp.example.com")
                .host("smtp.example.com")
                .credentials("user", "secret")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailConfig.builder()
                .host("smtp.example.com")
                .port(0)
                .credentials("user", "secret")
                .build());
        assertThrows(IllegalArgumentException.class, () -> HttpMailClient.builder()
                .baseUrl("https://smtp.example.com")
                .credentials("user", "secret")
                .httpClient(null));
    }

    @Test
    void resolvesTheMessagesEndpoint() {
        assertEquals("https://smtp.example.com/v1/messages",
                HttpMailConfig.builder().host("smtp.example.com")
                        .credentials("user", "secret").build().endpoint());
        assertEquals("https://smtp.example.com:8443/v1/messages",
                HttpMailConfig.builder().host("smtp.example.com").port(8443)
                        .credentials("user", "secret").build().endpoint());
        assertEquals("https://smtp.example.com/custom/v1/messages",
                HttpMailConfig.builder().baseUrl("https://smtp.example.com/custom/")
                        .credentials("user", "secret").build().endpoint());
        assertEquals("https://smtp.example.com/v1/messages",
                HttpMailConfig.builder().baseUrl("https://smtp.example.com/v1/messages")
                        .credentials("user", "secret").build().endpoint());
        assertEquals("https://smtp.example.com/v1/messages",
                HttpSubmissionClient.builder().host("smtp.example.com")
                        .credentials("user", "secret").build().endpoint());
    }

    @Test
    void sendsAMessageWithBasicAuthAndEnvelopeQuery() throws Exception {
        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> path = new AtomicReference<>();
        AtomicReference<String> query = new AtomicReference<>();
        AtomicReference<String> contentType = new AtomicReference<>();
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        String baseUrl = start(exchange -> {
            method.set(exchange.getRequestMethod());
            path.set(exchange.getRequestURI().getPath());
            query.set(exchange.getRequestURI().getRawQuery());
            contentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            respond(exchange, 202, "{\"message_ref\":\"ref-123\"}");
        });

        Mail mail = MailBuilder.create()
                .from("Sender <sender@example.com>")
                .to("a@example.com", "b@example.com")
                .bcc("hidden@example.com")
                .subject("Hello")
                .textBody("hello body")
                .build();
        try (HttpMailClient client = HttpMailClient.builder()
                .baseUrl(baseUrl)
                .credentials("crb_tx_123", "secret")
                .build()) {
            SendResult result = client.send(mail);
            assertTrue(result.success());
            assertEquals("ref-123", result.messageRef());
            assertEquals(202, result.statusCode());
            assertEquals(202, result.code());
            assertTrue(result.recipients().isEmpty());
            assertEquals("202 Accepted", result.message());
        }
        assertEquals("POST", method.get());
        assertEquals("/v1/messages", path.get());
        assertTrue(query.get().contains("from=sender%40example.com"), query.get());
        assertTrue(query.get().contains("to=a%40example.com"), query.get());
        assertTrue(query.get().contains("to=b%40example.com"), query.get());
        assertTrue(query.get().contains("to=hidden%40example.com"), query.get());
        assertEquals("message/rfc822", contentType.get());
        assertEquals("Basic " + Base64.getEncoder().encodeToString(
                "crb_tx_123:secret".getBytes(StandardCharsets.UTF_8)), authorization.get());
        assertTrue(body.get().contains("From: Sender <sender@example.com>"));
        assertTrue(body.get().contains("Subject: Hello"));
        assertTrue(body.get().contains("hello body"));
        assertFalse(body.get().contains("hidden@example.com"));
    }

    @Test
    void sendsRawMessagesWithANullSenderAndStreamsWithoutClosing() throws Exception {
        AtomicReference<String> query = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        String baseUrl = start(exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            respond(exchange, 202, "{\"message_ref\":\"raw-1\"}");
        });
        String raw = "From: sender@example.com\r\nTo: recipient@example.com\r\n\r\nbody\r\n";
        TrackingInputStream stream = new TrackingInputStream(raw.getBytes(StandardCharsets.UTF_8));
        HttpMailClient client = HttpMailClient.connect(HttpMailConfig.builder()
                .baseUrl(baseUrl + "/")
                .credentials("user", "secret")
                .build());
        try {
            SendResult result = client.sendRaw(Envelope.builder()
                    .from(sh.corbie.mail.model.Path.nullPath())
                    .to(java.util.List.of(
                            sh.corbie.mail.model.Recipient.of("recipient@example.com")))
                    .build(), stream);
            assertEquals("raw-1", result.messageRef());
        } finally {
            client.close();
        }
        assertTrue(query.get().contains("from="), query.get());
        assertFalse(query.get().contains("from=null"), query.get());
        assertTrue(query.get().contains("to=recipient%40example.com"), query.get());
        assertEquals(raw, body.get());
        assertFalse(stream.closed);
    }

    @Test
    void rejectsSmtpOnlyEnvelopeExtensionsWithoutCallingTheServer() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        String baseUrl = start(exchange -> {
            calls.incrementAndGet();
            respond(exchange, 202, "{}");
        });
        HttpMailClient client = HttpMailClient.builder()
                .baseUrl(baseUrl)
                .credentials("user", "secret")
                .build();
        Envelope requiringTls = Envelope.builder()
                .from("sender@example.com")
                .to(java.util.List.of(sh.corbie.mail.model.Recipient.of("to@example.com")))
                .requireTls(true)
                .build();
        assertThrows(IllegalArgumentException.class, () -> client.sendRaw(
                requiringTls, "raw".getBytes(StandardCharsets.UTF_8)));
        Envelope requiringDeliveryBy = Envelope.builder()
                .from("sender@example.com")
                .to(java.util.List.of(sh.corbie.mail.model.Recipient.of("to@example.com")))
                .deliveryBy(new sh.corbie.mail.model.DeliveryBy(3600,
                        sh.corbie.mail.model.DeliveryByMode.NOTIFY, false))
                .build();
        assertThrows(IllegalArgumentException.class, () -> client.sendRaw(
                requiringDeliveryBy, "raw".getBytes(StandardCharsets.UTF_8)));
        assertEquals(0, calls.get());
    }

    @Test
    void mapsHttpRefusalsAndRetryAfter() throws Exception {
        String baseUrl = start(exchange -> {
            exchange.getResponseHeaders().add("Retry-After", "60");
            respond(exchange, 403,
                    "{\"code\":\"not_permitted\",\"detail\":\"sender domain is not granted\","
                            + "\"smtp\":{\"code\":550,\"enhanced_code\":\"5.7.1\","
                            + "\"message\":\"sender domain is not granted\"}}");
        });
        HttpMailClient client = HttpMailClient.builder()
                .baseUrl(baseUrl)
                .credentials("user", "secret")
                .build();
        Mail mail = MailBuilder.create()
                .from("sender@example.com")
                .to("recipient@example.com")
                .subject("Hello")
                .textBody("body")
                .build();
        HttpException error = assertThrows(HttpException.class, () -> client.send(mail));
        assertTrue(error instanceof HttpSubmissionException);
        assertEquals(403, error.statusCode());
        assertEquals("not_permitted", error.code());
        assertEquals("sender domain is not granted", error.detail());
        assertEquals(Duration.ofSeconds(60), error.retryAfter());
        assertTrue(error.permanent());
        assertFalse(error.retryable());
        assertEquals(550, error.smtpResponse().code());
        assertEquals(550, error.smtp().code());
        assertEquals("5.7.1", error.smtp().enhancedCode());
        assertTrue(error.getCause() instanceof SmtpException);
    }

    @Test
    void rateLimitsAreRetryableAndMalformedAcceptedBodiesFail() throws Exception {
        String limitedUrl = start(exchange -> respond(exchange, 429,
                "{\"code\":\"rate_limited\",\"detail\":\"slow down\"}"));
        HttpMailClient limited = HttpMailClient.builder()
                .baseUrl(limitedUrl)
                .credentials("user", "secret")
                .build();
        HttpException error = assertThrows(HttpException.class, () -> limited.sendRaw(
                Envelope.builder().from("sender@example.com")
                        .to(java.util.List.of(sh.corbie.mail.model.Recipient.of("to@example.com")))
                        .build(),
                "From: sender@example.com\r\n\r\nbody\r\n".getBytes(StandardCharsets.UTF_8)));
        assertEquals(429, error.statusCode());
        assertTrue(error.retryable());
        assertFalse(error.permanent());
        assertEquals(Duration.ZERO, error.retryAfter());
        assertNull(error.smtpResponse());

        stop();
        String badUrl = start(exchange -> respond(exchange, 202, "not-json"));
        HttpMailClient bad = HttpMailClient.builder()
                .baseUrl(badUrl)
                .credentials("user", "secret")
                .build();
        assertThrows(IOException.class, () -> bad.sendRaw(
                Envelope.builder().from("sender@example.com")
                        .to(java.util.List.of(sh.corbie.mail.model.Recipient.of("to@example.com")))
                        .build(),
                "message".getBytes(StandardCharsets.UTF_8)));
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(bytes);
        out.writeTo(exchange.getResponseBody());
        exchange.close();
    }

    private static final class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed;

        TrackingInputStream(byte[] data) {
            super(data);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
