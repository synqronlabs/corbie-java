package sh.corbie.mail.examples;

import sh.corbie.mail.Cancellation;
import sh.corbie.mail.notify.AcceptedMessage;
import sh.corbie.mail.notify.AttemptEvent;
import sh.corbie.mail.notify.FaultEvent;
import sh.corbie.mail.notify.HandlerResult;
import sh.corbie.mail.notify.NotificationCallbacks;
import sh.corbie.mail.notify.NotificationClient;
import sh.corbie.mail.notify.NotificationClientOptions;

/**
 * Consumes one listener's client notification events over NATS JetStream.
 *
 * <p>Set the listener API key prefix in {@code CORBIE_USERNAME}, the secret in
 * {@code CORBIE_SECRET}, and the listener ID in {@code CORBIE_LISTENER}.
 * Enable notifications for the listener with the administrative API first. The
 * client connects to the production notification tier; override
 * {@code NotificationClientOptions.Builder#url(String)} for staging. Run with:
 * {@code ./gradlew :mail:runExample -Pexample=sh.corbie.mail.examples.NotificationsExample}
 */
public final class NotificationsExample {

    private NotificationsExample() {
    }

    public static void main(String[] args) throws Exception {
        String username = System.getenv("CORBIE_USERNAME");
        String secret = System.getenv("CORBIE_SECRET");
        String listenerId = System.getenv("CORBIE_LISTENER");

        try (NotificationClient client = NotificationClient.connect(
                NotificationClientOptions.builder()
                        .username(username)
                        .secret(secret)
                        .listener(listenerId)
                        .build())) {
            final Cancellation cancellation = Cancellation.create();
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
                @Override
                public void run() {
                    cancellation.cancel();
                }
            }));

            client.consume(new NotificationCallbacks() {
                @Override
                public HandlerResult onAccepted(AcceptedMessage message) {
                    System.out.println("accepted " + message.taskId()
                            + " " + message.message().subject()
                            + " terminal=" + message.routingDecision().terminalAction());
                    if (message.rawEmail() != null) {
                        // MTA listeners can download the raw message; a
                        // submission listener's accepted event carries no raw
                        // message access.
                        System.out.println("raw message: " + message.rawEmail().url());
                    }
                    return HandlerResult.CONTINUE;
                }

                @Override
                public HandlerResult onAttempt(AttemptEvent event) {
                    String reason = event.reason() == null ? "" : " (" + event.reason() + ")";
                    System.out.println(event.channel() + " " + event.taskId() + " "
                            + event.status() + reason);
                    return HandlerResult.CONTINUE;
                }

                @Override
                public HandlerResult onFault(FaultEvent event) {
                    System.out.println("script fault revision=" + event.scriptRevision()
                            + " reason=" + event.fault().reason()
                            + " suppressed=" + event.suppressedFaults());
                    return HandlerResult.CONTINUE;
                }
            }, cancellation);
        }
    }
}
