package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import reporte.ControlPresentacionReporte;
import java.time.LocalDate;

/** Configuración del periodo del reporte. */
public class ConfigReporteController {

    private final Navegador navegador;
    private final ControlPresentacionReporte mediador;

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFin;

    public ConfigReporteController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.reporte();
    }

    @FXML
    private void initialize() {
        LocalDate hoy = LocalDate.now();
        dpInicio.setValue(hoy);
        dpFin.setValue(hoy);
    }

    @FXML private void onHoy() {
        LocalDate hoy = LocalDate.now();
        dpInicio.setValue(hoy);
        dpFin.setValue(hoy);
    }

    @FXML private void onSemana() {
        LocalDate hoy = LocalDate.now();
        dpInicio.setValue(hoy.minusDays(6));
        dpFin.setValue(hoy);
    }

    @FXML private void onMes() {
        LocalDate hoy = LocalDate.now();
        dpInicio.setValue(hoy.withDayOfMonth(1));
        dpFin.setValue(hoy);
    }

    @FXML
    private void onGenerar() {
        LocalDate inicio = dpInicio.getValue();
        LocalDate fin = dpFin.getValue();
        if (inicio == null || fin == null) {
            mostrar(Alert.AlertType.WARNING, "Fechas requeridas",
                    "Seleccione la fecha de inicio y de fin.");
            return;
        }
        if (inicio.isAfter(fin)) {
            mostrar(Alert.AlertType.WARNING, "Rango inválido",
                    "La fecha de inicio no puede ser posterior a la de fin.");
            return;
        }
        navegador.async(
                () -> mediador.generarReporte(inicio, fin),
                rep -> navegador.mostrarReporteVentas(),
                err -> mostrar(Alert.AlertType.ERROR, "Error al generar el reporte",
                        "Verifique que la base de datos (MongoDB) esté disponible."));
    }

    @FXML
    private void onVolver() {
        navegador.mostrarVenta();
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
