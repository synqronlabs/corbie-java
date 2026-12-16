# Corbie Java SDK

[![Maven Central](https://img.shields.io/maven-central/v/sh.corbie/mail-jdk8?label=Maven%20Central&style=for-the-badge)](https://central.sonatype.com/artifact/sh.corbie/mail-jdk8)
[![JitPack](https://img.shields.io/jitpack/v/github/synqronlabs/corbie-java?color=blue&logo=jitpack&style=for-the-badge)](https://jitpack.io/#synqronlabs/corbie-java)
[![JavaDoc](https://img.shields.io/badge/docs-synqronlabs.github.io/corbie-java-blue?style=for-the-badge&logo=readthedocs)](https://synqronlabs.github.io/corbie-java/)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue?style=for-the-badge)](./LICENSE)
![Java](https://img.shields.io/badge/Java-8%2B-orange?style=for-the-badge)
![Maintenance](https://img.shields.io/maintenance/yes/2026?logo=github&style=for-the-badge)
[![Repo size](https://img.shields.io/github/repo-size/synqronlabs/corbie-java?style=for-the-badge)](https://github.com/synqronlabs/corbie-java)

The official Java client for the [Corbie](https://corbie.sh) email platform.
It has two modules:

- **`mail`**: send mail over SMTP or HTTPS, build and parse MIME messages,
  receive client notifications over NATS or webhooks, verify signed
  routing-script endpoint calls and notification webhook deliveries, and submit
  feedback.
- **`admin`**: drive the control-plane REST API: domains, listeners, routing
  scripts, webhook endpoints and subscriptions, suppressions, recipient sets,
  analytics, and the rest of your workspace.

## Documentation

| | |
| --- | --- |
| **JavaDoc (all modules)** | https://synqronlabs.github.io/corbie-java/ |
| `mail` JavaDoc | https://synqronlabs.github.io/corbie-java/mail/ |
| `admin` JavaDoc | https://synqronlabs.github.io/corbie-java/admin/ |
| `mail` guide | [`mail/README.md`](mail/README.md) |
| `admin` guide | [`admin/README.md`](admin/README.md) |

Both modules on this `jdk8` branch target **Java 8+**. Their runtime
dependencies are Jackson (notification/endpoint/feedback and REST JSON) and
OkHttp (feedback, raw-message downloads, HTTPS submission, and the control-plane
REST client); SMTP and MIME use just the JDK.


## Modules

| Module | Artifact | Guide | Use it when |
| --- | --- | --- | --- |
| `mail` | `sh.corbie:mail-jdk8` | [`mail/README.md`](mail/README.md) | You need to **send** mail, **build/parse** MIME, consume notifications, or submit feedback. |
| `admin` | `sh.corbie:admin-jdk8` | [`admin/README.md`](admin/README.md) | You need to **manage** your Corbie workspace through the control-plane API. |

## Installation

Install only the module(s) you need: `mail` to send/receive mail, `admin` to
manage your workspace. Both are published to Maven Central; snapshots and
unreleased builds come from JitPack.

### Maven Central (releases)

**Gradle**

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("sh.corbie:mail-jdk8:5.0.0-jdk8")    // send & receive mail
    implementation("sh.corbie:admin-jdk8:5.0.0-jdk8")   // control-plane API
}
```

**Maven**

```xml
<dependencies>
    <dependency>
        <groupId>sh.corbie</groupId>
        <artifactId>mail-jdk8</artifactId>
        <version>5.0.0-jdk8</version>
    </dependency>
    <dependency>
        <groupId>sh.corbie</groupId>
        <artifactId>admin-jdk8</artifactId>
        <version>5.0.0-jdk8</version>
    </dependency>
</dependencies>
```

### JitPack (snapshots / unreleased commits)

Use **GitHub Releases + Maven Central** for stable versions. If you need an
unreleased build (for example the latest `jdk8` or a specific commit), pull it
from [JitPack](https://jitpack.io/#synqronlabs/corbie-java):

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    // Latest commit on jdk8:
    implementation("com.github.synqronlabs.corbie-java:mail:jdk8-SNAPSHOT")
    implementation("com.github.synqronlabs.corbie-java:admin:jdk8-SNAPSHOT")
    // or pin an exact commit:
    // implementation("com.github.synqronlabs.corbie-java:mail:<commit-sha>")
    // implementation("com.github.synqronlabs.corbie-java:admin:<commit-sha>")
}
```

JitPack builds on demand, so the first request for a branch/commit may take a
minute while it compiles.

## Quick start: send an email

```java
import sh.corbie.mail.SendResult;
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

public class SendEmail {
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
                .build();

        try (SmtpClient client = SmtpClient.connect(config)) {
            SendResult result = client.send(mail);
            System.out.println("success=" + result.success() + " " + result.message());
        }
    }
}
```

### Commonly used operations

Multiple recipients, and copies:

```java
Mail mail = MailBuilder.create()
        .from("sender@example.com")
        .to("a@example.com", "b@example.com")
        .cc("copy@example.com")
        .bcc("hidden@example.com")
        .subject("Hello")
        .textBody("Plain text body")
        .build();
```

Attachments and inline images (`cid:` references). Read from memory or straight
from a `File`/`Path` (the type is inferred from the extension):

```java
import sh.corbie.mail.mime.MimeType;
import java.io.File;

Mail mail = MailBuilder.create()
        .from("sender@example.com")
        .to("recipient@example.com")
        .subject("Monthly report")
        .textBody("See attached.")
        .htmlBody("<p>See attached. <img src=\"cid:logo\"></p>")
        .attachFile("report.pdf", pdfBytes, MimeType.APPLICATION_PDF)
        .attachFile(new File("chart.png"))
        .attachInline("logo.png", "logo", logoBytes, MimeType.IMAGE_PNG)
        .build();
```

For environments that can make HTTP requests but cannot speak SMTP, submit raw
RFC 822 messages over HTTPS with `HttpMailClient` to `POST /v1/messages`:

```java
try (HttpMailClient client = HttpMailClient.builder()
        .baseUrl("https://smtp.corbie.mx")
        .credentials(credentialUsername, credentialSecret)
        .build()) {
    SendResult result = client.send(mail);
    System.out.println("accepted as " + result.messageRef());
}
```

Receiving mail is notification-driven: enable notifications for a listener, then
consume its accepted-message, delivery-attempt, and fault events over NATS or
subscribe an endpoint to receive the same events as signed webhook deliveries.
See [`mail/README.md` → Client notifications](mail/README.md#client-notifications).

The `mail` guide covers the rest: implicit TLS, HTTPS submission, raw RFC 5322
sends, DSN/extension parameters, MIME parsing, signed `corbie.http` endpoint and
notification webhook verification, and feedback.
See [`mail/README.md`](mail/README.md).

## Quick start: receive mail (notifications)

An accepted notification carries the parsed message summary, the SMTP envelope,
the routing-script decision, and (for MTA listeners) time-limited raw-message
access. Delivery attempts and sampled routing-script faults arrive on the same
consumer:

```java
import sh.corbie.mail.mime.ParsedEmail;
import sh.corbie.mail.notify.AcceptedMessage;
import sh.corbie.mail.notify.HandlerResult;
import sh.corbie.mail.notify.NotificationCallbacks;
import sh.corbie.mail.notify.NotificationClient;
import sh.corbie.mail.notify.NotificationClientOptions;

try (NotificationClient client = NotificationClient.connect(
        NotificationClientOptions.builder()
                .username(apiKeyPrefix)
                .secret(apiKeySecret)
                .listener(listenerId)
                .build())) {
    client.consume(new NotificationCallbacks() {
        @Override
        public HandlerResult onAccepted(AcceptedMessage message) throws Exception {
            System.out.println(message.taskId() + " " + message.message().subject()
                    + " terminal=" + message.routingDecision().terminalAction());
            if (message.rawEmail() != null) {
                ParsedEmail parsed = message.parse();    // download + parse the raw MIME
                System.out.println(parsed.subject());
            }
            return HandlerResult.CONTINUE;
        }
    });
}
```

A routing script that calls your own service with `corbie.http` signs the request;
verify it with `mail/webhook` and then decode the payload your endpoint defines.
For a third-party API that authenticates with its own key, store a write-only
endpoint credential with the `admin` module instead; those calls carry the
credential header and no Corbie signature. See
[`mail/README.md` → Signed endpoint calls](mail/README.md#signed-endpoint-calls).

## Quick start: manage your workspace

```java
import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.Listener;
import sh.corbie.admin.model.ListenerType;
import sh.corbie.admin.model.StreamType;
import sh.corbie.admin.model.Tenant;

public class ManageWorkspace {
    public static void main(String[] args) throws Exception {
        AdminClient admin = new AdminClient("your-access-token");
        Workspace ws = admin.workspace("my-workspace");

        // Workspace lifecycle state and holds.
        Tenant tenant = ws.tenant();
        System.out.println(tenant.slug() + " " + tenant.status());

        // List domains. Paged<T> is Iterable and follows cursor pages lazily.
        for (Domain domain : ws.domains().list()) {
            System.out.println(domain.domainName() + " status=" + domain.status());
        }

        // Onboard a sending domain and operate on the hydrated entity.
        Domain created = ws.domains().create("example.com");
        created.replace("dmarc@example.com");

        // Create a submission listener, then manage it through the same entity.
        Listener listener = ws.listeners().create(l -> l
                .displayName("Outbound transactional")
                .listenerType(ListenerType.SUBMISSION)
                .streamType(StreamType.TRANSACTIONAL));

        for (Listener l : ws.listeners().list()) {
            System.out.println(l.id() + " " + l.displayName() + " " + l.listenerType());
        }

        listener.rename("Outbound primary");
        listener.updateRspamdScanning(true);

        admin.close();
    }
}
```

`AdminClient` is `AutoCloseable`. Listeners expose child clients for routing
scripts, listener credentials, webhook subscriptions, sending-domain policy, and
MTA rate limits. For authentication, pagination, typed filters, error handling,
and every other resource family, see [`admin/README.md`](admin/README.md). For
sending and receiving mail, see
[`mail/README.md`](mail/README.md).

## Building from source

```bash
./gradlew build          # compile, test, and package every module
./gradlew assemble       # compile only
./gradlew test           # run the test suite
./gradlew :mail:test     # tests for one module
./gradlew javadoc        # generate the API docs into <module>/build/docs/javadoc
./gradlew clean          # remove build output
```

Build a fat jar (bundles runtime dependencies) or a sources jar for a module:

```bash
./gradlew :mail:fatJar
./gradlew :admin:fatJar
./gradlew :mail:sourcesJar
```

## Examples

Runnable examples live in a non-published `examples` source set in each module
(`mail/src/examples/java`, `admin/src/examples/java`). They are not part of the
jars or the normal build, so they never affect the published artifacts.

```bash
./gradlew :mail:compileExamplesJava      # compile the mail examples
./gradlew :admin:compileExamplesJava     # compile the admin examples

./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.SendEmailExample
./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.ManageListenersExample
```

The `mail` examples cover sending (text/HTML, attachments, raw messages, HTTPS
submission), consuming notifications, endpoint-call and notification-webhook
verification, MIME parsing, and feedback. The `admin` examples cover domains,
listeners, webhook subscriptions, pagination and filters, error handling, and
workspace lifecycle state.

## Contributing

Contributions are welcome: bug reports, feature requests, and pull requests.
See [`CONTRIBUTING.md`](CONTRIBUTING.md) for development setup, build and test
commands, coding guidelines, commit conventions, and the pull request checklist.

By contributing, you agree that your contributions are licensed under the
[Apache License 2.0](./LICENSE).

## License

Apache License 2.0. See [`LICENSE`](./LICENSE) and [`NOTICE`](./NOTICE).
