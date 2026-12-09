# Corbie Java SDK

[![Maven Central](https://img.shields.io/maven-central/v/sh.corbie/mail?label=Maven%20Central&style=for-the-badge)](https://central.sonatype.com/artifact/sh.corbie/mail)
[![JitPack](https://img.shields.io/jitpack/v/github/synqronlabs/corbie-java?color=blue&logo=jitpack&style=for-the-badge)](https://jitpack.io/#synqronlabs/corbie-java)
[![JavaDoc](https://img.shields.io/badge/docs-synqronlabs.github.io/corbie-java-blue?style=for-the-badge&logo=readthedocs)](https://synqronlabs.github.io/corbie-java/)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue?style=for-the-badge)](./LICENSE)
![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge)
![Maintenance](https://img.shields.io/maintenance/yes/2026?logo=github&style=for-the-badge)
[![Repo size](https://img.shields.io/github/repo-size/synqronlabs/corbie-java?style=for-the-badge)](https://github.com/synqronlabs/corbie-java)

The official Java client for the [Corbie](https://corbie.sh) email platform.
It has two modules:

- **`mail`**: send mail over SMTP, build and parse MIME messages, receive signed
  accepted-message notifications, signed routing-script endpoint calls, and
  submit feedback.
- **`admin`**: drive the control-plane REST API: domains, listeners, routing
  rules, suppressions, recipient sets, analytics, and the rest of your workspace.

## Documentation

| | |
| --- | --- |
| **JavaDoc (all modules)** | https://synqronlabs.github.io/corbie-java/ |
| `mail` JavaDoc | https://synqronlabs.github.io/corbie-java/mail/ |
| `admin` JavaDoc | https://synqronlabs.github.io/corbie-java/admin/ |
| `mail` guide | [`mail/README.md`](mail/README.md) |
| `admin` guide | [`admin/README.md`](admin/README.md) |

Both modules on this `main` branch target **Java 17+**. The only runtime
dependency they bring in is Jackson (notification/endpoint/feedback and REST
JSON); SMTP and MIME use just the JDK.

> **Java 8+?** Use the [`jdk8` branch](https://github.com/synqronlabs/corbie-java/tree/jdk8).
> It builds on a JDK 8 toolchain and publishes the `-jdk8` artifacts
> (`sh.corbie:mail-jdk8` and `sh.corbie:admin-jdk8`).

## Modules

| Module | Artifact | Guide | Use it when |
| --- | --- | --- | --- |
| `mail` | `sh.corbie:mail` | [`mail/README.md`](mail/README.md) | You need to **send** mail, **build/parse** MIME, consume notifications, or submit feedback. |
| `admin` | `sh.corbie:admin` | [`admin/README.md`](admin/README.md) | You need to **manage** your Corbie workspace through the control-plane API. |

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
    implementation("sh.corbie:mail:4.0.0")    // send & receive mail
    implementation("sh.corbie:admin:4.0.0")   // control-plane API
}
```

**Maven**

```xml
<dependencies>
    <dependency>
        <groupId>sh.corbie</groupId>
        <artifactId>mail</artifactId>
        <version>4.0.0</version>
    </dependency>
    <dependency>
        <groupId>sh.corbie</groupId>
        <artifactId>admin</artifactId>
        <version>4.0.0</version>
    </dependency>
</dependencies>
```

### JitPack (snapshots / unreleased commits)

Use **GitHub Releases + Maven Central** for stable versions. If you need an
unreleased build (for example the latest `main` or a specific commit), pull it
from [JitPack](https://jitpack.io/#synqronlabs/corbie-java):

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    // Latest commit on main:
    implementation("com.github.synqronlabs.corbie-java:mail:main-SNAPSHOT")
    implementation("com.github.synqronlabs.corbie-java:admin:main-SNAPSHOT")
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

Receiving mail is notification-driven: enable notifications for a listener, then
consume its accepted-message, delivery-attempt, and fault events over NATS. See
[`mail/README.md` → Client notifications](mail/README.md#client-notifications).

The `mail` guide covers the rest: implicit TLS, raw RFC 5322 sends, DSN/extension
parameters, MIME parsing, signed `mx.http` endpoint verification, and feedback.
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

A routing script that calls your own service with `mx.http` signs the request;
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
rules, listener credentials, sending-domain policy, and MTA rate limits. For authentication,
pagination, typed filters, error handling, and every other resource family, see
[`admin/README.md`](admin/README.md). For sending and receiving mail, see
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

The `mail` examples cover sending (text/HTML, attachments, raw messages),
consuming notifications, endpoint-call verification, MIME parsing, and feedback. The `admin` examples cover
domains, listeners, pagination and filters, error handling, and workspace
lifecycle state.

## Contributing

Contributions are welcome: bug reports, feature requests, and pull requests.
See [`CONTRIBUTING.md`](CONTRIBUTING.md) for development setup, build and test
commands, coding guidelines, commit conventions, and the pull request checklist.

By contributing, you agree that your contributions are licensed under the
[Apache License 2.0](./LICENSE).

## License

Apache License 2.0. See [`LICENSE`](./LICENSE) and [`NOTICE`](./NOTICE).
