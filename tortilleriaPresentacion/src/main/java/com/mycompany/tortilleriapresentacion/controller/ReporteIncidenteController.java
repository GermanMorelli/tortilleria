package com.mycompany.tortilleriapresentacion.controller;

import cierreCaja.ControlPresentacionCierre;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** Reporte de faltante con autorización de administrador. */
public class ReporteIncidenteController {

    private final Navegador navegador;
    private final ControlPresentacionCierre mediador;

    @FXML private TextArea txtMotivo;
    @FXML private TextField txtAcceso;

    public ReporteIncidenteController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.cierre();
    }

    @FXML
    private void onAutorizar() {
        if (txtMotivo.getText().trim().isEmpty() || txtAcceso.getText().trim().isEmpty()) {
            mostrar(Alert.AlertType.WARNING, "Datos incompletos",
                    "Indique el motivo del faltante y el acceso de administrador.");
            return;
        }
        String password = txtAcceso.getText().trim();
        if (!password.equals("123")) {
            mostrar(Alert.AlertType.ERROR, "Acceso Denegado",
                    "Contraseña incorrecta. El corte no fue autorizado.");
            return;
        }
        navegador.async(
                mediador::finalizarCorte,
                ok -> {
                    if (ok) {
                        navegador.mostrarTurnoCerrado();
                    } else {
                        mostrar(Alert.AlertType.ERROR, "Error",
                                "No se pudo guardar el corte en la base de datos.");
                    }
                },
                err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                        "No se pudo guardar el corte. Verifique que MongoDB esté disponible."));
    }

    @FXML
    private void onVolver() {
        navegador.mostrarRevisionCorte();
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
