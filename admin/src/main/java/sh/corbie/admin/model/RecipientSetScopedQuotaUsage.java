package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Highest per-set usage for a quota that applies inside one recipient set.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class RecipientSetScopedQuotaUsage {
    private final long usage;
    private final String recipientSetId;
    private final String setRef;
    private final String displayName;

    /** the highest usage observed */
    public long usage() {
        return usage;
    }

    /** identifier of the recipient set with the highest usage */
    public String recipientSetId() {
        return recipientSetId;
    }

    /** immutable reference of the recipient set */
    public String setRef() {
        return setRef;
    }

    /** human-readable recipient-set name, when set */
    public String displayName() {
        return displayName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RecipientSetScopedQuotaUsage that = (RecipientSetScopedQuotaUsage) o;
        return this.usage == that.usage
                && Objects.equals(this.recipientSetId, that.recipientSetId)
                && Objects.equals(this.setRef, that.setRef)
                && Objects.equals(this.displayName, that.displayName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.usage, this.recipientSetId, this.setRef, this.displayName);
    }

    @Override
    public String toString() {
        return "RecipientSetScopedQuotaUsage[usage=" + this.usage + ", recipientSetId="
                + this.recipientSetId + ", setRef=" + this.setRef + ", displayName="
                + this.displayName + "]";
    }

    /**
     * Creates a new RecipientSetScopedQuotaUsage.
     *
     * @param usage the highest usage observed
     * @param recipientSetId identifier of the recipient set with the highest usage
     * @param setRef immutable reference of the recipient set
     * @param displayName human-readable recipient-set name, when set
     */
    @JsonCreator
    public RecipientSetScopedQuotaUsage(long usage, String recipientSetId, String setRef,
                                        String displayName) {
        this.usage = usage;
        this.recipientSetId = recipientSetId;
        this.setRef = setRef;
        this.displayName = displayName;
    }
}
