package cl.duoc.rentacareft.dao;

import cl.duoc.rentacareft.model.Vehiculo;
import java.sql.SQLException;
import java.util.List;

public interface VehiculoDAO {
    void guardar(Vehiculo vehiculo) throws SQLException;
    List<Vehiculo> listarTodos() throws SQLException;
    Vehiculo buscarPorPatente(String patente) throws SQLException;
    void actualizar(Vehiculo vehiculo) throws SQLException;
    void eliminar(String patente) throws SQLException;
}