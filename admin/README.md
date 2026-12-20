# Corbie Admin SDK (Java)

The `admin` module is the Java client for the Corbie **control-plane REST API**. It
manages a workspace end to end: members and invites, API tokens, domains,
listeners, per-listener routing scripts, connected applications, listener
credentials, suppressions, recipient sets, auto-reply templates, forwarding
destinations, inbound routes, relays, storage integrations, webhook endpoints
and subscriptions, deliverability, quotas, rate limits, governance, and mail
analytics.

It mirrors the same `/v1` surface the customer dashboard uses, with typed
request/response models and a small dependency footprint (Jackson only).

- Group / artifact: `sh.corbie` / `admin`
- Current version: `5.1.0`
- JavaDoc: https://synqronlabs.github.io/corbie-java/admin/
- Requirements: **Java 17+** (this `main` branch). For Java 8+, use the
  [`jdk8` branch](https://github.com/synqronlabs/corbie-java/tree/jdk8) and the
  `sh.corbie:admin-jdk8` artifact.
- Runtime dependency: `com.fasterxml.jackson.core:jackson-databind`

---

## Installation

### From source

```sh
./gradlew :admin:build              # compile, test and package the module
./gradlew :admin:publishToMavenLocal
```

### Gradle (Maven Central)

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("sh.corbie:admin:5.1.0")
}
```

### Maven (Maven Central)

```xml
<dependency>
    <groupId>sh.corbie</groupId>
    <artifactId>admin</artifactId>
    <version>5.1.0</version>
</dependency>
```

### JitPack

Builds straight from GitHub, so you can target `main` or a commit.

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.synqronlabs.corbie-java:admin:5.1.0")
    // Latest main build:  ...:admin:main-SNAPSHOT
    // Or pin a commit:    ...:admin:<commit-sha>
}
```

---

## Quick start

```java
import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.Tenant;

public class AdminExample {
    public static void main(String[] args) throws Exception {
        AdminClient admin = new AdminClient("your-access-token");

        // Bind a tenant once. Every tenant-scoped family hangs off the Workspace.
        Workspace ws = admin.workspace("my-workspace");

        // Workspace lifecycle state and holds.
        Tenant tenant = ws.tenant();
        System.out.println(tenant.slug() + " " + tenant.status()
                + " accessHeld=" + tenant.held().access());

        // List domains. Paged<T> is Iterable and follows cursor pages lazily.
        for (Domain domain : ws.domains().list()) {
            System.out.println(domain.domainName() + " status=" + domain.status()
                    + " dkimVerified=" + domain.dkimVerified());
        }

        // Onboard a sending domain and operate on the hydrated entity.
        Domain created = ws.domains().create("example.com");
        if (!created.dkimVerified()) {
            created.replace("dmarc@example.com");
        }

        admin.close();
    }
}
```

`AdminClient` is `AutoCloseable`. Closing it releases the internal HTTP client
when the client created it.

---

## Authentication and client configuration

The control plane authenticates every request with a bearer token: a workspace
API token or a session token. The token is sent as
`Authorization: Bearer <token>` on every request.

```java
// Uses the default base URL (https://api.corbie.sh).
AdminClient admin = new AdminClient(accessToken);

// Or point at another environment:
AdminClient selfHosted = new AdminClient("https://api.example.com", accessToken);
```

Public operations work with a blank token:
`ws.smtpForwardDestinations().confirm(...)`.

Authorization is enforced by the control plane. A request the token is not
allowed to perform fails with `403` and a `PermissionDeniedException`.

### Constructors

| Constructor | Notes |
| --- | --- |
| `AdminClient(String token)` | Default base URL, API version, and rate limits |
| `AdminClient(String token, RateLimitConfig rateLimitConfig)` | Default base URL, custom retry behaviour |
| `AdminClient(String token, HttpClient http, ObjectMapper json)` | Default base URL, custom transport and codecs |
| `AdminClient(String baseUrl, String token)` | Explicit base URL |
| `AdminClient(String baseUrl, String token, RateLimitConfig rateLimitConfig)` | Custom retry behaviour |
| `AdminClient(String baseUrl, String token, String apiVersion)` | Custom API version prefix |
| `AdminClient(String baseUrl, String token, RateLimitConfig rateLimitConfig, String apiVersion)` | Both |
| `AdminClient(String baseUrl, String token, HttpClient http, ObjectMapper json)` | Custom transport and codecs |

`baseUrl` is normalised by stripping trailing slashes; when omitted it defaults
to `AdminClient.DEFAULT_BASE_URL` (`"https://api.corbie.sh"`). A blank or
missing `apiVersion` falls back to `AdminClient.DEFAULT_API_VERSION` (`"v1"`).

### API version

Every client-relative path is prefixed with the configured API version in one
place. Client code never hardcodes the version. `"/tenants/acme/domains"` becomes
`/v1/tenants/acme/domains` by default. Paths that already carry the prefix are
left untouched.

```java
AdminClient admin = new AdminClient("https://api.corbie.sh", token, "v1");

admin.baseUrl();        // https://api.corbie.sh
admin.apiVersion();     // v1
admin.json();           // the Jackson ObjectMapper in use
admin.rateLimitConfig();
```

### Rate limiting

When the control plane returns `429` (`rate_limited`) the client waits for the
`Retry-After` header (delta-seconds or HTTP date) and retries **GET** and
**DELETE** up to a bounded number of attempts. `POST`/`PUT` are never retried
automatically. If retries are exhausted a `RateLimitException` surfaces with
`retryAfter()` set.

```java
import sh.corbie.admin.RateLimitConfig;
import java.time.Duration;

RateLimitConfig rateLimits = RateLimitConfig.builder()
        .enabled(true)                            // default true
        .maxRetries(5)                            // default 3
        .defaultBackoff(Duration.ofSeconds(2))    // default 1s
        .maxBackoff(Duration.ofMinutes(1))        // default 60s
        .build();

AdminClient admin = new AdminClient("https://api.corbie.sh", token, rateLimits);

RateLimitConfig.defaults();   // retry up to 3 times, honour Retry-After
RateLimitConfig.disabled();   // surface 429 immediately
```

### Custom HTTP client and ObjectMapper

```java
import java.net.http.HttpClient;
import com.fasterxml.jackson.databind.ObjectMapper;

HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
ObjectMapper mapper = new ObjectMapper();

AdminClient admin = new AdminClient("https://api.corbie.sh", token, http, mapper);
```

This constructor uses the default API version and rate-limit config.

---

## Client structure

`AdminClient` is the connection. `admin.workspace(slug)` binds a tenant and
exposes every tenant-scoped collection.

| Owner | Accessor | Client | Manages |
| --- | --- | --- | --- |
| `Workspace` | `tenant()` | `Tenant` | Workspace lifecycle state and holds |
| `Workspace` | `members()` | `MembersClient` | Members, roles, and invites |
| `Workspace` | `apiTokens()` | `APITokensClient` | Workspace API tokens |
| `Workspace` | `domains()` | `DomainsClient` | Sending-domain onboarding and DNS verification |
| `Workspace` | `listeners()` | `ListenersClient` | Submission and MTA listeners |
| `Workspace` | `suppressions()` | `SuppressionsClient` | Tenant recipient suppressions |
| `Workspace` | `recipientSets()` | `RecipientSetsClient` | Reusable recipient collections and members |
| `Workspace` | `autoReplyTemplates()` | `AutoReplyTemplatesClient` | Auto-reply templates |
| `Workspace` | `smtpForwardDestinations()` | `SmtpForwardDestinationsClient` | Verified SMTP forwarding destinations |
| `Workspace` | `inboundRoutes()` | `InboundRoutesClient` | Recipient-domain routing to MTA listeners |
| `Workspace` | `smtpRelays()` | `SmtpRelaysClient` | Tenant SMTP relay integrations |
| `Workspace` | `storageIntegrations()` | `StorageIntegrationsClient` | Tenant object-storage integrations |
| `Workspace` | `webhookEndpoints()` | `WebhookEndpointsClient` | Webhook endpoints, signing secrets, and stored credentials for `corbie.http` |
| `Workspace` | `webhookSubscriptions()` | `WebhookSubscriptionsClient` | Listener webhook subscriptions (workspace-level; also `listener.webhookSubscriptions()`) |
| `Workspace` | `connectedApps()` | `ConnectedAppsClient` | Connected-application installations |
| `Workspace` | `deliverability()` | `DeliverabilityClient` | Workspace reputation state |
| `Workspace` | `quotas()` | `QuotasClient` | Effective tenant quotas and usage |
| `Workspace` | `mtaRateLimits()` | `MtaRateLimitsClient` | Tenant MTA rate-limit override |
| `Workspace` | `governance()` | `GovernanceClient` | Audit log, inbound routing outcomes, dedicated IP pools, resource search |
| `Workspace` | `mailAnalytics()` | `MailAnalyticsClient` | Mail activity and delivery aggregates |

