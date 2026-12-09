/**
 * Exception hierarchy for the Corbie admin SDK.
 *
 * <p>All SDK errors extend {@link CorbieException}. Failures from the
 * control plane are represented by {@link ApiException}, with common HTTP
 * statuses surfaced as typed subclasses such as {@link NotFoundException} and
 * {@link ValidationException}.
 */
package sh.corbie.admin.exception;
