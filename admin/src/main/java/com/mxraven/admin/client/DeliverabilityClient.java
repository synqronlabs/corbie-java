package com.mxraven.admin.client;

import com.mxraven.admin.AdminClient;
import com.mxraven.admin.model.TenantReputation;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Read-only workspace deliverability state.
 *
 * <p>These operations need {@code tenant.read}; internal evidence and operator
 * identities are redacted by the control plane.
 */
public final class DeliverabilityClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Creates a client bound to the given tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug
     */
    public DeliverabilityClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Reads the workspace reputation state.
     *
     * @return the reputation state; a workspace without history scores {@code 100}
     * @throws IOException if the request fails or is interrupted
     */
    public TenantReputation reputation() throws IOException {
        String path = "/tenants/" + encode(tenantSlug) + "/reputation";
        return client.get(path).as(TenantReputation.class);
    }

    private static String encode(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8);
    }
}
