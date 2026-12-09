package sh.corbie.mail.examples;

import sh.corbie.mail.SendResult;
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

import java.io.File;

/**
 * Sends a message with a file attachment and an inline image referenced as
 * {@code cid:logo}.
 *
 * <p>Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.SendWithAttachmentsExample}
 */
public final class SendWithAttachmentsExample {

    private SendWithAttachmentsExample() {
    }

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
                .subject("Monthly report")
                .textBody("See the attachment.")
                .htmlBody("<p>See the attachment and <img src=\"cid:logo\"></p>")
                .attachFile(new File("report.pdf"))
                .attachInline(new File("logo.png"), "logo")
                .build();

        try (SmtpClient client = SmtpClient.connect(config)) {
            SendResult result = client.send(mail);
            System.out.println("success=" + result.success());
        }
    }
}
