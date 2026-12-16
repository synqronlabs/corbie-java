package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.List;
import java.util.Objects;

/**
 * Wire representation of a listener webhook subscription.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class WebhookSubscriptionData {
    private final String id;
    private final String tenantId;
    private final String listenerId;
    private final String webhookEndpointId;
    private final List<WebhookEventType> eventTypes;
    private final String createdAt;

    /** subscription identifier */
    public String id() {
        return id;
    }

    /** identifier of the owning tenant */
    public String tenantId() {
        return tenantId;
    }

    /** identifier of the subscribed listener */
    public String listenerId() {
        return listenerId;
    }

    /** identifier of the destination webhook endpoint */
    public String webhookEndpointId() {
        return webhookEndpointId;
    }

    /** selected notification event types */
    public List<WebhookEventType> eventTypes() {
        return eventTypes;
    }

    /** timestamp when the subscription was created */
    public String createdAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        WebhookSubscriptionData that = (WebhookSubscriptionData) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.tenantId, that.tenantId)
                && Objects.equals(this.listenerId, that.listenerId)
                && Objects.equals(this.webhookEndpointId, that.webhookEndpointId)
                && Objects.equals(this.eventTypes, that.eventTypes)
                && Objects.equals(this.createdAt, that.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.tenantId, this.listenerId, this.webhookEndpointId,
                this.eventTypes, this.createdAt);
    }

    @Override
    public String toString() {
        return "WebhookSubscriptionData[id=" + this.id + ", tenantId=" + this.tenantId
                + ", listenerId=" + this.listenerId + ", webhookEndpointId="
                + this.webhookEndpointId + ", eventTypes=" + this.eventTypes
                + ", createdAt=" + this.createdAt + "]";
    }

    /**
     * Creates a new WebhookSubscriptionData.
     *
     * @param id subscription identifier
     * @param tenantId identifier of the owning tenant
     * @param listenerId identifier of the subscribed listener
     * @param webhookEndpointId identifier of the destination webhook endpoint
     * @param eventTypes selected notification event types
     * @param createdAt timestamp when the subscription was created
     */
    @JsonCreator
    public WebhookSubscriptionData(String id, String tenantId, String listenerId,
                                   String webhookEndpointId,
                                   List<WebhookEventType> eventTypes, String createdAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.listenerId = listenerId;
        this.webhookEndpointId = webhookEndpointId;
        this.eventTypes = eventTypes == null ? java.util.Collections.<WebhookEventType>emptyList()
                : WebhookEventTypesSupport.copyAndValidate(eventTypes, "event_types");
        this.createdAt = createdAt;
    }
}
