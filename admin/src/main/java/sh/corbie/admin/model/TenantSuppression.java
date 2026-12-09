package sh.corbie.admin.model;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Entity;
import sh.corbie.admin.model.UpdateTenantSuppressionRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Hydrated TenantSuppression entity. Reads return a snapshot; call <code>reload()</code> for fresh state.
 */
public final class TenantSuppression extends Entity<TenantSuppressionData> {
    /**
     * Creates a suppression bound to the given client, path, and data.
     *
     * @param client the admin client
     * @param path   the resource path
     * @param data   the backing data
     */
    public TenantSuppression(AdminClient client, String path, TenantSuppressionData data) {
        super(client, path, data);
    }

    private TenantSuppression(AdminClient client, String path, TenantSuppressionData data, boolean deleted) {
        super(client, path, data, deleted);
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
     * Returns the suppressed email address.
     *
     * @return the suppressed email address
     */
    public String emailAddress() {
        return data.emailAddress();
    }

    /**
     * Returns the reason the address is suppressed.
     *
     * @return the suppression reason
     */
    public SuppressionReason reason() {
        return data.reason();
    }

    /**
     * Returns the provider-canonical mailbox identity used for matching.
     *
     * <p>Provider-equivalent addresses (for example Gmail dot or subaddress
     * variants and domain aliases) share one suppression and this value.
     *
     * @return the canonical email address
     */
    public String canonicalEmailAddress() {
        return data.canonicalEmailAddress();
    }

    /**
     * Returns whether Corbie feedback, rather than a customer, wrote the
     * suppression. System-managed suppressions cannot be modified or deleted
     * through the tenant API.
     *
     * @return {@code true} when the suppression is system-managed
     */
    public boolean systemManaged() {
        return data.systemManaged();
    }

    /**
     * Returns the opaque provenance label, when the suppression has one.
     *
     * @return the provenance label, or {@code null} for a manual suppression
     */
    public String source() {
        return data.source();
    }

    /**
     * Returns the number of feedback signals that contributed to the suppression.
     *
     * @return the contributing feedback count
     */
    public long feedbackCount() {
        return data.feedbackCount();
    }

    /**
     * Returns the timestamp when the suppression was added.
     *
     * @return the addition timestamp
     */
    public String addedAt() {
        return data.addedAt();
    }

    /**
     * Returns the timestamp of the latest contributing feedback signal.
     *
     * @return the latest feedback timestamp, or {@code null}
     */
    public String lastFeedbackAt() {
        return data.lastFeedbackAt();
    }

    /**
     * Returns the timestamp when the suppression was last updated.
     *
     * @return the last-update timestamp
     */
    public String updatedAt() {
        return data.updatedAt();
    }

    /**
     * Re-fetches this suppression and returns a fresh snapshot.
     *
     * @return a fresh suppression snapshot
     * @throws IOException if the request fails
     */
    public TenantSuppression reload() throws IOException {
        return new TenantSuppression(client, path, client.get(path).as(TenantSuppressionData.class), isDeleted());
    }

    /**
     * Replaces the suppression reason.
     *
     * @param reason replacement suppression reason; may be null
     * @return the updated suppression
     * @throws IOException if the request fails
     */
    public TenantSuppression update(SuppressionReason reason) throws IOException {
        return update(new UpdateTenantSuppressionRequest(reason));
    }

    /**
     * Replaces the suppression reason using a builder.
     *
     * @param configure callback that configures the update request
     * @return the updated suppression
     * @throws IOException if the request fails
     */
    public TenantSuppression update(Consumer<UpdateTenantSuppressionRequest.Builder> configure) throws IOException {
        UpdateTenantSuppressionRequest.Builder builder = UpdateTenantSuppressionRequest.builder();
        configure.accept(builder);
        return update(builder.build());
    }

    /**
     * Replaces the suppression reason.
     *
     * @param request replacement request
     * @return the updated suppression
     * @throws IOException if the request fails
     */
    public TenantSuppression update(UpdateTenantSuppressionRequest request) throws IOException {
        return new TenantSuppression(client, path,
                client.put(path, request).as(TenantSuppressionData.class), isDeleted());
    }
}