`Workspace` is a lightweight binding. It holds the slug and a client reference,
so creating one per request is cheap. Use `admin.workspace("a")` and
`admin.workspace("b")` to work across tenants from a single `AdminClient`.

```java
Workspace ws = admin.workspace("my-workspace");
ws.slug();   // "my-workspace"
```

---

## Core concepts

### Hydrated entities

Reads and creations return an **entity**, not a bare record. An entity wraps the
wire record with the client and path needed to act on the resource, so you can
read it and operate on it directly.

```java
Domain d = ws.domains().create("example.com");

d.domainName();          // data accessor (delegated)
d.data();                // raw wire record (DomainData)
d.reload();              // refresh the snapshot
d.replace("dmarc@example.com");
d.listenerGrants();
d.delete();
d.isDeleted();           // local bookkeeping
```

Every entity exposes three things:

- **data** - every field of the underlying record, delegated (`domainName()`,
  `status()`, ...). The raw record is available through `data()`.
- **operations** - `reload()`, mutations (`replace`, `update`, `setActive`,
  `rotateSecret`, ...), and `delete()`.
- **children** - strictly-owned collections and singletons:
  `listener.routingScripts()`, `listener.credentials()`,
  `listener.sendingDomainPolicy()`, `listener.mtaRateLimit()`,
  `set.members()`, `domain.listenerGrants()`.

`Entity<D>` (base class) provides:

| Method | Description |
| --- | --- |
| `D data()` | The raw wire record |
| `boolean isDeleted()` | Local delete state for this instance |
| `boolean delete()` | Delete the resource; idempotent per instance |

Reads are snapshots. `isDeleted()` only reflects deletes made through that
instance, not deletes elsewhere.

### Pagination

List operations return `Paged<T>`, which implements `Iterable<T>` and fetches
pages lazily as you consume the iterator.

```java
for (Domain domain : ws.domains().list()) { /* ... */ }
List<Domain> all = ws.domains().list().toList();
ws.domains().list().stream().map(Domain::domainName).forEach(System.out::println);
```

`Paged<T>`:

| Method | Description |
| --- | --- |
| `Page<T> firstPage()` | The eagerly fetched first page |
| `boolean isEmpty()` | Cheap emptiness check |
| `Iterator<T> iterator()` | Lazy iterator across all pages |
| `Stream<T> stream()` | Lazy stream across all pages |
| `List<T> toList()` | Collect every page |
| `<R> Paged<R> map(Function<T,R> mapper)` | Map each element, keeping paging |

`Page<T>`:

| Method | Description |
| --- | --- |
| `List<T> items()` | Items on this page |
| `String nextPageToken()` / `previousPageToken()` / `lastPageToken()` | Opaque cursors |
| `boolean hasNext()` / `hasPrevious()` | Page availability |
| `Page<T> nextPage()` / `previousPage()` | Re-issue the same request with a cursor |
| `<R> Page<R> map(Function<T,R> mapper)` | Map the items |

Cursors are opaque. Never parse or persist them. Manual paging:

```java
Page<Domain> page = ws.domains().list().firstPage();
while (page != null) {
    for (Domain domain : page.items()) {
        System.out.println(domain.domainName());
    }
    page = page.hasNext() ? page.nextPage() : null;
}
```

`nextPage()` and `previousPage()` preserve the filters from the original call and
throw `IllegalStateException` when no such page exists. A transport failure while
fetching a later page surfaces as `UncheckedIOException` (the iterator cannot
declare checked exceptions).

`ListenersClient.listMtaListeners()` and `listSubmissionListeners()` return a
plain `List<Listener>` instead of a `Paged<T>`.

### Typed filters

Filterable list endpoints expose a fluent query builder with enums for every
closed value set, so you never need the wire parameter names.

```java
Paged<Domain> verified = ws.domains().query()
        .search("example.com")
        .status(DomainStatus.VERIFIED)
        .dkimVerified(true)
        .pageSize(50)
        .list();
```

| Query | Filters |
| --- | --- |
| `ws.domains().query()` | `search`, `status(DomainStatus)`, `spfVerified`, `dkimVerified`, `dmarcVerified`, `sendingEnabled` |
| `ws.listeners().query()` | `search`, `listenerType(ListenerType)`, `streamType(StreamType)`, `rspamdScanningEnabled` |
| `listener.routingScripts().query()` | `pageSize`, `pageToken` |
| `ws.suppressions().query()` | `search`, `reason(SuppressionReason)` |
| `ws.recipientSets().query()` | `search` |
| `set.members().query()` | `search`, `addedFrom`, `addedTo` |
| `ws.inboundRoutes().query()` | `search`, `mtaListenerId`, `domainName`, `verified` |
| `ws.governance().auditQuery()` | `search`, `actorKind(AuditActorKind)`, `actorId`, `action`, `resourceType`, `status(AuditStatus)`, `createdFrom`, `createdTo` |
| `ws.governance().searchQuery()` | `query` (required), `types(TenantSearchResourceType...)` |

Every builder provides `pageSize(int)` and `pageToken(String)` and terminates in
`list()` returning `Paged<T>`. Unset filters are omitted. The raw `QueryParams`
type remains available as an escape hatch.

`search(...)` requires at least 3 characters — the control plane rejects shorter
queries with an opaque `400`. The builder omits a blank value and rejects a
1–2 character value locally with a clear message. `QueryParams.q(...)` enforces
the same rule.

```java
QueryParams.create()
        .put("some_future_filter", "value")
        .pageSize(25)
        .pageToken(token)
        .q("search term");
```

### Errors

Non-success responses are decoded from the RFC 9457 `application/problem+json`
body and thrown as `ApiException`.

```java
import sh.corbie.admin.exception.ConflictException;
import sh.corbie.admin.exception.NotFoundException;
import sh.corbie.admin.exception.ValidationException;

try {
    ws.domains().create("example.com");
} catch (NotFoundException e) {          // 404
    // not found or not visible
} catch (ConflictException e) {          // 409
    // conflicts with current state
} catch (ValidationException e) {        // 422
    e.errors().forEach(err -> System.err.println(err.pointer() + " -> " + err.code()));
}
```

| Exception | Status | Notes |
| --- | --- | --- |
| `BadRequestException` | `400` | Malformed request |
| `AuthenticationException` | `401` | Missing, invalid or expired token |
| `PermissionDeniedException` | `403` | Missing scope or tenant access |
| `NotFoundException` | `404` | Not found or not visible |
| `ConflictException` | `409` | Conflicts with current state |
| `ValidationException` | `422` | Semantic rejection; see `errors()` |
| `RateLimitException` | `429` | Retried per `RateLimitConfig`, then thrown |
| `ServerException` | `5xx` | Control-plane failure |
| `ApiException` | any | Base class for all API errors |

