package com.mxraven.admin.model;

import com.mxraven.admin.internal.Java8;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.List;
import java.util.Objects;

/**
 * Request body for {@code POST /v1/tenants/{slug}/api-tokens}.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class CreateAPITokenRequest {
    private final String name;
    private final List<String> scopes;
    private final String expiresAt;

    /** the token's display name */
    public String name() {
        return name;
    }

    /** the permissions granted to the token */
    public List<String> scopes() {
        return scopes;
    }

    /** when the token expires, or {@code null} for no expiry */
    public String expiresAt() {
        return expiresAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CreateAPITokenRequest that = (CreateAPITokenRequest) o;
        return Objects.equals(this.name, that.name)
                && Objects.equals(this.scopes, that.scopes)
                && Objects.equals(this.expiresAt, that.expiresAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.name, this.scopes, this.expiresAt);
    }

    @Override
    public String toString() {
        return "CreateAPITokenRequest[" + "name=" + this.name + ", " + "scopes=" + this.scopes + ", " + "expiresAt=" + this.expiresAt + "]";
    }

    /**
     * Creates a new CreateAPITokenRequest.
     *
     * @param name the token's display name
     * @param scopes the permissions granted to the token
     * @param expiresAt when the token expires, or {@code null} for no expiry
     */
    @JsonCreator
    public CreateAPITokenRequest(String name, List<String> scopes, String expiresAt) {
        RequestSupport.requireString(name, "name", 100);
        RequestSupport.requireList(scopes, "scopes", 64);
        scopes = Java8.copyList(scopes);
        this.name = name;
        this.scopes = scopes;
        this.expiresAt = expiresAt;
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
