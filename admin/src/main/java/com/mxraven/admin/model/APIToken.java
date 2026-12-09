package com.mxraven.admin.model;

import java.util.List;

/**
 * A workspace API token without its bearer value.
 *
 * @param id the token identifier
 * @param name the token's display name
 * @param scopes the permissions granted to the token
 * @param createdBy the user identifier that created the token, when known
 * @param createdAt when the token was created
 * @param expiresAt when the token expires, or {@code null} for no expiry
 * @param lastUsedAt when the token was last used, when known
 */
public record APIToken(
        String id,
        String name,
        List<String> scopes,
        String createdBy,
        String createdAt,
        String expiresAt,
        String lastUsedAt) {

    /**
     * Creates a token, copying the scope list.
     */
    public APIToken {
        scopes = scopes == null ? List.of() : List.copyOf(scopes);
    }
}