Every exception carries `status()`, `code()` (stable, branch on this), `title()`,
`detail()`, `traceId()`, `errors()`, and `problem()`. The base class
`CorbieException` (runtime) is extended by every admin exception.

### Serialization

- Wire fields are `snake_case`; model records are `lowerCamelCase` and map
  automatically.
- Contract enums (statuses, kinds, scopes, analytics metrics/dimensions, ...) are
  typed enums in `sh.corbie.admin.model`. Each exposes `wire()` and
  `fromWire(String)` for the raw value.
- Unset optional request fields are omitted from the JSON body. Do not send
  `null` for an optional non-nullable field.
- Some request fields are required but nullable (for example
  `ReplaceDomainRequest.dmarcReportAddress`, suppression reasons, and
  `UpdateAutoReplyTemplateRequest.textBody`/`htmlBody`). Passing `null` sends an
  explicit `null` to clear the stored value. `ReplaceDomainRequest` also requires
  `sendingEnabled`: switching sending off requires a `null` DMARC report address,
  and keeping sending on requires sending the current value.
- Create-only secrets are returned once and never on reads:
  `IssuedListenerCredential.secret()`, `IssuedAPIToken.token()`, and
  `IssuedWebhookEndpoint.signingSecret()`. Store them
  immediately.
- Every `*Request` record exposes a fluent builder, and request-taking operations
  also accept a `Consumer<Builder>` configurator. `build()` fails fast on missing
  or invalid required fields.

---

## API reference

Every method throws `java.io.IOException` for transport failures and
`ApiException` for API error responses. Collection methods live on
`ws.<family>()`; per-resource operations live on the **entity** returned by
`get(...)`, `list()` or `create(...)`.

### Workspace

| Method | Endpoint |
| --- | --- |
| `String slug()` | - |
| `Tenant tenant()` | `GET /v1/tenants/{slug}` |

### Members - `ws.members()`

| Method | Endpoint |
| --- | --- |
| `Paged<Member> list()` | `GET /v1/tenants/{slug}/members` |
| `Member replaceRole(String userId, MemberRole role)` | `PUT .../members/{user_id}` |
| `void remove(String userId)` | `DELETE .../members/{user_id}` |
| `Paged<Invite> listInvites()` | `GET .../members/invites` |
| `Invite createInvite(CreateInviteRequest)` / `(Consumer<Builder>)` | `POST .../members/invites` |
| `void revokeInvite(String inviteId)` | `DELETE .../members/invites/{invite_id}` |
| `Member confirmInvite(String inviteId)` | `POST .../members/invites/{invite_id}/confirm` |

`Member` data: `userId()`, `displayName()`, `email()`, `role()`, `joinedAt()`.
`Invite` data: `id()`, `email()`, `role()`, `status()`, `expiresAt()`,
`createdAt()`, `acceptedBy()`. Reads need `members.read`; writes need
`members.write`. Only an owner changes an owner.

```java
for (Member member : ws.members().list()) {
    System.out.println(member.displayName() + " " + member.role());
}

Invite invite = ws.members().createInvite(i -> i
        .email("new@example.com")
        .role(MemberRole.OPERATOR));
ws.members().revokeInvite(invite.id());
```

### API tokens - `ws.apiTokens()`

| Method | Endpoint |
| --- | --- |
| `Paged<APIToken> list()` | `GET /v1/tenants/{slug}/api-tokens` |
| `IssuedAPIToken create(CreateAPITokenRequest)` / `(Consumer<Builder>)` | `POST .../api-tokens` |
| `void revoke(String tokenId)` | `DELETE .../api-tokens/{token_id}` |

`APIToken` data: `id()`, `name()`, `scopes()`, `createdBy()`, `createdAt()`,
`expiresAt()`, `lastUsedAt()`. `IssuedAPIToken` adds the one-time `token()`.
Listing never returns the bearer value; store it when created.

```java
IssuedAPIToken issued = ws.apiTokens().create(t -> t
        .name("CI")
        .scopes(List.of("domains.read")));
System.out.println(issued.token());   // shown once
ws.apiTokens().revoke(issued.apiToken().id());
```

### Domains - `ws.domains()`

| Method | Endpoint |
| --- | --- |
| `Paged<Domain> list()` | `GET /v1/tenants/{slug}/domains` |
| `DomainQuery query()` | builder for the above |
| `Domain get(String domainId)` | `GET /v1/tenants/{slug}/domains/{id}` |
| `Domain create(String domainName)` | `POST /v1/tenants/{slug}/domains` |
| `Domain create(String domainName, String dmarcReportAddress)` | `POST /v1/tenants/{slug}/domains` |

`DomainQuery`: `search(String)`, `status(DomainStatus)`, `spfVerified(boolean)`,
`dkimVerified(boolean)`, `dmarcVerified(boolean)`, `sendingEnabled(boolean)`,
`pageSize(int)`, `pageToken(String)`, `list()`.

`Domain` data: `id()`, `tenantId()`, `domainName()`, `verificationToken()`,
`sendingEnabled()`, `dkimActiveSelector()`, `dkimRotatedAt()`,
`dkimRotationRequestedAt()`, `spfVerified()`, `dkimVerified()`,
`dmarcVerified()`, `dmarcReportAddress()`, `dnsLastCheckedAt()`, `status()`,
`requiredCustomerRecords()`.
Operations: `reload()`, `replace(String dmarcReportAddress)`,
`replace(String dmarcReportAddress, boolean sendingEnabled)`,
`replace(ReplaceDomainRequest)` / `replace(Consumer<ReplaceDomainRequest.Builder>)`,
`rotateDkimKey()` (also on `ws.domains().rotateDkimKey(domainId)`),
`listenerGrants()` (returns `Paged<DomainListenerGrant>`), `delete()`.

`replace` replaces the nullable DMARC report address and whether outbound
sending is enabled. Switching sending off keeps the domain, its inbound route,
and its sending-domain-policy grants while queueing removal of the platform's
sending records and DKIM keys; switching it on again generates new DKIM keys and
publishes the records as creation does. `rotateDkimKey()` starts a rotation
ahead of the scheduled one and is refused unless the domain is verified, has no
rotation in progress, and last rotated at least 7 days ago.

```java
Domain d = ws.domains().create("example.com", "dmarc@example.com");
for (DnsInstructionRecord rec : d.requiredCustomerRecords()) {
    System.out.println(rec);
}
for (DomainListenerGrant grant : d.listenerGrants()) {
    System.out.println(grant.domainStatus());
}

d.replace(null, false);              // switch sending off without deleting
d.replace("dmarc@example.com", true); // switch it back on
d.rotateDkimKey();
```

### Listeners - `ws.listeners()`

| Method | Endpoint |
| --- | --- |
| `Paged<Listener> list()` | `GET /v1/tenants/{slug}/listeners` |
| `ListenerQuery query()` | builder for the above |
| `Listener get(String listenerId)` | `GET /v1/tenants/{slug}/listeners/{id}` |
| `Listener create(Consumer<CreateListenerRequest.Builder>)` | `POST /v1/tenants/{slug}/listeners` |
| `Listener create(CreateListenerRequest)` | `POST /v1/tenants/{slug}/listeners` |
| `List<Listener> listMtaListeners()` | all pages, filtered to MTA |
| `List<Listener> listSubmissionListeners()` | all pages, filtered to submission |

`ListenerQuery`: `search(String)`, `listenerType(ListenerType)`,
`streamType(StreamType)`, `rspamdScanningEnabled(boolean)`, `pageSize(int)`,
`pageToken(String)`, `list()`.

