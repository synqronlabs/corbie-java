package com.mxraven.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * A listener credential without secret material.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class ListenerCredentialData {
    private final String id;
    private final String tenantId;
    private final String listenerId;
    private final String username;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ListenerCredentialData that = (ListenerCredentialData) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.tenantId, that.tenantId)
                && Objects.equals(this.listenerId, that.listenerId)
                && Objects.equals(this.username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.tenantId, this.listenerId, this.username);
    }

    @Override
    public String toString() {
        return "ListenerCredentialData[" + "id=" + this.id + ", " + "tenantId=" + this.tenantId + ", " + "listenerId=" + this.listenerId + ", " + "username=" + this.username + "]";
    }

    /**
     * Creates a new ListenerCredentialData.
     *
     * @param id the credential identifier
     * @param tenantId the owning tenant identifier
     * @param listenerId the owning listener identifier
     * @param username the credential username
     */
    @JsonCreator
    public ListenerCredentialData(String id, String tenantId, String listenerId, String username) {
        this.id = id;
        this.tenantId = tenantId;
        this.listenerId = listenerId;
        this.username = username;
    }
}
