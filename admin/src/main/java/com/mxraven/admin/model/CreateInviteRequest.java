package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Request body for {@code POST /v1/tenants/{slug}/invites}.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class CreateInviteRequest {
    private final String email;
    private final MemberRole role;

    /** the invited address */
    public String email() {
        return email;
    }

    /** the role the invite grants */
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
        CreateInviteRequest that = (CreateInviteRequest) o;
        return Objects.equals(this.email, that.email)
                && Objects.equals(this.role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.email, this.role);
    }

    @Override
    public String toString() {
        return "CreateInviteRequest[" + "email=" + this.email + ", " + "role=" + this.role + "]";
    }

    /**
     * Creates a new CreateInviteRequest.
     *
     * @param email the invited address
     * @param role the role the invite grants
     */
    @JsonCreator
    public CreateInviteRequest(String email, MemberRole role) {
        RequestSupport.requireString(email, "email", 320);
        if (email.indexOf('@') < 0 || email.indexOf('\r') >= 0 || email.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("email must be a valid mailbox");
        }
        RequestSupport.require(role, "role");
        this.email = email;
        this.role = role;
    }

    /**
     * Creates a new request builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link CreateInviteRequest}. */
    public static final class Builder {
        private String email;
        private MemberRole role;

        /**
         * Sets the invited address.
         *
         * @param email the invited address
         * @return this builder
         */
        public Builder email(String email) {
            this.email = email;
            return this;
        }

        /**
         * Sets the role the invite grants.
         *
         * @param role the role the invite grants
         * @return this builder
         */
        public Builder role(MemberRole role) {
            this.role = role;
            return this;
        }

        /**
         * Builds the request.
         *
         * @return the invite request
         * @throws IllegalArgumentException when a field is missing or invalid
         */
        public CreateInviteRequest build() {
            return new CreateInviteRequest(email, role);
        }
    }
}