`Listener` data: `id()`, `tenantId()`, `displayName()`, `listenerType()`,
`streamType()`, `rspamdScanningEnabled()`, `activeScriptRevisionId()`,
`scriptBodyAccess()`.
Operations: `reload()`, `rename(String)`,
`update(Consumer<UpdateListenerRequest.Builder>)`,
`update(UpdateListenerRequest)`,
`updateRspamdScanning(boolean)`, `updateRspamdScanning(Consumer<...>)`,
`updateRspamdScanning(UpdateListenerRspamdScanningRequest)`,
`notificationSetting()`, `updateNotifications(boolean)`,
`updateNotifications(Consumer<UpdateListenerNotificationsRequest.Builder>)`,
`updateNotifications(UpdateListenerNotificationsRequest)`, `delete()`.
Children: `routingScripts()`, `credentials()`, `webhookSubscriptions()`,
`sendingDomainPolicy()`, `mtaRateLimit()`.

A new listener has no routing script and uses the listener-type default:
submission listeners deliver through the workspace's leased pool for the
listener's stream type when one is available, otherwise a shared pool; MTA
listeners drop after acceptance. The listener record reports the published
revision in `activeScriptRevisionId()` and whether the script may read the
message body in `scriptBodyAccess()`.

```java
Listener listener = ws.listeners().create(l -> l
        .displayName("Outbound transactional")
        .listenerType(ListenerType.SUBMISSION)
        .streamType(StreamType.TRANSACTIONAL));

listener.rename("Outbound primary");
listener.updateRspamdScanning(true);
listener.updateNotifications(true);
```

### Routing scripts - `listener.routingScripts()`

| Method | Endpoint |
| --- | --- |
| `ListenerScript get()` | `GET .../{listener}/script` |
| `ScriptRevision createRevision(String source)` | `POST .../{listener}/script/revisions` |
| `ScriptRevision createRevision(CreateScriptRevisionRequest)` | `POST .../{listener}/script/revisions` |
| `ScriptRevision getRevision(int revision)` | `GET .../{listener}/script/revisions/{revision}` |
| `Paged<ScriptRevisionSummary> listRevisions()` | `GET .../{listener}/script/revisions` |
| `ScriptRevisionQuery query()` | builder for the above |
| `ScriptSimulationResult simulate(int revision, SimulateScriptRevisionRequest)` | `POST .../revisions/{revision}/simulate` |
| `ListenerScript publish(int revision)` | `POST .../revisions/{revision}/publish` |
| `ListenerScript rollback(int revision)` | `POST .../script/rollback` |
| `ExportedListenerScript export()` | `POST .../script/export` |
| `ListenerScript delete()` | `DELETE .../{listener}/script` |
| `ListenerScript setBodyAccess(boolean enabled)` | `PUT .../script/body-access` |

`ScriptRevisionQuery`: `pageSize(int)`, `pageToken(String)`, `list()`.

`ListenerScript` data: `listenerId()`, `listenerType()`, `bodyAccess()`,
`published()`. Body access enables the `mail.body` methods, which read the
spooled message within per-method caps. Submission listeners cannot enable it,
a script that uses `mail.body` cannot be published or simulated while body
access is off, and body access cannot be turned off while the live script uses
`mail.body`.
`ScriptRevision` data: `id()`, `listenerId()`, `revision()`, `status()`,
`publishable()`, `source()`, `sourceSha256()`, `schemaVersion()`,
`dependencies()`, `diagnostics()`, `createdBy()`, `createdAt()`,
`publishedBy()`, `publishedAt()`.
`ScriptRevisionSummary` is the same metadata without the source.
`ScriptSimulationResult` reports `terminal()`, `defaultApplied()`, `intents()`,
`skipped()`, `log()`, `fault()`, `httpCalls()`, `trace()`, and `durationUs()`.
Each `ScriptHTTPCall` includes the applied `timeoutMs()` along with
`endpoint()`, `status()`, `durationMs()`, `requestBytes()`, `responseBytes()`,
and `error()`.
`SimulationFixture` can synthesize the text/plain body, the HTML body
(`bodyHtml()`, read by `mail.body:links()` and used as a text fallback), and up to
32 attachment metadata entries (`attachments()`, reported by
`mail.body:attachments()`).

Drafts are saved even when they do not compile, so work is never lost. Inspect
`publishable()` and `diagnostics()` before publishing:

```java
ScriptRevision revision = listener.routingScripts().createRevision("""
        function handle(mail, corbie)
          if mail.auth.dmarc.status == "fail" then
            return corbie.reject{ code = 550, enhanced = "5.7.1", text = "DMARC policy" }
          end
          return corbie.deliver:shared()
        end""");

if (!revision.publishable()) {
    for (ScriptDiagnostic diagnostic : revision.diagnostics()) {
        System.out.println(diagnostic.line() + ":" + diagnostic.column()
                + " " + diagnostic.severity() + " " + diagnostic.message());
    }
    return;
}

ScriptSimulationResult result = listener.routingScripts()
        .simulate(revision.revision(), SimulateScriptRevisionRequest.empty());
listener.routingScripts().publish(revision.revision());
```

`delete()` unpublishes the script so the listener runs its listener-type default
again. The published revision becomes superseded and history is kept, so
`rollback(revision)` can restore it.

Webhook endpoints are the destinations a script names in `corbie.http` and the
targets of listener webhook subscriptions. Accepted messages, delivery attempts,
and sampled routing-script faults arrive on the client notification stream in
the `mail` module or as signed deliveries to subscribed webhooks.

### Listener credentials - `listener.credentials()`

| Method | Endpoint |
| --- | --- |
| `Paged<ListenerCredential> list()` | `GET .../{listener}/credentials` |
| `IssuedListenerCredential create()` | `POST .../{listener}/credentials` |

`ListenerCredential` data: `id()`, `tenantId()`, `listenerId()`, `username()`.
`IssuedListenerCredential` additionally carries the one-time `secret()`.
`ListenerCredential` operations: `delete()`. There is no single-credential read.
A submission listener's credential authenticates SMTP submission; an MTA
listener's credential authenticates the client notification channel.

```java
IssuedListenerCredential credential = listener.credentials().create();
System.out.println(credential.username() + " " + credential.secret());   // store the secret now

for (ListenerCredential c : listener.credentials().list()) {
    c.delete();
}
```

### Sending-domain policy - `listener.sendingDomainPolicy()`

| Method | Endpoint |
| --- | --- |
| `SendingDomainPolicy get()` | `GET .../{listener}/sending-domain-policy` |
| `SendingDomainPolicy update(List<SendingDomainPolicyGrantRequest>)` | `PUT .../{listener}/sending-domain-policy` |
| `SendingDomainPolicy update(Consumer<ReplaceSendingDomainPolicyRequest.Builder>)` | `PUT .../{listener}/sending-domain-policy` |
| `SendingDomainPolicy update(ReplaceSendingDomainPolicyRequest)` | `PUT .../{listener}/sending-domain-policy` |

A grant covers exactly its domain; pending or suspended domains can be granted,
and runtime sending requires sending to be enabled and the domain verified.

### Listener MTA rate limit - `listener.mtaRateLimit()`

| Method | Endpoint |
| --- | --- |
| `MTARateLimitOverride get()` | `GET .../{listener}/mta-rate-limit-override` |
| `MTARateLimitOverride put(MTARateLimitPolicy)` | `PUT .../{listener}/mta-rate-limit-override` |
| `void delete()` | `DELETE .../{listener}/mta-rate-limit-override` |

`listener.mtaRateLimit()` is only valid for MTA listeners; calling it on a submission
listener throws `IllegalStateException` locally instead of a `422`.

### Suppressions - `ws.suppressions()`

| Method | Endpoint |
| --- | --- |
| `Paged<TenantSuppression> list()` | `GET /v1/tenants/{slug}/suppressions` |
| `SuppressionQuery query()` | builder for the above |
| `TenantSuppression get(String emailAddress)` | `GET .../suppressions/{email}` |
| `TenantSuppression create(Consumer<CreateTenantSuppressionRequest.Builder>)` | `POST /v1/tenants/{slug}/suppressions` |
| `TenantSuppression create(CreateTenantSuppressionRequest)` | `POST /v1/tenants/{slug}/suppressions` |

