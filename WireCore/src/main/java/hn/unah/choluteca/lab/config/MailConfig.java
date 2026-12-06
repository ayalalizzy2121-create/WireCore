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

    private volatile boolean enabled;
    private volatile String host;
    private volatile String port;
    private volatile boolean auth;
    private volatile boolean starttls;
    private volatile String username;
    private volatile String password;
    private volatile String fromName;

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
        this.fromName = props.getProperty("mail.from.name", "WireCore - Lab UNAH Choluteca").trim();
    }

    public synchronized void save(boolean enabled, String host, String port, boolean auth,
                                  boolean starttls, String username, String password, String fromName)
            throws IOException {
        String cleanHost = host == null ? "" : host.trim();
        String cleanPort = (port == null || port.isBlank()) ? "587" : port.trim();
        String cleanUser = username == null ? "" : username.trim();
        String cleanPass = password == null ? "" : password;
        String cleanFrom = (fromName == null || fromName.isBlank())
                ? "WireCore - Lab UNAH Choluteca"
                : fromName.trim();

        Properties props = new Properties();
        props.setProperty("mail.enabled", String.valueOf(enabled));
        props.setProperty("mail.smtp.host", cleanHost);
        props.setProperty("mail.smtp.port", cleanPort);
        props.setProperty("mail.smtp.auth", String.valueOf(auth));
        props.setProperty("mail.smtp.starttls", String.valueOf(starttls));
        props.setProperty("mail.username", cleanUser);
        props.setProperty("mail.password", cleanPass);
        props.setProperty("mail.from.name", cleanFrom);

        try (OutputStream out = Files.newOutputStream(EXTERNAL_PATH)) {
            props.store(out, "Configuración SMTP WireCore - UNAH Choluteca");
        }

        this.enabled = enabled;
        this.host = cleanHost;
        this.port = cleanPort;
        this.auth = auth;
        this.starttls = starttls;
        this.username = cleanUser;
        this.password = cleanPass;
        this.fromName = cleanFrom;
    }

    public synchronized boolean isSmtpReady() {
        return enabled && !host.isBlank() && !port.isBlank() && !username.isBlank()
                && (!auth || !password.isBlank());
    }

    public synchronized boolean isEnabled() { return enabled; }
    public synchronized String getHost() { return host; }
    public synchronized String getPort() { return port; }
    public synchronized boolean isAuth() { return auth; }
    public synchronized boolean isStarttls() { return starttls; }
    public synchronized String getUsername() { return username; }
    public synchronized String getPassword() { return password; }
    public synchronized String getFromName() { return fromName; }
}
