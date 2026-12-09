package sh.corbie.admin.examples;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.Listener;
import sh.corbie.admin.model.ListenerType;
import sh.corbie.admin.model.StreamType;

/**
 * Creates and manages listeners, and reaches the child clients that hang off a
 * listener.
 *
 * <p>Run with:
 * {@code ./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.ManageListenersExample}
 */
public final class ManageListenersExample {

    private ManageListenersExample() {
    }

    public static void main(String[] args) throws Exception {
        try (AdminClient admin = new AdminClient("your-access-token")) {
            Workspace ws = admin.workspace("my-workspace");

            Listener listener = ws.listeners().create(l -> l
                    .displayName("Outbound transactional")
                    .listenerType(ListenerType.SUBMISSION)
                    .streamType(StreamType.TRANSACTIONAL));

            for (Listener l : ws.listeners().list()) {
                System.out.println(l.id() + " " + l.displayName() + " " + l.listenerType());
            }

            listener.rename("Outbound primary");
            listener.updateRspamdScanning(true);
            listener.updateNotifications(true);

            // Child clients scoped to this listener:
            listener.routingScripts().listRevisions();
            listener.credentials().list();

            listener.delete();
        }
    }
}
