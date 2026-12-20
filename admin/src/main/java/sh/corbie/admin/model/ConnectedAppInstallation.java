package sh.corbie.admin.model;

import java.util.List;

/**
 * One application installation in a workspace.
 *
 * @param id installation identifier
 * @param appName application display name
 * @param clientId application's OAuth client identifier
 * @param scopes permissions granted to the installation
 * @param status installation lifecycle state
 * @param approvedAt approval timestamp
 * @param revokedAt when the installation was revoked, present only when revoked
 * @param lastUsedAt last authenticated call, when the application has called
 */
public record ConnectedAppInstallation(
        String id,
        String appName,
        String clientId,
        List<String> scopes,
        ConnectedAppInstallationStatus status,
        String approvedAt,
        String revokedAt,
        String lastUsedAt) {

    /**
     * Creates an installation, copying the scope list.
     */
    public ConnectedAppInstallation {
        scopes = scopes == null ? List.of() : List.copyOf(scopes);
    }
}
