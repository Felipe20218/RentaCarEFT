package cl.duoc.rentacareft.model;

public class Motocicleta extends Vehiculo {
    private static final int DIAS_PARA_DESCUENTO = 5;
    private static final double FACTOR_DESCUENTO = 0.90;
    private int cilindrada;

    public Motocicleta() {
        super();
    }

    public Motocicleta(String patente, String marca, String modelo, int precioDia, int cilindrada, Cliente clienteArrendatario) {
        super(patente, marca, modelo, precioDia, clienteArrendatario);
        this.cilindrada = cilindrada;
    }

    public int getCilindrada() { return cilindrada; }
    public void setCilindrada(int cilindrada) { this.cilindrada = cilindrada; }

    @Override
    public String getTipoVehiculo() {
        return "MOTO";
    }

    @Override
    public int getDatoExtra() {
        return cilindrada;
    }

    @Override
    public double calcularTotalArriendo(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("La cantidad de días debe ser mayor a 0.");
        }
        double subtotal = getPrecioDia() * dias;
        return (dias > DIAS_PARA_DESCUENTO) ? subtotal * FACTOR_DESCUENTO : subtotal;
    }

    @Override
    public String obtenerDetallePolimorfico() {
        int porcentajeDescuento = (int) Math.round((1.0 - FACTOR_DESCUENTO) * 100);
        return "Moto (" + cilindrada + " cc) - " + porcentajeDescuento + "% desc. (> " + DIAS_PARA_DESCUENTO + " días)";
    }
}