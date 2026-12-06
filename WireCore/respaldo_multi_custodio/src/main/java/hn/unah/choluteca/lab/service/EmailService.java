package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.config.MailConfig;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Servicio de envío de correos HTML mediante Jakarta Mail (SMTP TLS/SSL) con respaldo automático
 * en archivos HTML de vista previa cuando SMTP aún no está habilitado.
 */
public final class EmailService {

    public record EmailResult(boolean enviadoPorSmtp, Path archivoVistaPrevia, String mensaje, String error) {
        public boolean esExitoso() {
            return error == null;
        }
    }

    private static final Path PREVIEW_DIR = Path.of("correos_generados");
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static final ExecutorService MAIL_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "wirecore-mail-worker");
        t.setDaemon(true);
        return t;
    });

    private final HtmlTemplateService htmlService;

    public EmailService(HtmlTemplateService htmlService) {
        this.htmlService = htmlService;
    }

    public void enviarHtmlAsync(String toEmail, String ccEmail, String subject,
                                String htmlBody, String previewPrefix,
                                Consumer<EmailResult> onComplete) {
        MAIL_EXECUTOR.submit(() -> {
            EmailResult result = enviarHtmlSincrono(toEmail, ccEmail, subject, htmlBody, previewPrefix);
            if (onComplete != null) {
                onComplete.accept(result);
            }
        });
    }

    public EmailResult enviarHtmlSincrono(String toEmail, String ccEmail, String subject,
                                          String htmlBody, String previewPrefix) {
        MailConfig cfg = MailConfig.getInstance();

        if (!cfg.isSmtpReady()) {
            try {
                String fileName = (previewPrefix == null ? "correo" : previewPrefix)
                        + "_" + LocalDateTime.now().format(FILE_TS) + ".html";
                Path previewFile = htmlService.guardarHtml(PREVIEW_DIR, fileName, htmlBody);
                String destinoInfo = (toEmail == null || toEmail.isBlank()) ? "sin destinatario" : toEmail;
                return new EmailResult(false, previewFile,
                        "SMTP desactivado · Vista previa HTML guardada (" + destinoInfo + "): " + previewFile.getFileName(),
                        null);
            } catch (IOException ex) {
                return new EmailResult(false, null, null,
                        "No se pudo guardar vista previa HTML del correo: " + ex.getMessage());
            }
        }

        if (toEmail == null || toEmail.isBlank()) {
            return new EmailResult(false, null, null,
                    "El destinatario no tiene correo electrónico registrado.");
        }

        try {
            Session session = buildMailSession(cfg);
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(cfg.getUsername(), cfg.getFromName(), "UTF-8"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail.trim()));
            if (ccEmail != null && !ccEmail.isBlank() && !ccEmail.trim().equalsIgnoreCase(toEmail.trim())) {
                msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(ccEmail.trim()));
            }
            msg.setSubject(subject, "UTF-8");
            msg.setContent(htmlBody, "text/html; charset=UTF-8");
            Transport.send(msg);

            return new EmailResult(true, null,
                    "Correo enviado vía SMTP a " + toEmail.trim(), null);
        } catch (MessagingException | UnsupportedEncodingException ex) {
            return new EmailResult(false, null, null,
                    "Error SMTP al enviar a " + toEmail + ": " + ex.getMessage());
        }
    }

    private Session buildMailSession(MailConfig cfg) {
        Properties props = new Properties();
        props.put("mail.smtp.host", cfg.getHost());
        props.put("mail.smtp.port", cfg.getPort());
        props.put("mail.smtp.auth", String.valueOf(cfg.isAuth()));
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        if ("465".equals(cfg.getPort())) {
            props.put("mail.smtp.ssl.enable", "true");
        } else if (cfg.isStarttls()) {
            props.put("mail.smtp.starttls.enable", "true");
        }

        if (cfg.isAuth()) {
            return Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(cfg.getUsername(), cfg.getPassword());
                }
            });
        }
        return Session.getInstance(props);
    }
}
