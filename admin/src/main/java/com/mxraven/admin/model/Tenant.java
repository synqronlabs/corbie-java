package com.mxraven.admin.model;

/**
 * A workspace and its lifecycle state.
 *
 * <p>{@code status} is one of {@code active} or {@code closed}. {@code held}
 * reports the scopes the workspace is currently held in.
 *
 * @param id unique tenant identifier
 * @param slug URL-friendly tenant slug
 * @param status tenant lifecycle status
 * @param createdAt when the tenant was created
 * @param closedAt when the tenant was closed, when closed
 * @param held the scopes the workspace is held in
 */
public record Tenant(
        String id,
        String slug,
        TenantStatus status,
        String createdAt,
        String closedAt,
        TenantHeld held) {
}
