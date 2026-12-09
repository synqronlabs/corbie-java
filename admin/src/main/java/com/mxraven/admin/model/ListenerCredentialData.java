package com.mxraven.admin.model;

/**
 * A listener credential without secret material.
 *
 * @param id the credential identifier
 * @param tenantId the owning tenant identifier
 * @param listenerId the owning listener identifier
 * @param username the credential username
 */
public record ListenerCredentialData(
        String id,
        String tenantId,
        String listenerId,
        String username) {
}
