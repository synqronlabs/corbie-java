# Corbie Mail SDK (Java)

The `mail` module is the Java client for the Corbie email service. It sends mail
over SMTP or HTTPS, builds RFC 5322 / MIME messages (text, HTML, attachments),
parses raw messages, verifies signed routing-script endpoint calls and
notification webhook deliveries, consumes client notification events over NATS,
and submits recipient feedback.

- Group / artifact: `sh.corbie` / `mail-jdk8`
- Current version: `5.0.0-jdk8`
- JavaDoc: https://synqronlabs.github.io/corbie-java/mail/
- Requirements: **Java 8+** (Gradle compiles, tests, and documents on a JDK 8 toolchain).
- Runtime dependencies: `com.fasterxml.jackson.core:jackson-databind` (endpoint,
  feedback, and notification JSON), `com.squareup.okhttp3:okhttp` (feedback,
  raw-message downloads, and HTTPS submission), and `io.nats:jnats` (the client
  notification consumer); SMTP and MIME are pure JDK

What it covers:

- **SMTP submission** — STARTTLS / implicit TLS, AUTH (PLAIN, LOGIN, OAuth 2.0
  `XOAUTH2`), proxy support, the SMTP extension parameters (SIZE,
  8BITMIME/BINARYMIME, SMTPUTF8, REQUIRETLS, DELIVERBY, DSN, AUTH), automatic
  CHUNKING/`BDAT` and PIPELINING, per-send deadlines/cancellation, streaming of
  raw messages, and a thread-safe connection pool (`SmtpPool`) that health-checks,
  evicts, and drains connections.
- **HTTPS submission** — `HttpMailClient` (also named `HttpSubmissionClient`) for
  environments that cannot speak SMTP, posting raw RFC 822 messages to
  `POST /v1/messages` with HTTP Basic authentication and an envelope query.
- **Message building** — a fluent builder producing `multipart/alternative` and
  `multipart/mixed`, transfer encodings, and RFC 2047 header encoding.
- **MIME parsing** — a part tree plus a convenience `ParsedEmail` view.
- **Signed endpoint calls** — HMAC verification for routing-script `corbie.http`
  calls and listener notification webhook deliveries. The script or subscription
  decides the body, so you verify and then decode your schema or notification
  event.
- **Client notifications** — a NATS JetStream consumer for the per-listener
  accepted-message, delivery-attempt, and fault events, with automatic acknowledgement
  and exponential-backoff redelivery.
- **Feedback** — spam/ham learning and one-click unsubscribe.

---

## Installation

### From source

```sh
./gradlew :mail:build               # compile, test and package the module
./gradlew :mail:publishToMavenLocal
```

### Gradle (Maven Central)

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("sh.corbie:mail-jdk8:5.0.0-jdk8")
}
```

### Maven (Maven Central)

```xml
<dependency>
    <groupId>sh.corbie</groupId>
    <artifactId>mail-jdk8</artifactId>
    <version>5.0.0-jdk8</version>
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
    implementation("com.github.synqronlabs.corbie-java:mail:5.0.0-jdk8")
    // Latest main build:  ...:mail:main-SNAPSHOT
    // Or pin a commit:    ...:mail:<commit-sha>
}
```

---

## Quick start

Send a message:

```java
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.SendResult;
import sh.corbie.mail.mime.MimeType;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

public class MailExample {
    public static void main(String[] args) throws Exception {
        SmtpConfig config = SmtpConfig.builder()
                .host("smtp.corbie.mx")
                .port(587)
                .startTls()
                .credentials("smtp-user", "smtp-secret")
                .build();

        Mail mail = MailBuilder.create()
                .from("Sender <sender@example.com>")
                .to("recipient@example.com")
                .subject("Hello from Corbie")
                .textBody("Plain text body")
                .htmlBody("<p>HTML body</p>")
                .attachFile("report.pdf", reportBytes, MimeType.APPLICATION_PDF)
                .build();

        try (SmtpClient client = SmtpClient.connect(config)) {
            SendResult result = client.send(mail);
            System.out.println("accepted=" + result.success() + " " + result.message());
        }
    }
}
```

### High-throughput sending (pool + BDAT)

For bulk or multi-threaded submission, use `SmtpPool`. It keeps a bounded set of
authenticated connections, reuses them across sends, and is safe for concurrent
use (a bare `SmtpClient` is not).

```java
import sh.corbie.mail.SmtpPool;
import sh.corbie.mail.SendResult;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

