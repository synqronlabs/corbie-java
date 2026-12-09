/**
 * Core client types for the Corbie control-plane v1 REST API.
 *
 * <p>The entry point is {@link AdminClient}, configured with a control-plane
 * base URL and a bearer token. Tenant-scoped resource families are reached
 * through a {@link Workspace} bound to a tenant slug. Successful responses are
 * wrapped in {@link Response}; errors are raised as
 * {@link sh.corbie.admin.exception.ApiException}.
 */
package sh.corbie.admin;
