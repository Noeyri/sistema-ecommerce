package com.mycompany.sistema.ecommerce.conexion;

import com.mycompany.sistema.ecommerce.util.ConfigLoader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionPostgres {

    private static final String URL;
    private static final String USUARIO;
    private static final String PASSWORD;

    static {
        URL = "jdbc:postgresql://"
                + ConfigLoader.get("db.postgres.host", "localhost")
                + ":" + ConfigLoader.get("db.postgres.port", "5432")
                + "/" + ConfigLoader.get("db.postgres.database", "ecommerce");
        USUARIO = ConfigLoader.get("db.postgres.user", "postgres");
        PASSWORD = ConfigLoader.get("db.postgres.password", "admin");

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("No se encontro el driver JDBC de PostgreSQL en el classpath", e);
        }
    }

    private ConexionPostgres() {
        // Clase utilitaria: no se instancia
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}