SmtpPool pool = new SmtpPool(config, 8);          // at most 8 connections
ExecutorService workers = Executors.newFixedThreadPool(8);
try {
    for (Mail message : batch) {
        workers.submit(() -> {
            SendResult result = pool.send(message);   // borrows a connection
            System.out.println(result.messageRef() + " ok=" + result.success());
        });
    }
} finally {
    workers.shutdown();
    pool.close();
}
```

The high-throughput path is automatic when the server supports it:

- **`CHUNKING` / `BDAT`** — instead of `DATA`, the message is streamed with
  `BDAT … LAST`. There is no dot-stuffing and one fewer round trip per message,
  which is fastest for large bodies. You can also drive it directly with
  `client.bdat(bytes, true)`.
- **`PIPELINING`** — `MAIL FROM` and every `RCPT TO` are sent in one batch before
  the replies are read, hiding round-trip latency for multi-recipient sends.
- **`SIZE` / `BODY` / `SMTPUTF8`** — derived automatically by `MailBuilder`, so
  the server can accept or reject before the body is transferred.

No opt-in is required; each is used only when the server advertises the
extension. Per-send deadlines and cancellation work here too:
`pool.send(mail, SendOptions.builder().timeout(Duration.ofSeconds(30)).build())`.

The pool manages connection lifetime so a server-closed idle socket does not fail
your next send:

- **Health check** — an idle connection is probed with a short `NOOP` before
  reuse; a dead one is discarded and replaced.
- **Idle eviction / max lifetime** — connections are closed after 5 minutes idle
  and retired after 30 minutes regardless of use. Tune both with
  `new SmtpPool(config, maxSize, maxIdle, maxLifetime)`; zero disables that limit.
- **Graceful drain** — `close()` closes idle connections immediately, while
  `close(Duration gracePeriod)` waits up to the grace period for in-flight sends.
  `activeCount()` reports how many sends are borrowed.
- Sends are **not** retried: a failed transaction may already be partially
  delivered, so resending is the caller's decision.

Receive, verify, and parse an inbound message from the notification stream:

```java
import sh.corbie.mail.mime.Attachment;
import sh.corbie.mail.mime.ParsedEmail;
import sh.corbie.mail.notify.AcceptedMessage;
import sh.corbie.mail.notify.HandlerResult;
import sh.corbie.mail.notify.NotificationCallbacks;
import java.io.IOException;

NotificationCallbacks callbacks = new NotificationCallbacks() {
    @Override
    public HandlerResult onAccepted(AcceptedMessage message) throws IOException {
        ParsedEmail parsed = message.parse();           // download + parse the raw MIME
        System.out.println(parsed.subject());
        parsed.textBody().ifPresent(System.out::println);
        for (Attachment file : parsed.attachments()) {
            System.out.println(file.filename() + " (" + file.size() + " bytes)");
        }
        return HandlerResult.CONTINUE;
    }
};
```

A routing script that calls your own service with `corbie.http` is verified with
`mail/webhook`; see [Signed endpoint calls](#signed-endpoint-calls).

---

## SMTP client

### Choosing how to send

| You need to… | Use | Buffers the whole message? |
| --- | --- | --- |
| send one built `Mail` from one thread | `SmtpClient.send(Mail)` | yes |
| send many messages, or from several threads | `SmtpPool.send(...)` / `sendRaw(...)` | depends on the overload |
| send prebuilt RFC 5322 bytes already in memory | `sendRaw(Envelope, byte[])` | yes (you already hold them) |
| send a large or pre-rendered message without loading it all | `sendRaw(Envelope, InputStream)` | no — streams in 64 KiB chunks |
| drive the protocol yourself | `mail`, `rcpt`, `data`, `bdat`, `reset`, `lastResponse` | you own it |
| bound one transaction | `SendOptions.builder().timeout(Duration)` | — |
| abort one transaction from another thread | `SendOptions.builder().cancellation(Cancellation)` | — |

Rules of thumb:

- **Pool whenever it's concurrent or bulk; a bare `SmtpClient` for a single or
  long-lived single-threaded session.**
- **`send(Mail)` buffers**: it serializes the built content to a `byte[]` first
  (and makes a couple of copies), so it is fine for normal mail but wrong for
  very large bodies. Pre-render those to a file and use
  `sendRaw(envelope, Files.newInputStream(path))`.
- **Streaming only saves memory when the bytes were not already in heap.** A
  `ByteArrayInputStream` over an existing array gains nothing.
- **`BDAT`/`PIPELINING`/`SIZE`/`BODY`/`SMTPUTF8` are automatic** when the server
  advertises them, for every send method. Streaming and BDAT are independent:
  buffered sends also use a single `BDAT … LAST` when `CHUNKING` is available.

### Configuration

`SmtpConfig` is built with a fluent builder.

| Builder | Default | Description |
| --- | --- | --- |
| `host(String)` | `smtp.corbie.mx` | Server hostname. |
| `port(int)` | `587` | Server port. |
| `startTls()` | default | STARTTLS (typically 587). |
| `implicitTls()` | | Implicit TLS (typically 465; not published on `smtp.corbie.mx`). |
| `noTls()` | | No TLS (testing only). |
| `security(SecurityMode)` | `STARTTLS` | Explicit security mode. |
| `credentials(username, password)` | | Enables SMTP AUTH (`PLAIN` / `LOGIN`). |
| `oauthToken(String)` | | Enables OAuth 2.0 `XOAUTH2`; the username from `credentials(...)` is the identity. |
| `proxy(Proxy)` | direct | Route the connection through an HTTP or SOCKS proxy. |
| `sslContext(SSLContext)` | JDK default | Custom TLS context. |
| `localName(String)` | `localhost` | EHLO name. |
| `connectTimeout(Duration)` | 30s | Socket connect timeout. |
| `readTimeout(Duration)` | 2m | Socket read timeout. |
| `writeTimeout(Duration)` | 2m | Write-stall timeout: the connection is closed if a write makes no progress for this long. |

```java
SmtpConfig startTls = SmtpConfig.builder()
        .host("smtp.corbie.mx").port(587).startTls()
        .credentials("user", "pass").build();

// Implicit TLS for servers that publish it on 465; Corbie production
// publishes STARTTLS on smtp.corbie.mx:587 instead.
SmtpConfig implicit = SmtpConfig.builder()
        .host("smtp.example.com").port(465).implicitTls()
        .credentials("user", "pass").build();

