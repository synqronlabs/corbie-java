package sh.corbie.admin.model;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Entity;
import sh.corbie.admin.internal.Java8;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * A webhook endpoint subscribed to a listener's client notification events.
 */
public final class WebhookSubscription extends Entity<WebhookSubscriptionData> {

    /**
     * Creates a webhook subscription bound to the given client, path, and data.
     *
     * @param client underlying admin client
     * @param path client-relative subscription path
     * @param data backing subscription data
     */
    public WebhookSubscription(AdminClient client, String path, WebhookSubscriptionData data) {
        super(client, path, data);
    }

    private WebhookSubscription(AdminClient client, String path, WebhookSubscriptionData data,
                                boolean deleted) {
        super(client, path, data, deleted);
    }

    /** Returns the subscription identifier. */
    public String id() {
        return data.id();
    }

    /** Returns the owning tenant identifier. */
    public String tenantId() {
        return data.tenantId();
    }

    /** Returns the subscribed listener identifier. */
    public String listenerId() {
        return data.listenerId();
    }

    /** Returns the destination webhook endpoint identifier. */
    public String webhookEndpointId() {
        return data.webhookEndpointId();
    }

    /** Returns the selected notification event types. */
    public List<WebhookEventType> eventTypes() {
        return data.eventTypes();
    }

    /** Returns when the subscription was created. */
    public String createdAt() {
        return data.createdAt();
    }

    /** Re-fetches this subscription and returns a fresh snapshot. */
    public WebhookSubscription reload() throws IOException {
        return new WebhookSubscription(client, path,
                client.get(path).as(WebhookSubscriptionData.class), isDeleted());
    }

    /**
     * Replaces the selected event types using a builder.
     *
     * @param configure callback that configures the replacement request builder
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(Consumer<ReplaceWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        ReplaceWebhookSubscriptionRequest.Builder builder =
                ReplaceWebhookSubscriptionRequest.builder();
        configure.accept(builder);
        return replace(builder.build());
    }

    /**
     * Replaces the selected event types.
     *
     * @param request replacement request
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(ReplaceWebhookSubscriptionRequest request) throws IOException {
        return new WebhookSubscription(client, path,
                client.put(path, request).as(WebhookSubscriptionData.class), isDeleted());
    }
}
