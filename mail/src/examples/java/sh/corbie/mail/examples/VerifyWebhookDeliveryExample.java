package sh.corbie.mail.examples;

import sh.corbie.mail.notify.AcceptedNotification;
import sh.corbie.mail.notify.NotificationEvent;
import sh.corbie.mail.webhook.InvalidSignatureException;
import sh.corbie.mail.webhook.WebhookVerifier;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Verifies a signed notification webhook delivery and decodes its event.
 *
 * <p>Set the endpoint signing secret in {@code CORBIE_WEBHOOK_SECRET}. Run
 * with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.VerifyWebhookDeliveryExample}
 */
public final class VerifyWebhookDeliveryExample {

    private VerifyWebhookDeliveryExample() {
    }

    public static void main(String[] args) throws Exception {
        String signingSecret = System.getenv("CORBIE_WEBHOOK_SECRET");

        WebhookVerifier verifier = WebhookVerifier.builder()
                .secret(signingSecret)
                .build();

        String method = "POST";
        URI requestUri = URI.create("https://hooks.example.com/corbie/events");
        Map<String, String> headers = new HashMap<String, String>();
        headers.put(WebhookVerifier.HEADER_WEBHOOK_ID, "delivery-123");
        headers.put(WebhookVerifier.HEADER_TIMESTAMP, "1789302600");
        headers.put(WebhookVerifier.HEADER_SIGNATURE, "sha256=...");
        headers.put(WebhookVerifier.HEADER_SIGNATURE_KID, "whk_test");
        headers.put(WebhookVerifier.HEADER_EVENT, "accepted");
        byte[] body = ("{\"task_id\":\"task-1\",\"tenant_id\":\"tenant-1\","
                + "\"listener_id\":\"listener-1\",\"attempt\":1,"
                + "\"accepted_at_utc\":1700000000,\"occurred_at_utc\":1700000001,"
                + "\"routing_decision\":{\"terminal_action\":\"TERMINAL_ACTION_TYPE_DELIVER\","
                + "\"used_listener_default\":false},"
                + "\"envelope\":{\"mail_from\":\"sender@example.com\",\"rcpt_to\":[\"rcpt@example.com\"]}}")
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);

        try {
            NotificationEvent event = verifier.verifyEvent(method, requestUri, headers, body);
            if (event instanceof AcceptedNotification) {
                AcceptedNotification accepted = (AcceptedNotification) event;
                System.out.println("accepted " + accepted.message().taskId());
            }
        } catch (InvalidSignatureException e) {
            System.err.println("unauthorized: " + e.getMessage());
        }
    }
}
