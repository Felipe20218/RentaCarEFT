package cl.duoc.rentacareft.controller;

import cl.duoc.rentacareft.model.Auto;
import cl.duoc.rentacareft.model.Cliente;
import cl.duoc.rentacareft.model.Motocicleta;
import cl.duoc.rentacareft.model.Vehiculo;
import cl.duoc.rentacareft.repository.VehiculoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtPatente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecioDia;
    @FXML private Label lblDatoExtra;
    @FXML private TextField txtDatoExtra;

    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtLicenciaCliente;

    @FXML private TextField txtBuscarPatente;
    @FXML private TableView<Vehiculo> tblVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Number> colPrecio;
    @FXML private TableColumn<Vehiculo, String> colDetalle;
    @FXML private TableColumn<Vehiculo, String> colEstado;

    @FXML private TextField txtDiasSimulacion;
    @FXML private Label lblResultadoSimulacion;

    private final VehiculoRepository repository = new VehiculoRepository();
    private final ObservableList<Vehiculo> listaVehiculos = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("AUTO", "MOTO"));
        cmbTipo.setValue("AUTO");

        colPatente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatente()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoVehiculo()));
        colMarca.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMarca()));
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModelo()));
        colPrecio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPrecioDia()));
        colDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().obtenerDetallePolimorfico()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));

        tblVehiculos.setItems(listaVehiculos);

        tblVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarFormulario(seleccionado);
            }
        });

        cargarTabla();
    }

    @FXML
    private void onCambioTipo() {
        if ("AUTO".equals(cmbTipo.getValue())) {
            lblDatoExtra.setText("Cantidad de Puertas:");
            txtDatoExtra.setPromptText("Ej: 4");
        } else {
            lblDatoExtra.setText("Cilindrada (cc):");
            txtDatoExtra.setPromptText("Ej: 300");
        }
    }

    @FXML
    private void onRegistrar() {
        try {
            Vehiculo nuevo = construirVehiculoDesdeFormulario();
            repository.registrarVehiculo(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                    "Vehículo " + nuevo.getPatente() + " registrado correctamente en MySQL.");
            onLimpiar();
            cargarTabla();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Registrar", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        try {
            Vehiculo actualizado = construirVehiculoDesdeFormulario();
            repository.actualizarVehiculo(actualizado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                    "Datos del vehículo " + actualizado.getPatente() + " actualizados.");
            cargarTabla();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Actualizar", e.getMessage());
        }
    }

    @FXML
    private void onLiberar() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione un vehículo de la tabla para devolverlo.");
            return;
        }
        try {
            seleccionado.setClienteArrendatario(null);
            repository.actualizarVehiculo(seleccionado);
            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtLicenciaCliente.clear();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Vehículo Disponible",
                    "El vehículo " + seleccionado.getPatente() + " ha quedado disponible.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        String patente = (seleccionado != null) ? seleccionado.getPatente() : txtPatente.getText().trim();

        if (patente.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione un vehículo o ingrese su patente.");
            return;
        }
        try {
            repository.eliminarVehiculo(patente);
            onLimpiar();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado",
                    "Vehículo " + patente.toUpperCase() + " eliminado de la base de datos.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        String patente = txtBuscarPatente.getText().trim();
        if (patente.isEmpty()) {
            cargarTabla();
            return;
        }
        try {
            Vehiculo v = repository.buscarPorPatente(patente);
            listaVehiculos.clear();
            if (v != null) {
                listaVehiculos.add(v);
                cargarFormulario(v);
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados",
                        "No se encontró ningún vehículo con patente " + patente.toUpperCase());
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Búsqueda", e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        txtBuscarPatente.clear();
        cargarTabla();
    }

    @FXML
    private void onCalcularArriendo() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione un vehículo",
                    "Haga clic sobre un vehículo en la tabla para simular su arriendo.");
            return;
        }
        try {
            int dias = Integer.parseInt(txtDiasSimulacion.getText().trim());
            if (dias <= 0) {
                throw new IllegalArgumentException("Los días deben ser mayores a 0.");
            }
            double total = seleccionado.calcularTotalArriendo(dias);
            lblResultadoSimulacion.setText("Total (" + dias + " días): " + formatoCLP.format(total)
                    + " [" + seleccionado.obtenerDetallePolimorfico() + "]");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Dato inválido", "Ingrese un número entero válido de días.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        txtPatente.clear();
        cmbTipo.setValue("AUTO");
        onCambioTipo();
        txtMarca.clear();
        txtModelo.clear();
        txtPrecioDia.clear();
        txtDatoExtra.clear();
        txtRutCliente.clear();
        txtNombreCliente.clear();
        txtLicenciaCliente.clear();
        tblVehiculos.getSelectionModel().clearSelection();
    }

    private Vehiculo construirVehiculoDesdeFormulario() {
        String patente = txtPatente.getText().trim().toUpperCase();
        String tipo = cmbTipo.getValue();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String precioStr = txtPrecioDia.getText().trim();
        String extraStr = txtDatoExtra.getText().trim();

        if (patente.isEmpty() || marca.isEmpty() || modelo.isEmpty() || precioStr.isEmpty() || extraStr.isEmpty()) {
            throw new IllegalArgumentException("Todos los campos del vehículo son obligatorios.");
        }

        int precioDia;
        int datoExtra;
        try {
            precioDia = Integer.parseInt(precioStr);
            datoExtra = Integer.parseInt(extraStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Precio por día y puertas/cilindrada deben ser números enteros.");
        }

        if (precioDia <= 0 || datoExtra <= 0) {
            throw new IllegalArgumentException("El precio y las puertas/cilindrada deben ser mayores a cero.");
        }

        Cliente cliente = null;
        String rut = txtRutCliente.getText().trim();
        String nombre = txtNombreCliente.getText().trim();
        String licencia = txtLicenciaCliente.getText().trim();

        if (!rut.isEmpty() || !nombre.isEmpty() || !licencia.isEmpty()) {
            if (rut.isEmpty() || nombre.isEmpty() || licencia.isEmpty()) {
                throw new IllegalArgumentException("Para asignar un arriendo debe completar RUT, Nombre y Licencia del cliente.");
            }
            cliente = new Cliente(rut, nombre, licencia);
        }

        if ("AUTO".equals(tipo)) {
            return new Auto(patente, marca, modelo, precioDia, datoExtra, cliente);
        } else {
            return new Motocicleta(patente, marca, modelo, precioDia, datoExtra, cliente);
        }
    }

    private void cargarFormulario(Vehiculo v) {
        txtPatente.setText(v.getPatente());
        cmbTipo.setValue(v.getTipoVehiculo());
        onCambioTipo();
        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtPrecioDia.setText(String.valueOf(v.getPrecioDia()));
        txtDatoExtra.setText(String.valueOf(v.getDatoExtra()));

        if (v.getClienteArrendatario() != null) {
            txtRutCliente.setText(v.getClienteArrendatario().getRut());
            txtNombreCliente.setText(v.getClienteArrendatario().getNombre());
            txtLicenciaCliente.setText(v.getClienteArrendatario().getLicencia());
        } else {
            txtRutCliente.clear();
            txtNombreCliente.clear();
            txtLicenciaCliente.clear();
        }
    }

    private void cargarTabla() {
        try {
            List<Vehiculo> todos = repository.obtenerTodos();
            listaVehiculos.setAll(todos);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión MySQL",
                    "No se pudo cargar la flota desde MySQL: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}