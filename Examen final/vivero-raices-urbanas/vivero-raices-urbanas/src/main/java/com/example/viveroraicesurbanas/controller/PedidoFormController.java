package com.example.viveroraicesurbanas.controller;

import com.example.viveroraicesurbanas.model.*;
import com.example.viveroraicesurbanas.repository.PedidoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;

public class PedidoFormController {

    private static final String TIPO_INTERIOR = "Planta de interior";
    private static final String TIPO_HUERTO = "Plantín de huerto";

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Comprador> cmbComprador;
    @FXML private TextField txtDescripcion;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<EstadoPedido> cmbEstado;

    @FXML private TextField txtDiametro;
    @FXML private ComboBox<String> cmbLuz;

    @FXML private ComboBox<String> cmbEspecie;
    @FXML private ComboBox<String> cmbTemporada;

    private PedidoRepository repository;
    private PedidoPlantas pedidoEnEdicion;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_INTERIOR, TIPO_HUERTO));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPedido.values()));
        cmbLuz.setItems(FXCollections.observableArrayList(PlantaInterior.OPCIONES_LUZ));
        cmbEspecie.setItems(FXCollections.observableArrayList(PlantinHuerto.OPCIONES_ESPECIE));
        cmbTemporada.setItems(FXCollections.observableArrayList(PlantinHuerto.OPCIONES_TEMPORADA));

        dpFecha.setValue(LocalDate.now());
        cmbEstado.setValue(EstadoPedido.REGISTRADO);
        cmbTipo.setValue(TIPO_INTERIOR);
        actualizarCamposPorTipo();

        cmbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarCamposPorTipo());
    }

    public void configurar(PedidoRepository repository, PedidoPlantas pedidoEditar) {
        this.repository = repository;
        this.pedidoEnEdicion = pedidoEditar;
        recargarCompradores();

        if (pedidoEditar != null) {
            lblTituloForm.setText("Editar Pedido " + pedidoEditar.getCodigo());
            txtCodigo.setText(pedidoEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(pedidoEditar.getDescripcion());
            dpFecha.setValue(pedidoEditar.getFechaRegistro());
            txtCantidad.setText(String.valueOf(pedidoEditar.getCantidad()));
            cmbEstado.setValue(pedidoEditar.getEstado());
            cmbTipo.setValue(pedidoEditar.getTipo());

            for (Comprador c : cmbComprador.getItems()) {
                if (c.getCodigo().equals(pedidoEditar.getComprador().getCodigo())) {
                    cmbComprador.setValue(c);
                    break;
                }
            }

            if (pedidoEditar instanceof PlantaInterior pi) {
                txtDiametro.setText(String.valueOf(pi.getDiametroMaceta()));
                cmbLuz.setValue(pi.getLuzRequerida());
            } else if (pedidoEditar instanceof PlantinHuerto ph) {
                cmbEspecie.setValue(ph.getEspecie());
                cmbTemporada.setValue(ph.getTemporada());
            }
            actualizarCamposPorTipo();
        } else {
            cmbEstado.setDisable(true);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void recargarCompradores() {
        cmbComprador.setItems(FXCollections.observableArrayList(repository.listarCompradores()));
        if (!cmbComprador.getItems().isEmpty() && cmbComprador.getValue() == null) {
            cmbComprador.getSelectionModel().selectFirst();
        }
    }


    private void actualizarCamposPorTipo() {
        boolean esInterior = TIPO_INTERIOR.equals(cmbTipo.getValue());
        txtDiametro.setDisable(!esInterior);
        cmbLuz.setDisable(!esInterior);
        cmbEspecie.setDisable(esInterior);
        cmbTemporada.setDisable(esInterior);
    }

    @FXML
    private void onNuevoComprador() {
        Dialog<Comprador> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Comprador");
        dialog.setHeaderText("Registrar un comprador nuevo");

        ButtonType btnCrear = new ButtonType("Registrar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCrear, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        TextField tfCodigo = new TextField();
        tfCodigo.setPromptText("Ej: CMP-003");
        TextField tfNombre = new TextField();
        tfNombre.setPromptText("Nombre completo");

        grid.add(new Label("Código:"), 0, 0);
        grid.add(tfCodigo, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(tfNombre, 1, 1);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(boton -> {
            if (boton == btnCrear) {
                return new Comprador(tfCodigo.getText(), tfNombre.getText());
            }
            return null;
        });

        try {
            Optional<Comprador> res = dialog.showAndWait();
            if (res.isPresent()) {
                Comprador nuevo = res.get();
                repository.registrarComprador(nuevo);
                recargarCompradores();
                cmbComprador.setValue(nuevo);
            }
        } catch (IllegalArgumentException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("Error al registrar comprador", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String descripcion = txtDescripcion.getText();
            LocalDate fecha = dpFecha.getValue();
            int cantidad = parsearEntero(txtCantidad.getText(), "La cantidad debe ser un número entero.");
            Comprador comprador = cmbComprador.getValue();
            EstadoPedido estado = cmbEstado.getValue();

            PedidoPlantas pedido;
            if (TIPO_INTERIOR.equals(cmbTipo.getValue())) {
                int diametro = parsearEntero(txtDiametro.getText(), "El diámetro debe ser un número entero (8 a 40).");
                String luz = cmbLuz.getValue();
                pedido = (pedidoEnEdicion == null)
                        ? new PlantaInterior(codigo, descripcion, fecha, cantidad, comprador, diametro, luz)
                        : new PlantaInterior(codigo, descripcion, fecha, cantidad, estado, comprador, diametro, luz);
            } else {
                String especie = cmbEspecie.getValue();
                String temporada = cmbTemporada.getValue();
                pedido = (pedidoEnEdicion == null)
                        ? new PlantinHuerto(codigo, descripcion, fecha, cantidad, comprador, especie, temporada)
                        : new PlantinHuerto(codigo, descripcion, fecha, cantidad, estado, comprador, especie, temporada);
            }

            if (pedidoEnEdicion == null) {
                repository.registrarPedido(pedido);
            } else {
                repository.actualizarPedido(pedido);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError("Revisa los datos", e.getMessage());
        } catch (RuntimeException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}