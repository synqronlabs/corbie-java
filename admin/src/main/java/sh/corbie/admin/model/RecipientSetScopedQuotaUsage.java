package sh.corbie.admin.model;

/**
 * Highest per-set usage for a quota that applies inside one recipient set.
 *
 * @param usage           the highest usage observed
 * @param recipientSetId  identifier of the recipient set with the highest usage
 * @param setRef          immutable reference of the recipient set
 * @param displayName     human-readable recipient-set name, when set
 */
public record RecipientSetScopedQuotaUsage(
        long usage,
        String recipientSetId,
        String setRef,
        String displayName) {
}
