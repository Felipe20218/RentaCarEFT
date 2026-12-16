package cl.duoc.rentacareft.model;

public class Auto extends Vehiculo {
    private static final double SEGURO_DIARIO = 5000.0;
    private int cantidadPuertas;

    public Auto() {
        super();
    }

    public Auto(String patente, String marca, String modelo, int precioDia, int cantidadPuertas, Cliente clienteArrendatario) {
        super(patente, marca, modelo, precioDia, clienteArrendatario);
        this.cantidadPuertas = cantidadPuertas;
    }

    public int getCantidadPuertas() { return cantidadPuertas; }
    public void setCantidadPuertas(int cantidadPuertas) { this.cantidadPuertas = cantidadPuertas; }

    @Override
    public String getTipoVehiculo() {
        return "AUTO";
    }

    @Override
    public int getDatoExtra() {
        return cantidadPuertas;
    }

    @Override
    public double calcularTotalArriendo(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("La cantidad de días debe ser mayor a 0.");
        }
        return (getPrecioDia() * dias) + (SEGURO_DIARIO * dias);
    }

    @Override
    public String obtenerDetallePolimorfico() {
        return "Auto (" + cantidadPuertas + " puertas) - +$" + (int) SEGURO_DIARIO + "/día seguro";
    }
}