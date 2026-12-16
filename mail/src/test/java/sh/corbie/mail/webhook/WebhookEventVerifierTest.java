package sh.corbie.mail.webhook;

import org.junit.jupiter.api.Test;
import sh.corbie.mail.notify.AcceptedNotification;
import sh.corbie.mail.notify.NotificationEvent;
import sh.corbie.mail.notify.NotificationKind;
import sh.corbie.mail.notify.NotifyDecoder;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookEventVerifierTest {
    private static final String ACCEPTED_BODY = "{\"task_id\":\"task-1\",\"tenant_id\":\"tenant-1\","
            + "\"listener_id\":\"listener-1\",\"attempt\":1,"
            + "\"accepted_at_utc\":1700000000,\"occurred_at_utc\":1700000001,"
            + "\"routing_decision\":{\"terminal_action\":\"TERMINAL_ACTION_TYPE_DELIVER\","
            + "\"used_listener_default\":false},"
            + "\"envelope\":{\"mail_from\":\"sender@example.com\","
            + "\"rcpt_to\":[\"rcpt@example.com\"]}}";

    private static String now() {
        return String.valueOf(Instant.now().getEpochSecond());
    }

    @Test
    void verifiesAndDecodesANotificationDelivery() {
        byte[] body = WebhookTestSupport.bytes(ACCEPTED_BODY);
        Map<String, String> headers = WebhookTestSupport.signedHeaders(
                "POST", WebhookTestSupport.URI, body, now(), "delivery-1",
                WebhookTestSupport.SECRET);
        headers.put(WebhookVerifier.HEADER_EVENT, "accepted");
        WebhookVerifier verifier = WebhookVerifier.builder()
                .secret(WebhookTestSupport.SECRET)
                .build();

        NotificationEvent event = verifier.verifyEvent("POST", WebhookTestSupport.URI, headers, body);
        assertTrue(event instanceof AcceptedNotification);
        AcceptedNotification accepted = (AcceptedNotification) event;
        assertEquals(NotificationKind.ACCEPTED, accepted.kind());
        assertEquals("task-1", accepted.message().taskId());

        NotificationEvent alias = verifier.verifyNotification("POST", WebhookTestSupport.URI, headers, body);
        assertEquals(NotificationKind.ACCEPTED, alias.kind());
        assertEquals(NotificationKind.ACCEPTED,
                WebhookVerifier.decodeEvent("accepted", body).kind());
    }

    @Test
    void requiresAnEventHeaderAndRejectsTamperedBodies() {
        byte[] body = WebhookTestSupport.bytes(ACCEPTED_BODY);
        Map<String, String> headers = WebhookTestSupport.signedHeaders(
                "POST", WebhookTestSupport.URI, body, now(), "delivery-1",
                WebhookTestSupport.SECRET);
        WebhookVerifier verifier = WebhookVerifier.builder()
                .secret(WebhookTestSupport.SECRET)
                .build();

        assertThrows(WebhookException.class,
                () -> verifier.verifyEvent("POST", WebhookTestSupport.URI, headers, body));

        headers.put(WebhookVerifier.HEADER_EVENT, "accepted");
        assertThrows(InvalidSignatureException.class, () -> verifier.verifyEvent(
                "POST", WebhookTestSupport.URI, headers,
                WebhookTestSupport.bytes(ACCEPTED_BODY + " ")));

        assertThrows(sh.corbie.mail.notify.NotificationDecodeException.class,
                () -> NotifyDecoder.decodeEvent("accepted",
                        WebhookTestSupport.bytes("{\"task_id\":\"missing-fields\"}")));
    }
}
