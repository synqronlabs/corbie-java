package sh.corbie.admin.examples;

import sh.corbie.admin.AdminClient;
import sh.corbie.admin.ProblemError;
import sh.corbie.admin.exception.ApiException;
import sh.corbie.admin.exception.NotFoundException;
import sh.corbie.admin.exception.RateLimitException;
import sh.corbie.admin.exception.ValidationException;

/**
 * Shows how control-plane failures surface as typed exceptions.
 *
 * <p>Run with:
 * {@code ./gradlew :admin:runExample -Pexample=sh.corbie.admin.examples.ErrorHandlingExample}
 */
public final class ErrorHandlingExample {

    private ErrorHandlingExample() {
    }

    public static void main(String[] args) throws Exception {
        try (AdminClient admin = new AdminClient("your-access-token")) {
            admin.workspace("my-workspace").domains().get("missing-id");
        } catch (NotFoundException e) {
            System.out.println("not found: " + e.detail() + " (trace " + e.traceId() + ")");
        } catch (ValidationException e) {
            for (ProblemError error : e.errors()) {
                System.out.println(error.pointer() + ": " + error.detail());
            }
        } catch (RateLimitException e) {
            System.out.println("rate limited, retry after " + e.retryAfter());
        } catch (ApiException e) {
            System.out.println("HTTP " + e.status() + " " + e.code() + ": " + e.detail());
        }
    }
}
