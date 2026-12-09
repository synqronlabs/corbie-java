package sh.corbie.mail.examples;

import sh.corbie.mail.SendResult;
import sh.corbie.mail.SmtpClient;
import sh.corbie.mail.SmtpConfig;
import sh.corbie.mail.internal.Java8;
import sh.corbie.mail.model.BodyType;
import sh.corbie.mail.model.DSNEnvelopeParams;
import sh.corbie.mail.model.DSNRecipientParams;
import sh.corbie.mail.model.DeliveryBy;
import sh.corbie.mail.model.DeliveryByMode;
import sh.corbie.mail.model.Envelope;
import sh.corbie.mail.model.Path;
import sh.corbie.mail.model.Recipient;

import java.nio.charset.StandardCharsets;

/**
 * Sends with envelope parameters: DSN ({@code RET}/{@code ENVID}, per-recipient
 * {@code NOTIFY}/{@code ORCPT}), {@code BODY}, and DELIVERBY. Each parameter is
 * sent only when the server advertises the matching extension.
 *
 * <p>Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.EnvelopeParametersExample}
 */
public final class EnvelopeParametersExample {

    private EnvelopeParametersExample() {
    }

    public static void main(String[] args) throws Exception {
        SmtpConfig config = SmtpConfig.builder()
                .host("smtp.corbie.mx")
                .port(587)
                .startTls()
                .credentials("smtp-user", "smtp-secret")
                .build();

        Envelope envelope = Envelope.builder()
                .from(Path.of("sender@example.com"))
                .to(Java8.list(new Recipient(Path.of("recipient@example.com"),
                        new DSNRecipientParams(
                                Java8.list("SUCCESS", "FAILURE"),   // NEVER must be used alone
                                "orig@example.com"))))              // sent as rfc822;orig@example.com
                .bodyType(BodyType.EIGHT_BIT_MIME)                  // BODY=8BITMIME
                .deliveryBy(new DeliveryBy(3600, DeliveryByMode.NOTIFY, false))   // BY=3600;N
                .dsnParams(new DSNEnvelopeParams("FULL"))           // RET=FULL
                .envId("order-12345")                               // ENVID=order-12345
                .build();

        byte[] raw = ("From: sender@example.com\r\n"
                + "To: recipient@example.com\r\n"
                + "Subject: Envelope parameters\r\n"
                + "Date: Thu, 01 Jan 2026 00:00:00 +0000\r\n"
                + "\r\n"
                + "Body.\r\n").getBytes(StandardCharsets.UTF_8);

        try (SmtpClient client = SmtpClient.connect(config)) {
            SendResult result = client.sendRaw(envelope, raw);
            System.out.println("success=" + result.success() + " " + result.message());
        }
    }
}
