package com.mycompany.tortilleriapresentacion.controller;

import cierreCaja.ControlPresentacionCierre;
import cierreCaja.CorteCajaDTO;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Compara efectivo esperado vs. contado y decide el siguiente paso. */
public class RevisionCorteController {

    private final Navegador navegador;
    private final ControlPresentacionCierre mediador;

    @FXML private Label lblEsperado;
    @FXML private Label lblContado;
    @FXML private Label lblDiferencia;
    @FXML private Button btnAccion;

    private boolean faltante;

    public RevisionCorteController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.cierre();
    }

    @FXML
    private void initialize() {
        CorteCajaDTO corte = mediador.getCorteTemporal();
        if (corte == null) { // sin corte calculado: estado seguro, sin crash
            lblEsperado.setText("—");
            lblContado.setText("—");
            lblDiferencia.setText("—");
            btnAccion.setDisable(true);
            return;
        }
        lblEsperado.setText(String.format("$ %.2f", corte.getVentasEfectivo()));
        lblContado.setText(String.format("$ %.2f", corte.getEfectivoContado()));
        lblDiferencia.setText(String.format("$ %.2f", corte.getDiferencia()));

        faltante = corte.getDiferencia() < 0;
        if (faltante) {
            lblDiferencia.setStyle("-fx-text-fill: #C0392B; -fx-font-weight: bold;");
            btnAccion.setText("Reportar Incidente (Faltante)");
            btnAccion.getStyleClass().setAll("button", "btn-danger");
        } else {
            lblDiferencia.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            btnAccion.setText("Cerrar Caja");
            btnAccion.getStyleClass().setAll("button", "btn-success");
        }
    }

    @FXML
    private void onAccion() {
        if (faltante) {
            navegador.mostrarReporteIncidente();
            return;
        }
        navegador.async(
                mediador::finalizarCorte,
                ok -> {
                    if (ok) {
                        navegador.mostrarTurnoCerrado();
                    } else {
                        Alert a = new Alert(Alert.AlertType.ERROR);
                        a.setTitle("Error");
                        a.setHeaderText(null);
                        a.setContentText("No se pudo guardar el corte en la base de datos.");
                        a.showAndWait();
                    }
                },
                err -> {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Sin conexión a datos");
                    a.setHeaderText(null);
                    a.setContentText("No se pudo guardar el corte. Verifique que MongoDB esté disponible.");
                    a.showAndWait();
                });
    }

    @FXML
    private void onVolver() {
        navegador.mostrarCierrePrincipal();
    }
}
