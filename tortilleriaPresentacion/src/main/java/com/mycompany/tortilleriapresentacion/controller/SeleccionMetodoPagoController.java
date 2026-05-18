package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Pantalla previa al cobro: el cajero elige el método de pago.
 * El efectivo continúa a la captura del monto recibido; las tarjetas
 * pasan a la pantalla de captura de datos (simulada).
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
        navegador.mostrarPagoTarjeta("Tarjeta Debito", "débito");
    }

    @FXML
    private void onTarjetaCredito() {
        navegador.mostrarPagoTarjeta("Tarjeta Credito", "crédito");
    }

    @FXML
    private void onVolver() {
        navegador.mostrarVenta();
    }
}
