package sh.corbie.mail.examples;

import sh.corbie.mail.HttpMailClient;
import sh.corbie.mail.SendResult;
import sh.corbie.mail.model.Mail;
import sh.corbie.mail.model.MailBuilder;

/**
 * Submits a raw RFC 822 message over the Corbie HTTPS submission endpoint.
 *
 * <p>Use this compatibility path when the application can make HTTP requests
 * but cannot speak SMTP. Configure the submission credential in
 * {@code CORBIE_KEY_PREFIX}/{@code CORBIE_KEY_SECRET}. Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.HttpSubmissionExample}
 */
public final class HttpSubmissionExample {

    private HttpSubmissionExample() {
    }

    public static void main(String[] args) throws Exception {
        String username = System.getenv("CORBIE_KEY_PREFIX");
        String secret = System.getenv("CORBIE_KEY_SECRET");

        Mail mail = MailBuilder.create()
                .from("Acme <noreply@acme.example>")
                .to("customer@example.com")
                .subject("Your receipt")
                .textBody("Thanks for your order.")
                .build();

        try (HttpMailClient client = HttpMailClient.builder()
                .baseUrl("https://smtp.corbie.mx")
                .credentials(username, secret)
                .build()) {
            SendResult result = client.send(mail);
            System.out.println("accepted=" + result.success()
                    + " ref=" + result.messageRef()
                    + " status=" + result.statusCode());
        }
    }
}
