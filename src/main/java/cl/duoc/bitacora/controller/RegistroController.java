package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.Comic;
import cl.duoc.bitacora.model.Libro;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Periodico;
import cl.duoc.bitacora.model.Producto;
import cl.duoc.bitacora.model.Venta;
import cl.duoc.bitacora.repository.BitacoraRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class RegistroController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtStock;

    @FXML private GridPane boxLibro;
    @FXML private TextField txtAutor;

    @FXML private GridPane boxComic;
    @FXML private TextField txtSerie;
    @FXML private TextField txtNumeroEdicion;

    @FXML private GridPane boxPeriodico;
    @FXML private TextField txtNombreDiario;
    @FXML private CheckBox chkEdicionRescatada;

    @FXML private TextField txtBuscar;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colTitulo;
    @FXML private TableColumn<Producto, Integer> colAnio;
    @FXML private TableColumn<Producto, Double> colPrecioBase;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Double> colPrecioFinal;

    private BitacoraRepository repository;
    private final ObservableList<Producto> todos = FXCollections.observableArrayList();
    private final ObservableList<Producto> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        repository = new BitacoraRepository();

        cmbTipo.getItems().setAll(Libro.TIPO, Comic.TIPO, Periodico.TIPO);
        cmbTipo.getSelectionModel().selectFirst();
        mostrarCamposTipo();

        colId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colAnio.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getAnio()));
        colPrecioBase.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getPrecioBase()));
        colStock.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getStock()));
        colPrecioFinal.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().calcularPrecioFinal()));
        formatearPrecio(colPrecioBase);
        formatearPrecio(colPrecioFinal);
        tablaProductos.setItems(datosTabla);

        tablaProductos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarSeleccionEnFormulario(seleccionado);
                    }
                });

        // Filtro en vivo: se aplica cada vez que cambia el texto, sin botón
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        cargarProductos();
    }

    @FXML
    private void onTipoSeleccionado(ActionEvent event) {
        mostrarCamposTipo();
    }

    @FXML
    private void onRegistrar(ActionEvent event) {
        if (tablaProductos.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un producto seleccionado. Use Editar para modificarlo "
                    + "o Limpiar para registrar uno nuevo.");
            return;
        }
        if (!validarFormulario()) return;

        try {
            repository.agregarProducto(crearProducto());
            cargarProductos();
            limpiarFormulario();
            mostrarInfo("Producto registrado correctamente.");
        } catch (NumberFormatException ex) {
            mostrarError("Año, precio base, stock y número de edición deben ser números.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError("Error al guardar: " + ex.getMessage());
        }
    }

    @FXML
    private void onConsultar(ActionEvent event) {
        txtBuscar.clear();
        cargarProductos();
    }

    @FXML
    private void onEditar(ActionEvent event) {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un producto de la tabla para editarlo.");
            return;
        }
        if (!validarFormulario()) return;

        try {
            // Se construye un producto nuevo con los datos del formulario: si algún valor
            // no es válido, falla aquí y el producto de la tabla queda intacto.
            Producto actualizado = crearProducto();
            actualizado.setId(seleccionado.getId());

            repository.actualizarProducto(actualizado);
            cargarProductos();
            limpiarFormulario();
            mostrarInfo("Producto actualizado.");
        } catch (NumberFormatException ex) {
            mostrarError("Año, precio base, stock y número de edición deben ser números.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError("Error al actualizar: " + ex.getMessage());
        }
    }

    @FXML
    private void onEliminar(ActionEvent event) {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un producto de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el producto \"" + seleccionado.getTitulo() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            repository.eliminarProducto(seleccionado.getId());
            cargarProductos();
            limpiarFormulario();
        } catch (PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onLimpiar(ActionEvent event) {
        limpiarFormulario();
    }

    @FXML
    private void onRegistrarVenta(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ventas.fxml"));
            Parent raiz = loader.load();

            // Datos que la ventana principal le pasa a la de venta
            RegistroVentaController controlador = loader.getController();
            controlador.iniciar(repository, tablaProductos.getSelectionModel().getSelectedItem());

            Stage ventana = new Stage();
            ventana.setTitle("Registrar venta");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaProductos.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            // Datos que la ventana de venta le devuelve a la principal
            Venta venta = controlador.getVentaRegistrada();
            cargarProductos();
            if (venta != null) {
                mostrarInfo("Venta registrada: " + venta.getCantidad() + " x \""
                        + venta.getProducto().getTitulo() + "\" para "
                        + venta.getCliente().getNombre() + ".\nTotal: "
                        + formatoPesos(venta.calcularTotal()));
            }
        } catch (IOException ex) {
            mostrarError("No se pudo abrir la ventana de venta.");
        }
    }

    private void cargarProductos() {
        try {
            todos.setAll(repository.obtenerProductos());
            aplicarFiltro();
        } catch (PersistenciaException ex) {
            mostrarError("No se pudieron cargar los productos: " + ex.getMessage());
        }
    }

    private void aplicarFiltro() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        datosTabla.setAll(todos.stream()
                .filter(p -> p.getTitulo().toLowerCase().contains(filtro))
                .toList());
    }

    private Producto crearProducto() {
        String tipo = cmbTipo.getValue();
        String titulo = txtTitulo.getText().trim();
        int anio = Integer.parseInt(txtAnio.getText().trim());
        double precioBase = leerPrecio();
        int stock = Integer.parseInt(txtStock.getText().trim());

        if (Libro.TIPO.equals(tipo)) {
            return new Libro(titulo, anio, precioBase, stock, txtAutor.getText());
        }
        if (Comic.TIPO.equals(tipo)) {
            return new Comic(titulo, anio, precioBase, stock, txtSerie.getText(),
                    Integer.parseInt(txtNumeroEdicion.getText().trim()));
        }
        return new Periodico(titulo, anio, precioBase, stock, txtNombreDiario.getText(),
                chkEdicionRescatada.isSelected());
    }

    private double leerPrecio() {
        return Double.parseDouble(txtPrecioBase.getText().trim().replace(',', '.'));
    }

    private void cargarSeleccionEnFormulario(Producto p) {
        cmbTipo.setValue(p.getTipo());
        cmbTipo.setDisable(true);
        mostrarCamposTipo();

        txtTitulo.setText(p.getTitulo());
        txtAnio.setText(String.valueOf(p.getAnio()));
        txtPrecioBase.setText(String.valueOf(p.getPrecioBase()));
        txtStock.setText(String.valueOf(p.getStock()));

        if (p instanceof Libro libro) {
            txtAutor.setText(libro.getAutor());
        } else if (p instanceof Comic comic) {
            txtSerie.setText(comic.getSerie());
            txtNumeroEdicion.setText(String.valueOf(comic.getNumeroEdicion()));
        } else if (p instanceof Periodico periodico) {
            txtNombreDiario.setText(periodico.getNombreDiario());
            chkEdicionRescatada.setSelected(periodico.isEdicionRescatada());
        }
    }

    private void mostrarCamposTipo() {
        String tipo = cmbTipo.getValue();
        boolean esLibro = Libro.TIPO.equals(tipo);
        boolean esComic = Comic.TIPO.equals(tipo);
        boolean esPeriodico = Periodico.TIPO.equals(tipo);

        boxLibro.setVisible(esLibro);
        boxLibro.setManaged(esLibro);
        boxComic.setVisible(esComic);
        boxComic.setManaged(esComic);
        boxPeriodico.setVisible(esPeriodico);
        boxPeriodico.setManaged(esPeriodico);
    }

    private boolean validarFormulario() {
        if (cmbTipo.getValue() == null) {
            mostrarError("Seleccione el tipo de producto.");
            return false;
        }
        if (vacio(txtTitulo) || vacio(txtAnio) || vacio(txtPrecioBase) || vacio(txtStock)) {
            mostrarError("Complete título, año, precio base y stock.");
            return false;
        }
        String tipo = cmbTipo.getValue();
        if (Libro.TIPO.equals(tipo) && vacio(txtAutor)) {
            mostrarError("Ingrese el autor.");
            return false;
        }
        if (Comic.TIPO.equals(tipo) && (vacio(txtSerie) || vacio(txtNumeroEdicion))) {
            mostrarError("Ingrese la serie y el número de edición.");
            return false;
        }
        if (Periodico.TIPO.equals(tipo) && vacio(txtNombreDiario)) {
            mostrarError("Ingrese el nombre del diario.");
            return false;
        }
        return true;
    }

    private boolean vacio(TextField campo) {
        return campo.getText() == null || campo.getText().isBlank();
    }

    private void limpiarFormulario() {
        txtTitulo.clear();
        txtAnio.clear();
        txtPrecioBase.clear();
        txtStock.clear();
        txtAutor.clear();
        txtSerie.clear();
        txtNumeroEdicion.clear();
        txtNombreDiario.clear();
        chkEdicionRescatada.setSelected(false);
        cmbTipo.setDisable(false);
        cmbTipo.getSelectionModel().selectFirst();
        mostrarCamposTipo();
        tablaProductos.getSelectionModel().clearSelection();
    }

    private void formatearPrecio(TableColumn<Producto, Double> columna) {
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacio) {
                super.updateItem(valor, vacio);
                setText(vacio || valor == null ? null : formatoPesos(valor));
            }
        });
    }

    private String formatoPesos(double valor) {
        return String.format("$%,.0f", valor);
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}