package com.mxraven.admin.model;

import java.util.List;

/**
 * Request body for {@code POST /v1/tenants/{slug}/api-tokens}.
 *
 * @param name the token's display name
 * @param scopes the permissions granted to the token
 * @param expiresAt when the token expires, or {@code null} for no expiry
 */
public record CreateAPITokenRequest(
        String name,
        List<String> scopes,
        String expiresAt) {

    /**
     * Validates and creates a token request.
     *
     * @param name the token's display name
     * @param scopes the permissions granted to the token
     * @param expiresAt when the token expires, or {@code null} for no expiry
     * @throws IllegalArgumentException if the name or scopes are missing or invalid
     */
    public CreateAPITokenRequest {
        RequestSupport.requireString(name, "name", 100);
        RequestSupport.requireList(scopes, "scopes", 64);
        scopes = List.copyOf(scopes);
    }

    /**
     * Creates a new request builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link CreateAPITokenRequest}. */
    public static final class Builder {
        private String name;
        private List<String> scopes;
        private String expiresAt;

        /**
         * Sets the token's display name.
         *
         * @param name the token's display name
         * @return this builder
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * Sets the permissions granted to the token.
         *
         * @param scopes the granted permissions
         * @return this builder
         */
        public Builder scopes(List<String> scopes) {
            this.scopes = scopes;
            return this;
        }

        /**
         * Sets when the token expires.
         *
         * @param expiresAt the expiry timestamp, or {@code null} for no expiry
         * @return this builder
         */
        public Builder expiresAt(String expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        /**
         * Builds the request.
         *
         * @return the token request
         * @throws IllegalArgumentException when a field is missing or invalid
         */
        public CreateAPITokenRequest build() {
            return new CreateAPITokenRequest(name, scopes, expiresAt);
        }
    }
}