SmtpConfig oauth = SmtpConfig.builder()
        .host("smtp.gmail.com").port(587).startTls()
        .credentials("me@example.com", "")     // identity; password ignored
        .oauthToken(bearerToken)               // XOAUTH2
        .build();

SmtpConfig proxied = SmtpConfig.builder()
        .host("smtp.corbie.mx").port(587).startTls()
        .credentials("user", "pass")
        .proxy(new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("127.0.0.1", 1080)))
        .build();

SmtpConfig none = SmtpConfig.builder()
        .host("smtp.corbie.mx").port(25).noTls().build();
```

The host defaults to `SmtpConfig.DEFAULT_HOST` (`smtp.corbie.mx`); pass an explicit host to target
another environment.

AUTH mechanisms are chosen from what the server advertises. With `oauthToken(...)`
the client requires `XOAUTH2`; otherwise it uses `PLAIN` or `LOGIN`.

### The client

`SmtpClient` is `AutoCloseable`. `connect` performs the greeting, EHLO, STARTTLS
when configured, and AUTH.

```java
try (SmtpClient client = SmtpClient.connect(config)) {
    System.out.println(client.greeting());
    System.out.println("tls=" + client.isTls() + " auth=" + client.isAuthenticated());
    System.out.println("extensions=" + client.extensions());

    SendResult result = client.send(mail);
}
```

Low-level commands are available for manual transactions: `mail(String)`,
`rcpt(String)`, `data(byte[])`, `bdat(byte[], boolean)`, `noop()`, `reset()`,
`quit()`, and `lastResponse()`. `cancel()` tears down the connection from another
thread; see below for per-send cancellation.

> **Concurrency:** a single `SmtpClient` owns one socket and is **not** safe for
> concurrent use. For concurrent submissions use `SmtpPool` (see
> [High-throughput sending](#high-throughput-sending-pool--bdat)).

### Per-send deadline and cancellation

Pass `SendOptions` to bound a single transaction with a deadline and/or a
cooperative `Cancellation`. The deadline covers the exchange and the message
body; the monitor closes the connection if it passes or if a write stalls, so a
stuck transfer cannot run forever.

```java
import sh.corbie.mail.Cancellation;
import sh.corbie.mail.SendOptions;
import java.time.Duration;

SendResult result = client.send(mail, SendOptions.builder()
        .timeout(Duration.ofSeconds(30))
        .build());

// Abort one send from another thread without touching the connection otherwise:
Cancellation cancellation = Cancellation.create();
SendResult bounded = client.send(mail, SendOptions.builder()
        .cancellation(cancellation)
        .build());
cancellation.cancel();
```

If cancellation arrives while the client is between commands, the connection
stays usable; if it is blocked in a read or write, the connection is closed to
unblock it and the client is not reusable. A deadline that expires raises
`java.net.SocketTimeoutException`; cancellation raises `SmtpException`.

### Send result

`send` returns a `SendResult`:

| Member | Description |
| --- | --- |
| `success()` | Whether the message was accepted. Over SMTP: MAIL FROM, at least one recipient, and the body were accepted. |
| `message()` | The final server reply text, or the HTTPS status line. |
| `messageRef()` | The Corbie `message_ref` id from the final SMTP reply or HTTPS response, or `null` when absent. |
| `statusCode()` / `code()` | The final SMTP reply code or HTTP status code, or `0` when unavailable. |
| `recipients()` | One `RecipientResult` per recipient over SMTP; empty over HTTPS. |

`RecipientResult` exposes `recipient()`, `accepted()`, and `status()`. A failed
`MAIL FROM` or a recipient-only failure short-circuits the transaction — the
client sends `RSET` instead of `DATA`, so a send is never accepted while every
recipient was rejected.

`SmtpResponse.isSuccess()` is true only for 2xx replies; `isPositive()` also
covers 3xx intermediates. When the server returns an RFC 3463 code,
`response.enhancedStatus()` yields an `EnhancedStatus` (`5.1.1`, class, subject,
detail).

### Raw messages

`sendRaw` sends prebuilt RFC 5322 bytes with an explicit envelope.

```java
Envelope envelope = Envelope.builder()
        .from("sender@example.com")
        .to(java.util.Arrays.asList(Recipient.of("to@example.com")))
        .build();

client.sendRaw(envelope, rawMessageBytes);

// Stream from a file or socket instead of buffering the whole message:
try (InputStream message = Files.newInputStream(Path.of("big-message.eml"))) {   // java.nio.file.Path
    client.sendRaw(envelope, message);
}
```

Unlike `send(Mail)`, `sendRaw` does **not** add `Date`, `Message-ID`, or `MIME-Version`; the bytes must
already be a valid RFC 5322 message (at minimum `From`, `To`, and `Date`), and
they are not CRLF-normalized. The `InputStream` overload streams the body
(`BDAT` chunks when `CHUNKING` is advertised, otherwise `DATA` with dot-stuffing),
does not close the stream, and derives no `SIZE` parameter — set
`Envelope.size()` if the server requires one.

### SMTP extension parameters

When the server advertises support, the envelope's parameters are sent with the
transaction:

- `MAIL FROM`: `SIZE`, `BODY=8BITMIME`/`BINARYMIME`, `SMTPUTF8`, `REQUIRETLS`,
  `BY=` (DELIVERBY), `AUTH`, `RET`, `ENVID`, and free-form `extensionParams`.
- `RCPT TO`: `NOTIFY`, `ORCPT` (per recipient).

`MailBuilder` derives `SIZE`, `BODY`, and `SMTPUTF8` automatically: the size is
the serialized message length, `BODY` follows the content transfer encoding, and
`SMTPUTF8` is requested when any envelope address is non-ASCII. Set them
explicitly only on an envelope you build by hand (as below) or to override.

```java
import sh.corbie.mail.model.*;

