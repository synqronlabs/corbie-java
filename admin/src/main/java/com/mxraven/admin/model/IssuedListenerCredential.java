package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A listener credential returned by creation, including its one-time secret.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class IssuedListenerCredential {
    private final String id;
    private final String tenantId;
    private final String listenerId;
    private final String username;
    private final String secret;

    /** the credential identifier */
    public String id() {
        return id;
    }

    /** the owning tenant identifier */
    public String tenantId() {
        return tenantId;
    }

    /** the owning listener identifier */
    public String listenerId() {
        return listenerId;
    }

    /** the credential username */
    public String username() {
        return username;
    }

    /** the one-time plaintext secret */
    public String secret() {
        return secret;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        IssuedListenerCredential that = (IssuedListenerCredential) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.tenantId, that.tenantId)
                && Objects.equals(this.listenerId, that.listenerId)
                && Objects.equals(this.username, that.username)
                && Objects.equals(this.secret, that.secret);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.tenantId, this.listenerId, this.username, this.secret);
    }

    @Override
    public String toString() {
        return "IssuedListenerCredential[" + "id=" + this.id + ", " + "tenantId=" + this.tenantId + ", " + "listenerId=" + this.listenerId + ", " + "username=" + this.username + ", " + "secret=" + this.secret + "]";
    }

    /**
     * Creates a new IssuedListenerCredential.
     *
     * @param id the credential identifier
     * @param tenantId the owning tenant identifier
     * @param listenerId the owning listener identifier
     * @param username the credential username
     * @param secret the one-time plaintext secret
     */
    @JsonCreator
    public IssuedListenerCredential(String id, String tenantId, String listenerId, String username, String secret) {
        this.id = id;
        this.tenantId = tenantId;
        this.listenerId = listenerId;
        this.username = username;
        this.secret = secret;
    }
}
