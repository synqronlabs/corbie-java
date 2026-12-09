package sh.corbie.admin.examples;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.Paged;
import sh.corbie.admin.Workspace;
import sh.corbie.admin.model.Domain;
import sh.corbie.admin.model.DomainStatus;

import java.util.List;

/**
 * Demonstrates lazy cursor pagination and typed filters.
 *
 * <p>Run with:
 * {@code ./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.PaginateAndFilterExample}
 */
public final class PaginateAndFilterExample {

    private PaginateAndFilterExample() {
    }

    public static void main(String[] args) throws Exception {
        try (AdminClient admin = new AdminClient("your-access-token")) {
            Workspace ws = admin.workspace("my-workspace");

            Paged<Domain> verified = ws.domains().query()
                    .status(DomainStatus.VERIFIED)
                    .pageSize(100)
                    .list();

            // Iteration follows cursor pages lazily; only consumed pages are fetched.
            for (Domain domain : verified) {
                System.out.println(domain.domainName());
            }

            List<Domain> firstPage = verified.firstPage().items();
            System.out.println("first page size=" + firstPage.size());

            // Or pull a specific page and walk forwards.
            if (verified.firstPage().hasNext()) {
                List<Domain> second = verified.firstPage().nextPage().items();
                System.out.println("second page size=" + second.size());
            }
        }
    }
}
