package com.example.viveroraicesurbanas.controller;

import com.example.viveroraicesurbanas.HelloApplication;
import com.example.viveroraicesurbanas.dao.CompradorDAOMySQL;
import com.example.viveroraicesurbanas.dao.PedidoDAOMySQL;
import com.example.viveroraicesurbanas.model.PedidoPlantas;
import com.example.viveroraicesurbanas.repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<PedidoPlantas> tablaPedidos;
    @FXML private TableColumn<PedidoPlantas, String> colCodigo;
    @FXML private TableColumn<PedidoPlantas, String> colTipo;
    @FXML private TableColumn<PedidoPlantas, String> colComprador;
    @FXML private TableColumn<PedidoPlantas, String> colDescripcion;
    @FXML private TableColumn<PedidoPlantas, String> colEstado;
    @FXML private TableColumn<PedidoPlantas, String> colValor;
    @FXML private Label lblCantidadTotal;
    @FXML private Label lblSumaTotal;

    private final PedidoRepository repository =
            new PedidoRepository(new PedidoDAOMySQL(), new CompradorDAOMySQL());

    private final ObservableList<PedidoPlantas> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<PedidoPlantas> listaFiltrada;
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        formatoCLP.setMaximumFractionDigits(0);

        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colComprador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getComprador().getNombre()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(formatoCLP.format(d.getValue().calcularValor())));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", "Planta de interior", "Plantín de huerto"
        ));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaPedidos.setItems(listaFiltrada);


        txtBuscar.textProperty().addListener((obs, ant, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, ant, nuevo) -> aplicarFiltros());

        cargarPedidos();
    }

    private void cargarPedidos() {
        try {
            listaMaestra.setAll(repository.listarPedidos());
            aplicarFiltros();
        } catch (RuntimeException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudieron cargar los pedidos desde MySQL. Verifica que XAMPP esté encendido.\n" + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(p -> {
            boolean coincideTexto = texto.isEmpty()
                    || p.getCodigo().toLowerCase().contains(texto)
                    || p.getComprador().getNombre().toLowerCase().contains(texto);
            boolean coincideTipo = "Todos".equals(tipoSeleccionado)
                    || p.getTipo().equals(tipoSeleccionado);
            return coincideTexto && coincideTipo;
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int totalPedidos = listaFiltrada.size();
        int sumaValor = 0;
        for (PedidoPlantas p : listaFiltrada) {
            sumaValor += p.calcularValor();
        }
        lblCantidadTotal.setText("Pedidos mostrados: " + totalPedidos);
        lblSumaTotal.setText("Suma valor total: " + formatoCLP.format(sumaValor));
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        PedidoPlantas seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        PedidoPlantas seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar pedido " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarPedido(seleccionado.getCodigo());
                cargarPedidos();
            } catch (RuntimeException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(PedidoPlantas pedidoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("pedido-form.fxml"));
            Scene scene = new Scene(loader.load());

            PedidoFormController formController = loader.getController();
            formController.configurar(repository, pedidoEditar);

            Stage stage = new Stage();
            stage.setTitle(pedidoEditar == null ? "Nuevo Pedido" : "Editar Pedido " + pedidoEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (formController.isGuardado()) {
                cargarPedidos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana", e.getMessage());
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