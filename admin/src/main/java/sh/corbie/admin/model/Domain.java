package sh.corbie.admin.model;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Entity;
import sh.corbie.admin.Paged;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

/**
 * A tenant domain and its DNS verification state.
 *
 * <p>A domain must be verified and then granted to a submission listener through
 * its sending-domain policy before it can send. Reads return a snapshot; call
 * {@link #reload()} for fresh state.
 */
public final class Domain extends Entity<DomainData> {
    /**
     * Creates a domain entity bound to a client, path, and backing data.
     *
     * @param client admin client used for requests
     * @param path resource path
     * @param data backing domain data
     */
    public Domain(AdminClient client, String path, DomainData data) {
        super(client, path, data);
    }

    private Domain(AdminClient client, String path, DomainData data, boolean deleted) {
        super(client, path, data, deleted);
    }

    /** Returns the domain identifier. */
    public String id() {
        return data.id();
    }

    /** Returns the owning tenant identifier. */
    public String tenantId() {
        return data.tenantId();
    }

    /** Returns the domain name. */
    public String domainName() {
        return data.domainName();
    }

    /** Returns the DNS ownership verification token. */
    public String verificationToken() {
        return data.verificationToken();
    }

    /** Returns whether outbound sending is enabled. */
    public boolean sendingEnabled() {
        return data.sendingEnabled();
    }

    /** Returns the active DKIM selector. */
    public String dkimActiveSelector() {
        return data.dkimActiveSelector();
    }

    /** Returns when the active DKIM selector last changed, or when the domain was onboarded. */
    public String dkimRotatedAt() {
        return data.dkimRotatedAt();
    }

    /** Returns when the DKIM rotation in progress was requested, or {@code null}. */
    public String dkimRotationRequestedAt() {
        return data.dkimRotationRequestedAt();
    }

    /** Returns whether SPF is verified. */
    public boolean spfVerified() {
        return data.spfVerified();
    }

    /** Returns whether DKIM is verified. */
    public boolean dkimVerified() {
        return data.dkimVerified();
    }

    /** Returns whether DMARC is verified. */
    public boolean dmarcVerified() {
        return data.dmarcVerified();
    }

    /** Returns the optional DMARC aggregate report mailbox. */
    public String dmarcReportAddress() {
        return data.dmarcReportAddress();
    }

    /** Returns the timestamp of the last DNS check. */
    public String dnsLastCheckedAt() {
        return data.dnsLastCheckedAt();
    }

    /** Returns the lifecycle status. */
    public DomainStatus status() {
        return data.status();
    }

    /** Returns the DNS records the customer must create. */
    public List<DnsInstructionRecord> requiredCustomerRecords() {
        return data.requiredCustomerRecords();
    }

    /** Re-fetches this domain and returns a fresh snapshot. */
    public Domain reload() throws IOException {
        return new Domain(client, path, client.get(path).as(DomainData.class), isDeleted());
    }

    /**
     * Replaces the writable domain configuration while keeping outbound sending
     * enabled; {@code null} clears the DMARC report address.
     *
     * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
     * @return the updated domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain replace(String dmarcReportAddress) throws IOException {
        return replace(dmarcReportAddress, true);
    }

    /**
     * Replaces the writable domain configuration, including whether outbound
     * sending is enabled.
     *
     * @param dmarcReportAddress DMARC report address, or {@code null} to clear it;
     *                           must be {@code null} when {@code sendingEnabled} is false
     * @param sendingEnabled whether outbound sending is enabled
     * @return the updated domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain replace(String dmarcReportAddress, boolean sendingEnabled) throws IOException {
        return replace(new ReplaceDomainRequest(dmarcReportAddress, sendingEnabled));
    }

    /**
     * Replaces the writable domain configuration using a builder.
     *
     * @param configure callback that configures the replacement request builder
     * @return the updated domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain replace(Consumer<ReplaceDomainRequest.Builder> configure) throws IOException {
        ReplaceDomainRequest.Builder builder = ReplaceDomainRequest.builder();
        configure.accept(builder);
        return replace(builder.build());
    }

    /**
     * Replaces the writable domain configuration with a prepared request.
     *
     * @param request replacement request
     * @return the updated domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain replace(ReplaceDomainRequest request) throws IOException {
        DomainData updated = client.put(path, request).as(DomainData.class);
        return new Domain(client, path, updated, isDeleted());
    }

    /**
     * Asks Corbie to rotate this sending domain's DKIM key ahead of the
     * scheduled rotation.
     *
     * @return the domain with {@code dkimRotationRequestedAt} set until the rotation completes
     * @throws IOException if the request fails or is interrupted
     */
    public Domain rotateDkimKey() throws IOException {
        DomainData updated = client.post(path + "/dkim-rotation", null).as(DomainData.class);
        return new Domain(client, path, updated, isDeleted());
    }

    /**
     * Alias for {@link #rotateDkimKey()} using the contract's DKIM acronym
     * casing.
     *
     * @return the domain with {@code dkimRotationRequestedAt} set until the rotation completes
     * @throws IOException if the request fails or is interrupted
     */
    public Domain rotateDKIMKey() throws IOException {
        return rotateDkimKey();
    }

    /**
     * Listeners authorized to send from this domain.
     *
     * @return a page of domain listener grants
     * @throws IOException if the request fails or is interrupted
     */
    public Paged<DomainListenerGrant> listenerGrants() throws IOException {
        return client.paged(path + "/listener-grants", null, DomainListenerGrant.class);
    }
}
