package com.mxraven.admin.client;

import com.mxraven.admin.AdminClient;
import com.mxraven.admin.Paged;
import com.mxraven.admin.QueryParams;
import com.mxraven.admin.model.APIToken;
import com.mxraven.admin.model.CreateAPITokenRequest;
import com.mxraven.admin.model.IssuedAPIToken;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Workspace API tokens.
 *
 * <p>Listing requires {@code api_tokens.read}; creating requires
 * {@code api_tokens.write}; revoking requires {@code api_tokens.delete}. A token
 * belongs to the workspace and outlives the member who created it.
 */
public final class APITokensClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Creates a client bound to the given tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug
     */
    public APITokensClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Lists unrevoked API tokens, newest first.
     *
     * @return a lazily paginating collection of tokens
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<APIToken> list() throws IOException {
        return list(null);
    }

    Paged<APIToken> list(QueryParams params) throws IOException {
        return client.paged(base(), params == null ? null : params.toMap(), APIToken.class);
    }

    /**
     * Creates an API token.
     *
     * <p>The response carries the bearer value once; it cannot be retrieved
     * again.
     *
     * @param request the token name, scopes, and optional expiry
     * @return the issued token with its bearer value
     * @throws IOException if the request fails or is interrupted
     */
    public IssuedAPIToken create(CreateAPITokenRequest request) throws IOException {
        return client.post(base(), request).as(IssuedAPIToken.class);
    }

    /**
     * Creates an API token through the given builder consumer.
     *
     * @param configure consumer that configures the request builder
     * @return the issued token with its bearer value
     * @throws IOException if the request fails or is interrupted
     */
    public IssuedAPIToken create(Consumer<CreateAPITokenRequest.Builder> configure) throws IOException {
        CreateAPITokenRequest.Builder builder = CreateAPITokenRequest.builder();
        configure.accept(builder);
        return create(builder.build());
    }

    /**
     * Revokes an API token.
     *
     * @param tokenId the token identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void revoke(String tokenId) throws IOException {
        client.delete(base() + "/" + encode(tokenId));
    }

    private String base() {
        return "/tenants/" + encode(tenantSlug) + "/api-tokens";
    }

    private static String encode(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8);
    }
}
