package com.mxraven.admin.model;

/**
 * Request body for {@code POST /v1/tenants/{slug}/invites}.
 *
 * @param email the invited address
 * @param role the role the invite grants
 */
public record CreateInviteRequest(
        String email,
        MemberRole role) {

    /**
     * Validates and creates an invite request.
     *
     * @param email the invited address
     * @param role the role the invite grants
     * @throws IllegalArgumentException if the address or role is missing or invalid
     */
    public CreateInviteRequest {
        RequestSupport.requireString(email, "email", 320);
        if (email.indexOf('@') < 0 || email.indexOf('\r') >= 0 || email.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("email must be a valid mailbox");
        }
        RequestSupport.require(role, "role");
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
