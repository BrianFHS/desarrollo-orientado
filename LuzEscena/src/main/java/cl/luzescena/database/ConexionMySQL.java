package cl.luzescena.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMySQL {
    private static final String URL =
            "jdbc:mysql://localhost:3306/luz_escena";
    private static final String USUARIO = "alumno_java";
    private static final String CLAVE = "duoc2026";

    private ConexionMySQL() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
