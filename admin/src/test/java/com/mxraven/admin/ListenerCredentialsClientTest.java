package com.mxraven.admin;

import com.mxraven.admin.client.ListenerCredentialsClient;
import com.mxraven.admin.model.IssuedListenerCredential;
import com.mxraven.admin.model.ListenerCredential;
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

class ListenerCredentialsClientTest {
    private HttpServer server;
    private ListenerCredentialsClient credentials;

    private final AtomicReference<String> method = new AtomicReference<>();
    private final AtomicReference<String> path = new AtomicReference<>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        AdminClient client = new AdminClient("http://127.0.0.1:" + server.getAddress().getPort(), "token");
        credentials = new ListenerCredentialsClient(client, "/tenants/acme/listeners/l1/credentials");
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

        if (requestPath.equals("/v1/tenants/acme/listeners/l1/credentials")
                && requestMethod.equals("GET")) {
            exchange.getResponseHeaders().add("X-Next-Page-Token", "next");
            respond(exchange, 200, "[" + credentialJSON() + "]");
        } else if (requestPath.equals("/v1/tenants/acme/listeners/l1/credentials")
                && requestMethod.equals("POST")) {
            respond(exchange, 201, """
                    {"id":"c1","tenant_id":"t1","listener_id":"l1","username":"mxr_tx_1",
                     "secret":"one-time"}""");
        } else if (requestPath.equals("/v1/tenants/acme/listeners/l1/credentials/c1")
                && requestMethod.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            respond(exchange, 404, "{}");
        }
    }

    @Test
    void listsCreatesAndDeletesCredentials() throws Exception {
        Page<ListenerCredential> page = credentials.list().firstPage();
        assertEquals("/v1/tenants/acme/listeners/l1/credentials", path.get());
        assertEquals("next", page.nextPageToken());
        assertEquals("mxr_tx_1", page.items().get(0).username());

        IssuedListenerCredential issued = credentials.create();
        assertEquals("POST", method.get());
        assertEquals("one-time", issued.secret());

        page.items().get(0).delete();
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/listeners/l1/credentials/c1", path.get());
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String credentialJSON() {
        return """
                {"id":"c1","tenant_id":"t1","listener_id":"l1","username":"mxr_tx_1"}""";
    }
}
