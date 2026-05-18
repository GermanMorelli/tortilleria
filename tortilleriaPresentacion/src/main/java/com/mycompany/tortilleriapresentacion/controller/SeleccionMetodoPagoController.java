package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

/**
 * Pantalla previa al cobro: el cajero elige el método de pago.
 * El pago con tarjeta es <b>simulado</b> (siempre aprobado); el efectivo
 * continúa al flujo real de captura del monto recibido.
 */
public class SeleccionMetodoPagoController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;

    @FXML private Label lblTotal;

    public SeleccionMetodoPagoController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
    }

    @FXML
    private void initialize() {
        lblTotal.setText("Total a cobrar: $" + String.format("%.2f", mediador.getTotalActual()));
    }

    @FXML
    private void onEfectivo() {
        navegador.mostrarMetodoPago();
    }

    @FXML
    private void onTarjetaDebito() {
        cobrarConTarjeta("Tarjeta Debito", "débito");
    }

    @FXML
    private void onTarjetaCredito() {
        cobrarConTarjeta("Tarjeta Credito", "crédito");
    }

    @FXML
    private void onVolver() {
        navegador.mostrarVenta();
    }

    /**
     * Simula el cobro con tarjeta: muestra una aprobación ficticia y, al
     * confirmar, registra la venta con el método elegido. El monto recibido
     * se iguala al total porque el negocio sólo valida el efectivo.
     */
    private void cobrarConTarjeta(String metodoPago, String etiqueta) {
        double total = mediador.getTotalActual();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Pago con tarjeta");
        confirm.setHeaderText("Cobro de $" + String.format("%.2f", total)
                + " con tarjeta de " + etiqueta);
        confirm.setContentText("¿Aprobar el pago?");
        confirm.showAndWait().ifPresent(boton -> {
            if (boton.getButtonData().isCancelButton()) {
                return;
            }
            navegador.async(
                    () -> mediador.solicitarCobro(total, metodoPago),
                    r -> {
                        if (r.exito()) {
                            navegador.mostrarTicket(r.kilos(), r.precioKg(), r.total());
                        } else {
                            mostrar(Alert.AlertType.ERROR, "Pago Rechazado",
                                    "No se pudo procesar el pago con tarjeta.");
                        }
                    },
                    err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                            "No se pudo procesar el cobro. Verifique que MongoDB esté disponible."));
        });
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
