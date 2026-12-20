package sh.corbie.admin.model;

/**
 * A listener's routing script.
 *
 * <p>A listener without a published revision uses the listener-type default:
 * submission listeners deliver through the shared pool, and MTA listeners drop
 * after acceptance.
 *
 * @param listenerId owning listener identifier
 * @param listenerType submission or MTA
 * @param bodyAccess whether the {@code mail.body} methods may read the spooled
 *                   message (MTA only). A script that uses {@code mail.body}
 *                   cannot be published or simulated while this is false, and
 *                   it cannot be turned off while the live script uses
 *                   {@code mail.body}.
 * @param published the currently published revision, when one exists
 */
public record ListenerScript(
        String listenerId,
        ListenerType listenerType,
        boolean bodyAccess,
        ScriptRevision published) {
}