Envelope envelope = Envelope.builder()
        .from(Path.of("sender@example.com"))
        .to(java.util.Arrays.asList(new Recipient(Path.of("to@example.com"),
                new DSNRecipientParams(java.util.Arrays.asList("SUCCESS", "FAILURE"), "rfc822;orig@example.com"))))
        .size(raw.length)
        .bodyType(BodyType.EIGHT_BIT_MIME)
        .smtpUtf8(true)
        .dsnParams(new DSNEnvelopeParams("FULL"))
        .envId("abc123")
        .build();
```

`REQUIRETLS` requires an active TLS session and server support, otherwise the
send fails with an `SmtpException`. ENVID/ORCPT values are xtext-encoded
(RFC 3461); `DsnXText.encode` / `DsnXText.decode` are available directly. An
`ORCPT` without an address type is sent as `rfc822;<value>`.

Parameter values are validated: an unknown `NOTIFY` flag, `NEVER` combined with
another flag, a malformed `ORCPT` address type, or an ENVID over 100 encoded
characters fails the send with an `SmtpException` rather than being sent or
silently dropped.

---

## HTTPS submission

For environments that can make HTTP requests but cannot speak SMTP, use
`HttpMailClient` (or its alias `HttpSubmissionClient`) to post raw RFC 822
messages to `POST /v1/messages`. The transport uses HTTP Basic authentication
with the same submission credential as SMTP, sends
`Content-Type: message/rfc822`, and carries the envelope in the query string
(`from`, repeated `to`). A `202` response means Corbie durably queued the
message and carries the Corbie `message_ref`.

```java
import sh.corbie.mail.HttpMailClient;
import sh.corbie.mail.SendResult;

try (HttpMailClient client = HttpMailClient.builder()
        .baseUrl("https://smtp.corbie.mx")
        .credentials(credentialUsername, credentialSecret)
        .build()) {
    SendResult result = client.send(mail);
    System.out.println("accepted as " + result.messageRef()
            + " status=" + result.statusCode());
}
```

The same client also supports `sendRaw(Envelope, byte[])` and streaming
`sendRaw(Envelope, InputStream)` (the stream is not closed). HTTPS submission is
raw-message only: it returns no per-recipient detail, and envelope extensions
such as `DELIVERBY` and `REQUIRETLS` are rejected locally before sending. A
refusal is an `HttpSubmissionException` (an `HttpException`) with
`statusCode()`, the stable problem `code()`, `detail()`, `retryAfter()` (a
`Duration`, zero when absent), and `retryable()` / `permanent()`. When the mail
server made the decision, `smtpResponse()` and `smtp()` carry its SMTP reply and
the exception cause is an `SmtpException`. The client does not retry
automatically; retry `429` or `503` with the same request and a stable
`Message-ID`.

| Builder | Description |
| --- | --- |
| `.baseUrl(String)` | Base URL, for example `https://smtp.corbie.mx`. The `/v1/messages` path is appended. Cannot be combined with `.host(String)`. |
| `.host(String)` / `.port(int)` | Host-based form using HTTPS and port 443 by default. |
| `.credentials(username, secret)` | Required submission credential. |
| `.httpClient(OkHttpClient)` | Custom OkHttp client. |
| `.sslContext(SSLContext)` | TLS context for the default HTTP client. |
| `.timeout(Duration)` | Overall request timeout. Default 11 minutes. |
| `close()` | Marks the client closed and releases an owned OkHttp client. |

---

## Building messages

`MailBuilder` composes a `Mail` (envelope + content).

### Addresses and headers

```java
Mail mail = MailBuilder.create()
        .from("Sender Name <sender@example.com>")   // or .from(MailboxAddress), or .nullSender()
        .sender("bounce@example.com")
        .to("a@example.com", "b@example.com")
        .cc("c@example.com")
        .bcc("hidden@example.com")
        .replyTo("support@example.com")
        .subject("Subject line")
        .messageId("<id@example.com>")
        .inReplyTo("<parent@example.com>")
        .references("<one@example.com>", "<two@example.com>")
        .date(Instant.now())
        .header("X-Custom-Header", "custom-value")
        .build();
```

`Date` and `Message-ID` are generated when omitted. Setting both `textBody` and
`htmlBody` produces a `multipart/alternative`; non-ASCII text is quoted-printable
encoded and non-ASCII header text is RFC 2047 encoded automatically.

`messageId`, `inReplyTo`, and `references` accept bare or angle-bracketed ids; the
builder adds the `<...>` brackets when they are missing.

Addresses are parsed and validated: `MailboxAddress.of(String)` requires a
`local@domain` form and rejects `"not an address"`, and `Header`/`MailboxAddress`
reject CR, LF, and NUL so a value cannot smuggle in extra header fields or SMTP
commands. Display names containing RFC 5322 specials are quoted
(`"Doe, Jane" <jane@example.com>`). Long header values are folded, and non-ASCII
header values are emitted as one or more RFC 2047 encoded-words.

