package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * The scopes a workspace is held in.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class TenantHeld {
    private final boolean access;
    private final boolean outbound;

    /** whether access to the workspace is held */
    public boolean access() {
        return access;
    }

    /** whether outbound delivery is held */
    public boolean outbound() {
        return outbound;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TenantHeld that = (TenantHeld) o;
        return this.access == that.access
                && this.outbound == that.outbound;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.access, this.outbound);
    }

    @Override
    public String toString() {
        return "TenantHeld[" + "access=" + this.access + ", " + "outbound=" + this.outbound + "]";
    }

    /**
     * Creates a new TenantHeld.
     *
     * @param access whether access to the workspace is held
     * @param outbound whether outbound delivery is held
     */
    @JsonCreator
    public TenantHeld(boolean access, boolean outbound) {
        this.access = access;
        this.outbound = outbound;
    }
}
