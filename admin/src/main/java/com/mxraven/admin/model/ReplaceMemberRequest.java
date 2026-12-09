package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Request body for {@code PUT /v1/tenants/{slug}/members/{user_id}}.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class ReplaceMemberRequest {
    private final MemberRole role;

    /** the member's new role */
    public MemberRole role() {
        return role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ReplaceMemberRequest that = (ReplaceMemberRequest) o;
        return Objects.equals(this.role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.role);
    }

    @Override
    public String toString() {
        return "ReplaceMemberRequest[" + "role=" + this.role + "]";
    }

    /**
     * Creates a new ReplaceMemberRequest.
     *
     * @param role the member's new role
     */
    @JsonCreator
    public ReplaceMemberRequest(MemberRole role) {
        RequestSupport.require(role, "role");
        this.role = role;
    }
}
