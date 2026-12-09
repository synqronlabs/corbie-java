package com.mxraven.admin.client;

import com.mxraven.admin.AdminClient;
import com.mxraven.admin.model.ConnectedAppInstallation;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Applications installed in a workspace.
 *
 * <p>Listing requires {@code connected_apps.read}; revoking requires
 * {@code connected_apps.write}.
 */
public final class ConnectedAppsClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Creates a client bound to the given tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug
     */
    public ConnectedAppsClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Lists live installations, newest first.
     *
     * <p>The endpoint is not paginated.
     *
     * @return every live installation
     * @throws IOException if the request fails or is interrupted
     */
    public List<ConnectedAppInstallation> list() throws IOException {
        return client.get(base()).listOf(ConnectedAppInstallation.class);
    }

    /**
     * Revokes an installation. Access ends immediately; the revoked grant is
     * retained as history.
     *
     * @param installationId installation identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void revoke(String installationId) throws IOException {
        client.delete(one(installationId));
    }

    private String base() {
        return "/tenants/" + encode(tenantSlug) + "/connected-apps";
    }

    private String one(String installationId) {
        return base() + "/" + encode(installationId);
    }

    private static String encode(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8);
    }
}
