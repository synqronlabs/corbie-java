package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Highest per-listener usage for a quota that applies inside one listener.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class ListenerScopedQuotaUsage {
    private final long usage;
    private final String listenerId;
    private final String listenerDisplayName;

    /** the highest usage observed */
    public long usage() {
        return usage;
    }

    /** identifier of the listener with the highest usage */
    public String listenerId() {
        return listenerId;
    }

    /** human-readable listener name */
    public String listenerDisplayName() {
        return listenerDisplayName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ListenerScopedQuotaUsage that = (ListenerScopedQuotaUsage) o;
        return this.usage == that.usage
                && Objects.equals(this.listenerId, that.listenerId)
                && Objects.equals(this.listenerDisplayName, that.listenerDisplayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.usage, this.listenerId, this.listenerDisplayName);
    }

    @Override
    public String toString() {
        return "ListenerScopedQuotaUsage[usage=" + this.usage + ", listenerId=" + this.listenerId
                + ", listenerDisplayName=" + this.listenerDisplayName + "]";
    }

    /**
     * Creates a new ListenerScopedQuotaUsage.
     *
     * @param usage the highest usage observed
     * @param listenerId identifier of the listener with the highest usage
     * @param listenerDisplayName human-readable listener name
     */
    @JsonCreator
    public ListenerScopedQuotaUsage(long usage, String listenerId, String listenerDisplayName) {
        this.usage = usage;
        this.listenerId = listenerId;
        this.listenerDisplayName = listenerDisplayName;
    }
}
