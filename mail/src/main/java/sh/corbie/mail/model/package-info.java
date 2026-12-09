/**
 * The message model shared by the mail module's SMTP and MIME layers.
 *
 * <p>It defines the SMTP envelope ({@link sh.corbie.mail.model.Envelope}), the
 * message content ({@link sh.corbie.mail.model.Content}), addressing
 * ({@link sh.corbie.mail.model.MailboxAddress}, {@link sh.corbie.mail.model.Path},
 * and {@link sh.corbie.mail.model.Recipient}), header collections
 * ({@link sh.corbie.mail.model.Headers}), delivery parameters, trace fields, and
 * the outbound {@link sh.corbie.mail.model.MailBuilder}.
 */
package sh.corbie.mail.model;
