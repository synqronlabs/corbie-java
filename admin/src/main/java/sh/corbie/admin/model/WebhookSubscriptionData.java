package sh.corbie.admin.model;

import java.util.List;

/**
 * Wire representation of a listener webhook subscription.
 *
 * <p>Prefer the {@link WebhookSubscription} entity, which exposes this data
 * plus the subscription's operations.
 *
 * @param id                 subscription identifier
 * @param tenantId           identifier of the owning tenant
 * @param listenerId         identifier of the subscribed listener
 * @param webhookEndpointId  identifier of the destination webhook endpoint
 * @param eventTypes         selected notification event types
 * @param createdAt          timestamp when the subscription was created
 */
public record WebhookSubscriptionData(
        String id,
        String tenantId,
        String listenerId,
        String webhookEndpointId,
        List<WebhookEventType> eventTypes,
        String createdAt) {

    /**
     * Creates wire data, copying and validating the event types.
     */
    public WebhookSubscriptionData {
        eventTypes = eventTypes == null ? List.of()
                : WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
    }
}
