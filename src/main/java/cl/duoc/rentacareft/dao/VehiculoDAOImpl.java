package cl.duoc.rentacareft.dao;

import cl.duoc.rentacareft.conexion.ConexionBD;
import cl.duoc.rentacareft.model.Auto;
import cl.duoc.rentacareft.model.Cliente;
import cl.duoc.rentacareft.model.Motocicleta;
import cl.duoc.rentacareft.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements VehiculoDAO {

    @Override
    public void guardar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO vehiculo (patente, tipo_vehiculo, marca, modelo, precio_dia, dato_extra, rut_cliente) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                String rutCliente = null;
                if (v.getClienteArrendatario() != null) {
                    guardarOActualizarCliente(conn, v.getClienteArrendatario());
                    rutCliente = v.getClienteArrendatario().getRut();
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, v.getPatente().toUpperCase());
                    ps.setString(2, v.getTipoVehiculo());
                    ps.setString(3, v.getMarca());
                    ps.setString(4, v.getModelo());
                    ps.setInt(5, v.getPrecioDia());
                    ps.setInt(6, v.getDatoExtra());
                    if (rutCliente != null) {
                        ps.setString(7, rutCliente);
                    } else {
                        ps.setNull(7, Types.VARCHAR);
                    }
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT v.*, c.nombre AS nombre_cliente, c.licencia AS licencia_cliente " +
                "FROM vehiculo v LEFT JOIN cliente c ON v.rut_cliente = c.rut ORDER BY v.patente";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearVehiculo(rs));
            }
        }
        return lista;
    }

    @Override
    public Vehiculo buscarPorPatente(String patente) throws SQLException {
        String sql = "SELECT v.*, c.nombre AS nombre_cliente, c.licencia AS licencia_cliente " +
                "FROM vehiculo v LEFT JOIN cliente c ON v.rut_cliente = c.rut WHERE v.patente = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patente.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearVehiculo(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE vehiculo SET tipo_vehiculo = ?, marca = ?, modelo = ?, precio_dia = ?, dato_extra = ?, rut_cliente = ? " +
                "WHERE patente = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                String rutCliente = null;
                if (v.getClienteArrendatario() != null) {
                    guardarOActualizarCliente(conn, v.getClienteArrendatario());
                    rutCliente = v.getClienteArrendatario().getRut();
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, v.getTipoVehiculo());
                    ps.setString(2, v.getMarca());
                    ps.setString(3, v.getModelo());
                    ps.setInt(4, v.getPrecioDia());
                    ps.setInt(5, v.getDatoExtra());
                    if (rutCliente != null) {
                        ps.setString(6, rutCliente);
                    } else {
                        ps.setNull(6, Types.VARCHAR);
                    }
                    ps.setString(7, v.getPatente().toUpperCase());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void eliminar(String patente) throws SQLException {
        String sql = "DELETE FROM vehiculo WHERE patente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patente.toUpperCase());
            ps.executeUpdate();
        }
    }

    private void guardarOActualizarCliente(Connection conn, Cliente c) throws SQLException {
        String sqlBuscar = "SELECT rut FROM cliente WHERE rut = ?";
        boolean existe = false;

        try (PreparedStatement psBuscar = conn.prepareStatement(sqlBuscar)) {
            psBuscar.setString(1, c.getRut());
            try (ResultSet rs = psBuscar.executeQuery()) {
                existe = rs.next();
            }
        }

        if (existe) {
            String sqlUpdate = "UPDATE cliente SET nombre = ?, licencia = ? WHERE rut = ?";
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdate)) {
                psUpd.setString(1, c.getNombre());
                psUpd.setString(2, c.getLicencia());
                psUpd.setString(3, c.getRut());
                psUpd.executeUpdate();
            }
        } else {
            String sqlInsert = "INSERT INTO cliente (rut, nombre, licencia) VALUES (?, ?, ?)";
            try (PreparedStatement psIns = conn.prepareStatement(sqlInsert)) {
                psIns.setString(1, c.getRut());
                psIns.setString(2, c.getNombre());
                psIns.setString(3, c.getLicencia());
                psIns.executeUpdate();
            }
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        String patente = rs.getString("patente");
        String tipo = rs.getString("tipo_vehiculo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int precioDia = rs.getInt("precio_dia");
        int datoExtra = rs.getInt("dato_extra");
        String rutCliente = rs.getString("rut_cliente");

        Cliente cliente = null;
        if (rutCliente != null && !rutCliente.isBlank()) {
            cliente = new Cliente(
                    rutCliente,
                    rs.getString("nombre_cliente"),
                    rs.getString("licencia_cliente")
            );
        }

        if ("AUTO".equalsIgnoreCase(tipo)) {
            return new Auto(patente, marca, modelo, precioDia, datoExtra, cliente);
        } else {
            return new Motocicleta(patente, marca, modelo, precioDia, datoExtra, cliente);
        }
    }
}