`SuppressionQuery`: `search(String)`, `reason(SuppressionReason)`,
`pageSize(int)`, `pageToken(String)`, `list()`.

`TenantSuppression` data: `tenantId()`, `emailAddress()`,
`canonicalEmailAddress()`, `reason()`, `systemManaged()`, `source()`,
`feedbackCount()`, `addedAt()`, `lastFeedbackAt()`, `updatedAt()`.
System-managed suppressions cannot be modified or deleted through the tenant API.
Operations: `reload()`, `update(SuppressionReason)`,
`update(Consumer<UpdateTenantSuppressionRequest.Builder>)`,
`update(UpdateTenantSuppressionRequest)`, `delete()`.

```java
ws.suppressions().create(s -> s
        .emailAddress("bounce@example.com")
        .reason(SuppressionReason.BOUNCE));
```

### Recipient sets - `ws.recipientSets()`

| Method | Endpoint |
| --- | --- |
| `Paged<RecipientSet> list()` | `GET /v1/tenants/{slug}/recipient-sets` |
| `RecipientSetQuery query()` | builder for the above |
| `RecipientSet create(Consumer<CreateRecipientSetRequest.Builder>)` | `POST /v1/tenants/{slug}/recipient-sets` |
| `RecipientSet create(CreateRecipientSetRequest)` | `POST /v1/tenants/{slug}/recipient-sets` |
| `RecipientSet getByRef(String setRef)` | `GET .../recipient-sets/{set_ref}` |

`RecipientSetQuery`: `search(String)`, `pageSize(int)`, `pageToken(String)`,
`list()`.

`RecipientSet` data: `id()`, `tenantId()`, `setRef()`, `displayName()`,
`description()`, `createdAt()`, `updatedAt()`.
Operations: `reload()`, `update(Consumer<UpdateRecipientSetRequest.Builder>)`,
`update(UpdateRecipientSetRequest)`, `delete()`, `members()`.

#### Recipient set members - `set.members()`

| Method | Endpoint |
| --- | --- |
| `Paged<RecipientSetMember> list()` | `GET .../recipient-sets/{set_ref}/members` |
| `RecipientSetMemberQuery query()` | builder for the above |
| `RecipientSetMember add(String emailAddress)` | `POST .../members` |
| `RecipientSetMember add(Consumer<RecipientSetMemberRequest.Builder>)` | `POST .../members` |
| `RecipientSetMember add(RecipientSetMemberRequest)` | `POST .../members` |
| `void delete(String emailAddress)` | `DELETE .../members/{email}` |
| `RecipientSetBatchResult batchAdd(List<String>)` | `POST .../members/batch` |
| `RecipientSetBatchResult batchAdd(Consumer<RecipientSetMembersBatchRequest.Builder>)` | `POST .../members/batch` |
| `RecipientSetBatchResult batchAdd(RecipientSetMembersBatchRequest)` | `POST .../members/batch` |
| `RecipientSetBatchResult batchDelete(List<String>)` | `POST .../members/batch-delete` |
| `RecipientSetBatchResult batchDelete(Consumer<RecipientSetMembersBatchRequest.Builder>)` | `POST .../members/batch-delete` |
| `RecipientSetBatchResult batchDelete(RecipientSetMembersBatchRequest)` | `POST .../members/batch-delete` |

`RecipientSetMemberQuery`: `search(String)`, `addedFrom(String)`,
`addedTo(String)`, `pageSize(int)`, `pageToken(String)`, `list()`.
`RecipientSetMember` data: `emailAddress()`, `addedAt()`; operation `delete()`.

```java
RecipientSet set = ws.recipientSets().create(s -> s.displayName("VIP customers"));
set.members().add("vip@example.com");
set.members().batchAdd(List.of("a@example.com", "b@example.com"));

for (RecipientSetMember member : set.members().list()) {
    System.out.println(member.emailAddress() + " " + member.addedAt());
}
```

### Auto-reply templates - `ws.autoReplyTemplates()`

| Method | Endpoint |
| --- | --- |
| `Paged<AutoReplyTemplate> list()` | `GET /v1/tenants/{slug}/auto-reply-templates` |
| `AutoReplyTemplate create(Consumer<CreateAutoReplyTemplateRequest.Builder>)` | `POST .../auto-reply-templates` |
| `AutoReplyTemplate create(CreateAutoReplyTemplateRequest)` | `POST .../auto-reply-templates` |
| `AutoReplyTemplate get(String templateId)` | `GET .../auto-reply-templates/{id}` |
| `AutoReplyTemplate getByRef(String templateRef)` | `GET .../auto-reply-templates/ref/{template_ref}` |
| `AutoReplyTemplateContent getContent(String templateId)` | `GET .../auto-reply-templates/{template_id}/content` |

`AutoReplyTemplate` data: `id()`, `tenantId()`, `templateRef()`, `displayName()`,
`fromAddress()`, `isActive()`, `content()`, `senderReadiness()`.
Operations: `reload()`, `update(Consumer<UpdateAutoReplyTemplateRequest.Builder>)`,
`update(UpdateAutoReplyTemplateRequest)`, `setActive(boolean)`,
`setActive(Consumer<SetAutoReplyTemplateActiveRequest.Builder>)`,
`setActive(SetAutoReplyTemplateActiveRequest)`, `delete()`.

```java
AutoReplyTemplate tpl = ws.autoReplyTemplates().create(t -> t
        .displayName("Out of office")
        .fromAddress("noreply@example.com")
        .textBody("We will get back to you shortly."));
tpl.setActive(true);
```

### SMTP forward destinations - `ws.smtpForwardDestinations()`

| Method | Endpoint |
| --- | --- |
| `Paged<SmtpForwardDestination> list()` | `GET /v1/tenants/{slug}/smtp-forward-destinations` |
| `SmtpForwardDestination create(Consumer<CreateSmtpForwardDestinationRequest.Builder>)` | `POST .../smtp-forward-destinations` |
| `SmtpForwardDestination create(CreateSmtpForwardDestinationRequest)` | `POST .../smtp-forward-destinations` |
| `SmtpForwardDestinationConfirmation confirm(String token)` | `POST /v1/smtp-forward-destination-verifications/confirm` (public) |
| `SmtpForwardDestinationConfirmation confirm(Consumer<ConfirmSmtpForwardDestinationRequest.Builder>)` | public confirm |
| `SmtpForwardDestinationConfirmation confirm(ConfirmSmtpForwardDestinationRequest)` | public confirm |
| `SmtpForwardDestination get(String destinationId)` | `GET .../{id}` |
| `SmtpForwardDestination getByRef(String destinationRef)` | `GET .../ref/{destination_ref}` |

`SmtpForwardDestination` data: `id()`, `tenantId()`, `destinationRef()`,
`displayName()`, `emailAddress()`, `verificationStatus()`, `verificationMethod()`,
`deliveryStatus()`, `verifiedAt()`, `deliveryRequestedAt()`,
`verificationEmailSentAt()`, `createdAt()`, `updatedAt()`.
Operations: `reload()`, `sendVerification()`, `delete()`.

### Inbound routes - `ws.inboundRoutes()`

| Method | Endpoint |
| --- | --- |
| `Paged<InboundRoute> list()` | `GET /v1/tenants/{slug}/inbound-routes` |
| `InboundRouteQuery query()` | builder for the above |
| `InboundRoute create(Consumer<CreateInboundRouteRequest.Builder>)` | `POST .../inbound-routes` |
| `InboundRoute create(CreateInboundRouteRequest)` | `POST .../inbound-routes` |
| `InboundRoute get(String routeId)` | `GET .../inbound-routes/{id}` |

`InboundRouteQuery`: `search(String)`, `mtaListenerId(String)`,
`domainName(String)`, `verified(boolean)`, `pageSize(int)`, `pageToken(String)`,
`list()`.

