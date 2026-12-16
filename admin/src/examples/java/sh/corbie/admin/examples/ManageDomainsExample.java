package sh.corbie.admin.examples;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.DomainListenerGrant;

/**
 * Creates, reads, updates, and deletes sending domains for a workspace.
 *
 * <p>Run with:
 * {@code ./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.ManageDomainsExample}
 */
public final class ManageDomainsExample {

    private ManageDomainsExample() {
    }

    public static void main(String[] args) throws Exception {
        try (AdminClient admin = new AdminClient("your-access-token")) {
            Workspace ws = admin.workspace("my-workspace");

            Domain domain = ws.domains().create("example.com");
            domain.replace("dmarc@example.com");
            domain.rotateDkimKey();

            for (DomainListenerGrant grant : domain.listenerGrants()) {
                System.out.println("listener=" + grant.listenerId()
                        + " status=" + grant.domainStatus());
            }

            for (Domain d : ws.domains().list()) {
                System.out.println(d.domainName() + " status=" + d.status()
                        + " dkimVerified=" + d.dkimVerified());
            }

            domain.delete();
        }
    }
}
