package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A workspace member.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class Member {
    private final String userId;
    private final String displayName;
    private final String email;
    private final MemberRole role;
    private final String joinedAt;

    /** the member's user identifier */
    public String userId() {
        return userId;
    }

    /** the member's display name */
    public String displayName() {
        return displayName;
    }

    /** the member's email address, when known */
    public String email() {
        return email;
    }

    /** the member's role */
    public MemberRole role() {
        return role;
    }

    /** when the member joined */
    public String joinedAt() {
        return joinedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Member that = (Member) o;
        return Objects.equals(this.userId, that.userId)
                && Objects.equals(this.displayName, that.displayName)
                && Objects.equals(this.email, that.email)
                && Objects.equals(this.role, that.role)
                && Objects.equals(this.joinedAt, that.joinedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.userId, this.displayName, this.email, this.role, this.joinedAt);
    }

    @Override
    public String toString() {
        return "Member[" + "userId=" + this.userId + ", " + "displayName=" + this.displayName + ", " + "email=" + this.email + ", " + "role=" + this.role + ", " + "joinedAt=" + this.joinedAt + "]";
    }

    /**
     * Creates a new Member.
     *
     * @param userId the member's user identifier
     * @param displayName the member's display name
     * @param email the member's email address, when known
     * @param role the member's role
     * @param joinedAt when the member joined
     */
    @JsonCreator
    public Member(String userId, String displayName, String email, MemberRole role, String joinedAt) {
        this.userId = userId;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
        this.joinedAt = joinedAt;
    }
}
