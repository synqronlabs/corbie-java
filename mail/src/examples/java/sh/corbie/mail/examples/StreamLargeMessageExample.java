package sh.corbie.mail.examples;

import sh.corbie.mail.SendOptions;
import sh.corbie.mail.SendResult;
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.internal.Java8;
import sh.corbie.mail.model.Envelope;
import sh.corbie.mail.model.Path;
import sh.corbie.mail.model.Recipient;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.Duration;

/**
 * Streams a large prebuilt message from disk without loading it all into memory.
 *
 * <p>Set {@link Envelope#size()} to the exact byte length: a known size lets the
 * client use a single {@code BDAT ... LAST} when the server advertises
 * {@code CHUNKING}. With no size it streams through dot-stuffed {@code DATA}
 * instead. Either way the body is read in 64 KiB chunks.
 *
 * <p>Unlike {@code send(Mail)}, a raw message is not altered, so it must already
 * be a valid RFC 5322 message (including {@code Date}).
 *
 * <p>Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.StreamLargeMessageExample}
 */
public final class StreamLargeMessageExample {

    private StreamLargeMessageExample() {
    }

    public static void main(String[] args) throws Exception {
        SmtpConfig config = SmtpConfig.builder()
                .host("smtp.corbie.mx")
                .port(587)
                .startTls()
                .credentials("smtp-user", "smtp-secret")
                .build();

        File file = new File("big-message.eml");

        Envelope envelope = Envelope.builder()
                .from(Path.of("sender@example.com"))
                .to(Java8.list(Recipient.of("recipient@example.com")))
                .size(file.length())
                .build();

        try (InputStream message = new FileInputStream(file);
             SmtpClient client = SmtpClient.connect(config)) {
            SendResult result = client.sendRaw(envelope, message, SendOptions.builder()
                    .timeout(Duration.ofMinutes(5))
                    .build());
            System.out.println("streamed " + file.length() + " bytes -> success="
                    + result.success() + " ref=" + result.messageRef());
        }
    }
}
