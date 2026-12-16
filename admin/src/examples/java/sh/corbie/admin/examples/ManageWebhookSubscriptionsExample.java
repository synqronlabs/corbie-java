package sh.corbie.admin.examples;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.CreateWebhookSubscriptionRequest;
import sh.corbie.admin.model.ReplaceWebhookSubscriptionRequest;
import sh.corbie.admin.model.WebhookEventType;
import sh.corbie.admin.model.WebhookSubscription;

/**
 * Subscribes a listener's client notification events to a webhook endpoint.
 *
 * <p>Run with:
 * {@code ./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.ManageWebhookSubscriptionsExample}
 */
public final class ManageWebhookSubscriptionsExample {

    private ManageWebhookSubscriptionsExample() {
    }

    public static void main(String[] args) throws Exception {
        try (AdminClient admin = new AdminClient("your-access-token")) {
            Workspace ws = admin.workspace("my-workspace");

            WebhookSubscription subscription = ws.listeners().get("listener-id")
                    .webhookSubscriptions()
                    .create(CreateWebhookSubscriptionRequest.builder()
                            .webhookEndpointId("webhook-endpoint-id")
                            .eventTypes(WebhookEventType.ACCEPTED, WebhookEventType.FAULT)
                            .build());
            System.out.println("subscribed " + subscription.id()
                    + " events=" + subscription.eventTypes());

            subscription.replace(ReplaceWebhookSubscriptionRequest.builder()
                    .eventTypes(WebhookEventType.ALL)
                    .build());

            for (WebhookSubscription current : ws.listeners().get("listener-id")
                    .webhookSubscriptions().list()) {
                System.out.println(current.id() + " -> " + current.webhookEndpointId());
            }

            subscription.delete();
        }
    }
}
