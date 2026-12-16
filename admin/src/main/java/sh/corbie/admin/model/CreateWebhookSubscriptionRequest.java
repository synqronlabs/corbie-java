package sh.corbie.admin.model;

import java.util.Arrays;
import java.util.List;

/**
 * Request body for
 * {@code POST /v1/tenants/{slug}/listeners/{listener_id}/webhook-subscriptions}.
 *
 * @param webhookEndpointId active webhook endpoint in the same workspace this listener has no subscription to yet
 * @param eventTypes        one or more of {@code accepted}, {@code attempt}, and {@code fault}, or exactly {@code ["*"]}
 */
public record CreateWebhookSubscriptionRequest(
        String webhookEndpointId,
        List<WebhookEventType> eventTypes) {

    /**
     * Validates and creates a webhook-subscription request.
     *
     * @param webhookEndpointId active webhook endpoint identifier
     * @param eventTypes        selected notification event types
     * @throws IllegalArgumentException when a field is missing or invalid
     */
    public CreateWebhookSubscriptionRequest {
        RequestSupport.requireUuid(webhookEndpointId, "webhook_endpoint_id");
        eventTypes = WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
    }

    /**
     * Creates a request from an endpoint identifier and event types.
     *
     * @param webhookEndpointId active webhook endpoint identifier
     * @param eventTypes        selected notification event types
     */
    public CreateWebhookSubscriptionRequest(String webhookEndpointId, WebhookEventType... eventTypes) {
        this(webhookEndpointId, eventTypes == null ? null : Arrays.asList(eventTypes));
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link CreateWebhookSubscriptionRequest}. */
    public static final class Builder {
        private String webhookEndpointId;
        private List<WebhookEventType> eventTypes;

        /**
         * Sets the destination webhook endpoint identifier.
         *
         * @param webhookEndpointId webhook endpoint identifier
         * @return this builder
         */
        public Builder webhookEndpointId(String webhookEndpointId) {
            this.webhookEndpointId = webhookEndpointId;
            return this;
        }

        /**
         * Sets the selected notification event types.
         *
         * @param eventTypes selected event types
         * @return this builder
         */
        public Builder eventTypes(List<WebhookEventType> eventTypes) {
            this.eventTypes = eventTypes;
            return this;
        }

        /**
         * Sets the selected notification event types.
         *
         * @param eventTypes selected event types
         * @return this builder
         */
        public Builder eventTypes(WebhookEventType... eventTypes) {
            this.eventTypes = eventTypes == null ? null : Arrays.asList(eventTypes);
            return this;
        }

        /**
         * Builds the request.
         *
         * @return a new request
         * @throws IllegalArgumentException when a field is missing or invalid
         */
        public CreateWebhookSubscriptionRequest build() {
            return new CreateWebhookSubscriptionRequest(webhookEndpointId, eventTypes);
        }
    }
}
