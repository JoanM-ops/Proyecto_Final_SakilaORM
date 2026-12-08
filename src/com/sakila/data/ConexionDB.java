package com.sakila.data;

import com.sakila.util.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {

    /** Conexión compartida por toda la aplicación. */
    private static Connection connection;

    /** Constructor privado: no se instancia. */
    private ConexionDB() {
    }

    /**
     * Devuelve la conexión activa; la crea o la restablece si es necesario.
     *
     * @return conexión JDBC abierta
     * @throws SQLException si no se puede conectar (driver ausente, credenciales, servidor caído)
     */
    public static synchronized Connection get() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            String driver = Config.get("db.driver", "");
            if (!driver.isBlank()) {
                try {
                    Class.forName(driver.trim());
                } catch (ClassNotFoundException ex) {
                    throw new SQLException("Driver JDBC no encontrado: " + driver, ex);
                }
            }
            connection = DriverManager.getConnection(
                    Config.get("db.url", "jdbc:mysql://localhost:3306/sakila"),
                    Config.get("db.user", "root"),
                    Config.get("db.password", ""));
            connection.setAutoCommit(true);
        }
        return connection;
    }

    /**
     * Prueba la conexión.
     *
     * @return null si la conexión es correcta; de lo contrario el mensaje de error
     */
    public static String test() {
        try {
            get();
            return null;
        } catch (SQLException ex) {
            return ex.getMessage();
        }
    }

    /** Cierra la conexión compartida. */
    public static synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {
            // nada que hacer al cerrar
        } finally {
            connection = null;
            SchemaInfo.refresh();
        }
    }
}
