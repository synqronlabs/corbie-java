package sh.corbie.mail.examples;

import sh.corbie.mail.SendResult;
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

/**
 * Sends a plain-text and HTML email over SMTP.
 *
 * <p>Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.SendEmailExample}
 */
public final class SendEmailExample {

    private SendEmailExample() {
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
