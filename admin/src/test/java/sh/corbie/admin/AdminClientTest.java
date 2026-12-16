package sh.corbie.admin;

import sh.corbie.admin.exception.ApiException;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.Listener;
import sh.corbie.admin.model.ListenerNotificationSetting;
import sh.corbie.admin.model.ListenerType;
import sh.corbie.admin.model.MTARateLimitPolicy;
import sh.corbie.admin.model.MailAnalyticsBucketGranularity;
import sh.corbie.admin.model.MailAnalyticsListenerOverview;
import sh.corbie.admin.model.MailAnalyticsListenerState;
import sh.corbie.admin.model.ReplaceDomainRequest;
import sh.corbie.admin.model.SmtpRelay;
import sh.corbie.admin.model.StreamType;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminClientTest {
    private static HttpServer server;
    private static int port;

    private static final AtomicReference<String> LAST_METHOD = new AtomicReference<>();
    private static final AtomicReference<String> LAST_AUTH = new AtomicReference<>();
    private static final AtomicReference<String> LAST_BODY = new AtomicReference<>();
    private static final AtomicReference<String> LAST_PATH = new AtomicReference<>();
    private static final AtomicReference<String> LAST_QUERY = new AtomicReference<>();

    @BeforeAll
    static void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", AdminClientTest::handle);
        server.start();
        port = server.getAddress().getPort();
    }

    @AfterAll
    static void stop() {
        server.stop(0);
    }

    private static void handle(HttpExchange exchange) throws IOException {
        LAST_METHOD.set(exchange.getRequestMethod());
        LAST_AUTH.set(exchange.getRequestHeaders().getFirst("Authorization"));
        LAST_BODY.set(new String(sh.corbie.admin.internal.Java8.readAllBytes(exchange.getRequestBody()), StandardCharsets.UTF_8));
        LAST_PATH.set(exchange.getRequestURI().getPath());
        LAST_QUERY.set(exchange.getRequestURI().getRawQuery());

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (path.equals("/v1/tenants/acme/domains") && method.equals("GET")) {
            exchange.getResponseHeaders().add("X-Next-Page-Token", "next-token");
            respond(exchange, 200, "[" + domainJSON() + "]");
        } else if (path.equals("/v1/tenants/acme/domains") && method.equals("POST")) {
            respond(exchange, 201, domainJSON());
        } else if (path.equals("/v1/tenants/acme/listeners") && method.equals("POST")) {
            respond(exchange, 201, listenerJSON());
        } else if (path.equals("/v1/tenants/acme/listeners/l1") && method.equals("GET")) {
            respond(exchange, 200, listenerJSON());
        } else if (path.equals("/v1/tenants/acme/listeners/l1/notifications") && method.equals("GET")) {
            respond(exchange, 200, listenerNotificationsJSON(true));
        } else if (path.equals("/v1/tenants/acme/listeners/l1/notifications") && method.equals("PUT")) {
            respond(exchange, 200, listenerNotificationsJSON(false));
        } else if (path.equals("/v1/tenants/acme/mail-analytics/listener-overview") && method.equals("GET")) {
            respond(exchange, 200, mailAnalyticsListenerOverviewJSON());
        } else if (path.equals("/v1/tenants/acme/mta-rate-limit-override") && method.equals("GET")) {
            respond(exchange, 200, mtaRateLimitOverrideJSON());
        } else if (path.equals("/v1/tenants/acme/mta-rate-limit-override") && method.equals("PUT")) {
            respond(exchange, 200, mtaRateLimitOverrideJSON());
        } else if (path.equals("/v1/tenants/acme/domains/d1") && method.equals("GET")) {
            respond(exchange, 200, domainJSON());
        } else if (path.equals("/v1/tenants/acme/domains/d1") && method.equals("PUT")) {
            respond(exchange, 200, domainJSON());
        } else if (path.equals("/v1/tenants/acme/domains/d1/dkim-rotation") && method.equals("POST")) {
            respond(exchange, 202, domainJSON());
        } else if (path.equals("/v1/tenants/acme/auto-reply-templates/ref/welcome") && method.equals("GET")) {
            respond(exchange, 200, autoReplyTemplateJSON());
        } else if (path.equals("/v1/tenants/acme/storage-integrations/ref/archive") && method.equals("GET")) {
            respond(exchange, 200, storageIntegrationJSON());
        } else if (path.equals("/v1/tenants/acme/webhook-endpoints/ref/hooks") && method.equals("GET")) {
            respond(exchange, 200, webhookEndpointJSON());
        } else if (path.equals("/v1/tenants/acme/smtp-forward-destinations/ref/forwarding")
                && method.equals("GET")) {
            respond(exchange, 200, smtpForwardDestinationJSON());
        } else if (path.equals("/v1/tenants/acme/smtp-relays/ref/primary") && method.equals("GET")) {
            respond(exchange, 200, smtpRelayJSON());
        } else if (path.equals("/v1/tenants/acme/smtp-relays/r1") && method.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            exchange.getResponseHeaders().add("X-Trace-ID", "0123456789abcdef0123456789abcdef");
            respond(exchange, 422, "{\"type\":\"urn:corbie:problem:validation_failed\","
                    + "\"title\":\"Validation failed\",\"status\":422,"
                    + "\"code\":\"validation_failed\",\"detail\":\"slug is invalid\","
                    + "\"trace_id\":\"0123456789abcdef0123456789abcdef\","
                    + "\"errors\":[{\"pointer\":\"/slug\",\"code\":\"invalid_slug\","
                    + "\"detail\":\"bad slug\"}]}");
        }
    }

    private static String domainJSON() {
        return "{\"id\":\"d1\",\"tenant_id\":\"t1\",\"domain_name\":\"example.com\","
                + "\"verification_token\":\"tok\",\"sending_enabled\":true,"
                + "\"dkim_active_selector\":\"crb1\","
                + "\"dkim_rotated_at\":\"2026-01-01T00:00:00Z\","
                + "\"dkim_rotation_requested_at\":null,\"spf_verified\":false,"
                + "\"dkim_verified\":false,\"dmarc_verified\":false,"
                + "\"dmarc_report_address\":null,\"dns_last_checked_at\":null,"
                + "\"status\":\"pending\"}";
    }

    private static String autoReplyTemplateJSON() {
        return "{\"id\":\"art1\",\"tenant_id\":\"t1\",\"template_ref\":\"welcome\","
                + "\"display_name\":\"Welcome\",\"from_address\":\"a@b.com\"}";
    }

    private static String storageIntegrationJSON() {
        return "{\"id\":\"s1\",\"tenant_id\":\"t1\",\"storage_ref\":\"archive\","
                + "\"display_name\":\"Archive\",\"is_active\":true,\"credentials_present\":true}";
    }

    private static String webhookEndpointJSON() {
        return "{\"id\":\"w1\",\"tenant_id\":\"t1\",\"webhook_ref\":\"hooks\","
                + "\"display_name\":\"Hooks\",\"target_url\":\"https://example.com/hook\","
                + "\"signing_kid\":\"k1\",\"has_signing_secret\":true,\"is_active\":true,"
                + "\"created_at\":\"2026-01-01T00:00:00Z\",\"updated_at\":\"2026-01-01T00:00:00Z\"}";
    }

    private static String smtpForwardDestinationJSON() {
        return "{\"id\":\"f1\",\"tenant_id\":\"t1\",\"destination_ref\":\"forwarding\","
                + "\"display_name\":\"Forward\",\"email_address\":\"f@example.com\","
                + "\"verification_status\":\"pending\",\"delivery_status\":\"queued\","
                + "\"created_at\":\"2026-01-01T00:00:00Z\",\"updated_at\":\"2026-01-01T00:00:00Z\"}";
    }

    private static String smtpRelayJSON() {
        return "{\"id\":\"r1\",\"tenant_id\":\"t1\",\"relay_ref\":\"primary\","
                + "\"display_name\":\"Primary\",\"is_active\":true,\"credentials_present\":true,"
                + "\"host\":\"smtp.relay.example\",\"port\":587,\"username\":\"relay-user\","
                + "\"password\":{\"present\":true,\"length\":32}}";
    }

    private static String mtaRateLimitOverrideJSON() {
        return "{\"scope\":\"tenant\",\"tenant_id\":\"t1\","
                + "\"inherited\":{\"message_rate_per_minute\":60,\"recipient_rate_per_minute\":600,"
                + "\"task_rate_per_minute\":600,\"burst\":50,\"max_concurrency\":10},"
                + "\"effective\":{\"message_rate_per_minute\":60,\"recipient_rate_per_minute\":600,"
                + "\"task_rate_per_minute\":600,\"burst\":50,\"max_concurrency\":10},"
                + "\"effective_source\":\"guardrail\"}";
    }

    private static String listenerJSON() {
        return "{\"id\":\"l1\",\"tenant_id\":\"t1\",\"display_name\":\"Listener\","
                + "\"listener_type\":\"mta\",\"stream_type\":\"marketing\","
                + "\"default_terminal_action_type\":\"DROP\","
                + "\"default_terminal_action_payload\":{},\"rspamd_scanning_enabled\":true}";
    }

    private static String listenerNotificationsJSON(boolean enabled) {
        return "{\"enabled\":" + enabled + ",\"subject\":\"corbie.client.events\","
                + "\"consumer\":\"listener-l1-events\"}";
    }

    private static String mailAnalyticsListenerOverviewJSON() {
        String metrics = "{\"accepted_messages\":{\"total\":10,\"submission\":6,\"mta\":4},"
                + "\"egress_tasks\":7,"
                + "\"delivery_success_rate\":{\"numerator\":5,\"denominator\":6,\"value\":0.8333},"
                + "\"smtp_responses\":{\"successful\":5,\"temporary_failure\":1,\"permanent_failure\":0}}";
        return "{\"start_at\":\"2026-09-01T00:00:00Z\",\"end_at\":\"2026-09-02T00:00:00Z\","
                + "\"bucket_granularity\":\"hour\",\"queried_at\":\"2026-09-02T00:00:05Z\","
                + "\"eventual_consistency_notice\":\"ledger data is eventually consistent\","
                + "\"listener\":{\"listener_id\":\"l1\",\"display_name\":\"Listener\","
                + "\"listener_state\":\"current\"},"
                + "\"summary\":" + metrics + ","
                + "\"time_series\":[{\"bucket_start\":\"2026-09-01T00:00:00Z\","
                + "\"bucket_end\":\"2026-09-01T01:00:00Z\",\"metrics\":" + metrics + "}]}";
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private AdminClient client() {
        return new AdminClient("http://127.0.0.1:" + port, "secret-token");
    }

    @Test
    void sendsBearerTokenAndParsesPagination() throws IOException {
        Paged<Domain> page = client().workspace("acme").domains().list();
        assertEquals("Bearer secret-token", LAST_AUTH.get());
        assertEquals("GET", LAST_METHOD.get());
        Page<Domain> first = page.firstPage();
        assertEquals(1, first.items().size());
        assertEquals("example.com", first.items().get(0).domainName());
        assertEquals("next-token", first.nextPageToken());
        assertTrue(first.hasNext());
        assertFalse(first.hasPrevious());
    }

    @Test
    void serializesRequestsAsSnakeCaseAndOmitsUnsetOptionals() throws IOException {
        client().workspace("acme").domains().create("example.com");
        assertEquals("POST", LAST_METHOD.get());
        assertTrue(LAST_BODY.get().contains("\"domain_name\":\"example.com\""));
        assertFalse(LAST_BODY.get().contains("domainName"));
        assertFalse(LAST_BODY.get().contains("dmarc_report_address"));
    }

    @Test
    void sendsExplicitNullForRequiredNullableFields() throws IOException {
        client().workspace("acme").domains().get("d1").replace((String) null);
        assertEquals("PUT", LAST_METHOD.get());
        assertEquals("{\"dmarc_report_address\":null,\"sending_enabled\":true}", LAST_BODY.get());
    }

    @Test
    void replacesDomainSendingStateAndRequestsDkimRotation() throws IOException {
        Domain domain = client().workspace("acme").domains().get("d1");
        domain.replace(null, false);
        assertEquals("PUT", LAST_METHOD.get());
        assertEquals("{\"dmarc_report_address\":null,\"sending_enabled\":false}", LAST_BODY.get());

        domain.replace(ReplaceDomainRequest.builder()
                .dmarcReportAddress("dmarc@example.com")
                .sendingEnabled(true)
                .build());
        assertEquals("{\"dmarc_report_address\":\"dmarc@example.com\",\"sending_enabled\":true}", LAST_BODY.get());

        domain.rotateDkimKey();
        assertEquals("POST", LAST_METHOD.get());
        assertEquals("/v1/tenants/acme/domains/d1/dkim-rotation", LAST_PATH.get());

        client().workspace("acme").domains().rotateDkimKey("d1");
        assertEquals("/v1/tenants/acme/domains/d1/dkim-rotation", LAST_PATH.get());
    }

    @Test
    void configuratorOverloadBuildsAndSendsTheRequest() throws IOException {
        client().workspace("acme").listeners().create(listener -> listener
                .displayName("Inbound")
                .listenerType(ListenerType.MTA)
                .streamType(StreamType.MARKETING));
        assertEquals("POST", LAST_METHOD.get());
        assertTrue(LAST_BODY.get().contains("\"display_name\":\"Inbound\""));
        assertTrue(LAST_BODY.get().contains("\"listener_type\":\"mta\""));
    }

    @Test
    void rejectsLooseMtaRateLimitOverrideBeforeSending() {
        MTARateLimitPolicy looser = new MTARateLimitPolicy(600, 6000, 600, 100, 50);
        assertThrows(IllegalArgumentException.class,
                () -> client().workspace("acme").mtaRateLimits().put(looser));
    }

    @Test
    void acceptsStricterMtaRateLimitOverride() throws IOException {
        client().workspace("acme").mtaRateLimits().put(new MTARateLimitPolicy(30, 300, 300, 25, 5));
        assertEquals("PUT", LAST_METHOD.get());
    }

    @Test
    void getByRefResolvesAndRebindsToIdPath() throws IOException {
        assertEquals("art1", client().workspace("acme").autoReplyTemplates().getByRef("welcome").id());
        assertEquals("/v1/tenants/acme/auto-reply-templates/ref/welcome", LAST_PATH.get());

        assertEquals("s1", client().workspace("acme").storageIntegrations().getByRef("archive").id());
        assertEquals("/v1/tenants/acme/storage-integrations/ref/archive", LAST_PATH.get());

        assertEquals("w1", client().workspace("acme").webhookEndpoints().getByRef("hooks").id());
        assertEquals("/v1/tenants/acme/webhook-endpoints/ref/hooks", LAST_PATH.get());

        assertEquals("f1", client().workspace("acme").smtpForwardDestinations().getByRef("forwarding").id());
        assertEquals("/v1/tenants/acme/smtp-forward-destinations/ref/forwarding", LAST_PATH.get());

        SmtpRelay relay = client().workspace("acme").smtpRelays().getByRef("primary");
        assertEquals("r1", relay.id());
        assertEquals("smtp.relay.example", relay.host());
        assertEquals(Integer.valueOf(587), relay.port());
        assertEquals("relay-user", relay.username());
        assertEquals(32, relay.password().length());
        assertEquals("/v1/tenants/acme/smtp-relays/ref/primary", LAST_PATH.get());

        relay.delete();
        assertEquals("/v1/tenants/acme/smtp-relays/r1", LAST_PATH.get());
    }

    @Test
    void readsAndUpdatesListenerNotificationSettings() throws IOException {
        Listener listener = client().workspace("acme").listeners().get("l1");

        ListenerNotificationSetting setting = listener.notificationSetting();
        assertEquals("GET", LAST_METHOD.get());
        assertEquals("/v1/tenants/acme/listeners/l1/notifications", LAST_PATH.get());
        assertTrue(setting.enabled());
        assertEquals("corbie.client.events", setting.subject());
        assertEquals("listener-l1-events", setting.consumer());

        ListenerNotificationSetting updated = listener.updateNotifications(n -> n.enabled(false));
        assertEquals("PUT", LAST_METHOD.get());
        assertEquals("/v1/tenants/acme/listeners/l1/notifications", LAST_PATH.get());
        assertTrue(LAST_BODY.get().contains("\"enabled\":false"));
        assertFalse(updated.enabled());
    }

    @Test
    void fetchesMailAnalyticsListenerOverview() throws IOException {
        MailAnalyticsListenerOverview overview = client().workspace("acme").mailAnalytics()
                .getMailAnalyticsListenerOverview("2026-09-01T00:00:00Z", "2026-09-02T00:00:00Z", "l1");
        assertEquals("GET", LAST_METHOD.get());
        assertEquals("/v1/tenants/acme/mail-analytics/listener-overview", LAST_PATH.get());
        assertTrue(LAST_QUERY.get().contains("listener_id=l1"));
        assertEquals(MailAnalyticsBucketGranularity.HOUR, overview.bucketGranularity());
        assertEquals(MailAnalyticsListenerState.CURRENT, overview.listener().listenerState());
        assertEquals(10, overview.summary().acceptedMessages().total());
        assertEquals(7, overview.summary().egressTasks());
        assertEquals(1, overview.timeSeries().size());
        assertEquals("2026-09-01T01:00:00Z", overview.timeSeries().get(0).bucketEnd());
        assertEquals(5, overview.timeSeries().get(0).metrics().smtpResponses().successful());
    }

    @Test
    void parsesRfc9457ProblemIntoApiException() {
        ApiException error = assertThrows(ApiException.class,
                () -> client().workspace("missing").domains().list());
        assertEquals(422, error.status());
        assertEquals("validation_failed", error.code());
        assertEquals("slug is invalid", error.detail());
        assertEquals("0123456789abcdef0123456789abcdef", error.traceId());
        assertEquals(1, error.errors().size());
        assertEquals("/slug", error.errors().get(0).pointer());
        assertEquals("invalid_slug", error.errors().get(0).code());
    }

    @Test
    void defaultsToTheProductionBaseUrl() {
        AdminClient client = new AdminClient("token");
        assertEquals("https://api.corbie.sh", client.baseUrl());
        assertEquals(AdminClient.DEFAULT_BASE_URL, client.baseUrl());
        assertEquals("v1", client.apiVersion());
    }
}
