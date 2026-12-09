package com.mxraven.admin.model;

import com.mxraven.admin.internal.Java8;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.List;
import java.util.Objects;

/**
 * One application installation in a workspace.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class ConnectedAppInstallation {
    private final String id;
    private final String appName;
    private final String clientId;
    private final List<String> scopes;
    private final String approvedAt;
    private final String lastUsedAt;

    /** installation identifier */
    public String id() {
        return id;
    }

    /** application display name */
    public String appName() {
        return appName;
    }

    /** application's OAuth client identifier */
    public String clientId() {
        return clientId;
    }

    /** permissions granted to the installation */
    public List<String> scopes() {
        return scopes;
    }

    /** approval timestamp */
    public String approvedAt() {
        return approvedAt;
    }

    /** last authenticated call, when the application has called */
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
        ConnectedAppInstallation that = (ConnectedAppInstallation) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.appName, that.appName)
                && Objects.equals(this.clientId, that.clientId)
                && Objects.equals(this.scopes, that.scopes)
                && Objects.equals(this.approvedAt, that.approvedAt)
                && Objects.equals(this.lastUsedAt, that.lastUsedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.appName, this.clientId, this.scopes, this.approvedAt, this.lastUsedAt);
    }

    @Override
    public String toString() {
        return "ConnectedAppInstallation[" + "id=" + this.id + ", " + "appName=" + this.appName + ", " + "clientId=" + this.clientId + ", " + "scopes=" + this.scopes + ", " + "approvedAt=" + this.approvedAt + ", " + "lastUsedAt=" + this.lastUsedAt + "]";
    }

    /**
     * Creates a new ConnectedAppInstallation.
     *
     * @param id installation identifier
     * @param appName application display name
     * @param clientId application's OAuth client identifier
     * @param scopes permissions granted to the installation
     * @param approvedAt approval timestamp
     * @param lastUsedAt last authenticated call, when the application has called
     */
    @JsonCreator
    public ConnectedAppInstallation(String id, String appName, String clientId, List<String> scopes, String approvedAt, String lastUsedAt) {
        scopes = scopes == null ? Java8.list() : Java8.copyList(scopes);
        this.id = id;
        this.appName = appName;
        this.clientId = clientId;
        this.scopes = scopes;
        this.approvedAt = approvedAt;
        this.lastUsedAt = lastUsedAt;
    }
}
