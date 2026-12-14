package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.Cliente;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Producto;
import cl.duoc.bitacora.model.StockInsuficienteException;
import cl.duoc.bitacora.model.Venta;
import cl.duoc.bitacora.repository.BitacoraRepository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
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

    private BitacoraRepository repository;
    private Venta ventaRegistrada;

    @FXML
    public void initialize() {
        configurarCombos();
        txtNombre.setDisable(true);
        txtCorreo.setDisable(true);
        txtCantidad.textProperty().addListener((obs, anterior, nuevo) -> calcularTotal());
    }

    // La ventana principal llama a este método al abrir la ventana de venta:
    // le pasa el Repository y, si había uno seleccionado, el producto elegido.
    public void iniciar(BitacoraRepository repository, Producto productoInicial) {
        this.repository = repository;
        cargarDatos();

        if (productoInicial != null) {
            for (Producto p : cmbProducto.getItems()) {
                if (p.getId() == productoInicial.getId()) {
                    cmbProducto.setValue(p);
                    break;
                }
            }
        }
    }

    // La ventana principal lo consulta al cerrarse esta ventana (null si no hubo venta)
    public Venta getVentaRegistrada() {
        return ventaRegistrada;
    }

    private void configurarCombos() {
        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getNombre() + " (" + c.getCorreo() + ")";
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });
        cmbProducto.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                return p == null ? "" : p.getTitulo() + " (" + p.getTipo() + ")";
            }

            @Override
            public Producto fromString(String s) {
                return null;
            }
        });
    }

    private void cargarDatos() {
        try {
            cmbCliente.getItems().setAll(repository.obtenerClientes());
            cmbProducto.getItems().setAll(repository.obtenerProductos());
        } catch (PersistenciaException ex) {
            mostrarError("No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    @FXML
    private void onProductoSeleccionado(ActionEvent event) {
        Producto p = cmbProducto.getValue();
        if (p == null) return;
        txtStock.setText(String.valueOf(p.getStock()));
        txtPrecio.setText(formatoPesos(p.calcularPrecioFinal()));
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

        Cliente nuevoCliente = null;
        try {
            Producto producto = cmbProducto.getValue();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            Cliente cliente;
            if (chkClienteNuevo.isSelected()) {
                nuevoCliente = new Cliente(txtNombre.getText().trim(), txtCorreo.getText().trim());
                repository.agregarCliente(nuevoCliente);
                cliente = nuevoCliente;
            } else {
                cliente = cmbCliente.getValue();
            }

            Venta venta = new Venta(cliente, producto, cantidad);
            repository.registrarVenta(venta);

            ventaRegistrada = venta;
            cerrar();
        } catch (StockInsuficienteException ex) {
            mostrarError(ex.getMessage());
            conservarClienteNuevo(nuevoCliente);
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
            conservarClienteNuevo(nuevoCliente);
        }
    }

    @FXML
    private void onCancelar(ActionEvent event) {
        cerrar();
    }

    private boolean validar() {
        Producto producto = cmbProducto.getValue();
        if (producto == null) {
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

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad debe ser un número entero.");
            return false;
        }
        if (cantidad <= 0) {
            mostrarError("La cantidad debe ser mayor que cero.");
            return false;
        }
        // Se revisa antes de guardar al cliente nuevo, para no dejarlo guardado si la venta no se puede hacer
        if (cantidad > producto.getStock()) {
            mostrarError("Stock insuficiente de \"" + producto.getTitulo() + "\": disponible "
                    + producto.getStock() + ", solicitado " + cantidad + ".");
            return false;
        }
        return true;
    }

    // Si el cliente nuevo ya quedó guardado pero la venta falló, se deja seleccionado
    // para que al reintentar no se intente guardar otra vez el mismo correo.
    private void conservarClienteNuevo(Cliente cliente) {
        if (cliente == null || cliente.getId() == 0) return;

        try {
            cmbCliente.getItems().setAll(repository.obtenerClientes());
        } catch (PersistenciaException ex) {
            mostrarError("No se pudo actualizar la lista de clientes: " + ex.getMessage());
            return;
        }
        for (Cliente c : cmbCliente.getItems()) {
            if (c.getId() == cliente.getId()) {
                cmbCliente.setValue(c);
                break;
            }
        }
        chkClienteNuevo.setSelected(false);
        cmbCliente.setDisable(false);
        txtNombre.clear();
        txtCorreo.clear();
        txtNombre.setDisable(true);
        txtCorreo.setDisable(true);
    }

    private void calcularTotal() {
        Producto p = cmbProducto.getValue();
        if (p == null || txtCantidad.getText().isBlank()) {
            txtTotal.clear();
            return;
        }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            txtTotal.setText(formatoPesos(p.calcularPrecioFinal() * cantidad));
        } catch (NumberFormatException ex) {
            txtTotal.clear();
        }
    }

    private String formatoPesos(double valor) {
        return String.format("$%,.0f", valor);
    }

    private void cerrar() {
        ((Stage) txtCantidad.getScene().getWindow()).close();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}

