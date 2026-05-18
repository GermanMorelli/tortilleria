package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta.ResultadoCobro;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Cobro en efectivo (único método; el pago con tarjeta fue retirado). */
public class MetodoPagoController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;

    @FXML private Label lblTotal;
    @FXML private TextField txtEfectivo;

    public MetodoPagoController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
    }

    @FXML
    private void initialize() {
        lblTotal.setText("Total a cobrar: $" + String.format("%.2f", mediador.getTotalActual()));
    }

    @FXML
    private void onConfirmarPago() {
        double dineroRecibido;
        try {
            dineroRecibido = Double.parseDouble(txtEfectivo.getText().trim());
        } catch (NumberFormatException ex) {
            mostrar(Alert.AlertType.ERROR, "Monto inválido",
                    "Ingrese el efectivo recibido como número.");
            return;
        }

        final double efectivo = dineroRecibido;
        navegador.async(
                () -> mediador.solicitarCobro(efectivo, "Efectivo"),
                r -> {
                    if (r.exito()) {
                        navegador.mostrarTicket(r.kilos(), r.precioKg(), r.total());
                    } else {
                        mostrar(Alert.AlertType.ERROR, "Pago Rechazado",
                                "El efectivo recibido es insuficiente.");
                    }
                },
                err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                        "No se pudo procesar el cobro. Verifique que MongoDB esté disponible."));
    }

    @FXML
    private void onVolver() {
        navegador.mostrarSeleccionMetodoPago();
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
