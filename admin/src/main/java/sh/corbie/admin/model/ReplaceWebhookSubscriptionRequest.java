package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Request body for
 * <code>PUT /v1/tenants/{slug}/listeners/{listener_id}/webhook-subscriptions/{subscription_id}</code>.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class ReplaceWebhookSubscriptionRequest {
    private final List<WebhookEventType> eventTypes;

    /** selected notification event types */
    public List<WebhookEventType> eventTypes() {
        return eventTypes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ReplaceWebhookSubscriptionRequest that = (ReplaceWebhookSubscriptionRequest) o;
        return Objects.equals(this.eventTypes, that.eventTypes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.eventTypes);
    }

    @Override
    public String toString() {
        return "ReplaceWebhookSubscriptionRequest[eventTypes=" + this.eventTypes + "]";
    }

    /**
     * Creates a new ReplaceWebhookSubscriptionRequest.
     *
     * @param eventTypes selected notification event types
     */
    @JsonCreator
    public ReplaceWebhookSubscriptionRequest(List<WebhookEventType> eventTypes) {
        this.eventTypes = WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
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
         */
        public ReplaceWebhookSubscriptionRequest build() {
            return new ReplaceWebhookSubscriptionRequest(eventTypes);
        }
    }
}
