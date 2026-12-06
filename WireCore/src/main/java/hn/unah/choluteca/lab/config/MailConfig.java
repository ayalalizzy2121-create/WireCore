package hn.unah.choluteca.lab.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Administra la configuración SMTP de correo electrónico cargada desde {@code ./mail.properties}
 * (con respaldo en classpath).
 */
public final class MailConfig {

    private static final String FILE_NAME = "mail.properties";
    private static final Path EXTERNAL_PATH = Path.of(FILE_NAME);

    private boolean enabled;
    private String host;
    private String port;
    private boolean auth;
    private boolean starttls;
    private String username;
    private String password;
    private String fromName;

    private MailConfig() {
        reload();
    }

    private static class Holder {
        private static final MailConfig INSTANCE = new MailConfig();
    }

    public static MailConfig getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized void reload() {
        Properties props = new Properties();
        boolean loaded = false;

        if (Files.exists(EXTERNAL_PATH)) {
            try (InputStream in = Files.newInputStream(EXTERNAL_PATH)) {
                props.load(in);
                loaded = true;
            } catch (IOException ignored) {
                loaded = false;
            }
        }

        if (!loaded) {
            try (InputStream in = MailConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored) {
                // Usa valores por defecto
            }
        }

        this.enabled = Boolean.parseBoolean(props.getProperty("mail.enabled", "false").trim());
        this.host = props.getProperty("mail.smtp.host", "smtp.gmail.com").trim();
        this.port = props.getProperty("mail.smtp.port", "587").trim();
        this.auth = Boolean.parseBoolean(props.getProperty("mail.smtp.auth", "true").trim());
        this.starttls = Boolean.parseBoolean(props.getProperty("mail.smtp.starttls", "true").trim());
        this.username = props.getProperty("mail.username", "").trim();
        this.password = props.getProperty("mail.password", "");
        this.fromName = props.getProperty("mail.from.name", "Wire Core - Lab UNAH Choluteca").trim();
    }

    public synchronized void save(boolean enabled, String host, String port, boolean auth,
                                  boolean starttls, String username, String password, String fromName)
            throws IOException {
        this.enabled = enabled;
        this.host = host == null ? "" : host.trim();
        this.port = port == null ? "587" : port.trim();
        this.auth = auth;
        this.starttls = starttls;
        this.username = username == null ? "" : username.trim();
        this.password = password == null ? "" : password;
        this.fromName = (fromName == null || fromName.isBlank())
                ? "Wire Core - Lab UNAH Choluteca"
                : fromName.trim();

        Properties props = new Properties();
        props.setProperty("mail.enabled", String.valueOf(this.enabled));
        props.setProperty("mail.smtp.host", this.host);
        props.setProperty("mail.smtp.port", this.port);
        props.setProperty("mail.smtp.auth", String.valueOf(this.auth));
        props.setProperty("mail.smtp.starttls", String.valueOf(this.starttls));
        props.setProperty("mail.username", this.username);
        props.setProperty("mail.password", this.password);
        props.setProperty("mail.from.name", this.fromName);

        try (OutputStream out = Files.newOutputStream(EXTERNAL_PATH)) {
            props.store(out, "Configuración SMTP Wire Core - UNAH Choluteca");
        }
    }

    public boolean isSmtpReady() {
        return enabled && !host.isBlank() && !port.isBlank() && !username.isBlank() && !password.isBlank();
    }

    public boolean isEnabled() { return enabled; }
    public String getHost() { return host; }
    public String getPort() { return port; }
    public boolean isAuth() { return auth; }
    public boolean isStarttls() { return starttls; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFromName() { return fromName; }
}