### Attachments

Attachments wrap the message in a `multipart/mixed`. Content types use the
`MimeType` enum (or a raw string for a type not in the enum).

```java
import sh.corbie.mail.mime.MimeType;

Mail mail = MailBuilder.create()
        .from("sender@example.com")
        .to("a@example.com")
        .textBody("See attached.")
        .htmlBody("<p>See attached. <img src=\"cid:logo\"></p>")
        .attachFile("report.pdf", pdfBytes, MimeType.APPLICATION_PDF)
        .attachInline("logo.png", "logo", logoBytes, MimeType.IMAGE_PNG)   // cid:logo
        .build();
```

Read straight from disk with a `File` or `Path`; the type is guessed from the
extension (`MimeType.fromFilename` / `fromPath`) and can be overridden:

```java
.attachFile(new File("report.pdf"))
.attachFile(Path.of("chart.png"), MimeType.IMAGE_PNG)
.attachInline(Path.of("logo.png"), "logo")
```

### Raw body and serialization

Use `body(byte[], contentType, encoding)` for a pre-encoded body. `Content.toRaw()`
serializes headers and body to wire bytes.

```java
byte[] raw = mail.content().toRaw();
```

---

## Parsing messages

Parsing is pure MIME: multipart boundaries, nested parts, base64 and
quoted-printable transfer encodings, charsets, RFC 2047 encoded-words, and
RFC 2231 parameter values are all handled.

### `ParsedEmail`

A convenience view of a raw message.

```java
import sh.corbie.mail.mime.Attachment;
import sh.corbie.mail.mime.ParsedEmail;

ParsedEmail parsed = ParsedEmail.parse(rawBytes);
System.out.println(parsed.subject());
System.out.println(parsed.from() + " -> " + parsed.to());
parsed.textBody().ifPresent(System.out::println);
parsed.htmlBody().ifPresent(System.out::println);
parsed.date().ifPresent(System.out::println);
for (Attachment file : parsed.attachments()) {
    file.download(Path.of("/tmp/attachments"));   // writes into the directory under file.filename()
}
```

`Attachment` also exposes `data()`, `openStream()`, and `writeTo(OutputStream)`; `download(Path)` writes to
an explicit file, or into a directory using the attachment's filename.

| Member | Description |
| --- | --- |
| `subject()` | Decoded `Subject`. |
| `from()` / `to()` / `cc()` | `List<MailboxAddress>`. |
| `messageId()` / `date()` | `Optional`. |
| `textBody()` / `htmlBody()` | First non-attachment body of that type. |
| `attachments()` | `List<Attachment>` (includes inline parts). |
| `headers()` | Raw top-level `Headers`. |
| `mime()` | The root `MimePart`. |

`Attachment` exposes `filename()`, `contentType()`, `inline()`, `contentId()`,
`data()`, and `size()`.

### `MimePart` and `MimeParser`

For full control, walk the MIME tree.

```java
import sh.corbie.mail.mime.MimeParser;
import sh.corbie.mail.mime.MimePart;

MimePart root = MimeParser.parse(rawBytes);
for (MimePart part : root.parts()) {
    System.out.println(part.mediaType() + " " + part.filename().orElse(""));
}
```

`MimePart` exposes `headers()`, `mediaType()`, `charset()`, `encoding()`,
`filename()`, `contentId()`, `disposition()`, `isMultipart()`, `parts()`,
`rawBody()`, `decodedBody()`, `text()`, `isAttachment()`, `isTextBody()`.

From an accepted notification, `AcceptedMessage.parse()` downloads (verifying
size and SHA-256) and parses in one call; `RawEmail.fetch()` / `parse()` are
available too.

---

## Signed endpoint calls

Routing scripts call tenant-registered endpoints with `corbie.http`, and
listener webhook subscriptions POST client notification events to endpoints.
Corbie signs every call with the endpoint's HMAC-SHA256 key. For a script call
the script decides the request body, so this package verifies the signature and
stops there: decode the schema your endpoint defines.

### Verifying a call

```java
import sh.corbie.mail.webhook.InvalidSignatureException;
import sh.corbie.mail.webhook.WebhookVerifier;

WebhookVerifier verifier = WebhookVerifier.builder()
        .secret(signingSecret)     // shown once when the endpoint is created or rotated
        .build();

// Pass the exact raw body bytes and the request headers (case-insensitive Map):
try {
    verifier.verify(method, requestUri, headers, rawBody);
} catch (InvalidSignatureException e) {
    response.setStatus(401);
    return;
}
MyPayload payload = json.readValue(rawBody, MyPayload.class);
```

`headers` is any `Map<String, String>`, and `requestUri` must be the public,
absolute request URL, including any proxy-forwarded scheme and host: the
signature covers the host the sender called. `verify` throws
`InvalidSignatureException` when the HMAC does not match
`PayloadTooLargeException` for an oversized body, and `WebhookException` for
missing headers or a stale timestamp. Map those to `401`, `413`, and `400`
respectively.

| Builder | Description |
| --- | --- |
| `.secret(String)` | Signing secret, used as literal bytes. |
| `.key(kid, secret)` | Per-key secret; repeat to accept multiple keys during rotation. |
| `.tolerance(Duration)` | Maximum clock skew. Default 5 minutes; `Duration.ZERO` disables. |
| `.maxBodyBytes(long)` | Maximum body size accepted. Default 1 MiB. |
| `.clock(Clock)` | Clock used for timestamp checks. |

