package sh.corbie.admin.model;

/**
 * Presence and length metadata for a credential the API never returns.
 *
 * @param present whether a credential is stored
 * @param length  length of the stored credential in Unicode code points
 */
public record MaskedCredential(boolean present, int length) {
}
