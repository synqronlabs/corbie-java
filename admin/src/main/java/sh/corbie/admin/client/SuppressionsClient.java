package sh.corbie.admin.client;

import sh.corbie.admin.internal.Java8;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Paged;
import sh.corbie.admin.QueryParams;
import sh.corbie.admin.model.CreateTenantSuppressionRequest;
import sh.corbie.admin.model.TenantSuppression;
import sh.corbie.admin.model.TenantSuppressionData;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Tenant suppression collection. Reads and creation return hydrated
 * {@link TenantSuppression} entities keyed by email address.
 */
public final class SuppressionsClient {
    private final AdminClient client;
    private final String tenantSlug;

    /**
     * Creates a client bound to the given tenant.
     *
     * @param client underlying admin client
     * @param tenantSlug tenant slug
     */
    public SuppressionsClient(AdminClient client, String tenantSlug) {
        this.client = client;
        this.tenantSlug = tenantSlug;
    }

    /**
     * Starts a typed, fluent list request.
     *
     * @return a new suppression query
     */
    public SuppressionQuery query() {
        return new SuppressionQuery(this);
    }

    /**
     * Lists suppressions for the tenant.
     *
     * @return a lazily paginated collection of tenant suppressions
     * @throws IOException if the request fails or is interrupted
     */
    public Paged<TenantSuppression> list() throws IOException {
        return list(null);
    }

    Paged<TenantSuppression> list(QueryParams params) throws IOException {
        return client.paged(base(), params == null ? null : params.toMap(), TenantSuppressionData.class)
                .map(data -> new TenantSuppression(client, one(data.emailAddress()), data));
    }

    /**
     * Creates a suppression configured through the given builder consumer.
     *
     * @param configure consumer that populates the creation request builder
     * @return the created suppression
     * @throws IOException if the request fails or is interrupted
     */
    public TenantSuppression create(Consumer<CreateTenantSuppressionRequest.Builder> configure) throws IOException {
        CreateTenantSuppressionRequest.Builder builder = CreateTenantSuppressionRequest.builder();
        configure.accept(builder);
        return create(builder.build());
    }

    /**
     * Creates a suppression described by the given request.
     *
     * @param request suppression creation request
     * @return the created suppression
     * @throws IOException if the request fails or is interrupted
     */
    public TenantSuppression create(CreateTenantSuppressionRequest request) throws IOException {
        TenantSuppressionData data = client.post(base(), request).as(TenantSuppressionData.class);
        return new TenantSuppression(client, one(data.emailAddress()), data);
    }

    private String base() {
        return "/tenants/" + tenantSlug + "/suppressions";
    }

    private String one(String emailAddress) {
        return base() + "/" + encode(emailAddress);
    }

    private static String encode(String segment) {
        return Java8.urlEncode(segment);
    }

    /**
     * Gets a suppression by email address.
     *
     * @param emailAddress suppressed email address
     * @return the suppression
     * @throws IOException if the request fails or is interrupted
     */
    public TenantSuppression get(String emailAddress) throws IOException {
        String resourcePath = one(emailAddress);
        return new TenantSuppression(client, resourcePath, client.get(resourcePath).as(TenantSuppressionData.class));
    }
}
