/**
 * The core Corbie mail package for submitting messages over SMTP or HTTPS.
 *
 * <p>{@link sh.corbie.mail.SmtpClient} submits over SMTP and
 * {@link sh.corbie.mail.HttpMailClient} submits raw messages over the HTTPS
 * endpoint. Configure SMTP with {@link sh.corbie.mail.SmtpConfig} or HTTPS with
 * {@link sh.corbie.mail.HttpMailConfig}, send a message, and inspect the outcome
 * through {@link sh.corbie.mail.SendResult}.
 *
 * <p>Message building and modeling live in {@code sh.corbie.mail.model},
 * MIME parsing and generation in {@code sh.corbie.mail.mime}, recipient
 * feedback in {@code sh.corbie.mail.feedback}, signed endpoint-call and
 * notification-webhook verification in {@code sh.corbie.mail.webhook}, and client
 * notification consumption in {@code sh.corbie.mail.notify}.
 */
package sh.corbie.mail;
