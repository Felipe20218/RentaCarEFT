package cl.duoc.rentacareft.model;

public abstract class Vehiculo implements Rentable {
    private String patente;
    private String marca;
    private String modelo;
    private int precioDia;
    private Cliente clienteArrendatario;

    public Vehiculo() {
    }

    public Vehiculo(String patente, String marca, String modelo, int precioDia) {
        this(patente, marca, modelo, precioDia, null);
    }

    public Vehiculo(String patente, String marca, String modelo, int precioDia, Cliente clienteArrendatario) {
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.precioDia = precioDia;
        this.clienteArrendatario = clienteArrendatario;
    }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getPrecioDia() { return precioDia; }
    public void setPrecioDia(int precioDia) { this.precioDia = precioDia; }

    public Cliente getClienteArrendatario() { return clienteArrendatario; }
    public void setClienteArrendatario(Cliente clienteArrendatario) { this.clienteArrendatario = clienteArrendatario; }

    public abstract String getTipoVehiculo();
    public abstract int getDatoExtra();

    public String getEstado() {
        return (clienteArrendatario == null) ? "Disponible" : "Arrendado a " + clienteArrendatario.getNombre();
    }
}