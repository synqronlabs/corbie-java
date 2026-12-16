package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Presence and length metadata for a credential the API never returns.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class MaskedCredential {
    private final boolean present;
    private final int length;

    /** whether a credential is stored */
    public boolean present() {
        return present;
    }

    /** length of the stored credential in Unicode code points */
    public int length() {
        return length;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MaskedCredential that = (MaskedCredential) o;
        return this.present == that.present && this.length == that.length;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.present, this.length);
    }

    @Override
    public String toString() {
        return "MaskedCredential[present=" + this.present + ", length=" + this.length + "]";
    }

    /**
     * Creates a new MaskedCredential.
     *
     * @param present whether a credential is stored
     * @param length length of the stored credential
     */
    @JsonCreator
    public MaskedCredential(boolean present, int length) {
        this.present = present;
        this.length = length;
    }
}
