package cl.duoc.rentacareft.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:rentacar.db";

    public static Connection obtenerConexion() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        crearTablasSiNoExisten(conn);
        return conn;
    }

    private static void crearTablasSiNoExisten(Connection conn) throws SQLException {
        String sqlCliente = "CREATE TABLE IF NOT EXISTS cliente (" +
                "rut VARCHAR(15) PRIMARY KEY, " +
                "nombre VARCHAR(100) NOT NULL, " +
                "licencia VARCHAR(30) NOT NULL)";

        String sqlVehiculo = "CREATE TABLE IF NOT EXISTS vehiculo (" +
                "patente VARCHAR(15) PRIMARY KEY, " +
                "tipo_vehiculo VARCHAR(20) NOT NULL, " +
                "marca VARCHAR(50) NOT NULL, " +
                "modelo VARCHAR(50) NOT NULL, " +
                "precio_dia INT NOT NULL, " +
                "dato_extra INT NOT NULL, " +
                "rut_cliente VARCHAR(15), " +
                "FOREIGN KEY (rut_cliente) REFERENCES cliente(rut))";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCliente);
            stmt.execute(sqlVehiculo);
        }
    }
}