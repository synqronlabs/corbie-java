package sh.corbie.admin.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for {@code PUT /v1/tenants/{slug}/domains/{domain_id}}. This is a
 * full replacement of the writable domain configuration: its nullable DMARC
 * aggregate report address and whether outbound sending is enabled.
 *
 * <p>Pass {@code null} for {@code dmarcReportAddress} to clear it. When
 * {@code sendingEnabled} is {@code false}, {@code dmarcReportAddress} must be
 * {@code null}. The convenience constructor and builder default
 * {@code sendingEnabled} to {@code true}, preserving the previous behaviour of
 * only replacing the report address.
 *
 * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
 * @param sendingEnabled     whether outbound sending is enabled for the domain
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ReplaceDomainRequest(String dmarcReportAddress, boolean sendingEnabled) {

    /**
     * Validates and creates a domain replacement request.
     *
     * @param dmarcReportAddress DMARC report address, or {@code null} to clear it
     * @param sendingEnabled     whether outbound sending is enabled
     * @throws IllegalArgumentException when the address is too long or is set
     *                                  while sending is disabled
     */
    public ReplaceDomainRequest {
        if (dmarcReportAddress != null
                && dmarcReportAddress.codePointCount(0, dmarcReportAddress.length()) > 320) {
            throw new IllegalArgumentException("dmarc_report_address must be 320 characters or fewer");
        }
        if (!sendingEnabled && dmarcReportAddress != null) {
            throw new IllegalArgumentException("dmarc_report_address must be null when sending_enabled is false");
        }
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
         * @throws IllegalArgumentException when a field is invalid
         */
        public ReplaceDomainRequest build() {
            return new ReplaceDomainRequest(dmarcReportAddress, sendingEnabled);
        }
    }
}
