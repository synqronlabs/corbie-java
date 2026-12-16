package sh.corbie.admin.model;

import java.util.Arrays;
import java.util.List;

/**
 * Request body for
 * {@code PUT /v1/tenants/{slug}/listeners/{listener_id}/webhook-subscriptions/{subscription_id}}.
 *
 * @param eventTypes one or more of {@code accepted}, {@code attempt}, and {@code fault}, or exactly {@code ["*"]}
 */
public record ReplaceWebhookSubscriptionRequest(List<WebhookEventType> eventTypes) {

    /**
     * Validates and creates a replacement request.
     *
     * @param eventTypes selected notification event types
     * @throws IllegalArgumentException when the event types are missing or invalid
     */
    public ReplaceWebhookSubscriptionRequest {
        eventTypes = WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
    }

    /**
     * Creates a request from event types.
     *
     * @param eventTypes selected notification event types
     */
    public ReplaceWebhookSubscriptionRequest(WebhookEventType... eventTypes) {
        this(eventTypes == null ? null : Arrays.asList(eventTypes));
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link ReplaceWebhookSubscriptionRequest}. */
    public static final class Builder {
        private List<WebhookEventType> eventTypes;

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
         * @throws IllegalArgumentException when the event types are missing or invalid
         */
        public ReplaceWebhookSubscriptionRequest build() {
            return new ReplaceWebhookSubscriptionRequest(eventTypes);
        }
    }
}
