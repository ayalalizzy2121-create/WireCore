package hn.unah.choluteca.lab.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Fábrica centralizada de conexiones JDBC hacia MySQL 8.0.
 */
public final class ConexionBD {

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        DatabaseConfig cfg = DatabaseConfig.getInstance();
        return DriverManager.getConnection(cfg.getJdbcUrl(), cfg.getUser(), cfg.getPassword());
    }

    public static Optional<String> getConnectionError() {
        try (Connection conn = getConnection()) {
            if (conn != null && conn.isValid(3)) {
                return Optional.empty();
            }
            return Optional.of("La conexión no respondió como válida.");
        } catch (SQLException ex) {
            return Optional.of(ex.getMessage());
        }
    }

    public static boolean testConnection() {
        return getConnectionError().isEmpty();
    }
}
