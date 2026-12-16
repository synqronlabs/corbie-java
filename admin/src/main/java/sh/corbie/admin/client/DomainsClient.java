package sh.corbie.admin.client;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Paged;
import sh.corbie.admin.QueryParams;
import sh.corbie.admin.model.CreateDomainRequest;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.DomainData;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Tenant domain collection. Every read and creation returns a hydrated
 * {@link Domain} entity whose operations ({@code replace}, {@code rotateDkimKey},
 * {@code delete}, {@code listenerGrants}) act on that domain.
 *
 * <pre>{@code
 * for (Domain d : ws.domains().list()) {
 *     System.out.println(d.domainName() + " " + d.status());
 * }
 *
 * Domain d = ws.domains().create("example.com");
 * d.replace("dmarc@example.com");
 * }</pre>
 */
public final class DomainsClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Create a client for the domain collection of a tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug whose domains are accessed
     */
    public DomainsClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Start a typed, fluent list request.
     *
     * @return a new domain query
     */
    public DomainQuery query() {
        return new DomainQuery(this);
    }

    /**
     * List all domains (first page fetched eagerly, remaining pages lazy).
     *
     * @return a lazily paginating collection of domains
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<Domain> list() throws IOException {
        return list(null);
    }

    Paged<Domain> list(QueryParams params) throws IOException {
        return client.paged(path(), params == null ? null : params.toMap(), DomainData.class)
                .map(data -> new Domain(client, path() + "/" + data.id(), data));
    }

    /**
     * Get a domain by its identifier.
     *
     * @param domainId domain identifier
     * @return the hydrated domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain get(String domainId) throws IOException {
        String resourcePath = path() + "/" + domainId;
        return new Domain(client, resourcePath, client.get(resourcePath).as(DomainData.class));
    }

    /**
     * Onboard a domain for outbound sending.
     *
     * @param domainName domain name to onboard
     * @return the created domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain create(String domainName) throws IOException {
        return create(domainName, null);
    }

    /**
     * Onboard a domain and set its DMARC aggregate report address.
     *
     * @param domainName domain name to onboard
     * @param dmarcReportAddress DMARC aggregate report address; may be {@code null}
     * @return the created domain
     * @throws IOException if the request fails or is interrupted
     */
    public Domain create(String domainName, String dmarcReportAddress) throws IOException {
        DomainData data = client.post(path(), new CreateDomainRequest(domainName, dmarcReportAddress))
                .as(DomainData.class);
        return new Domain(client, path() + "/" + data.id(), data);
    }

    /**
     * Asks Corbie to rotate a sending domain's DKIM key ahead of its scheduled
     * rotation.
     *
     * @param domainId domain identifier
     * @return the domain with {@code dkimRotationRequestedAt} set until the rotation completes
     * @throws IOException if the request fails or is interrupted
     */
    public Domain rotateDkimKey(String domainId) throws IOException {
        String resourcePath = path() + "/" + encode(domainId);
        DomainData data = client.post(resourcePath + "/dkim-rotation", null).as(DomainData.class);
        return new Domain(client, path() + "/" + data.id(), data);
    }

    /**
     * Alias for {@link #rotateDkimKey(String)} using the contract's DKIM acronym
     * casing.
     *
     * @param domainId domain identifier
     * @return the domain with {@code dkimRotationRequestedAt} set until the rotation completes
     * @throws IOException if the request fails or is interrupted
     */
    public Domain rotateDKIMKey(String domainId) throws IOException {
        return rotateDkimKey(domainId);
    }

    private String path() {
        return "/tenants/" + tenantSlug + "/domains";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
