package sh.corbie.admin.model;

/**
 * One domain grant in a sending-domain policy replacement.
 *
 * @param domainId identifier of the granted domain
 */
public record SendingDomainPolicyGrantRequest(String domainId) {

    /**
     * Validates and creates a sending-domain grant.
     *
     * @param domainId identifier of the granted domain
     * @throws IllegalArgumentException if the domain identifier is missing or not
     *         a UUID
     */
    public SendingDomainPolicyGrantRequest {
        RequestSupport.requireUuid(domainId, "domain_id");
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds {@link SendingDomainPolicyGrantRequest} instances. */
    public static final class Builder {
        private String domainId;

        /**
         * Sets the granted domain identifier.
         *
         * @param domainId identifier of the granted domain
         * @return this builder
         */
        public Builder domainId(String domainId) {
            this.domainId = domainId;
            return this;
        }

        /**
         * Builds the request.
         *
         * @return a new request
         * @throws IllegalArgumentException when a field is missing or invalid
         */
        public SendingDomainPolicyGrantRequest build() {
            return new SendingDomainPolicyGrantRequest(domainId);
        }
    }
}
