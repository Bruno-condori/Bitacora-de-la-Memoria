package cl.duoc.bitacora.controller;

import cl.duoc.bitacora.model.Comic;
import cl.duoc.bitacora.model.Libro;
import cl.duoc.bitacora.model.PersistenciaException;
import cl.duoc.bitacora.model.Periodico;
import cl.duoc.bitacora.model.Producto;
import cl.duoc.bitacora.repository.BitacoraRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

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

    @FXML private Button btnRegistrar;
    @FXML private Button btnConsultar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;

    @FXML private TextField txtBuscar;
    @FXML private Button btnBuscar;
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
        tablaProductos.setItems(datosTabla);

        tablaProductos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarSeleccionEnFormulario(seleccionado);
                    }
                });

        cargarProductos();
    }

    @FXML
    private void onTipoSeleccionado(ActionEvent event) {
        mostrarCamposTipo();
    }

    @FXML
    private void onRegistrar(ActionEvent event) {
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
            seleccionado.setTitulo(txtTitulo.getText().trim());
            seleccionado.setAnio(Integer.parseInt(txtAnio.getText().trim()));
            seleccionado.setPrecioBase(leerPrecio());
            seleccionado.setStock(Integer.parseInt(txtStock.getText().trim()));

            if (seleccionado instanceof Libro libro) {
                libro.setAutor(txtAutor.getText());
            } else if (seleccionado instanceof Comic comic) {
                comic.setSerie(txtSerie.getText());
                comic.setNumeroEdicion(Integer.parseInt(txtNumeroEdicion.getText().trim()));
            } else if (seleccionado instanceof Periodico periodico) {
                periodico.setNombreDiario(txtNombreDiario.getText());
                periodico.setEdicionRescatada(chkEdicionRescatada.isSelected());
            }

            repository.actualizarProducto(seleccionado);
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

        try {
            repository.eliminarProducto(seleccionado.getId());
            cargarProductos();
            limpiarFormulario();
        } catch (PersistenciaException ex) {
            mostrarError("Error al eliminar: " + ex.getMessage());
        }
    }

    @FXML
    private void onLimpiar(ActionEvent event) {
        limpiarFormulario();
    }

    @FXML
    private void onBuscar(ActionEvent event) {
        aplicarFiltro();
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

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}