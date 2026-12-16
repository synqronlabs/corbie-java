package sh.corbie.admin.model;

/**
 * Highest per-listener usage for a quota that applies inside one listener.
 *
 * @param usage               the highest usage observed
 * @param listenerId          identifier of the listener with the highest usage
 * @param listenerDisplayName human-readable listener name
 */
public record ListenerScopedQuotaUsage(
        long usage,
        String listenerId,
        String listenerDisplayName) {
}