The canonical string is six newline-separated fields: timestamp, request ID,
method, lowercase host, escaped path plus raw query, and the lowercase hex
SHA-256 of the raw body. `X-Corbie-Listener` and `X-Corbie-Revision` identify
the script call but are **not** signed; treat them as context, not as an
authorization decision.

### Verifying notification webhook deliveries

A listener webhook subscription delivers the same client notification events as
the NATS stream as a signed `POST`. The event type is in the
`X-Corbie-Event` header (`accepted`, `attempt`, or `fault`), and the body is the
event JSON. Verify the signature and decode the event in one step with
`verifyEvent` (or `verifyNotification`):

```java
NotificationEvent event = verifier.verifyEvent(method, requestUri, headers, rawBody);
if (event instanceof AcceptedNotification) {
    AcceptedNotification accepted = (AcceptedNotification) event;
    System.out.println(accepted.message().taskId());
} else if (event instanceof AttemptNotification) {
    AttemptNotification attempt = (AttemptNotification) event;
    System.out.println(attempt.attempt().status());
} else if (event instanceof FaultNotification) {
    FaultNotification fault = (FaultNotification) event;
    System.out.println(fault.fault().fault().reason());
}
```

`X-Corbie-Event` is not part of the signed canonical request. The
`X-Corbie-Webhook-ID` header is the same on retries, so it can be used to drop
duplicates. Ignore event types your receiver does not recognize; return any
`2xx` status to acknowledge a delivery, and Corbie retries anything else. You
can also decode a body independently with `WebhookVerifier.decodeEvent(kind,
rawBody)` or `NotificationClient.decodeEvent(kind, rawBody)`.

### Stored credentials

An endpoint can instead store a write-only credential for a third-party API that
authenticates with its own key. While a credential is set, `corbie.http` calls carry
that header and the script's headers, but no signature and no
`X-Corbie-*` signing headers. This package cannot verify those calls; validate
the credential with your own authentication middleware. Configure and remove it
with the `admin` module's `WebhookEndpoint.setCredential(...)` and
`deleteCredential()`.

An endpoint receives the `corbie.http` calls a routing script makes, and when
subscribed through the `admin` module, the listener's accepted-message,
delivery-attempt, and sampled fault events as signed webhook deliveries. The
same events are also available on the pull-based client notification stream
below.

---

## Client notifications

Enable notifications for a listener with the administrative API, then consume
that listener's accepted-message, delivery-attempt, and sampled fault events
over NATS. The client authenticates with the same API key used for SMTP
submission and manages the WebSocket transport, acknowledgement, and
redelivery.

