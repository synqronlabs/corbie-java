package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A listener authorized to send from a domain.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class DomainListenerGrant {
    private final String listenerId;
    private final String listenerDisplayName;
    private final ListenerType listenerType;
    private final StreamType streamType;
    private final DomainStatus domainStatus;

    /** identifier of the granted listener */
    public String listenerId() {
        return listenerId;
    }

    /** human-readable listener name */
    public String listenerDisplayName() {
        return listenerDisplayName;
    }

    /** always {@code submission} */
    public ListenerType listenerType() {
        return listenerType;
    }

    /** {@code transactional} or {@code marketing} */
    public StreamType streamType() {
        return streamType;
    }

    /** {@code pending}, {@code verified}, or {@code suspended} */
    public DomainStatus domainStatus() {
        return domainStatus;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DomainListenerGrant that = (DomainListenerGrant) o;
        return Objects.equals(this.listenerId, that.listenerId)
                && Objects.equals(this.listenerDisplayName, that.listenerDisplayName)
                && Objects.equals(this.listenerType, that.listenerType)
                && Objects.equals(this.streamType, that.streamType)
                && Objects.equals(this.domainStatus, that.domainStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.listenerId, this.listenerDisplayName, this.listenerType,
                this.streamType, this.domainStatus);
    }

    @Override
    public String toString() {
        return "DomainListenerGrant[listenerId=" + this.listenerId + ", listenerDisplayName="
                + this.listenerDisplayName + ", listenerType=" + this.listenerType
                + ", streamType=" + this.streamType + ", domainStatus=" + this.domainStatus + "]";
    }

    /**
     * Creates a new DomainListenerGrant.
     *
     * @param listenerId identifier of the granted listener
     * @param listenerDisplayName human-readable listener name
     * @param listenerType always {@code submission}
     * @param streamType {@code transactional} or {@code marketing}
     * @param domainStatus {@code pending}, {@code verified}, or {@code suspended}
     */
    @JsonCreator
    public DomainListenerGrant(String listenerId, String listenerDisplayName, ListenerType listenerType,
                               StreamType streamType, DomainStatus domainStatus) {
        this.listenerId = listenerId;
        this.listenerDisplayName = listenerDisplayName;
        this.listenerType = listenerType;
        this.streamType = streamType;
        this.domainStatus = domainStatus;
    }
}
