package com.mxraven.admin.model;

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
 * @param httpEndpoints number of webhook endpoints available to mx.http
 * @param autoReplyTemplates number of auto-reply templates
 * @param manualTenantSuppressions number of manual tenant suppressions
 * @param recipientSets number of recipient sets
 * @param recipientSetMembers number of recipient set members
 * @param dedicatedIpLeases number of dedicated IP leases
 * @param dedicatedIpAddresses number of dedicated IP addresses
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
        long dedicatedIpAddresses) {
}
