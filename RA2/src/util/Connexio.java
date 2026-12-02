package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Connexio {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/botiga";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "1234";

    private Connexio() {
    }

    public static Connection getConnection() throws SQLException {
        String url = config("DB_URL", "db.url", DEFAULT_URL);
        String usuari = config("DB_USER", "db.user", DEFAULT_USER);
        String contrasenya = config("DB_PASSWORD", "db.password", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, usuari, contrasenya);
    }

    private static String config(String variableEntorn, String propietat, String perDefecte) {
        String valor = System.getProperty(propietat);
        if (valor == null) {
            valor = System.getenv(variableEntorn);
        }
        return valor == null ? perDefecte : valor;
    }
}