To receive the same events by HTTP push instead, create a listener webhook
subscription with the `admin` module (`listener.webhookSubscriptions()`) and
verify deliveries with `WebhookVerifier.verifyEvent(...)`; see
[Signed endpoint calls](#signed-endpoint-calls).

```java
import sh.corbie.mail.notify.AcceptedMessage;
import sh.corbie.mail.notify.AttemptEvent;
import sh.corbie.mail.notify.HandlerResult;
import sh.corbie.mail.notify.NotificationCallbacks;
import sh.corbie.mail.notify.NotificationClient;
import sh.corbie.mail.notify.NotificationClientOptions;

NotificationClient client = NotificationClient.connect(
        NotificationClientOptions.builder()
                .username("crb_tx_ab12cd34ef56")
                .secret(System.getenv("CORBIE_SECRET"))
                .listener(listenerId)
                .build());

client.consume(new NotificationCallbacks() {
    @Override
    public HandlerResult onAccepted(AcceptedMessage message) {
        System.out.println("accepted " + message.taskId()
                + " terminal=" + message.routingDecision().terminalAction());
        return HandlerResult.CONTINUE;
    }

    @Override
    public HandlerResult onAttempt(AttemptEvent event) {
        System.out.println(event.channel() + " " + event.status() + " " + event.reason());
        return HandlerResult.CONTINUE;
    }

    @Override
    public HandlerResult onFault(FaultEvent event) {
        System.out.println("script fault " + event.scriptRevision()
                + " " + event.fault().reason());
        return HandlerResult.CONTINUE;
    }
});
```

| Member | Description |
| --- | --- |
| `.url(String)` | Overrides the notification tier URL. Defaults to `wss://nats.corbie.sh`; a missing port defaults to 443 for `wss://` and 80 for `ws://`. |
| `.username(String)` / `.secret(String)` | The listener API key prefix and secret, the same values used for SMTP submission. |
| `.listener(String)` | Required listener ID; derives the durable consumer name and inbox prefix. |
| `.consumer(String)` | Overrides the durable consumer name. Defaults to `notify-<listener>`. |
| `.connectTimeout(Duration)` | Deadline for establishing the connection. Default 10s. |
| `.sslContext(SSLContext)` | TLS configuration for a `wss://` connection. |
| `.onError(Consumer<NotificationException>)` | Receives non-fatal connection errors and, when set, takes responsibility for undecodable events so consumption continues. |
| `consume(handler[, Cancellation])` | Consumes events until the handler stops, the client closes, or the cancellation fires. |
| `events([Cancellation])` | Iterates deliveries for manual `ack()`, `nak(Duration)`, and `term()` handling. |
| `close()` | Releases the connection. Idempotent. |

A handler that returns `HandlerResult.CONTINUE` acknowledges the event. A
handler that throws leaves it unacknowledged, and the server redelivers it with
a delay that doubles with each attempt up to 30 seconds. Return
`HandlerResult.STOP` to acknowledge the current event and stop. Cancelling
through a `Cancellation` and calling `close()` are normal stops.

`NotificationCallbacks` receives the payload directly:
`onAccepted(AcceptedMessage)`, `onAttempt(AttemptEvent)`, and
`onFault(FaultEvent)`; branch on `event.channel()` for `smtp` or `s3`. Prefer
the functional `NotificationHandler` when a single lambda is enough:
`client.consume(event -> HandlerResult.CONTINUE);`

An accepted message carries the parsed summary and headers, the SMTP envelope,
the routing-script decision (`terminalAction()`, `scriptRevision()`,
`deps`-checked `intents()`, `skipped()`, `log()`, `fault()`, `httpCalls()`), and
raw-message access. `message.parse()` downloads and parses the raw message for
an MTA listener; a submission listener's `rawEmail()` is empty. An attempt event
carries the egress channel (`smtp` or `s3`) and the delivery status;
`correlationId()` joins it back to the accepted event's `task_id`.

An MTA listener's routing-script fault defers the transaction with a `451`
reply, so no accepted event exists. A sampled `FaultEvent` carries the deferred
transaction's `messageRef()`, envelope `mailFrom()`, faulted `recipient()`, the
`smtpResponse()` the sender received, the script revision, the `fault()` reason
and message, the script's `log()` lines, and every `httpCalls()` audit record.
Faults are sampled at most once per script revision per minute per smtp-mta
replica; `suppressedFaults()` counts the same-revision faults that were not
reported. An `httpCalls()` entry's `cached()` is true when an identical earlier
call in the same MTA transaction answered it, so the endpoint was called once.

For manual acknowledgement, iterate with `client.events()`. Each delivery
exposes `ack()`, `nak(Duration)`, and `term()`:

```java
import sh.corbie.mail.notify.NotificationDelivery;
import sh.corbie.mail.notify.NotificationIterator;

try (NotificationIterator iterator = client.events()) {
    for (NotificationDelivery delivery : iterator) {
        try {
            process(delivery.event());
            delivery.ack();
        } catch (Exception e) {
            delivery.nak(Duration.ofSeconds(5));
        }
    }
}
```

The stream keeps events for 24 hours from creation regardless of
acknowledgement. A client that is offline longer than the retention window
cannot recover the gap. Connections that share one API key share one consumer,
so events are distributed between them rather than duplicated to each.

---

## Feedback

Teach the Corbie spam filter by submitting misclassified messages. The service
matches a message by SHA-256, so submit the exact raw RFC 822 bytes Corbie
processed. The client targets the Corbie service base URL by default
(`https://api.corbie.sh`), where the feedback routes are served under
`/v1/feedback`; use `.baseUrl(...)` to target another environment.

```java
import sh.corbie.mail.feedback.FeedbackClient;
import sh.corbie.mail.feedback.LearningResult;

FeedbackClient feedback = FeedbackClient.builder()
        .credentials("crb_tx_ab12cd34ef56", apiKeySecret)   // submission API key
        .build();

LearningResult result = feedback.learnSpam(rawMessage);
System.out.println(result.status() + " " + result.disposition()
        + " matched " + result.matchedHashKind());

feedback.learnHam(rawMessage);
feedback.unsubscribe(token);   // unauthenticated RFC 8058 one-click
```

| Member | Description |
| --- | --- |
| `.baseUrl(String)` | Overrides the feedback service base URL. Defaults to `https://api.corbie.sh`; feedback is served under `/v1/feedback`. |
| `.credentials(username, secret)` | Submission API key used by the learning methods. |
| `.httpClient(OkHttpClient)` | Custom client. |
| `.requestTimeout(Duration)` | Per-request timeout. Default 30s. |
| `.maxRequestBytes(long)` | Cap on bytes read from a raw-message `InputStream`. Default 64 MiB. |
| `learnSpam(byte[])` / `learnSpam(InputStream)` | Teach that the message is spam. |
| `learnHam(byte[])` / `learnHam(InputStream)` | Teach that the message is not spam. |
| `learn(Disposition, byte[])` | Explicit disposition (`SPAM` / `HAM`). |
| `unsubscribe(String token)` | RFC 8058 one-click unsubscribe. |
| `learnSpamAsync(byte[])` / `learnHamAsync(byte[])` | Non-blocking variants returning `CompletableFuture<LearningResult>`. |
| `learnAsync(Disposition, byte[])` | Non-blocking explicit disposition. |
| `unsubscribeAsync(String)` | Non-blocking one-click unsubscribe. |

The `*Async` methods return a `CompletableFuture`; cancelling it aborts that one
request. Responses are read through a 64 KiB cap, so a misbehaving service cannot
exhaust memory. Failures are thrown as `FeedbackException`; branch on
`statusCode()` rather than `detail()`. `retryable()` is true for `429` and `5xx`.
A `404` means no stored evidence matched the submitted bytes.

---

## Exceptions

| Exception | When |
| --- | --- |
| `sh.corbie.mail.exception.CorbieException` | Base exception for mail SDK errors (runtime). |
| `sh.corbie.mail.SmtpException` | SMTP failures: auth rejected, STARTTLS unavailable, etc. |
| `sh.corbie.mail.HttpException` / `HttpSubmissionException` | HTTPS submission refusal; inspect `statusCode()`, `code()`, `retryAfter()`, `retryable()`, and `permanent()`. |
| `sh.corbie.mail.webhook.WebhookException` | Signed endpoint-call verification failed. |
| `sh.corbie.mail.webhook.InvalidSignatureException` | The HMAC did not match; respond `401`. |
| `sh.corbie.mail.webhook.PayloadTooLargeException` | The body exceeded the verifier limit; respond `413`. |
| `sh.corbie.mail.notify.NotificationException` | Notification connection or consume failures. |
| `sh.corbie.mail.notify.NotificationDecodeException` | A notification body did not match the model; the event is terminated rather than retried. |
| `sh.corbie.mail.feedback.FeedbackException` | Feedback service errors; `statusCode()`, `detail()`, `retryable()`. |

Transport failures (SMTP I/O, raw message download, feedback HTTP) surface as
`IOException`.

---

## Packages and models

- `sh.corbie.mail` — `SmtpClient`, `SmtpPool`, `SmtpConfig`, `HttpMailClient`
  (alias `HttpSubmissionClient`), `HttpMailConfig`, `SendOptions`,
  `Cancellation`, `SendResult`, `RecipientResult`, `SmtpResponse`, `EnhancedStatus`,
  `SmtpException`, `HttpException`, `HttpSubmissionException`, `DsnXText`.
- `sh.corbie.mail.model` — `Mail`, `MailBuilder`, `Envelope`, `Path`,
  `Recipient`, `MailboxAddress`, `Headers`, `Header`, `Content`, `BodyType`,
  `DeliveryBy`, `DeliveryByMode`, `DSNEnvelopeParams`, `DSNRecipientParams`,
  `Extension`, `TraceField`.

`sh.corbie.mail.model.Path` shares its simple name with `java.nio.file.Path`;
qualify one of them when both are in scope.
- `sh.corbie.mail.mime` — `MimeParser`, `MimePart`, `ParsedEmail`, `Attachment`,
  `MimeWriter`, `MimeType`, `ContentTransferEncoding`.
- `sh.corbie.mail.webhook` — `WebhookVerifier` and the verification
  exceptions for signed `corbie.http` endpoint calls.
- `sh.corbie.mail.feedback` — `FeedbackClient`, `Disposition`, `LearningResult`,
  `FeedbackException`.
- `sh.corbie.mail.notify` — `NotificationClient`, `NotificationClientOptions`,
  `NotificationHandler`, `NotificationCallbacks`, `NotificationEvent`
  (`AcceptedNotification` / `AttemptNotification` / `FaultNotification`),
  `AcceptedMessage`, `FaultEvent`,
  `RoutingDecision`, `RoutingIntent`, `RoutingSkip`, `RoutingFault`,
  `RoutingHTTPCall`, `Verdicts`, `RawEmail`, `AttemptEvent`, `AttemptChannel`,
  `StatusOutcome`, `NotificationIterator`, `NotificationDelivery`,
  `HandlerResult`, `NotificationException`, `NotificationDecodeException`.

Contract enums expose `wire()` and `fromWire(String)` (`MimeType.fromWire` returns
`Optional<MimeType>`). E-mail addresses use `MailboxAddress` (`localPart`, `domain`, `displayName`).

---

## Runnable examples

The `mail/src/examples/java` source set contains small, runnable programs. Compile
them with `./gradlew :mail:compileExamplesJava` and run one with
`./gradlew :mail:runExample -Pexample=<fully.qualified.Class>`.

| Example | Shows |
| --- | --- |
| `SendEmailExample` | Basic send: `connect` + `send(Mail)` with plain-text and HTML bodies. |
| `PoolSendingExample` | Reusing a small `SmtpPool` for several sends. |
| `SendWithAttachmentsExample` | File and inline attachments. |
| `SendRawMessageExample` | Prebuilt RFC 5322 bytes with an explicit envelope. |
| `HttpSubmissionExample` | Submitting a raw message over the HTTPS endpoint. |
| `StreamLargeMessageExample` | Streaming a large message from disk (`BDAT`/`DATA`). |
| `SendWithDeadlineExample` | Per-send deadline and cancellation. |
| `HighThroughputPoolExample` | Concurrent batch send through a bounded pool. |
| `SessionCapabilitiesExample` | Inspecting TLS, AUTH, and EHLO extensions. |
| `LowLevelTransactionExample` | Manual `MAIL`/`RCPT`/`DATA`/`BDAT`. |
| `EnvelopeParametersExample` | DSN, ORCPT, DELIVERBY, BODY. |
| `OAuthAndProxyExample` | `XOAUTH2` and SOCKS proxy configuration. |
| `ParseMimeExample` | Parsing a raw MIME message. |
| `VerifyEndpointCallExample` | Verifying a signed `corbie.http` endpoint call. |
| `NotificationsExample` | Consuming client notification events over NATS. |
| `FeedbackExample` / `FeedbackAsyncExample` | Feedback learning, sync and async. |

The `Driver` class under `mail/src/test/java/com/corbie/mail` is a larger
scratchpad that runs all of these sections against a live server.

## Building and testing

```sh
./gradlew :mail:test      # unit tests
./gradlew :mail:compileExamplesJava
./gradlew :mail:build     # compile, test and package
./gradlew build           # all modules
```

## License

See the repository root for license information. Contributions are welcome: see
[`CONTRIBUTING.md`](../CONTRIBUTING.md).
