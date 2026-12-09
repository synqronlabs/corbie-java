package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A workspace invite.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class Invite {
    private final String id;
    private final String email;
    private final MemberRole role;
    private final InviteStatus status;
    private final String expiresAt;
    private final String createdAt;
    private final String acceptedBy;

    /** the invite identifier */
    public String id() {
        return id;
    }

    /** the invited address */
    public String email() {
        return email;
    }

    /** the role the invite grants */
    public MemberRole role() {
        return role;
    }

    /** the invite's lifecycle state */
    public InviteStatus status() {
        return status;
    }

    /** when the invite expires */
    public String expiresAt() {
        return expiresAt;
    }

    /** when the invite was created */
    public String createdAt() {
        return createdAt;
    }

    /** the accepting user identifier, when accepted */
    public String acceptedBy() {
        return acceptedBy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Invite that = (Invite) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.email, that.email)
                && Objects.equals(this.role, that.role)
                && Objects.equals(this.status, that.status)
                && Objects.equals(this.expiresAt, that.expiresAt)
                && Objects.equals(this.createdAt, that.createdAt)
                && Objects.equals(this.acceptedBy, that.acceptedBy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.email, this.role, this.status, this.expiresAt, this.createdAt, this.acceptedBy);
    }

    @Override
    public String toString() {
        return "Invite[" + "id=" + this.id + ", " + "email=" + this.email + ", " + "role=" + this.role + ", " + "status=" + this.status + ", " + "expiresAt=" + this.expiresAt + ", " + "createdAt=" + this.createdAt + ", " + "acceptedBy=" + this.acceptedBy + "]";
    }

    /**
     * Creates a new Invite.
     *
     * @param id the invite identifier
     * @param email the invited address
     * @param role the role the invite grants
     * @param status the invite's lifecycle state
     * @param expiresAt when the invite expires
     * @param createdAt when the invite was created
     * @param acceptedBy the accepting user identifier, when accepted
     */
    @JsonCreator
    public Invite(String id, String email, MemberRole role, InviteStatus status, String expiresAt, String createdAt, String acceptedBy) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.status = status;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
        this.acceptedBy = acceptedBy;
    }
}
