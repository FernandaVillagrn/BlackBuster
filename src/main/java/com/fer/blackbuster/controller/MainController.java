package com.fer.blackbuster.controller;
import com.fer.blackbuster.dao.CatalogoDAO;
import com.fer.blackbuster.dao.CatalogoDAOImpl;
import com.fer.blackbuster.dao.PersistenciaException;
import com.fer.blackbuster.model.Catalogo;
import com.fer.blackbuster.model.Cliente;
import com.fer.blackbuster.model.Pelicula;
import com.fer.blackbuster.model.Videojuego;
import com.fer.blackbuster.repository.CatalogoRepository;
import com.fer.blackbuster.repository.CatalogoRepositoryImpl;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Locale;
import java.io.IOException;


public class MainController {

        private final CatalogoRepository repository = new CatalogoRepositoryImpl(new CatalogoDAOImpl());

        private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

        @FXML private ComboBox<String> cbTipo;
        @FXML private TextField txtBuscar;
        @FXML private TextField txtTitulo;
        @FXML private TextField txtAnioEstreno;
        @FXML private TextField txtCopiasDisponibles;
        @FXML private TextField txtDuracionMinutos;
        @FXML private CheckBox chkEstreno;
        @FXML private TextField txtPlataforma;
        @FXML private CheckBox chkMultijugador;
        @FXML private Button btnRegistrar;
        @FXML private Button btnCancelar;

        @FXML private TableView<Catalogo> tabla;
        @FXML private TableColumn<Catalogo, Integer> colId;
        @FXML private TableColumn<Catalogo, String> colTipo;
        @FXML private TableColumn<Catalogo, String> colTitulo;
        @FXML private TableColumn<Catalogo, Integer> colAnioEstreno;
        @FXML private TableColumn<Catalogo, Integer> colCopiasDisponibles;
        @FXML private TableColumn<Catalogo, String> colCosto;

        @FXML private Label lblMensaje;

        private final ObservableList<Catalogo> datosCatalogo = FXCollections.observableArrayList();
        private FilteredList<Catalogo> datosFiltrados;

        /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
        private Catalogo enEdicion;

