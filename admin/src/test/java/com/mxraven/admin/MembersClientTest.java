package com.mxraven.admin;

import com.mxraven.admin.client.MembersClient;
import com.mxraven.admin.model.Invite;
import com.mxraven.admin.model.InviteStatus;
import com.mxraven.admin.model.Member;
import com.mxraven.admin.model.MemberRole;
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

class MembersClientTest {
    private HttpServer server;
    private MembersClient members;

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
        members = client.workspace("acme").members();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        method.set(exchange.getRequestMethod());
        path.set(exchange.getRequestURI().getPath());
        query.set(exchange.getRequestURI().getRawQuery());
        body.set(new String(com.mxraven.admin.internal.Java8.readAllBytes(exchange.getRequestBody()),
                StandardCharsets.UTF_8));
        String requestPath = exchange.getRequestURI().getPath();
        String requestMethod = exchange.getRequestMethod();

        if (requestPath.equals("/v1/tenants/acme/members") && requestMethod.equals("GET")) {
            exchange.getResponseHeaders().add("X-Next-Page-Token", "next");
            respond(exchange, 200, "[" + memberJSON() + "]");
        } else if (requestPath.equals("/v1/tenants/acme/members/u1") && requestMethod.equals("PUT")) {
            respond(exchange, 200, memberJSON());
        } else if (requestPath.equals("/v1/tenants/acme/members/u1") && requestMethod.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else if (requestPath.equals("/v1/tenants/acme/members/invites") && requestMethod.equals("GET")) {
            exchange.getResponseHeaders().add("X-Next-Page-Token", "next");
            respond(exchange, 200, "[" + inviteJSON() + "]");
        } else if (requestPath.equals("/v1/tenants/acme/members/invites") && requestMethod.equals("POST")) {
            respond(exchange, 201, inviteJSON());
        } else if (requestPath.equals("/v1/tenants/acme/members/invites/i1")
                && requestMethod.equals("DELETE")) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        } else if (requestPath.equals("/v1/tenants/acme/members/invites/i1/confirm")
                && requestMethod.equals("POST")) {
            respond(exchange, 200, memberJSON());
        } else {
            respond(exchange, 404, "{}");
        }
    }

    @Test
    void listsMembersWithPagination() throws Exception {
        Page<Member> page = members.list().firstPage();
        assertEquals("/v1/tenants/acme/members", path.get());
        assertEquals("next", page.nextPageToken());
        assertEquals("u1", page.items().get(0).userId());
        assertEquals(MemberRole.OWNER, page.items().get(0).role());
        assertEquals("2026-01-01T00:00:00Z", page.items().get(0).joinedAt());
    }

    @Test
    void replacesARoleAndRemovesAMember() throws Exception {
        Member updated = members.replaceRole("u1", MemberRole.OPERATOR);
        assertEquals("PUT", method.get());
        assertEquals("/v1/tenants/acme/members/u1", path.get());
        assertEquals("{\"role\":\"operator\"}", body.get());
        assertEquals(MemberRole.OWNER, updated.role());

        members.remove("u1");
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/members/u1", path.get());
    }

    @Test
    void managesInvites() throws Exception {
        Page<Invite> page = members.listInvites().firstPage();
        assertEquals("/v1/tenants/acme/members/invites", path.get());
        assertEquals("next", page.nextPageToken());
        assertEquals(InviteStatus.PENDING, page.items().get(0).status());

        Invite invite = members.createInvite(i -> i.email("new@example.com").role(MemberRole.OPERATOR));
        assertEquals("POST", method.get());
        assertEquals("/v1/tenants/acme/members/invites", path.get());
        assertEquals("{\"email\":\"new@example.com\",\"role\":\"operator\"}", body.get());
        assertEquals("new@example.com", invite.email());

        members.revokeInvite("i1");
        assertEquals("DELETE", method.get());
        assertEquals("/v1/tenants/acme/members/invites/i1", path.get());

        Member confirmed = members.confirmInvite("i1");
        assertEquals("POST", method.get());
        assertEquals("/v1/tenants/acme/members/invites/i1/confirm", path.get());
        assertEquals("u1", confirmed.userId());
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private static String memberJSON() {
        return "{\"user_id\":\"u1\",\"display_name\":\"Ada\",\"email\":\"ada@example.com\","
                + "\"role\":\"owner\",\"joined_at\":\"2026-01-01T00:00:00Z\"}";
    }

    private static String inviteJSON() {
        return "{\"id\":\"i1\",\"email\":\"new@example.com\",\"role\":\"operator\","
                + "\"status\":\"pending\",\"expires_at\":\"2026-01-08T00:00:00Z\","
                + "\"created_at\":\"2026-01-01T00:00:00Z\"}";
    }
}
