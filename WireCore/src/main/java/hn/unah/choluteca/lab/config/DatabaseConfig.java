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

    private String host;
    private String port;
    private String database;
    private String user;
    private String password;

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
        this.host = host.trim();
        this.port = port.trim();
        this.database = database.trim();
        this.user = user.trim();
        this.password = password != null ? password : "";

        Properties props = new Properties();
        props.setProperty("db.host", this.host);
        props.setProperty("db.port", this.port);
        props.setProperty("db.name", this.database);
        props.setProperty("db.user", this.user);
        props.setProperty("db.password", this.password);

        try (OutputStream out = Files.newOutputStream(EXTERNAL_PATH)) {
            props.store(out, "Configuración de conexión MySQL - Laboratorio UNAH Choluteca");
        }
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Tegucigalpa&characterEncoding=UTF-8";
    }

    public String getHost() {
        return host;
    }

    public String getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }
}
