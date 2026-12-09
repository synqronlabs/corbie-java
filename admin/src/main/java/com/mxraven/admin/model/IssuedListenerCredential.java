package com.mxraven.admin.model;

/**
 * A listener credential returned by creation, including its one-time secret.
 *
 * @param id the credential identifier
 * @param tenantId the owning tenant identifier
 * @param listenerId the owning listener identifier
 * @param username the credential username
 * @param secret the one-time plaintext secret
 */
public record IssuedListenerCredential(
        String id,
        String tenantId,
        String listenerId,
        String username,
        String secret) {
}
