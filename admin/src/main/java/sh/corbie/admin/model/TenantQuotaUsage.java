package sh.corbie.admin.model;

/**
 * Current resource usage for a tenant.
 *
 * @param submissionListeners number of submission listeners
 * @param mtaListeners number of MTA listeners
 * @param domains number of domains
 * @param inboundRoutes number of inbound routes
 * @param listenerCredentials number of listener credentials
 * @param scriptSourceBytes total routing-script source bytes
 * @param smtpRelays number of SMTP relays
 * @param storageIntegrations number of storage integrations
 * @param httpEndpoints number of webhook endpoints available to {@code corbie.http}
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
public record TenantQuotaUsage(
        long submissionListeners,
        long mtaListeners,
        long domains,
        long inboundRoutes,
        long listenerCredentials,
        long scriptSourceBytes,
        long smtpRelays,
        long storageIntegrations,
        long httpEndpoints,
        long autoReplyTemplates,
        long manualTenantSuppressions,
        long recipientSets,
        long recipientSetMembers,
        long dedicatedIpLeases,
        long dedicatedIpAddresses,
        ListenerScopedQuotaUsage listenerCredentialsPerListener,
        ListenerScopedQuotaUsage scriptRevisionsPerListener,
        ListenerScopedQuotaUsage webhookSubscriptionsPerListener,
        RecipientSetScopedQuotaUsage recipientSetMembersPerSet) {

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
    public TenantQuotaUsage(
            long submissionListeners,
            long mtaListeners,
            long domains,
            long inboundRoutes,
            long listenerCredentials,
            long scriptSourceBytes,
            long smtpRelays,
            long storageIntegrations,
            long httpEndpoints,
            long autoReplyTemplates,
            long manualTenantSuppressions,
            long recipientSets,
            long recipientSetMembers,
            long dedicatedIpLeases,
            long dedicatedIpAddresses) {
        this(submissionListeners, mtaListeners, domains, inboundRoutes, listenerCredentials,
                scriptSourceBytes, smtpRelays, storageIntegrations, httpEndpoints,
                autoReplyTemplates, manualTenantSuppressions, recipientSets,
                recipientSetMembers, dedicatedIpLeases, dedicatedIpAddresses,
                null, null, null, null);
    }
}
