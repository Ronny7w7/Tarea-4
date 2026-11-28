package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Patron SINGLETON: una unica instancia que administra la conexion a MySQL. */
public class ConexionDB {
    // ====== CONFIGURA AQUI TUS DATOS DE MYSQL ======
    private static final String SERVIDOR = "jdbc:mysql://localhost:3306/";
    private static final String BASE_DATOS = "tarea4_db";
    private static final String USUARIO = "root";
    private static final String CLAVE = "Estudi@nteMeritorio1-";
    // ================================================

    private static ConexionDB instancia;
    private Connection conexion;

    private ConexionDB() { }

    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    public synchronized Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            // Crea la base de datos si no existe
            try (Connection tmp = DriverManager.getConnection(
                    SERVIDOR + "?serverTimezone=UTC", USUARIO, CLAVE);
                 Statement st = tmp.createStatement()) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + BASE_DATOS);
            }
            conexion = DriverManager.getConnection(
                    SERVIDOR + BASE_DATOS + "?serverTimezone=UTC", USUARIO, CLAVE);
            crearTabla();
        }
        return conexion;
    }

    private void crearTabla() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS usuarios ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "nombre_usuario VARCHAR(50) NOT NULL UNIQUE,"
                + "nombre VARCHAR(60) NOT NULL,"
                + "apellido VARCHAR(60) NOT NULL,"
                + "telefono VARCHAR(20) NOT NULL,"
                + "correo VARCHAR(100) NOT NULL,"
                + "password VARCHAR(64) NOT NULL)";
        try (Statement st = conexion.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
