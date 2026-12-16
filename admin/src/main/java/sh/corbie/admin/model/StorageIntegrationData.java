package sh.corbie.admin.model;

/**
 * Wire representation backing the {@link StorageIntegration} entity.
 *
 * <p>The configuration fields and {@code secretKey} are returned exactly as the
 * last create or update wrote them, and are omitted (and therefore
 * {@code null}) when the stored configuration cannot be read now.
 *
 * @param id unique integration identifier
 * @param tenantId identifier of the owning tenant
 * @param storageRef stable reference for the integration
 * @param displayName human-readable integration name
 * @param isActive whether the integration is active
 * @param credentialsPresent whether storage credentials are stored
 * @param bucketName target bucket name, when readable
 * @param region bucket region, when readable
 * @param endpointUrl custom endpoint URL, when readable
 * @param forcePathStyle whether path-style bucket addressing is used, when readable
 * @param accessKey storage access key, when readable
 * @param secretKey masked storage secret key, when readable
 */
public record StorageIntegrationData(
        String id,
        String tenantId,
        String storageRef,
        String displayName,
        boolean isActive,
        boolean credentialsPresent,
        String bucketName,
        String region,
        String endpointUrl,
        Boolean forcePathStyle,
        String accessKey,
        MaskedCredential secretKey) {

    /**
     * Creates integration data without the optional configuration fields
     * returned on reads.
     *
     * @param id unique integration identifier
     * @param tenantId identifier of the owning tenant
     * @param storageRef stable reference for the integration
     * @param displayName human-readable integration name
     * @param isActive whether the integration is active
     * @param credentialsPresent whether storage credentials are stored
     */
    public StorageIntegrationData(
            String id,
            String tenantId,
            String storageRef,
            String displayName,
            boolean isActive,
            boolean credentialsPresent) {
        this(id, tenantId, storageRef, displayName, isActive, credentialsPresent,
                null, null, null, null, null, null);
    }
}
