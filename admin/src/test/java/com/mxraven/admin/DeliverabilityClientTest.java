package com.mxraven.admin;

import com.mxraven.admin.client.DeliverabilityClient;
import com.mxraven.admin.model.TenantReputation;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliverabilityClientTest {
    private HttpServer server;
    private DeliverabilityClient deliverability;
    private final AtomicReference<String> path = new AtomicReference<>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        AdminClient client = new AdminClient("http://127.0.0.1:" + server.getAddress().getPort(), "token");
        deliverability = client.workspace("acme").deliverability();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        path.set(exchange.getRequestURI().getPath());
        if (path.get().equals("/v1/tenants/acme/reputation")
                && exchange.getRequestMethod().equals("GET")) {
            respond(exchange, 200, "{\"tenant_id\":\"t1\",\"score\":92,"
                    + "\"consecutive_negative_count\":1,\"successful_delivery_count\":1200,"
                    + "\"successes_since_negative\":40,\"negative_feedback_count\":3,"
                    + "\"last_positive_at\":\"2026-01-02T00:00:00Z\","
                    + "\"last_negative_at\":\"2026-01-01T00:00:00Z\","
                    + "\"updated_at\":\"2026-01-02T00:00:00Z\"}");
        } else {
            respond(exchange, 404, "{}");
        }
    }

    @Test
    void readsTheWorkspaceReputation() throws Exception {
        TenantReputation reputation = deliverability.reputation();
        assertEquals("/v1/tenants/acme/reputation", path.get());
        assertEquals(92, reputation.score());
        assertEquals(1, reputation.consecutiveNegativeCount());
        assertEquals(1200, reputation.successfulDeliveryCount());
        assertEquals(3, reputation.negativeFeedbackCount());
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
