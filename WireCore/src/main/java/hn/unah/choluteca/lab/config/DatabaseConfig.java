package hn.unah.choluteca.lab.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Administra los parámetros de conexión a MySQL cargándolos desde {@code ./db.properties}
 * (si existe junto al proyecto) o desde los recursos del classpath.
 */
public final class DatabaseConfig {

    private static final String FILE_NAME = "db.properties";
    private static final Path EXTERNAL_PATH = Path.of(FILE_NAME);

    private volatile String host;
    private volatile String port;
    private volatile String database;
    private volatile String user;
    private volatile String password;

    private DatabaseConfig() {
        reload();
    }

    private static class Holder {
        private static final DatabaseConfig INSTANCE = new DatabaseConfig();
    }

    public static DatabaseConfig getInstance() {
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
            try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored) {
                // Usa valores por defecto si no se puede leer
            }
        }

        this.host = props.getProperty("db.host", "localhost").trim();
        this.port = props.getProperty("db.port", "3306").trim();
        this.database = props.getProperty("db.name", "lab_unah_choluteca").trim();
        this.user = props.getProperty("db.user", "root").trim();
        this.password = props.getProperty("db.password", "");
    }

    public synchronized void save(String host, String port, String database, String user, String password)
            throws IOException {
        String cleanHost = host == null ? "localhost" : host.trim();
        String cleanPort = port == null || port.isBlank() ? "3306" : port.trim();
        String cleanDb = database == null ? "" : database.trim();
        String cleanUser = user == null ? "" : user.trim();
        String cleanPass = password != null ? password : "";

        Properties props = new Properties();
        props.setProperty("db.host", cleanHost);
        props.setProperty("db.port", cleanPort);
        props.setProperty("db.name", cleanDb);
        props.setProperty("db.user", cleanUser);
        props.setProperty("db.password", cleanPass);

        try (OutputStream out = Files.newOutputStream(EXTERNAL_PATH)) {
            props.store(out, "Configuración de conexión MySQL - Laboratorio UNAH Choluteca");
        }

        this.host = cleanHost;
        this.port = cleanPort;
        this.database = cleanDb;
        this.user = cleanUser;
        this.password = cleanPass;
    }

    public synchronized String getJdbcUrl() {
        String h = stripUrlUnsafe(host, "localhost");
        String p = stripUrlUnsafe(port, "3306");
        String d = stripUrlUnsafe(database, "lab_unah_choluteca");
        return "jdbc:mysql://" + h + ":" + p + "/" + d
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Tegucigalpa"
                + "&characterEncoding=UTF-8&connectTimeout=5000&socketTimeout=15000";
    }

    private static String stripUrlUnsafe(String raw, String fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        String clean = raw.trim().replaceAll("[?&#/\\\\\\s]", "");
        return clean.isEmpty() ? fallback : clean;
    }

    public synchronized String getHost() {
        return host;
    }

    public synchronized String getPort() {
        return port;
    }

    public synchronized String getDatabase() {
        return database;
    }

    public synchronized String getUser() {
        return user;
    }

    public synchronized String getPassword() {
        return password;
    }
}
