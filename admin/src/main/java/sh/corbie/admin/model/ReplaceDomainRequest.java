package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Objects;

/**
 * Request body for <code>PUT /v1/tenants/{slug}/domains/{domain_id}</code>. This is a
 * full replacement of the writable domain configuration: its nullable DMARC
 * aggregate report address and whether outbound sending is enabled.
 */
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
@JsonInclude(JsonInclude.Include.ALWAYS)
public final class ReplaceDomainRequest {
    private final String dmarcReportAddress;
    private final boolean sendingEnabled;

    /** DMARC report address, or {@code null} to clear it */
    public String dmarcReportAddress() {
        return dmarcReportAddress;
    }

    /** whether outbound sending is enabled */
    public boolean sendingEnabled() {
        return sendingEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ReplaceDomainRequest that = (ReplaceDomainRequest) o;
        return this.sendingEnabled == that.sendingEnabled
                && Objects.equals(this.dmarcReportAddress, that.dmarcReportAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.dmarcReportAddress, this.sendingEnabled);
    }

    @Override
    public String toString() {
        return "ReplaceDomainRequest[dmarcReportAddress=" + this.dmarcReportAddress
                + ", sendingEnabled=" + this.sendingEnabled + "]";
    }

    /**
     * Creates a new ReplaceDomainRequest.
     *
     * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
     * @param sendingEnabled whether outbound sending is enabled
     */
    @JsonCreator
    public ReplaceDomainRequest(String dmarcReportAddress, boolean sendingEnabled) {
        if (dmarcReportAddress != null
                && dmarcReportAddress.codePointCount(0, dmarcReportAddress.length()) > 320) {
            throw new IllegalArgumentException("dmarc_report_address must be 320 characters or fewer");
        }
        if (!sendingEnabled && dmarcReportAddress != null) {
            throw new IllegalArgumentException("dmarc_report_address must be null when sending_enabled is false");
        }
        this.dmarcReportAddress = dmarcReportAddress;
        this.sendingEnabled = sendingEnabled;
    }

    /**
     * Creates a request that replaces the DMARC report address while keeping
     * outbound sending enabled.
     *
     * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
     */
    public ReplaceDomainRequest(String dmarcReportAddress) {
        this(dmarcReportAddress, true);
    }

    /**
     * Creates a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link ReplaceDomainRequest}. */
    public static final class Builder {
        private String dmarcReportAddress;
        private boolean sendingEnabled = true;

        /**
         * Sets the DMARC report address.
         *
         * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
         * @return this builder
         */
        public Builder dmarcReportAddress(String dmarcReportAddress) {
            this.dmarcReportAddress = dmarcReportAddress;
            return this;
        }

        /**
         * Sets whether outbound sending is enabled. Defaults to {@code true}.
         *
         * @param sendingEnabled whether sending is enabled
         * @return this builder
         */
        public Builder sendingEnabled(boolean sendingEnabled) {
            this.sendingEnabled = sendingEnabled;
            return this;
        }

        /**
         * Builds the request.
         *
         * @return a new request
         */
        public ReplaceDomainRequest build() {
            return new ReplaceDomainRequest(dmarcReportAddress, sendingEnabled);
        }
    }
}
