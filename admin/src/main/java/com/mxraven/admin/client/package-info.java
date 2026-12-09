/**
 * Resource-family clients for the Corbie control-plane v1 REST API.
 *
 * <p>These types are not constructed directly. Tenant-scoped families are
 * obtained from {@link com.mxraven.admin.Workspace} (for example
 * {@link APITokensClient}, {@link MembersClient}, {@link DomainsClient},
 * {@link ListenersClient}, {@link DeliverabilityClient},
 * {@link MailAnalyticsClient}, and {@link GovernanceClient}).
 *
 * <p>Collection clients return hydrated entities wrapped in
 * {@link com.mxraven.admin.Paged} and expose typed fluent query builders such as
 * {@link DomainQuery}, {@link ListenerQuery}, {@link InboundRouteQuery}, and
 * {@link AuditLogQuery}. Single-listener children such as
 * {@link ListenerCredentialsClient} and {@link ListenerMtaRateLimitClient} are
 * reached from their owning entity.
 */
package com.mxraven.admin.client;
