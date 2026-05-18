package com.mycompany.tortilleriapresentacion.controller;

import cierreCaja.ControlPresentacionCierre;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

/** Captura del efectivo físico contado en la caja. */
public class ConteoEfectivoController {

    private final Navegador navegador;
    private final ControlPresentacionCierre mediador;

    @FXML private TextField txtEfectivo;

    public ConteoEfectivoController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.cierre();
    }

    @FXML
    private void onContinuar() {
        double dineroFisico;
        try {
            dineroFisico = Double.parseDouble(txtEfectivo.getText().trim());
        } catch (NumberFormatException ex) {
            mostrar(Alert.AlertType.ERROR, "Cantidad inválida",
                    "Ingrese el efectivo contado como número.");
            return;
        }
        navegador.async(
                () -> mediador.procesarConteo(dineroFisico),
                corte -> navegador.mostrarRevisionCorte(),
                err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                        "No se pudo calcular el corte. Verifique que MongoDB esté disponible."));
    }

    @FXML
    private void onVolver() {
        navegador.mostrarCierrePrincipal();
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