        @FXML
        private void initialize() {
            cbTipo.setItems(FXCollections.observableArrayList(Pelicula.TIPO, Videojuego.TIPO));
            cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

            colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
            colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
            colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
            colAnioEstreno.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioEstreno()));
            colCopiasDisponibles.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCopiasDisponibles()));
            colCosto.setCellValueFactory(c ->
                    new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoArriendo())));
            tabla.setPlaceholder(new Label("No hay ítems en el catálogo para mostrar."));

            datosFiltrados = new FilteredList<>(datosCatalogo, item -> true);
            tabla.setItems(datosFiltrados);

            if (txtBuscar != null) {
                txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro(actual));
            }

            limpiarFormulario();
            cargarTabla();
        }


        @FXML
        private void onRegistrar() {
            Catalogo item;
            try {
                item = crearDesdeFormulario();
            } catch (IllegalArgumentException e) {
                mostrarError(e.getMessage());
                return;
            }

            try {
                if (enEdicion == null) {
                    repository.guardar(item);
                    cargarTabla();
                    limpiarFormulario();
                    mostrarExito(describir(item) + " registrado correctamente.");
                } else {
                    item.setId(enEdicion.getId());
                    repository.actualizar(item);
                    cargarTabla();
                    limpiarFormulario();
                    mostrarExito(describir(item) + " actualizado correctamente.");
                }
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }

        @FXML
        private void onEditar() {
            Catalogo seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarError("Selecciona un ítem de la tabla para editar.");
                return;
            }
            enEdicion = seleccionado;
            cbTipo.setValue(seleccionado.getTipo());
            cbTipo.setDisable(true);
            txtTitulo.setText(seleccionado.getTitulo());
            txtAnioEstreno.setText(String.valueOf(seleccionado.getAnioEstreno()));
            txtCopiasDisponibles.setText(String.valueOf(seleccionado.getCopiasDisponibles()));

            if (seleccionado instanceof Pelicula pelicula) {
                txtDuracionMinutos.setText(String.valueOf(pelicula.getDuracionMinutos()));
                chkEstreno.setSelected(pelicula.isEstreno());
            } else if (seleccionado instanceof Videojuego videojuego) {
                txtPlataforma.setText(videojuego.getPlataforma());
                chkMultijugador.setSelected(videojuego.isMultijugador());
            }

            btnRegistrar.setText("Guardar cambios");
            btnCancelar.setDisable(false);
            txtTitulo.requestFocus();
            mostrarInfo("Editando " + describir(seleccionado)
                    + ". Modifica los datos y presiona Guardar cambios.");
        }

        @FXML
        private void onCancelar() {
            limpiarFormulario();
            mostrarInfo("Edición cancelada.");
        }

        @FXML
        private void onEliminar() {
            Catalogo seleccionado = tabla.getSelectionModel().getSelectedItem();
            if (seleccionado == null) {
                mostrarError("Selecciona un ítem de la tabla para eliminar.");
                return;
            }
            try {
                repository.eliminar(seleccionado.getId());
                if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                    limpiarFormulario();
                }
                cargarTabla();
                mostrarExito(describir(seleccionado) + " eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }

        @FXML
        private void onAbrirVistaSecundaria() {
            Catalogo seleccionado = tabla.getSelectionModel().getSelectedItem();
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/fer/blackbuster/detalle-view.fxml"));
                Parent root = loader.load();

                // Si tu controlador secundario recibe el ítem seleccionado:
                // DetalleController detalleController = loader.getController();
                // detalleController.setItem(seleccionado);

                Stage stage = new Stage();
                stage.setTitle("Detalle / Gestión de Arriendo");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setScene(new Scene(root));
                stage.showAndWait();

                cargarTabla();
            } catch (IOException e) {
                mostrarError("No fue posible abrir la vista secundaria: " + e.getMessage());
            }
        }

        // apoyo

        private void cargarTabla() {
            try {
                datosCatalogo.setAll(repository.obtenerTodos());
                aplicarFiltro(txtBuscar != null ? txtBuscar.getText() : "");
            } catch (PersistenciaException e) {
                datosCatalogo.clear();
                mostrarError("Error al leer la información: " + e.getMessage());
            }
        }

        private void aplicarFiltro(String textoBusqueda) {
            String filtro = (textoBusqueda == null) ? "" : textoBusqueda.trim().toLowerCase(LOCALE_CL);
            datosFiltrados.setPredicate(item -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideTitulo = item.getTitulo() != null
                        && item.getTitulo().toLowerCase(LOCALE_CL).contains(filtro);
                boolean coincideTipo = item.getTipo() != null
                        && item.getTipo().toLowerCase(LOCALE_CL).contains(filtro);
                return coincideTitulo || coincideTipo;
            });
        }

        private Catalogo crearDesdeFormulario() {
            String tipo = cbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                throw new IllegalArgumentException("Selecciona el tipo de ítem.");
            }
            String titulo = txtTitulo.getText();
            if (titulo == null || titulo.trim().isEmpty()) {
                throw new IllegalArgumentException("El título no puede estar vacío.");
            }
            int anioEstreno = leerEntero(txtAnioEstreno.getText(),
                    "Año: debe ser un número entero válido.");
            int copiasDisponibles = leerEntero(txtCopiasDisponibles.getText(),
                    "Copias: debe ser un número entero válido.");
            if (copiasDisponibles < 0) {
                throw new IllegalArgumentException("Copias disponibles: no puede ser negativo.");
            }

            if (Pelicula.TIPO.equals(tipo)) {
                int duracion = leerEntero(txtDuracionMinutos.getText(),
                        "Duración: debe ser un número entero en minutos.");
                return new Pelicula(titulo.trim(), anioEstreno, copiasDisponibles,
                        duracion, chkEstreno.isSelected());
            }

            String plataforma = txtPlataforma.getText();
            if (plataforma == null || plataforma.trim().isEmpty()) {
                throw new IllegalArgumentException("Plataforma: no puede estar vacía.");
            }
            return new Videojuego(titulo.trim(), anioEstreno, copiasDisponibles,
                    plataforma.trim(), chkMultijugador.isSelected());
        }

        private int leerEntero(String texto, String mensajeError) {
            if (texto == null || texto.trim().isEmpty()) {
                throw new IllegalArgumentException(mensajeError);
            }
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(mensajeError);
            }
        }

        private void actualizarCamposPorTipo() {
            boolean esPelicula = Pelicula.TIPO.equals(cbTipo.getValue());
            boolean esVideojuego = Videojuego.TIPO.equals(cbTipo.getValue());

            if (txtDuracionMinutos != null) {
                txtDuracionMinutos.setDisable(!esPelicula);
            }
            if (chkEstreno != null) {
                chkEstreno.setDisable(!esPelicula);
            }
            if (txtPlataforma != null) {
                txtPlataforma.setDisable(!esVideojuego);
            }
            if (chkMultijugador != null) {
                chkMultijugador.setDisable(!esVideojuego);
            }
        }

        private void limpiarFormulario() {
            enEdicion = null;
            cbTipo.setDisable(false);
            cbTipo.setValue(null);
            txtTitulo.clear();
            txtAnioEstreno.clear();
            txtCopiasDisponibles.clear();
            if (txtDuracionMinutos != null) {
                txtDuracionMinutos.clear();
            }
            if (chkEstreno != null) {
                chkEstreno.setSelected(false);
            }
            if (txtPlataforma != null) {
                txtPlataforma.clear();
            }
            if (chkMultijugador != null) {
                chkMultijugador.setSelected(false);
            }
            btnRegistrar.setText("Registrar");
            btnCancelar.setDisable(true);
            actualizarCamposPorTipo();
            tabla.getSelectionModel().clearSelection();
        }

        private String describir(Catalogo registro) {
            return registro.getTitulo() + " (" + registro.getTipo() + ")";
        }

        private String formatearCosto(double costo) {
            return String.format(LOCALE_CL, "$%,.0f", costo);
        }

        private void mostrarExito(String mensaje) {
            mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
        }

        private void mostrarInfo(String mensaje) {
            mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
        }

        private void mostrarError(String mensaje) {
            mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
        }

        private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
            lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                    + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
            lblMensaje.setText(mensaje);
        }
    }