`InboundRoute` data: `id()`, `tenantId()`, `mtaListenerId()`, `domainName()`,
`isVerified()`, `verificationStatus()`, `txtVerified()`, `mxVerified()`,
`dnsLastCheckedAt()`, `verificationToken()`, `requiredCustomerRecords()`.
Operations: `reload()`, `update(String mtaListenerId, String domainName)`,
`update(Consumer<UpdateInboundRouteRequest.Builder>)`,
`update(UpdateInboundRouteRequest)`, `delete()`.

### SMTP relays - `ws.smtpRelays()`

| Method | Endpoint |
| --- | --- |
| `Paged<SmtpRelay> list()` | `GET /v1/tenants/{slug}/smtp-relays` |
| `SmtpRelay create(Consumer<CreateSmtpRelayRequest.Builder>)` | `POST .../smtp-relays` |
| `SmtpRelay create(CreateSmtpRelayRequest)` | `POST .../smtp-relays` |
| `SmtpRelay get(String relayId)` | `GET .../smtp-relays/{id}` |
| `SmtpRelay getByRef(String relayRef)` | `GET .../smtp-relays/ref/{relay_ref}` |

`SmtpRelay` data: `id()`, `tenantId()`, `relayRef()`, `displayName()`,
`isActive()`, `credentialsPresent()`, and on reads, when readable, `host()`,
`port()`, `username()`, and `password()` (`MaskedCredential`).
Operations: `reload()`, `update(Consumer<UpdateSmtpRelayRequest.Builder>)`,
`update(UpdateSmtpRelayRequest)`, `setActive(boolean)`,
`setActive(Consumer<SetIntegrationActiveRequest.Builder>)`,
`setActive(SetIntegrationActiveRequest)`, `delete()`.

### Storage integrations - `ws.storageIntegrations()`

| Method | Endpoint |
| --- | --- |
| `Paged<StorageIntegration> list()` | `GET /v1/tenants/{slug}/storage-integrations` |
| `StorageIntegration create(Consumer<CreateStorageIntegrationRequest.Builder>)` | `POST .../storage-integrations` |
| `StorageIntegration create(CreateStorageIntegrationRequest)` | `POST .../storage-integrations` |
| `StorageIntegration get(String integrationId)` | `GET .../{id}` |
| `StorageIntegration getByRef(String storageRef)` | `GET .../ref/{storage_ref}` |

`StorageIntegration` data: `id()`, `tenantId()`, `storageRef()`, `displayName()`,
`isActive()`, `credentialsPresent()`, and on reads, when readable, `bucketName()`,
`region()`, `endpointUrl()`, `forcePathStyle()`, `accessKey()`, and `secretKey()`
(`MaskedCredential`).
Operations: `reload()`,
`update(Consumer<UpdateStorageIntegrationRequest.Builder>)`,
`update(UpdateStorageIntegrationRequest)`, `setActive(boolean)`,
`setActive(Consumer<SetIntegrationActiveRequest.Builder>)`,
`setActive(SetIntegrationActiveRequest)`, `delete()`.

### Webhook endpoints - `ws.webhookEndpoints()`

| Method | Endpoint |
| --- | --- |
| `Paged<WebhookEndpoint> list()` | `GET /v1/tenants/{slug}/webhook-endpoints` |
| `IssuedWebhookEndpoint create(Consumer<CreateWebhookEndpointRequest.Builder>)` | `POST .../webhook-endpoints` |
| `IssuedWebhookEndpoint create(CreateWebhookEndpointRequest)` | `POST .../webhook-endpoints` |
| `WebhookEndpoint get(String endpointId)` | `GET .../webhook-endpoints/{id}` |
| `WebhookEndpoint getByRef(String webhookRef)` | `GET .../webhook-endpoints/ref/{webhook_ref}` |

`WebhookEndpoint` data: `id()`, `tenantId()`, `webhookRef()`, `displayName()`,
`targetUrl()`, `signingKid()`, `hasSigningSecret()`, `credentialHeader()`,
`isActive()`, `createdAt()`, `updatedAt()`.
Operations: `reload()`, `update(Consumer<UpdateWebhookEndpointRequest.Builder>)`,
`update(UpdateWebhookEndpointRequest)`, `setActive(boolean)`,
`setActive(Consumer<SetIntegrationActiveRequest.Builder>)`,
`setActive(SetIntegrationActiveRequest)`, `rotateSecret()`,
`setCredential(SetWebhookEndpointCredentialRequest)`, `deleteCredential()`,
`delete()`.
`IssuedWebhookEndpoint` carries the one-time `signingSecret()`.

Webhook endpoints are the destinations a routing script calls with
`corbie.http`. Accepted messages, delivery attempts, and sampled script faults
arrive on the client notification stream in the `mail` module.

`setCredential(...)` stores a write-only credential and header name for a
third-party API that authenticates with a key instead of verifying Corbie's
signature. While a credential is set, `corbie.http` calls carry that header and
no `X-Corbie-*` signature headers. `credentialHeader()` reports the configured
header, never the value. `deleteCredential()` makes calls signed again.

```java
IssuedWebhookEndpoint endpoint = ws.webhookEndpoints().create(w -> w
        .displayName("Risk checks")
        .targetUrl("https://example.com/corbie/risk-check"));
System.out.println(endpoint.signingSecret());   // store now; verify calls with sh.corbie.mail.webhook

// For a third-party API that uses its own key instead of Corbie signatures:
endpoint.setCredential(SetWebhookEndpointCredentialRequest.of("X-API-Key", "sk-123"));
```

### Webhook subscriptions - `listener.webhookSubscriptions()`

| Method | Endpoint |
| --- | --- |
| `Paged<WebhookSubscription> list()` | `GET .../{listener}/webhook-subscriptions` |
| `WebhookSubscription create(Consumer<CreateWebhookSubscriptionRequest.Builder>)` | `POST .../{listener}/webhook-subscriptions` |
| `WebhookSubscription create(CreateWebhookSubscriptionRequest)` | `POST .../{listener}/webhook-subscriptions` |
| `WebhookSubscription get(String subscriptionId)` | `GET .../webhook-subscriptions/{subscription_id}` |
| `WebhookSubscription replace(String subscriptionId, ReplaceWebhookSubscriptionRequest)` | `PUT .../webhook-subscriptions/{subscription_id}` |
| `void delete(String subscriptionId)` | `DELETE .../webhook-subscriptions/{subscription_id}` |

`ws.webhookSubscriptions()` is the workspace-level form; pass the listener ID to
each method. A listener can have several subscriptions, each to a different
active endpoint in the same workspace; an endpoint with a subscription cannot
be deactivated or deleted.

`WebhookSubscription` data: `id()`, `tenantId()`, `listenerId()`,
`webhookEndpointId()`, `eventTypes()`, `createdAt()`. Operations: `reload()`,
`replace(...)`, `delete()`. `eventTypes()` is a list of `WebhookEventType`:
`ACCEPTED`, `ATTEMPT`, `FAULT`, or exactly `ALL` (`["*"]`) for every event type,
including types added later. Receivers must ignore event types they do not
recognize. Deliveries are signed with the endpoint's signing secret and verified
with the `mail` module's `WebhookVerifier.verifyEvent(...)`.

```java
WebhookSubscription subscription = listener.webhookSubscriptions()
        .create(CreateWebhookSubscriptionRequest.builder()
                .webhookEndpointId(endpointId)
                .eventTypes(WebhookEventType.ACCEPTED, WebhookEventType.FAULT)
                .build());
subscription.replace(ReplaceWebhookSubscriptionRequest.builder()
        .eventTypes(WebhookEventType.ALL)
        .build());
```

### Connected applications - `ws.connectedApps()`

| Method | Endpoint |
| --- | --- |
| `List<ConnectedAppInstallation> list()` | `GET /v1/tenants/{slug}/connected-apps` |
| `void revoke(String installationId)` | `DELETE .../connected-apps/{installation_id}` |

