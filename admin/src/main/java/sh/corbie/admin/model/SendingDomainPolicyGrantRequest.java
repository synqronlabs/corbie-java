package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.util.Objects;

/**
 * One domain grant in a sending-domain policy replacement.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public final class SendingDomainPolicyGrantRequest {
    private final String domainId;

    /** identifier of the granted domain */
    public String domainId() {
        return domainId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SendingDomainPolicyGrantRequest that = (SendingDomainPolicyGrantRequest) o;
        return Objects.equals(this.domainId, that.domainId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.domainId);
    }

    @Override
    public String toString() {
        return "SendingDomainPolicyGrantRequest[domainId=" + this.domainId + "]";
    }

    /**
     * Creates a new SendingDomainPolicyGrantRequest.
     *
     * @param domainId identifier of the granted domain
     * @throws IllegalArgumentException if the domain identifier is missing or not
     *         a UUID
     */
    @JsonCreator
    public SendingDomainPolicyGrantRequest(String domainId) {
        RequestSupport.requireUuid(domainId, "domain_id");
        this.domainId = domainId;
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
         */
        public SendingDomainPolicyGrantRequest build() {
            return new SendingDomainPolicyGrantRequest(domainId);
        }
    }
}
