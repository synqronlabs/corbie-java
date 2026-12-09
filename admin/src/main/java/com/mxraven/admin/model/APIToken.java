package com.mxraven.admin.model;

import com.mxraven.admin.internal.Java8;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.List;
import java.util.Objects;

/**
 * A workspace API token without its bearer value.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class APIToken {
    private final String id;
    private final String name;
    private final List<String> scopes;
    private final String createdBy;
    private final String createdAt;
    private final String expiresAt;
    private final String lastUsedAt;

    /** the token identifier */
    public String id() {
        return id;
    }

    /** the token's display name */
    public String name() {
        return name;
    }

    /** the permissions granted to the token */
    public List<String> scopes() {
        return scopes;
    }

    /** the user identifier that created the token, when known */
    public String createdBy() {
        return createdBy;
    }

    /** when the token was created */
    public String createdAt() {
        return createdAt;
    }

    /** when the token expires, or {@code null} for no expiry */
    public String expiresAt() {
        return expiresAt;
    }

    /** when the token was last used, when known */
    public String lastUsedAt() {
        return lastUsedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        APIToken that = (APIToken) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.name, that.name)
                && Objects.equals(this.scopes, that.scopes)
                && Objects.equals(this.createdBy, that.createdBy)
                && Objects.equals(this.createdAt, that.createdAt)
                && Objects.equals(this.expiresAt, that.expiresAt)
                && Objects.equals(this.lastUsedAt, that.lastUsedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.name, this.scopes, this.createdBy, this.createdAt, this.expiresAt, this.lastUsedAt);
    }

    @Override
    public String toString() {
        return "APIToken[" + "id=" + this.id + ", " + "name=" + this.name + ", " + "scopes=" + this.scopes + ", " + "createdBy=" + this.createdBy + ", " + "createdAt=" + this.createdAt + ", " + "expiresAt=" + this.expiresAt + ", " + "lastUsedAt=" + this.lastUsedAt + "]";
    }

    /**
     * Creates a new APIToken.
     *
     * @param id the token identifier
     * @param name the token's display name
     * @param scopes the permissions granted to the token
     * @param createdBy the user identifier that created the token, when known
     * @param createdAt when the token was created
     * @param expiresAt when the token expires, or {@code null} for no expiry
     * @param lastUsedAt when the token was last used, when known
     */
    @JsonCreator
    public APIToken(String id, String name, List<String> scopes, String createdBy, String createdAt, String expiresAt, String lastUsedAt) {
        scopes = scopes == null ? Java8.list() : Java8.copyList(scopes);
        this.id = id;
        this.name = name;
        this.scopes = scopes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.lastUsedAt = lastUsedAt;
    }
}
