package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.dao.ClienteDAO;
import cl.duoc.bitacora.dao.ClienteMySqlDAO;
import cl.duoc.bitacora.dao.ProductoDAO;
import cl.duoc.bitacora.dao.ProductoMySqlDAO;
import cl.duoc.bitacora.dao.VentaDAO;
import cl.duoc.bitacora.dao.VentaMySqlDAO;
import cl.duoc.bitacora.model.Cliente;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Producto;
import cl.duoc.bitacora.model.StockInsuficienteException;
import cl.duoc.bitacora.model.Venta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

public class RegistroVentaController {

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Producto> cmbProducto;
    @FXML private TextField txtStock;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtTotal;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    private final ClienteDAO clienteDAO = new ClienteMySqlDAO();
    private final ProductoDAO productoDAO = new ProductoMySqlDAO();
    private final VentaDAO ventaDAO = new VentaMySqlDAO();

    @FXML
    public void initialize() {
        configurarCombos();
        cargarDatos();
        txtNombre.setDisable(true);
        txtCorreo.setDisable(true);
        txtCantidad.textProperty().addListener((obs, anterior, nuevo) -> calcularTotal());
    }

    private void configurarCombos() {
        cmbCliente.setConverter(new StringConverter<>() {
            @Override public String toString(Cliente c) { return c == null ? "" : c.getNombre(); }
            @Override public Cliente fromString(String s) { return null; }
        });
        cmbProducto.setConverter(new StringConverter<>() {
            @Override public String toString(Producto p) { return p == null ? "" : p.getTitulo(); }
            @Override public Producto fromString(String s) { return null; }
        });
    }

    private void cargarDatos() {
        try {
            cmbCliente.getItems().setAll(clienteDAO.obtenerTodos());
            cmbProducto.getItems().setAll(productoDAO.obtenerTodos());
        } catch (PersistenciaException ex) {
            mostrarError("No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    @FXML
    private void onProductoSeleccionado(ActionEvent event) {
        Producto p = cmbProducto.getValue();
        if (p == null) return;
        txtStock.setText(String.valueOf(p.getStock()));
        txtPrecio.setText(String.valueOf(p.calcularPrecioFinal()));
        calcularTotal();
    }

    @FXML
    private void onClienteNuevo(ActionEvent event) {
        boolean nuevo = chkClienteNuevo.isSelected();
        cmbCliente.setDisable(nuevo);
        txtNombre.setDisable(!nuevo);
        txtCorreo.setDisable(!nuevo);
        if (nuevo) {
            cmbCliente.setValue(null);
        } else {
            txtNombre.clear();
            txtCorreo.clear();
        }
    }

    @FXML
    private void onRegistrarVenta(ActionEvent event) {
        if (!validar()) return;

        try {
            Producto producto = cmbProducto.getValue();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            Cliente cliente;
            if (chkClienteNuevo.isSelected()) {
                cliente = new Cliente(txtNombre.getText().trim(), txtCorreo.getText().trim());
                clienteDAO.insertar(cliente);
            } else {
                cliente = cmbCliente.getValue();
            }

            Venta venta = new Venta(cliente, producto, cantidad);
            ventaDAO.registrar(venta);

            mostrarInfo("Venta registrada correctamente.");
            limpiar();
            cargarDatos();
        } catch (StockInsuficienteException ex) {
            mostrarError("Stock insuficiente: " + ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError("Error al guardar: " + ex.getMessage());
        }
    }

    private boolean validar() {
        if (cmbProducto.getValue() == null) {
            mostrarError("Seleccione un producto.");
            return false;
        }
        if (chkClienteNuevo.isSelected()) {
            if (txtNombre.getText().isBlank() || txtCorreo.getText().isBlank()) {
                mostrarError("Ingrese nombre y correo del cliente nuevo.");
                return false;
            }
        } else if (cmbCliente.getValue() == null) {
            mostrarError("Seleccione un cliente.");
            return false;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) {
                mostrarError("La cantidad debe ser mayor a 0.");
                return false;
            }
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad debe ser un número entero.");
            return false;
        }
        return true;
    }

    private void calcularTotal() {
        Producto p = cmbProducto.getValue();
        if (p == null || txtCantidad.getText().isBlank()) {
            txtTotal.clear();
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            txtTotal.setText(String.valueOf(p.calcularPrecioFinal() * cantidad));
        } catch (NumberFormatException ex) {
            txtTotal.clear();
        }
    }

    private void limpiar() {
        cmbCliente.setValue(null);
        cmbProducto.setValue(null);
        txtStock.clear();
        txtPrecio.clear();
        txtCantidad.clear();
        txtTotal.clear();
        txtNombre.clear();
        txtCorreo.clear();
        chkClienteNuevo.setSelected(false);
        cmbCliente.setDisable(false);
        txtNombre.setDisable(true);
        txtCorreo.setDisable(true);
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}

