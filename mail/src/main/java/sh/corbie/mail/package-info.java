/**
 * The core Corbie mail package for submitting messages over SMTP.
 *
 * <p>{@link sh.corbie.mail.SmtpClient} is the main entry point. Configure a
 * connection with {@link sh.corbie.mail.SmtpConfig}, send a message with
 * {@link sh.corbie.mail.SmtpClient#send(sh.corbie.mail.model.Mail)}, and
 * inspect the outcome through {@link sh.corbie.mail.SendResult}.
 *
 * <p>Message building and modeling live in {@code sh.corbie.mail.model},
 * MIME parsing and generation in {@code sh.corbie.mail.mime}, recipient
 * feedback in {@code sh.corbie.mail.feedback}, signed endpoint-call
 * and notification-webhook verification in {@code sh.corbie.mail.webhook}, and client notification
 * consumption in {@code sh.corbie.mail.notify}.
 */
package sh.corbie.mail;
