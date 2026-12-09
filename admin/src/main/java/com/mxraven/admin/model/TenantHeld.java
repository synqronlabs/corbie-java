package com.mxraven.admin.model;

/**
 * The scopes a workspace is held in.
 *
 * @param access whether access to the workspace is held
 * @param outbound whether outbound delivery is held
 */
public record TenantHeld(
        boolean access,
        boolean outbound) {
}
