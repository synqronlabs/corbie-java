package sh.corbie.admin.model;

/**
 * Wire representation backing the {@link SmtpRelay} entity.
 *
 * <p>{@code host}, {@code port}, {@code username}, and {@code password} are
 * returned exactly as the last create or update wrote them. They are omitted
 * (and therefore {@code null}) when the stored configuration cannot be read now.
 *
 * @param id unique relay identifier
 * @param tenantId identifier of the owning tenant
 * @param relayRef stable reference for the relay
 * @param displayName human-readable relay name
 * @param isActive whether the relay is active
 * @param credentialsPresent whether relay credentials are stored
 * @param host relay host, when readable
 * @param port relay port, when readable
 * @param username relay username, when readable
 * @param password masked relay password credential, when readable
 */
public record SmtpRelayData(
        String id,
        String tenantId,
        String relayRef,
        String displayName,
        boolean isActive,
        boolean credentialsPresent,
        String host,
        Integer port,
        String username,
        MaskedCredential password) {

    /**
     * Creates relay data without the optional connection details returned on
     * reads.
     *
     * @param id unique relay identifier
     * @param tenantId identifier of the owning tenant
     * @param relayRef stable reference for the relay
     * @param displayName human-readable relay name
     * @param isActive whether the relay is active
     * @param credentialsPresent whether relay credentials are stored
     */
    public SmtpRelayData(
            String id,
            String tenantId,
            String relayRef,
            String displayName,
            boolean isActive,
            boolean credentialsPresent) {
        this(id, tenantId, relayRef, displayName, isActive, credentialsPresent,
                null, null, null, null);
    }
}
