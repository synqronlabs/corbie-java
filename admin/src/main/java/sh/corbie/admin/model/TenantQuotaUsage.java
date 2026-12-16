package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Current resource usage for a tenant.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class TenantQuotaUsage {
    private final long submissionListeners;
    private final long mtaListeners;
    private final long domains;
    private final long inboundRoutes;
    private final long listenerCredentials;
    private final long scriptSourceBytes;
    private final long smtpRelays;
    private final long storageIntegrations;
    private final long httpEndpoints;
    private final long autoReplyTemplates;
    private final long manualTenantSuppressions;
    private final long recipientSets;
    private final long recipientSetMembers;
    private final long dedicatedIpLeases;
    private final long dedicatedIpAddresses;
    private final ListenerScopedQuotaUsage listenerCredentialsPerListener;
    private final ListenerScopedQuotaUsage scriptRevisionsPerListener;
    private final ListenerScopedQuotaUsage webhookSubscriptionsPerListener;
    private final RecipientSetScopedQuotaUsage recipientSetMembersPerSet;

    /** number of submission listeners */
    public long submissionListeners() {
        return submissionListeners;
    }

    /** number of MTA listeners */
    public long mtaListeners() {
        return mtaListeners;
    }

    /** number of domains */
    public long domains() {
        return domains;
    }

    /** number of inbound routes */
    public long inboundRoutes() {
        return inboundRoutes;
    }

    /** number of listener credentials */
    public long listenerCredentials() {
        return listenerCredentials;
    }

    /** total routing-script source bytes */
    public long scriptSourceBytes() {
        return scriptSourceBytes;
    }

    /** number of SMTP relays */
    public long smtpRelays() {
        return smtpRelays;
    }

    /** number of storage integrations */
    public long storageIntegrations() {
        return storageIntegrations;
    }

    /** number of webhook endpoints available to {@code corbie.http} */
    public long httpEndpoints() {
        return httpEndpoints;
    }

    /** number of auto-reply templates */
    public long autoReplyTemplates() {
        return autoReplyTemplates;
    }

    /** number of manual tenant suppressions */
    public long manualTenantSuppressions() {
        return manualTenantSuppressions;
    }

    /** number of recipient sets */
    public long recipientSets() {
        return recipientSets;
    }

    /** number of recipient set members */
    public long recipientSetMembers() {
        return recipientSetMembers;
    }

    /** number of dedicated IP leases */
    public long dedicatedIpLeases() {
        return dedicatedIpLeases;
    }

    /** number of dedicated IP addresses */
    public long dedicatedIpAddresses() {
        return dedicatedIpAddresses;
    }

    /** highest listener credentials usage per listener */
    public ListenerScopedQuotaUsage listenerCredentialsPerListener() {
        return listenerCredentialsPerListener;
    }

    /** highest script revisions usage per listener */
    public ListenerScopedQuotaUsage scriptRevisionsPerListener() {
        return scriptRevisionsPerListener;
    }

    /** highest webhook subscriptions usage per listener */
    public ListenerScopedQuotaUsage webhookSubscriptionsPerListener() {
        return webhookSubscriptionsPerListener;
    }

    /** highest recipient-set member usage per set */
    public RecipientSetScopedQuotaUsage recipientSetMembersPerSet() {
        return recipientSetMembersPerSet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TenantQuotaUsage that = (TenantQuotaUsage) o;
        return this.submissionListeners == that.submissionListeners
                && this.mtaListeners == that.mtaListeners
                && this.domains == that.domains
                && this.inboundRoutes == that.inboundRoutes
                && this.listenerCredentials == that.listenerCredentials
                && this.scriptSourceBytes == that.scriptSourceBytes
                && this.smtpRelays == that.smtpRelays
                && this.storageIntegrations == that.storageIntegrations
                && this.httpEndpoints == that.httpEndpoints
                && this.autoReplyTemplates == that.autoReplyTemplates
                && this.manualTenantSuppressions == that.manualTenantSuppressions
                && this.recipientSets == that.recipientSets
                && this.recipientSetMembers == that.recipientSetMembers
                && this.dedicatedIpLeases == that.dedicatedIpLeases
                && this.dedicatedIpAddresses == that.dedicatedIpAddresses
                && Objects.equals(this.listenerCredentialsPerListener, that.listenerCredentialsPerListener)
                && Objects.equals(this.scriptRevisionsPerListener, that.scriptRevisionsPerListener)
                && Objects.equals(this.webhookSubscriptionsPerListener, that.webhookSubscriptionsPerListener)
                && Objects.equals(this.recipientSetMembersPerSet, that.recipientSetMembersPerSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.submissionListeners, this.mtaListeners, this.domains,
                this.inboundRoutes, this.listenerCredentials, this.scriptSourceBytes,
                this.smtpRelays, this.storageIntegrations, this.httpEndpoints,
                this.autoReplyTemplates, this.manualTenantSuppressions, this.recipientSets,
                this.recipientSetMembers, this.dedicatedIpLeases, this.dedicatedIpAddresses,
                this.listenerCredentialsPerListener, this.scriptRevisionsPerListener,
                this.webhookSubscriptionsPerListener, this.recipientSetMembersPerSet);
    }

    @Override
    public String toString() {
        return "TenantQuotaUsage[submissionListeners=" + this.submissionListeners
                + ", mtaListeners=" + this.mtaListeners + ", domains=" + this.domains
                + ", inboundRoutes=" + this.inboundRoutes + ", listenerCredentials="
                + this.listenerCredentials + ", scriptSourceBytes=" + this.scriptSourceBytes
                + ", smtpRelays=" + this.smtpRelays + ", storageIntegrations="
                + this.storageIntegrations + ", httpEndpoints=" + this.httpEndpoints
                + ", autoReplyTemplates=" + this.autoReplyTemplates
                + ", manualTenantSuppressions=" + this.manualTenantSuppressions
                + ", recipientSets=" + this.recipientSets + ", recipientSetMembers="
                + this.recipientSetMembers + ", dedicatedIpLeases=" + this.dedicatedIpLeases
                + ", dedicatedIpAddresses=" + this.dedicatedIpAddresses
                + ", listenerCredentialsPerListener=" + this.listenerCredentialsPerListener
                + ", scriptRevisionsPerListener=" + this.scriptRevisionsPerListener
                + ", webhookSubscriptionsPerListener=" + this.webhookSubscriptionsPerListener
                + ", recipientSetMembersPerSet=" + this.recipientSetMembersPerSet + "]";
    }

    /**
     * Creates a new TenantQuotaUsage.
     *
     * @param submissionListeners number of submission listeners
     * @param mtaListeners number of MTA listeners
     * @param domains number of domains
     * @param inboundRoutes number of inbound routes
     * @param listenerCredentials number of listener credentials
     * @param scriptSourceBytes total routing-script source bytes
     * @param smtpRelays number of SMTP relays
     * @param storageIntegrations number of storage integrations
     * @param httpEndpoints number of webhook endpoints
     * @param autoReplyTemplates number of auto-reply templates
     * @param manualTenantSuppressions number of manual tenant suppressions
     * @param recipientSets number of recipient sets
     * @param recipientSetMembers number of recipient set members
     * @param dedicatedIpLeases number of dedicated IP leases
     * @param dedicatedIpAddresses number of dedicated IP addresses
     * @param listenerCredentialsPerListener highest listener credentials usage per listener
     * @param scriptRevisionsPerListener highest script revisions usage per listener
     * @param webhookSubscriptionsPerListener highest webhook subscriptions usage per listener
     * @param recipientSetMembersPerSet highest recipient-set member usage per set
     */
    @JsonCreator
    public TenantQuotaUsage(long submissionListeners, long mtaListeners, long domains,
                            long inboundRoutes, long listenerCredentials, long scriptSourceBytes,
                            long smtpRelays, long storageIntegrations, long httpEndpoints,
                            long autoReplyTemplates, long manualTenantSuppressions,
                            long recipientSets, long recipientSetMembers,
                            long dedicatedIpLeases, long dedicatedIpAddresses,
                            ListenerScopedQuotaUsage listenerCredentialsPerListener,
                            ListenerScopedQuotaUsage scriptRevisionsPerListener,
                            ListenerScopedQuotaUsage webhookSubscriptionsPerListener,
                            RecipientSetScopedQuotaUsage recipientSetMembersPerSet) {
        this.submissionListeners = submissionListeners;
        this.mtaListeners = mtaListeners;
        this.domains = domains;
        this.inboundRoutes = inboundRoutes;
        this.listenerCredentials = listenerCredentials;
        this.scriptSourceBytes = scriptSourceBytes;
        this.smtpRelays = smtpRelays;
        this.storageIntegrations = storageIntegrations;
        this.httpEndpoints = httpEndpoints;
        this.autoReplyTemplates = autoReplyTemplates;
        this.manualTenantSuppressions = manualTenantSuppressions;
        this.recipientSets = recipientSets;
        this.recipientSetMembers = recipientSetMembers;
        this.dedicatedIpLeases = dedicatedIpLeases;
        this.dedicatedIpAddresses = dedicatedIpAddresses;
        this.listenerCredentialsPerListener = listenerCredentialsPerListener;
        this.scriptRevisionsPerListener = scriptRevisionsPerListener;
        this.webhookSubscriptionsPerListener = webhookSubscriptionsPerListener;
        this.recipientSetMembersPerSet = recipientSetMembersPerSet;
    }

    /**
     * Creates usage without any per-listener or per-set high-watermarks.
     *
     * @param submissionListeners number of submission listeners
     * @param mtaListeners number of MTA listeners
     * @param domains number of domains
     * @param inboundRoutes number of inbound routes
     * @param listenerCredentials number of listener credentials
     * @param scriptSourceBytes total routing-script source bytes
     * @param smtpRelays number of SMTP relays
     * @param storageIntegrations number of storage integrations
     * @param httpEndpoints number of webhook endpoints
     * @param autoReplyTemplates number of auto-reply templates
     * @param manualTenantSuppressions number of manual tenant suppressions
     * @param recipientSets number of recipient sets
     * @param recipientSetMembers number of recipient set members
     * @param dedicatedIpLeases number of dedicated IP leases
     * @param dedicatedIpAddresses number of dedicated IP addresses
     */
    public TenantQuotaUsage(long submissionListeners, long mtaListeners, long domains,
                            long inboundRoutes, long listenerCredentials, long scriptSourceBytes,
                            long smtpRelays, long storageIntegrations, long httpEndpoints,
                            long autoReplyTemplates, long manualTenantSuppressions,
                            long recipientSets, long recipientSetMembers,
                            long dedicatedIpLeases, long dedicatedIpAddresses) {
        this(submissionListeners, mtaListeners, domains, inboundRoutes, listenerCredentials,
                scriptSourceBytes, smtpRelays, storageIntegrations, httpEndpoints,
                autoReplyTemplates, manualTenantSuppressions, recipientSets,
                recipientSetMembers, dedicatedIpLeases, dedicatedIpAddresses,
                null, null, null, null);
    }
}
