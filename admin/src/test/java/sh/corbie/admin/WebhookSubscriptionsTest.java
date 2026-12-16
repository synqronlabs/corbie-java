package sh.corbie.admin;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sh.corbie.admin.internal.Java8;
import sh.corbie.admin.model.CreateWebhookSubscriptionRequest;
import sh.corbie.admin.model.ReplaceWebhookSubscriptionRequest;
import sh.corbie.admin.model.WebhookEventType;
import sh.corbie.admin.model.WebhookSubscription;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookSubscriptionsTest {
    private static final String ENDPOINT_ID = "00000000-0000-0000-0000-000000000001";
    private HttpServer server;
    private AdminClient client;
    private final AtomicReference<String> method = new AtomicReference<String>();
    private final AtomicReference<String> path = new AtomicReference<String>();
    private final AtomicReference<String> body = new AtomicReference<String>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        client = new AdminClient("http://127.0.0.1:" + server.getAddress().getPort(), "token");
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        method.set(exchange.getRequestMethod());
        path.set(exchange.getRequestURI().getPath());
        body.set(new String(Java8.readAllBytes(exchange.getRequestBody()), StandardCharsets.UTF_8));
        String requestMethod = exchange.getRequestMethod();
        if ("DELETE".equals(requestMethod)) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        if (path.get().endsWith("/webhook-subscriptions") && "GET".equals(requestMethod)) {
            respond(exchange, 200, "[" + subscriptionJSON() + "]");
        } else if (path.get().endsWith("/webhook-subscriptions") && "POST".equals(requestMethod)) {
            respond(exchange, 201, subscriptionJSON());
        } else {
            respond(exchange, 200, subscriptionJSON());
        }
    }

    private static String subscriptionJSON() {
        return "{\"id\":\"s1\",\"tenant_id\":\"t1\",\"listener_id\":\"l1\","
                + "\"webhook_endpoint_id\":\"" + ENDPOINT_ID + "\","
                + "\"event_types\":[\"accepted\",\"fault\"],"
                + "\"created_at\":\"2026-01-01T00:00:00Z\"}";
    }

    @Test
    void managesListenerSubscriptionsAndEventTypes() throws Exception {
        List<WebhookSubscription> subscriptions =
                client.workspace("acme").listeners().get("l1").webhookSubscriptions().list().toList();
        assertEquals(1, subscriptions.size());
        WebhookSubscription subscription = subscriptions.get(0);
        assertEquals("s1", subscription.id());
        assertEquals("l1", subscription.listenerId());
        assertEquals(ENDPOINT_ID, subscription.webhookEndpointId());
        assertEquals(Arrays.asList(WebhookEventType.ACCEPTED, WebhookEventType.FAULT),
                subscription.eventTypes());
        assertEquals("/v1/tenants/acme/listeners/l1/webhook-subscriptions", path.get());

        WebhookSubscription created = client.workspace("acme").listeners().get("l1")
                .webhookSubscriptions().create(CreateWebhookSubscriptionRequest.builder()
                        .webhookEndpointId(ENDPOINT_ID)
                        .eventTypes(WebhookEventType.ACCEPTED, WebhookEventType.ATTEMPT)
                        .build());
        assertEquals("POST", method.get());
        assertEquals("/v1/tenants/acme/listeners/l1/webhook-subscriptions", path.get());
        assertTrue(body.get().contains("\"webhook_endpoint_id\":\"" + ENDPOINT_ID + "\""));
        assertTrue(body.get().contains("\"event_types\":[\"accepted\",\"attempt\"]"));
        assertEquals("s1", created.id());

        WebhookSubscription replaced = created.replace(
                ReplaceWebhookSubscriptionRequest.builder()
                        .eventTypes(WebhookEventType.ALL)
                        .build());
        assertEquals("PUT", method.get());
        assertEquals("/v1/tenants/acme/listeners/l1/webhook-subscriptions/s1", path.get());
        assertEquals("{\"event_types\":[\"*\"]}", body.get());
        assertEquals("s1", replaced.id());

        replaced.delete();
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/listeners/l1/webhook-subscriptions/s1", path.get());

        WebhookSubscription viaWorkspace = client.workspace("acme").webhookSubscriptions()
                .create("l1", new CreateWebhookSubscriptionRequest(
                        ENDPOINT_ID, WebhookEventType.ACCEPTED));
        assertEquals("POST", method.get());
        assertEquals("/v1/tenants/acme/listeners/l1/webhook-subscriptions", path.get());
        assertEquals("s1", viaWorkspace.id());
    }

    @Test
    void validatesEventTypeSelections() {
        assertThrows(IllegalArgumentException.class, () ->
                new CreateWebhookSubscriptionRequest(ENDPOINT_ID, Java8.<WebhookEventType>list()));
        assertThrows(IllegalArgumentException.class, () ->
                new CreateWebhookSubscriptionRequest(ENDPOINT_ID,
                        Arrays.asList(WebhookEventType.ALL, WebhookEventType.ACCEPTED)));
        assertThrows(IllegalArgumentException.class, () ->
                new CreateWebhookSubscriptionRequest("not-a-uuid",
                        Java8.list(WebhookEventType.ACCEPTED)));
        assertThrows(IllegalArgumentException.class, () ->
                ReplaceWebhookSubscriptionRequest.builder()
                        .eventTypes(Java8.<WebhookEventType>list()).build());
        assertEquals("*", WebhookEventType.ALL.wire());
        assertEquals(WebhookEventType.ATTEMPT, WebhookEventType.fromWire("attempt"));
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
