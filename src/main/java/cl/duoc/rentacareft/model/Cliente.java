package cl.duoc.rentacareft.model;

public class Cliente {
    private String rut;
    private String nombre;
    private String licencia;

    public Cliente() {
    }

    public Cliente(String rut, String nombre, String licencia) {
        this.rut = rut;
        this.nombre = nombre;
        this.licencia = licencia;
    }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getLicencia() { return licencia; }
    public void setLicencia(String licencia) { this.licencia = licencia; }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}