`ConnectedAppInstallation` data: `id()`, `appName()`, `clientId()`,
`scopes()`, `status()`, `approvedAt()`, `revokedAt()`, `lastUsedAt()`.
Listing needs `connected_apps.read`; revoking needs `connected_apps.write`. The
endpoint is not paginated. Revoked installations stay in the list as history;
`status()` is `ConnectedAppInstallationStatus.ACTIVE` or `REVOKED` and tells
them apart from the active one. Revoking ends access immediately and retains
the grant as history; revoking an already revoked installation fails with a
conflict (`connected_app_already_revoked`).

```java
for (ConnectedAppInstallation installation : ws.connectedApps().list()) {
    System.out.println(installation.appName() + " " + installation.scopes());
}
ws.connectedApps().revoke("installation-id");
```

### Deliverability - `ws.deliverability()`

| Method | Endpoint |
| --- | --- |
| `TenantReputation reputation()` | `GET /v1/tenants/{slug}/reputation` |

`TenantReputation` data: `tenantId()`, `score()`,
`consecutiveNegativeCount()`, `successfulDeliveryCount()`,
`successesSinceNegative()`, `negativeFeedbackCount()`, `lastPositiveAt()`,
`lastNegativeAt()`, `updatedAt()`. A workspace without recorded history scores
`100`. Reading needs `tenant.read`.

```java
TenantReputation reputation = ws.deliverability().reputation();
System.out.println(reputation.score());
```

### Quotas - `ws.quotas()`

| Method | Endpoint |
| --- | --- |
| `TenantQuota get()` | `GET /v1/tenants/{slug}/quotas` |

`EffectiveTenantQuotas` includes `maxWebhookSubscriptionsPerListener()`.
`TenantQuotaUsage` includes the scalar usage counters plus optional
per-listener high-watermarks (`listenerCredentialsPerListener()`,
`scriptRevisionsPerListener()`, `webhookSubscriptionsPerListener()`) and
`recipientSetMembersPerSet()`.

### MTA rate limits - `ws.mtaRateLimits()`

| Method | Endpoint |
| --- | --- |
| `MTARateLimitOverride get()` | `GET /v1/tenants/{slug}/mta-rate-limit-override` |
| `MTARateLimitOverride put(MTARateLimitPolicy)` | `PUT .../mta-rate-limit-override` |
| `void delete()` | `DELETE .../mta-rate-limit-override` |

Listener-level overrides live on `listener.mtaRateLimit()`.

### Governance - `ws.governance()`

| Method | Endpoint |
| --- | --- |
| `Paged<AuditLog> listAuditLog()` | `GET /v1/tenants/{slug}/audit-log` |
| `AuditLogQuery auditQuery()` | builder for the above |
| `Paged<InboundRoutingOutcome> listInboundRoutingOutcomes()` | `GET .../inbound-routing-outcomes` |
| `InboundRoutingOutcomeQuery inboundRoutingOutcomeQuery()` | builder for the above |
| `Paged<TenantDedicatedIPPool> listDedicatedIPPools()` | `GET .../dedicated-ip-pools` |
| `Paged<TenantDedicatedIPPool> listDedicatedIPPools(QueryParams)` | `GET .../dedicated-ip-pools` |
| `Paged<TenantResourceSearchResult> search(String query)` | `GET .../search` |
| `ResourceSearchQuery searchQuery()` | builder for the above |

`AuditLogQuery`: `search(String)`, `actorKind(AuditActorKind)`, `actorId(String)`,
`action(String)`, `resourceType(String)`, `status(AuditStatus)`,
`createdFrom(String)`, `createdTo(String)`, `pageSize(int)`, `pageToken(String)`,
`list()`.

`InboundRoutingOutcomeQuery`: `listenerId(String)`, `pageSize(int)`,
`pageToken(String)`, `list()`.

`ResourceSearchQuery`: `query(String)` (required by the control plane),
`types(TenantSearchResourceType...)`, `pageSize(int)`, `pageToken(String)`,
`list()`.

```java
for (AuditLog entry : ws.governance().auditQuery()
        .actorKind(AuditActorKind.HUMAN)
        .status(AuditStatus.SUCCESS)
        .pageSize(100)
        .list()) {
    System.out.println(entry);
}

for (TenantResourceSearchResult hit : ws.governance().searchQuery()
        .query("example.com")
        .types(TenantSearchResourceType.DOMAIN, TenantSearchResourceType.LISTENER)
        .list()) {
    System.out.println(hit);
}
```

### Mail analytics - `ws.mailAnalytics()`

All operations are `GET /v1/tenants/{slug}/mail-analytics/{operation}` with a
required `start_at`/`end_at` interval. Metric and dimension arguments are the
`MailAnalyticsMetric` / `MailAnalyticsDimension` enums.

Intervals are validated locally before the request: both timestamps must use UTC
(zero offset), `start_at < end_at`, span at most 31 days, and align to UTC hour
boundaries for intervals up to 72 hours or day boundaries for longer ones.
Lifecycle operations additionally require `observation_end_at` in UTC, not before
`end_at`, with a cohort of at most 7 days and an observation horizon of at most 8
days. `limit` must be 1-20. Violations throw `IllegalArgumentException`.

| Method | Operation |
| --- | --- |
| `MailAnalyticsOverview getMailAnalyticsOverview(String startAt, String endAt)` | `overview` |
| `MailAnalyticsOverview getMailAnalyticsOverview(QueryParams params)` | `overview` |
| `MailAnalyticsLifecycle getMailAnalyticsLifecycle(String startAt, String endAt, String observationEndAt)` | `lifecycle` |
| `MailAnalyticsLifecycle getMailAnalyticsLifecycle(QueryParams params)` | `lifecycle` |
| `MailAnalyticsBreakdown getMailAnalyticsBreakdown(String startAt, String endAt, MailAnalyticsMetric, MailAnalyticsDimension)` | `breakdown` |
| `MailAnalyticsBreakdown getMailAnalyticsBreakdown(String startAt, String endAt, MailAnalyticsMetric, MailAnalyticsDimension, Integer limit)` | `breakdown` |
| `MailAnalyticsComparison getMailAnalyticsComparison(String startAt, String endAt)` | `comparison` |
| `MailAnalyticsComparison getMailAnalyticsComparison(QueryParams params)` | `comparison` |
| `MailAnalyticsActivityHeatmap getMailAnalyticsActivityHeatmap(String startAt, String endAt)` | `activity-heatmap` |
| `MailAnalyticsActivityHeatmap getMailAnalyticsActivityHeatmap(QueryParams params)` | `activity-heatmap` |
| `MailAnalyticsSeries getMailAnalyticsSeries(String startAt, String endAt, MailAnalyticsMetric, MailAnalyticsDimension)` | `series` |
| `MailAnalyticsSeries getMailAnalyticsSeries(String startAt, String endAt, MailAnalyticsMetric, MailAnalyticsDimension, Integer limit)` | `series` |
| `MailAnalyticsDomainLifecycle getMailAnalyticsDomainLifecycle(String startAt, String endAt, String observationEndAt)` | `domain-lifecycle` |
| `MailAnalyticsDomainLifecycle getMailAnalyticsDomainLifecycle(String startAt, String endAt, String observationEndAt, String recipientDomain, Integer limit)` | `domain-lifecycle` |
| `MailAnalyticsDomainLifecycle getMailAnalyticsDomainLifecycle(QueryParams params)` | `domain-lifecycle` |
| `MailAnalyticsTaskSizeStatistics getMailAnalyticsTaskSizeStatistics(String startAt, String endAt)` | `task-size-statistics` |
| `MailAnalyticsTaskSizeStatistics getMailAnalyticsTaskSizeStatistics(QueryParams params)` | `task-size-statistics` |
| `MailAnalyticsListenerOverview getMailAnalyticsListenerOverview(String startAt, String endAt, String listenerId)` | `listener-overview` |
| `MailAnalyticsListenerOverview getMailAnalyticsListenerOverview(QueryParams params)` | `listener-overview` |

