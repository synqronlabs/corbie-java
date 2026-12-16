/**
 * Verifies signed Corbie endpoint calls and notification webhook deliveries.
 *
 * <p>Routing scripts call tenant-registered endpoints with {@code corbie.http},
 * and a listener webhook subscription POSTs client notification events to an
 * endpoint. Corbie signs each request with the endpoint's HMAC-SHA256 key. The signature
 * covers the method, host, request target, timestamp, request ID, and raw body,
 * and is sent in the {@code X-Corbie-*} headers. A receiver verifies the
 * request with {@link sh.corbie.mail.webhook.WebhookVerifier} and then parses
 * the payload its endpoint defines:
 *
 * <pre>{@code
 * verifier.verify(method, requestUri, headers, body);
 * MyPayload payload = json.readValue(body, MyPayload.class);
 * }</pre>
 *
 * <p>The {@code X-Corbie-Listener} and {@code X-Corbie-Revision} headers
 * identify the script call but are not signed; use them as context, not for
 * authorization.
 *
 * <p>An endpoint configured with a stored credential is called with that
 * credential header and no {@code X-Corbie-*} signature headers. Those calls
 * are not verifiable with this package; validate the credential with your own
 * authentication middleware.
 *
 * <p>A webhook subscription delivery carries the event type in
 * {@code X-Corbie-Event} and the same JSON payload the client notification
 * stream publishes. Verify and decode it with
 * {@link sh.corbie.mail.webhook.WebhookVerifier#verifyEvent(String, java.net.URI, java.util.Map, byte[])};
 * event types your receiver does not recognize should be ignored. The same
 * events are available on the pull stream in {@link sh.corbie.mail.notify}.
 */
package sh.corbie.mail.webhook;
