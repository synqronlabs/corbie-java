package sh.corbie.admin;

import sh.corbie.admin.client.ConnectedAppsClient;
import sh.corbie.admin.model.ConnectedAppInstallation;
import sh.corbie.admin.model.ConnectedAppInstallationStatus;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConnectedAppsClientTest {
    private HttpServer server;
    private ConnectedAppsClient apps;
    private final AtomicReference<String> method = new AtomicReference<>();
    private final AtomicReference<String> path = new AtomicReference<>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        AdminClient client = new AdminClient("http://127.0.0.1:" + server.getAddress().getPort(), "token");
        apps = client.workspace("acme").connectedApps();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        method.set(exchange.getRequestMethod());
        path.set(exchange.getRequestURI().getPath());
        String requestPath = exchange.getRequestURI().getPath();
        String requestMethod = exchange.getRequestMethod();

        if (requestPath.equals("/v1/tenants/acme/connected-apps") && requestMethod.equals("GET")) {
            respond(exchange, 200, "[" + installationJSON() + "," + revokedInstallationJSON() + "]");
        } else if (requestPath.equals("/v1/tenants/acme/connected-apps/i1")
                && requestMethod.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            respond(exchange, 404, "{}");
        }
    }

    @Test
    void listsAndRevokesInstallations() throws Exception {
        List<ConnectedAppInstallation> installations = apps.list();
        assertEquals(2, installations.size());
        assertEquals("Risk bot", installations.get(0).appName());
        assertEquals("client-1", installations.get(0).clientId());
        assertEquals("connected_apps.read", installations.get(0).scopes().get(0));
        assertEquals(ConnectedAppInstallationStatus.ACTIVE, installations.get(0).status());
        assertEquals("2026-01-01T00:00:00Z", installations.get(0).approvedAt());
        assertEquals(ConnectedAppInstallationStatus.REVOKED, installations.get(1).status());
        assertEquals("2026-02-01T00:00:00Z", installations.get(1).revokedAt());

        apps.revoke("i1");
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/connected-apps/i1", path.get());
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String installationJSON() {
        return "{\"id\":\"i1\",\"app_name\":\"Risk bot\",\"client_id\":\"client-1\","
                + "\"scopes\":[\"connected_apps.read\"],\"status\":\"active\","
                + "\"approved_at\":\"2026-01-01T00:00:00Z\",\"last_used_at\":null}";
    }

    private static String revokedInstallationJSON() {
        return "{\"id\":\"i2\",\"app_name\":\"Legacy\",\"client_id\":\"client-2\","
                + "\"scopes\":[],\"status\":\"revoked\","
                + "\"approved_at\":\"2025-12-01T00:00:00Z\","
                + "\"revoked_at\":\"2026-02-01T00:00:00Z\",\"last_used_at\":null}";
    }
}