```java
MailAnalyticsSeries series = ws.mailAnalytics().getMailAnalyticsSeries(
        "2026-09-01T00:00:00Z",
        "2026-09-02T00:00:00Z",
        MailAnalyticsMetric.DATA_BYTES,
        MailAnalyticsDimension.STREAM);
```

---

## Low-level request API

For endpoints not yet wrapped by a typed client, `AdminClient` exposes the raw
request methods. Paths are client-relative and get the API version prefix
automatically.

| Method | Description |
| --- | --- |
| `Response get(String path)` | GET |
| `Response get(String path, Map<String,String> query)` | GET with query |
| `Response post(String path, Object body)` | POST |
| `Response post(String path, Map<String,String> query, Object body)` | POST with query |
| `Response put(String path, Object body)` | PUT |
| `Response delete(String path)` | DELETE |
| `<T> Paged<T> paged(String path, Map<String,String> query, Class<T> elementType)` | Lazily paginated GET |
| `Response request(String method, String path, Map<String,String> query, Object body)` | Full control |

`Response`:

| Method | Description |
| --- | --- |
| `int status()` | HTTP status |
| `HttpHeaders headers()` | All response headers |
| `Optional<String> header(String name)` | First header value |
| `JsonNode body()` | Decoded JSON body, or `null` |
| `<T> T as(Class<T> type)` | Decode body to a single object |
| `<T> List<T> listOf(Class<T> elementType)` | Decode body to a list |
| `<T> Page<T> pageOf(Class<T> elementType)` | Decode body to a page |

```java
Response response = admin.get("/tenants/my-workspace/domains");
JsonNode body = response.body();
```

---

## Models

Typed request and response models live in `sh.corbie.admin.model`. Notable
records include:

- Tenancy: `Tenant`, `TenantStatus`, `TenantHeld`, `TenantQuota`,
  `TenantQuotaUsage`, `ListenerScopedQuotaUsage`, `RecipientSetScopedQuotaUsage`,
  `EffectiveTenantQuotas`, `TenantDedicatedIPPool`.
- Members and tokens: `Member`, `MemberRole`, `Invite`, `InviteStatus`,
  `CreateInviteRequest`, `ReplaceMemberRequest`, `APIToken`, `IssuedAPIToken`,
  `CreateAPITokenRequest`.
- Deliverability: `TenantReputation`.
- Domains: `Domain`, `DomainData`, `DomainStatus`, `DomainListenerGrant`,
  `DnsInstructionRecord`, `DnsRecordType`, `CreateDomainRequest`,
  `ReplaceDomainRequest`.
- Listeners: `Listener`, `ListenerData`, `ListenerType`, `StreamType`,
  `CreateListenerRequest`, `UpdateListenerRequest`,
  `UpdateListenerRspamdScanningRequest`, `ListenerNotificationSetting`,
  `UpdateListenerNotificationsRequest`.
- Routing scripts: `ListenerScript`, `ScriptRevision`, `ScriptRevisionSummary`,
  `ScriptRevisionStatus`, `ScriptDependencies`, `ScriptDiagnostic`,
  `ScriptDiagnosticSeverity`, `ScriptFault`, `ScriptFaultReason`, `ScriptIntent`,
  `ScriptIntentKind`, `ScriptSkippedIntent`, `ScriptHTTPCall`,
  `ScriptSimulationResult`, `ScriptTraceEntry`, `CreateScriptRevisionRequest`,
  `RollbackListenerScriptRequest`, `UpdateListenerScriptBodyAccessRequest`,
  `ExportedListenerScript`, `SimulationFixture`, `SimulationHeader`,
  `SimulationAttachment`, `SimulationHTTPStub`, `SimulateScriptRevisionRequest`.
- Connected applications: `ConnectedAppInstallation`,
  `ConnectedAppInstallationStatus`.
- Listener credentials: `ListenerCredential`, `ListenerCredentialData`,
  `IssuedListenerCredential`.
- Sending-domain policy: `SendingDomainPolicy`, `SendingDomainPolicyGrant`,
  `SendingDomainPolicyGrantRequest`, `ReplaceSendingDomainPolicyRequest`.
- Suppressions: `TenantSuppression`, `TenantSuppressionData`,
  `SuppressionReason`, `CreateTenantSuppressionRequest`,
  `UpdateTenantSuppressionRequest`.
- Recipient sets: `RecipientSet`, `RecipientSetData`, `RecipientSetMember`,
  `RecipientSetMemberData`, `RecipientSetMemberRequest`,
  `RecipientSetMembersBatchRequest`, `RecipientSetBatchResult`,
  `CreateRecipientSetRequest`, `UpdateRecipientSetRequest`.
- Auto-reply: `AutoReplyTemplate`, `AutoReplyTemplateData`,
  `AutoReplyTemplateContent`, `AutoReplyTemplateContentSummary`,
  `AutoReplyTemplateHeader`,
  `AutoReplySenderReadiness`, `CreateAutoReplyTemplateRequest`,
  `UpdateAutoReplyTemplateRequest`, `SetAutoReplyTemplateActiveRequest`,
  `MaskedTemplateField`.
- SMTP forwarding: `SmtpForwardDestination`, `SmtpForwardDestinationData`,
  `SmtpForwardDestinationConfirmation`,
  `SmtpForwardDestinationVerificationMethod`,
  `SmtpForwardDestinationVerificationStatus`,
  `SmtpForwardVerificationDeliveryStatus`,
  `CreateSmtpForwardDestinationRequest`,
  `ConfirmSmtpForwardDestinationRequest`.
- Inbound routes: `InboundRoute`, `InboundRouteData`,
  `InboundRouteVerificationStatus`, `CreateInboundRouteRequest`,
  `UpdateInboundRouteRequest`.
- Relays and storage: `SmtpRelay`, `SmtpRelayData`, `CreateSmtpRelayRequest`,
  `UpdateSmtpRelayRequest`; `StorageIntegration`, `StorageIntegrationData`,
  `CreateStorageIntegrationRequest`, `UpdateStorageIntegrationRequest`,
  `SetIntegrationActiveRequest`.
- Webhooks: `WebhookEndpoint`, `WebhookEndpointData`, `IssuedWebhookEndpoint`,
  `CreateWebhookEndpointRequest`, `UpdateWebhookEndpointRequest`,
  `SetWebhookEndpointCredentialRequest`; `WebhookSubscription`,
  `WebhookSubscriptionData`, `WebhookEventType`,
  `CreateWebhookSubscriptionRequest`, `ReplaceWebhookSubscriptionRequest`.
- Masked credentials: `MaskedCredential` (returned for stored relay passwords
  and storage secret keys).
- MTA rate limits: `MTARateLimitPolicy`, `MTARateLimitOverride`,
  `MtaRateLimitScope`, `MtaRateLimitSource`.
- Governance: `AuditLog`, `AuditActorKind`, `AuditStatus`,
  `InboundRoutingOutcome`, `InboundRoutingOutcomeDisposition`,
  `InboundRoutingOutcomeTerminalAction`, `TenantResourceSearchResult`,
  `TenantSearchResourceType`.
- Mail analytics: the `MailAnalytics*` family, including metrics, dimensions,
  buckets, breakdowns, series, lifecycle, listener overviews, latency and
  task-size statistics.
- Shared: `Problem`, `ProblemError`, `RequestSupport`.

Timestamps are ISO-8601 strings. Contract enums expose `wire()` and
`fromWire(String)`.

---

## Building and testing

```sh
./gradlew :admin:test      # unit tests
./gradlew :admin:build     # compile, test and package
./gradlew build            # all modules
```

## License

See the repository root for license information. Contributions are welcome: see
[`CONTRIBUTING.md`](../CONTRIBUTING.md).
