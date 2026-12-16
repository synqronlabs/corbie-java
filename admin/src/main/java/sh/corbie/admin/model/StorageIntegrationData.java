package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * Wire representation backing the {@link StorageIntegration} entity.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class StorageIntegrationData {
    private final String id;
    private final String tenantId;
    private final String storageRef;
    private final String displayName;
    private final boolean isActive;
    private final boolean credentialsPresent;
    private final String bucketName;
    private final String region;
    private final String endpointUrl;
    private final Boolean forcePathStyle;
    private final String accessKey;
    private final MaskedCredential secretKey;

    /** unique integration identifier */
    public String id() {
        return id;
    }

    /** identifier of the owning tenant */
    public String tenantId() {
        return tenantId;
    }

    /** stable reference for the integration */
    public String storageRef() {
        return storageRef;
    }

    /** human-readable integration name */
    public String displayName() {
        return displayName;
    }

    /** whether the integration is active */
    public boolean isActive() {
        return isActive;
    }

    /** whether storage credentials are stored */
    public boolean credentialsPresent() {
        return credentialsPresent;
    }

    /** target bucket name, when readable */
    public String bucketName() {
        return bucketName;
    }

    /** bucket region, when readable */
    public String region() {
        return region;
    }

    /** custom endpoint URL, when readable */
    public String endpointUrl() {
        return endpointUrl;
    }

    /** whether path-style bucket addressing is used, when readable */
    public Boolean forcePathStyle() {
        return forcePathStyle;
    }

    /** storage access key, when readable */
    public String accessKey() {
        return accessKey;
    }

    /** masked storage secret key, when readable */
    public MaskedCredential secretKey() {
        return secretKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StorageIntegrationData that = (StorageIntegrationData) o;
        return Objects.equals(this.id, that.id)
                && Objects.equals(this.tenantId, that.tenantId)
                && Objects.equals(this.storageRef, that.storageRef)
                && Objects.equals(this.displayName, that.displayName)
                && this.isActive == that.isActive
                && this.credentialsPresent == that.credentialsPresent
                && Objects.equals(this.bucketName, that.bucketName)
                && Objects.equals(this.region, that.region)
                && Objects.equals(this.endpointUrl, that.endpointUrl)
                && Objects.equals(this.forcePathStyle, that.forcePathStyle)
                && Objects.equals(this.accessKey, that.accessKey)
                && Objects.equals(this.secretKey, that.secretKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id, this.tenantId, this.storageRef, this.displayName,
                this.isActive, this.credentialsPresent, this.bucketName, this.region,
                this.endpointUrl, this.forcePathStyle, this.accessKey, this.secretKey);
    }

    @Override
    public String toString() {
        return "StorageIntegrationData[id=" + this.id + ", tenantId=" + this.tenantId
                + ", storageRef=" + this.storageRef + ", displayName=" + this.displayName
                + ", isActive=" + this.isActive + ", credentialsPresent="
                + this.credentialsPresent + ", bucketName=" + this.bucketName
                + ", region=" + this.region + ", endpointUrl=" + this.endpointUrl
                + ", forcePathStyle=" + this.forcePathStyle + ", accessKey="
                + this.accessKey + ", secretKey=" + this.secretKey + "]";
    }

    /**
     * Creates a new StorageIntegrationData.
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
    @JsonCreator
    public StorageIntegrationData(String id, String tenantId, String storageRef,
                                  String displayName, boolean isActive,
                                  boolean credentialsPresent, String bucketName, String region,
                                  String endpointUrl, Boolean forcePathStyle,
                                  String accessKey, MaskedCredential secretKey) {
        this.id = id;
        this.tenantId = tenantId;
        this.storageRef = storageRef;
        this.displayName = displayName;
        this.isActive = isActive;
        this.credentialsPresent = credentialsPresent;
        this.bucketName = bucketName;
        this.region = region;
        this.endpointUrl = endpointUrl;
        this.forcePathStyle = forcePathStyle;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
    }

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
    public StorageIntegrationData(String id, String tenantId, String storageRef,
                                  String displayName, boolean isActive,
                                  boolean credentialsPresent) {
        this(id, tenantId, storageRef, displayName, isActive, credentialsPresent,
                null, null, null, null, null, null);
    }
}
