package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriadtos.DetalleVentaDTO;
import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/** Punto de venta: alta de productos al carrito y cobro. */
public class VentaController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;

    @FXML private TextField txtKilosTortilla;
    @FXML private TextField txtKilosMasa;
    @FXML private TableView<DetalleVentaDTO> tablaCarrito;
    @FXML private TableColumn<DetalleVentaDTO, String> colProducto;
    @FXML private TableColumn<DetalleVentaDTO, String> colTipo;
    @FXML private TableColumn<DetalleVentaDTO, Number> colKilos;
    @FXML private TableColumn<DetalleVentaDTO, String> colSubtotal;
    @FXML private Label lblTotal;

    private final ObservableList<DetalleVentaDTO> filas = FXCollections.observableArrayList();

    public VentaController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
    }

    @FXML
    private void initialize() {
        colProducto.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoProducto"));
        colKilos.setCellValueFactory(new PropertyValueFactory<>("cantidadKilos"));
        colSubtotal.setCellValueFactory(d ->
                new SimpleStringProperty(String.format("$%.2f", d.getValue().getSubtotal())));
        tablaCarrito.setItems(filas);
        actualizarTabla();
    }

    @FXML
    private void onAgregarTortilla() {
        agregar(txtKilosTortilla, "Tortilla de Maíz", "Tortilla", "Tortilla");
    }

    @FXML
    private void onAgregarMasa() {
        agregar(txtKilosMasa, "Masa Blanca", "Masa", "Masa");
    }

    private void agregar(TextField campo, String nombre, String tipo, String etiqueta) {
        try {
            double kilos = Double.parseDouble(campo.getText().trim());
            mediador.agregarProducto(nombre, tipo, kilos);
            actualizarTabla();
        } catch (NumberFormatException ex) {
            error("Ingrese una cantidad válida para " + etiqueta + ".");
        }
    }

    @FXML
    private void onCobrar() {
        if (mediador.getCarritoActual().isEmpty()) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Carrito Vacío");
            a.setHeaderText(null);
            a.setContentText("Agregue productos al carrito antes de cobrar.");
            a.showAndWait();
            return;
        }
        navegador.mostrarMetodoPago();
    }

    @FXML private void onCancelarVentas() { navegador.mostrarCancelacion(); }
    @FXML private void onReportes()       { navegador.mostrarConfigReporte(); }
    @FXML private void onCierreCaja()     { navegador.mostrarCierrePrincipal(); }
    @FXML private void onPedidoDomicilio() { navegador.mostrarPedidoDomicilio(); }

    private void actualizarTabla() {
        filas.setAll(mediador.getCarritoActual());
        lblTotal.setText("Total: $" + String.format("%.2f", mediador.getTotalActual()));
    }

    private void error(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
