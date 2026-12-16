package sh.corbie.admin.model;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Entity;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Hydrated WebhookEndpoint entity. Reads return a snapshot; call <code>reload()</code> for fresh state.
 */
public final class WebhookEndpoint extends Entity<WebhookEndpointData> {
    /**
     * Creates an endpoint bound to the given client, path, and data.
     *
     * @param client the admin client
     * @param path   the resource path
     * @param data   the backing data
     */
    public WebhookEndpoint(AdminClient client, String path, WebhookEndpointData data) {
        super(client, path, data);
    }

    private WebhookEndpoint(AdminClient client, String path, WebhookEndpointData data, boolean deleted) {
        super(client, path, data, deleted);
    }

    /**
     * Returns the entity identifier.
     *
     * @return the entity identifier
     */
    public String id() {
        return data.id();
    }

    /**
     * Returns the identifier of the owning tenant.
     *
     * @return the owning tenant identifier
     */
    public String tenantId() {
        return data.tenantId();
    }

    /**
     * Returns the stable reference for the endpoint.
     *
     * @return the endpoint reference
     */
    public String webhookRef() {
        return data.webhookRef();
    }

    /**
     * Returns the human-readable endpoint name.
     *
     * @return the endpoint name
     */
    public String displayName() {
        return data.displayName();
    }

    /**
     * Returns the HTTPS URL that routing scripts call with {@code corbie.http}.
     *
     * @return the delivery target URL
     */
    public String targetUrl() {
        return data.targetUrl();
    }

    /**
     * Returns the key identifier used to sign endpoint calls.
     *
     * @return the signing key identifier
     */
    public String signingKid() {
        return data.signingKid();
    }

    /**
     * Returns whether a signing secret is stored.
     *
     * @return {@code true} if a signing secret is stored
     */
    public boolean hasSigningSecret() {
        return data.hasSigningSecret();
    }

    /**
     * Returns the header that carries the endpoint's stored credential on
     * routing-script {@code corbie.http} calls.
     *
     * <p>The credential value is write-only and never returned. Absent when the
     * endpoint has no credential and calls are signed instead.
     *
     * @return the credential header, or {@code null}
     */
    public String credentialHeader() {
        return data.credentialHeader();
    }

    /**
     * Returns whether the endpoint is active.
     *
     * @return {@code true} if the endpoint is active
     */
    public boolean isActive() {
        return data.isActive();
    }

    /**
     * Returns the timestamp when the endpoint was created.
     *
     * @return the creation timestamp
     */
    public String createdAt() {
        return data.createdAt();
    }

    /**
     * Returns the timestamp when the endpoint was last updated.
     *
     * @return the last-update timestamp
     */
    public String updatedAt() {
        return data.updatedAt();
    }

    /**
     * Re-fetches this endpoint and returns a fresh snapshot.
     *
     * @return a fresh endpoint snapshot
     * @throws IOException if the request fails
     */
    public WebhookEndpoint reload() throws IOException {
        return new WebhookEndpoint(client, path, client.get(path).as(WebhookEndpointData.class), isDeleted());
    }

    /**
     * Replaces this endpoint's configuration using a builder.
     *
     * @param configure callback that configures the update request
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint update(Consumer<UpdateWebhookEndpointRequest.Builder> configure) throws IOException {
        UpdateWebhookEndpointRequest.Builder builder = UpdateWebhookEndpointRequest.builder();
        configure.accept(builder);
        return update(builder.build());
    }

    /**
     * Replaces this endpoint's configuration.
     *
     * @param request replacement request
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint update(UpdateWebhookEndpointRequest request) throws IOException {
        return new WebhookEndpoint(client, path, client.put(path, request).as(WebhookEndpointData.class), isDeleted());
    }

    /**
     * Enables or disables the endpoint.
     *
     * @param isActive whether the endpoint is active
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint setActive(boolean isActive) throws IOException {
        return setActive(new SetIntegrationActiveRequest(isActive));
    }

    /**
     * Enables or disables the endpoint using a builder.
     *
     * @param configure callback that configures the active-state request
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint setActive(Consumer<SetIntegrationActiveRequest.Builder> configure) throws IOException {
        SetIntegrationActiveRequest.Builder builder = SetIntegrationActiveRequest.builder();
        configure.accept(builder);
        return setActive(builder.build());
    }

    /**
     * Sets the endpoint active state.
     *
     * @param request active-state request
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint setActive(SetIntegrationActiveRequest request) throws IOException {
        return new WebhookEndpoint(client, path,
                client.put(path + "/active", request).as(WebhookEndpointData.class), isDeleted());
    }

    /**
     * Replaces the signing key and returns the new one-time signing secret.
     *
     * @return the issued endpoint carrying the new signing secret
     * @throws IOException if the request fails
     */
    public IssuedWebhookEndpoint rotateSecret() throws IOException {
        return client.post(path + "/rotate-secret", null).as(IssuedWebhookEndpoint.class);
    }

    /**
     * Stores a credential that {@code corbie.http} calls to this endpoint send as a
     * header.
     *
     * <p>The value is write-only and never returned. While a credential is set,
     * calls carry only the script's headers and the credential: they are not
     * signed and carry no {@code X-Corbie-*} headers.
     *
     * @param request the header and credential value
     * @return the updated endpoint
     * @throws IOException if the request fails
     */
    public WebhookEndpoint setCredential(SetWebhookEndpointCredentialRequest request) throws IOException {
        return new WebhookEndpoint(client, path,
                client.put(path + "/credential", request).as(WebhookEndpointData.class), isDeleted());
    }

    /**
     * Removes the stored credential so {@code corbie.http} calls are signed again.
     *
     * <p>The operation is idempotent.
     *
     * @return the updated endpoint without a credential
     * @throws IOException if the request fails
     */
    public WebhookEndpoint deleteCredential() throws IOException {
        return new WebhookEndpoint(client, path,
                client.delete(path + "/credential").as(WebhookEndpointData.class), isDeleted());
    }

}
