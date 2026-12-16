package sh.corbie.admin.client;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Paged;
import sh.corbie.admin.QueryParams;
import sh.corbie.admin.model.CreateWebhookSubscriptionRequest;
import sh.corbie.admin.model.ReplaceWebhookSubscriptionRequest;
import sh.corbie.admin.model.WebhookSubscription;
import sh.corbie.admin.model.WebhookSubscriptionData;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * A listener's webhook subscriptions. Obtain one bound to a listener from
 * {@link sh.corbie.admin.model.Listener#webhookSubscriptions()}, or obtain a
 * workspace-level client from {@link sh.corbie.admin.Workspace#webhookSubscriptions()}
 * and pass the listener identifier to each call.
 *
 * <p>A subscription delivers a listener's client notification events to one
 * active webhook endpoint of the same workspace.
 */
public final class WebhookSubscriptionsClient {
    private final AdminClient client;
    private final String tenantSlug;
    private final String listenerBasePath;

    /**
     * Creates a workspace-level webhook-subscriptions client whose methods take
     * a listener identifier.
     *
     * @param client     underlying admin client
     * @param tenantSlug tenant slug whose listeners are accessed
     */
    public WebhookSubscriptionsClient(AdminClient client, String tenantSlug) {
        this(client, tenantSlug, null);
    }

    private WebhookSubscriptionsClient(AdminClient client, String tenantSlug, String listenerBasePath) {
        this.client = client;
        this.tenantSlug = tenantSlug;
        this.listenerBasePath = listenerBasePath;
    }

    /**
     * Creates a client bound to one listener's webhook subscriptions.
     *
     * @param client              underlying admin client
     * @param listenerResourcePath client-relative listener resource path
     * @return a listener-bound client
     */
    public static WebhookSubscriptionsClient forListener(AdminClient client, String listenerResourcePath) {
        return new WebhookSubscriptionsClient(client, null, listenerResourcePath + "/webhook-subscriptions");
    }

    // --- Listener-bound operations ------------------------------------------

    /**
     * Lists this listener's webhook subscriptions (first page fetched eagerly,
     * remaining pages lazy).
     *
     * @return a lazily paginating collection of subscriptions
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<WebhookSubscription> list() throws IOException {
        return list((QueryParams) null);
    }

    /**
     * Lists this listener's webhook subscriptions with explicit pagination.
     *
     * @param params query parameters, or {@code null} for defaults
     * @return a lazily paginating collection of subscriptions
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<WebhookSubscription> list(QueryParams params) throws IOException {
        String base = requireListenerBase();
        return client.paged(base, params == null ? null : params.toMap(), WebhookSubscriptionData.class)
                .map(data -> new WebhookSubscription(client, base + "/" + encode(data.id()), data));
    }

    /**
     * Gets a subscription of this listener.
     *
     * @param subscriptionId subscription identifier
     * @return the hydrated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription get(String subscriptionId) throws IOException {
        return getAt(requireListenerBase(), subscriptionId);
    }

    /**
     * Subscribes a webhook endpoint to this listener using a builder.
     *
     * @param configure callback that configures the creation request builder
     * @return the created subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription create(Consumer<CreateWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        return createAt(requireListenerBase(), configure);
    }

    /**
     * Subscribes a webhook endpoint to this listener.
     *
     * @param request creation request
     * @return the created subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription create(CreateWebhookSubscriptionRequest request) throws IOException {
        return createAt(requireListenerBase(), request);
    }

    /**
     * Replaces a subscription's event types using a builder.
     *
     * @param subscriptionId subscription identifier
     * @param configure      callback that configures the replacement request builder
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(String subscriptionId,
                                       Consumer<ReplaceWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        return replaceAt(requireListenerBase(), subscriptionId, configure);
    }

    /**
     * Replaces a subscription's event types.
     *
     * @param subscriptionId subscription identifier
     * @param request        replacement request
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(String subscriptionId,
                                       ReplaceWebhookSubscriptionRequest request) throws IOException {
        return replaceAt(requireListenerBase(), subscriptionId, request);
    }

    /**
     * Deletes a subscription of this listener.
     *
     * @param subscriptionId subscription identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void delete(String subscriptionId) throws IOException {
        deleteAt(requireListenerBase(), subscriptionId);
    }

    // --- Workspace-level operations -----------------------------------------

    /**
     * Lists a listener's webhook subscriptions.
     *
     * @param listenerId listener identifier
     * @return a lazily paginating collection of subscriptions
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<WebhookSubscription> list(String listenerId) throws IOException {
        return list(listenerId, null);
    }

    /**
     * Lists a listener's webhook subscriptions with explicit pagination.
     *
     * @param listenerId listener identifier
     * @param params     query parameters, or {@code null} for defaults
     * @return a lazily paginating collection of subscriptions
     * @throws IOException if the first page request fails or is interrupted
     */
    public Paged<WebhookSubscription> list(String listenerId, QueryParams params) throws IOException {
        String base = listenerBase(listenerId);
        return client.paged(base, params == null ? null : params.toMap(), WebhookSubscriptionData.class)
                .map(data -> new WebhookSubscription(client, base + "/" + encode(data.id()), data));
    }

    /**
     * Gets a listener's webhook subscription.
     *
     * @param listenerId     listener identifier
     * @param subscriptionId subscription identifier
     * @return the hydrated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription get(String listenerId, String subscriptionId) throws IOException {
        return getAt(listenerBase(listenerId), subscriptionId);
    }

    /**
     * Subscribes a webhook endpoint to a listener using a builder.
     *
     * @param listenerId listener identifier
     * @param configure  callback that configures the creation request builder
     * @return the created subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription create(String listenerId,
                                      Consumer<CreateWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        return createAt(listenerBase(listenerId), configure);
    }

    /**
     * Subscribes a webhook endpoint to a listener.
     *
     * @param listenerId listener identifier
     * @param request    creation request
     * @return the created subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription create(String listenerId, CreateWebhookSubscriptionRequest request)
            throws IOException {
        return createAt(listenerBase(listenerId), request);
    }

    /**
     * Replaces a listener subscription's event types using a builder.
     *
     * @param listenerId     listener identifier
     * @param subscriptionId subscription identifier
     * @param configure      callback that configures the replacement request builder
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(String listenerId, String subscriptionId,
                                       Consumer<ReplaceWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        return replaceAt(listenerBase(listenerId), subscriptionId, configure);
    }

    /**
     * Replaces a listener subscription's event types.
     *
     * @param listenerId     listener identifier
     * @param subscriptionId subscription identifier
     * @param request        replacement request
     * @return the updated subscription
     * @throws IOException if the request fails or is interrupted
     */
    public WebhookSubscription replace(String listenerId, String subscriptionId,
                                       ReplaceWebhookSubscriptionRequest request) throws IOException {
        return replaceAt(listenerBase(listenerId), subscriptionId, request);
    }

    /**
     * Deletes a listener's webhook subscription.
     *
     * @param listenerId     listener identifier
     * @param subscriptionId subscription identifier
     * @throws IOException if the request fails or is interrupted
     */
    public void delete(String listenerId, String subscriptionId) throws IOException {
        deleteAt(listenerBase(listenerId), subscriptionId);
    }

    // --- Shared request paths ------------------------------------------------

    private WebhookSubscription getAt(String base, String subscriptionId) throws IOException {
        String resourcePath = base + "/" + encode(subscriptionId);
        return new WebhookSubscription(client, resourcePath,
                client.get(resourcePath).as(WebhookSubscriptionData.class));
    }

    private WebhookSubscription createAt(String base,
                                         Consumer<CreateWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        CreateWebhookSubscriptionRequest.Builder builder = CreateWebhookSubscriptionRequest.builder();
        configure.accept(builder);
        return createAt(base, builder.build());
    }

    private WebhookSubscription createAt(String base, CreateWebhookSubscriptionRequest request)
            throws IOException {
        WebhookSubscriptionData data = client.post(base, request).as(WebhookSubscriptionData.class);
        return new WebhookSubscription(client, base + "/" + encode(data.id()), data);
    }

    private WebhookSubscription replaceAt(String base, String subscriptionId,
                                          Consumer<ReplaceWebhookSubscriptionRequest.Builder> configure)
            throws IOException {
        ReplaceWebhookSubscriptionRequest.Builder builder =
                ReplaceWebhookSubscriptionRequest.builder();
        configure.accept(builder);
        return replaceAt(base, subscriptionId, builder.build());
    }

    private WebhookSubscription replaceAt(String base, String subscriptionId,
                                          ReplaceWebhookSubscriptionRequest request)
            throws IOException {
        String resourcePath = base + "/" + encode(subscriptionId);
        return new WebhookSubscription(client, resourcePath,
                client.put(resourcePath, request).as(WebhookSubscriptionData.class));
    }

    private void deleteAt(String base, String subscriptionId) throws IOException {
        client.delete(base + "/" + encode(subscriptionId));
    }

    private String requireListenerBase() {
        if (listenerBasePath == null) {
            throw new IllegalStateException(
                    "this client is workspace-level; pass a listenerId to the webhook-subscription methods");
        }
        return listenerBasePath;
    }

    private String listenerBase(String listenerId) {
        if (listenerId == null || listenerId.isBlank()) {
            throw new IllegalArgumentException("listenerId is required");
        }
        return "/tenants/" + encode(tenantSlug) + "/listeners/" + encode(listenerId)
                + "/webhook-subscriptions";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
