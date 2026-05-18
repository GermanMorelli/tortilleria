package com.mycompany.tortilleriapresentacion.controller;

import cierreCaja.ControlPresentacionCierre;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Resumen de ventas del día por método antes de iniciar el cierre. */
public class CierrePrincipalController {

    private final Navegador navegador;
    private final ControlPresentacionCierre mediador;

    @FXML private Label lblEfectivo;
    @FXML private Label lblCredito;
    @FXML private Label lblDebito;
    @FXML private Label lblTotal;
    @FXML private Button btnIniciar;

    public CierrePrincipalController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.cierre();
    }

    @FXML
    private void initialize() {
        navegador.async(
                mediador::obtenerTotalesDelDia,
                t -> {
                    lblEfectivo.setText(String.format("$ %.2f", t[0]));
                    lblCredito.setText(String.format("$ %.2f", t[1]));
                    lblDebito.setText(String.format("$ %.2f", t[2]));
                    lblTotal.setText(String.format("$ %.2f", t[0] + t[1] + t[2]));
                },
                err -> {
                    btnIniciar.setDisable(true);
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Sin conexión a datos");
                    a.setHeaderText("No se pudieron obtener los totales del día.");
                    a.setContentText("Verifique que la base de datos (MongoDB) esté disponible.");
                    a.showAndWait();
                });
    }

    @FXML
    private void onIniciar() {
        navegador.mostrarConteoEfectivo();
    }

    @FXML
    private void onVolver() {
        navegador.mostrarVenta();
    }
}
