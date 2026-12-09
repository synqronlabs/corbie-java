package com.mxraven.admin.model;

/**
 * An API token returned by creation, including its one-time bearer value.
 *
 * @param token the one-time bearer value
 * @param apiToken the token metadata
 */
public record IssuedAPIToken(
        String token,
        APIToken apiToken) {
}
