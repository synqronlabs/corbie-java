package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Request body for
 * <code>POST /v1/tenants/{slug}/listeners/{listener_id}/webhook-subscriptions</code>.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class CreateWebhookSubscriptionRequest {
    private final String webhookEndpointId;
    private final List<WebhookEventType> eventTypes;

    /** active webhook endpoint identifier */
    public String webhookEndpointId() {
        return webhookEndpointId;
    }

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
        CreateWebhookSubscriptionRequest that = (CreateWebhookSubscriptionRequest) o;
        return Objects.equals(this.webhookEndpointId, that.webhookEndpointId)
                && Objects.equals(this.eventTypes, that.eventTypes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.webhookEndpointId, this.eventTypes);
    }

    @Override
    public String toString() {
        return "CreateWebhookSubscriptionRequest[webhookEndpointId=" + this.webhookEndpointId
                + ", eventTypes=" + this.eventTypes + "]";
    }

    /**
     * Creates a new CreateWebhookSubscriptionRequest.
     *
     * @param webhookEndpointId active webhook endpoint identifier
     * @param eventTypes selected notification event types
     */
    @JsonCreator
    public CreateWebhookSubscriptionRequest(String webhookEndpointId,
                                            List<WebhookEventType> eventTypes) {
        RequestSupport.requireUuid(webhookEndpointId, "webhook_endpoint_id");
        this.webhookEndpointId = webhookEndpointId;
        this.eventTypes = WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
    }

    /**
     * Creates a request from an endpoint identifier and event types.
     *
     * @param webhookEndpointId active webhook endpoint identifier
     * @param eventTypes selected notification event types
     */
    public CreateWebhookSubscriptionRequest(String webhookEndpointId,
                                            WebhookEventType... eventTypes) {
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
         */
        public CreateWebhookSubscriptionRequest build() {
            return new CreateWebhookSubscriptionRequest(webhookEndpointId, eventTypes);
        }
    }
}
