package cl.duoc.rentacareft.model;

public interface Rentable {
    double calcularTotalArriendo(int dias);
    String obtenerDetallePolimorfico();
}