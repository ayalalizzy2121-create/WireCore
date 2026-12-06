package hn.unah.choluteca.lab.service;

import hn.unah.choluteca.lab.config.MailConfig;
import hn.unah.choluteca.lab.util.ValidationUtil;
import jakarta.mail.AuthenticationFailedException;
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
import java.net.UnknownHostException;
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
    private static final DateTimeFormatter FILE_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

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
            EmailResult result;
            try {
                result = enviarHtmlSincrono(toEmail, ccEmail, subject, htmlBody, previewPrefix);
            } catch (Throwable ex) {
                result = new EmailResult(false, null, null,
                        "Error inesperado al procesar el correo: "
                                + (ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName()));
            }
            if (onComplete != null) {
                onComplete.accept(result);
            }
        });
    }

    public EmailResult enviarHtmlSincrono(String toEmail, String ccEmail, String subject,
                                          String htmlBody, String previewPrefix) {
        if (toEmail == null || toEmail.isBlank()) {
            return new EmailResult(false, null, null,
                    "El destinatario no tiene correo electrónico registrado.");
        }
        if (!ValidationUtil.isValidEmail(toEmail)) {
            return new EmailResult(false, null, null,
                    "El correo del destinatario no tiene un formato válido: " + toEmail.trim());
        }

        MailConfig cfg = MailConfig.getInstance();

        if (!cfg.isSmtpReady()) {
            try {
                String fileName = (previewPrefix == null ? "correo" : previewPrefix)
                        + "_" + LocalDateTime.now().format(FILE_TS) + ".html";
                Path previewFile = htmlService.guardarHtml(PREVIEW_DIR, fileName, htmlBody);
                return new EmailResult(false, previewFile,
                        "SMTP desactivado · Vista previa HTML guardada (" + toEmail.trim() + "): " + previewFile.getFileName(),
                        null);
            } catch (IOException ex) {
                return new EmailResult(false, null, null,
                        "No se pudo guardar vista previa HTML del correo: " + ex.getMessage());
            }
        }

        try {
            Session session = buildMailSession(cfg);
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(cfg.getUsername(), cfg.getFromName(), "UTF-8"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail.trim()));
            if (ccEmail != null && !ccEmail.isBlank()
                    && ValidationUtil.isValidEmail(ccEmail)
                    && !ccEmail.trim().equalsIgnoreCase(toEmail.trim())) {
                msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(ccEmail.trim()));
            }
            msg.setSubject(subject, "UTF-8");
            msg.setContent(htmlBody, "text/html; charset=UTF-8");
            Transport.send(msg);

            return new EmailResult(true, null,
                    "Correo enviado vía SMTP a " + toEmail.trim(), null);
        } catch (MessagingException | UnsupportedEncodingException ex) {
            return new EmailResult(false, null, null, traducirErrorSmtp(ex, cfg, toEmail));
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
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        props.put("mail.smtp.ssl.trust", cfg.getHost());

        if ("465".equals(cfg.getPort())) {
            props.put("mail.smtp.ssl.enable", "true");
        } else if (cfg.isStarttls()) {
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }

        String rawPass = cfg.getPassword() == null ? "" : cfg.getPassword();
        String effectivePass = cfg.getHost() != null && cfg.getHost().toLowerCase().contains("gmail")
                ? rawPass.replaceAll("\\s+", "")
                : rawPass;

        if (cfg.isAuth()) {
            return Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(cfg.getUsername(), effectivePass);
                }
            });
        }
        return Session.getInstance(props);
    }

    private String traducirErrorSmtp(Exception ex, MailConfig cfg, String toEmail) {
        String raw = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        String lower = raw.toLowerCase();
        if (ex instanceof AuthenticationFailedException || lower.contains("535") || lower.contains("username and password")) {
            return "Autenticación SMTP rechazada para " + cfg.getUsername()
                    + ". En Gmail debe activar la verificación en 2 pasos y usar una Contraseña de aplicación de 16 caracteres (no la contraseña normal).";
        }
        if (ex.getCause() instanceof UnknownHostException || lower.contains("unknownhost")) {
            return "No se encontró el servidor SMTP '" + cfg.getHost() + "'. Verifique el nombre del servidor y su conexión a internet.";
        }
        if (lower.contains("timed out") || lower.contains("connect")) {
            return "No se pudo conectar con " + cfg.getHost() + ":" + cfg.getPort()
                    + ". Verifique el puerto (587 con STARTTLS o 465 con SSL) y su conexión/firewall.";
        }
        return "Error SMTP al enviar a " + toEmail.trim() + ": " + raw;
    }
}
