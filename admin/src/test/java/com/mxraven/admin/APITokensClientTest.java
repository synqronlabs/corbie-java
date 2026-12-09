package com.mxraven.admin;

import com.mxraven.admin.client.APITokensClient;
import com.mxraven.admin.model.APIToken;
import com.mxraven.admin.model.IssuedAPIToken;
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

class APITokensClientTest {
    private HttpServer server;
    private APITokensClient tokens;

    private final AtomicReference<String> method = new AtomicReference<>();
    private final AtomicReference<String> path = new AtomicReference<>();
    private final AtomicReference<String> query = new AtomicReference<>();
    private final AtomicReference<String> body = new AtomicReference<>();

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
        AdminClient client = new AdminClient("http://127.0.0.1:" + server.getAddress().getPort(), "token");
        tokens = client.workspace("acme").apiTokens();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        method.set(exchange.getRequestMethod());
        path.set(exchange.getRequestURI().getPath());
        query.set(exchange.getRequestURI().getRawQuery());
        body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        String requestPath = exchange.getRequestURI().getPath();
        String requestMethod = exchange.getRequestMethod();

        if (requestPath.equals("/v1/tenants/acme/api-tokens") && requestMethod.equals("GET")) {
            exchange.getResponseHeaders().add("X-Next-Page-Token", "next");
            respond(exchange, 200, "[" + tokenJSON() + "]");
        } else if (requestPath.equals("/v1/tenants/acme/api-tokens") && requestMethod.equals("POST")) {
            respond(exchange, 201, "{\"token\":\"secret\",\"api_token\":" + tokenJSON() + "}");
        } else if (requestPath.equals("/v1/tenants/acme/api-tokens/t1")
                && requestMethod.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else {
            respond(exchange, 404, "{}");
        }
    }

    @Test
    void listsTokensWithPagination() throws Exception {
        Page<APIToken> page = tokens.list().firstPage();
        assertEquals("/v1/tenants/acme/api-tokens", path.get());
        assertEquals("next", page.nextPageToken());
        assertEquals("CI", page.items().get(0).name());
        assertEquals(List.of("domains.read"), page.items().get(0).scopes());
    }

    @Test
    void createsAndRevokesAToken() throws Exception {
        IssuedAPIToken issued = tokens.create(t -> t.name("CI").scopes(List.of("domains.read")));
        assertEquals("POST", method.get());
        assertEquals("/v1/tenants/acme/api-tokens", path.get());
        assertEquals("{\"name\":\"CI\",\"scopes\":[\"domains.read\"]}", body.get());
        assertEquals("secret", issued.token());
        assertEquals("t1", issued.apiToken().id());

        tokens.revoke("t1");
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/api-tokens/t1", path.get());
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String tokenJSON() {
        return """
                {"id":"t1","name":"CI","scopes":["domains.read"],"created_by":"u1",
                 "created_at":"2026-01-01T00:00:00Z","expires_at":null,"last_used_at":null}""";
    }
}
