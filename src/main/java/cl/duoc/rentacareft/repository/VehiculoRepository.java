package cl.duoc.rentacareft.repository;

import cl.duoc.rentacareft.dao.VehiculoDAO;
import cl.duoc.rentacareft.dao.VehiculoDAOImpl;
import cl.duoc.rentacareft.model.Vehiculo;

import java.sql.SQLException;
import java.util.List;

public class VehiculoRepository {
    private final VehiculoDAO vehiculoDAO;

    public VehiculoRepository() {
        this.vehiculoDAO = new VehiculoDAOImpl();
    }

    public void registrarVehiculo(Vehiculo vehiculo) throws Exception {
        if (vehiculoDAO.buscarPorPatente(vehiculo.getPatente()) != null) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la patente " + vehiculo.getPatente());
        }
        vehiculoDAO.guardar(vehiculo);
    }

    public List<Vehiculo> obtenerTodos() throws SQLException {
        return vehiculoDAO.listarTodos();
    }

    public Vehiculo buscarPorPatente(String patente) throws SQLException {
        return vehiculoDAO.buscarPorPatente(patente);
    }

    public void actualizarVehiculo(Vehiculo vehiculo) throws SQLException {
        vehiculoDAO.actualizar(vehiculo);
    }

    public void eliminarVehiculo(String patente) throws SQLException {
        vehiculoDAO.eliminar(patente);
    }
}