package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import reporte.ControlPresentacionReporte;
import reporte.ReporteVentasDTO;

/** Desglose detallado del periodo. */
public class ResultadosPeriodoController {

    private final Navegador navegador;
    private final ControlPresentacionReporte mediador;

    @FXML private Label lblIngresos;
    @FXML private Label lblIngTortilla;
    @FXML private Label lblIngMasa;
    @FXML private Label lblKilosTortilla;
    @FXML private Label lblKilosMasa;
    @FXML private Label lblEfectivo;
    @FXML private Label lblDebito;
    @FXML private Label lblCredito;
    @FXML private Label lblKilosTotal;

    public ResultadosPeriodoController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.reporte();
    }

    @FXML
    private void initialize() {
        ReporteVentasDTO r = mediador.getReporteActual();
        if (r == null) {
            return;
        }
        lblIngresos.setText(String.format("$ %.2f", r.getTotalIngresos()));
        lblIngTortilla.setText(String.format("$ %.2f", r.getIngresosTortilla()));
        lblIngMasa.setText(String.format("$ %.2f", r.getIngresosMasa()));
        lblKilosTortilla.setText(String.format("%.3f KG", r.getKilosTortilla()));
        lblKilosMasa.setText(String.format("%.3f KG", r.getKilosMasa()));
        lblEfectivo.setText(String.format("$ %.2f", r.getTotalEfectivo()));
        lblDebito.setText(String.format("$ %.2f", r.getTotalDebito()));
        lblCredito.setText(String.format("$ %.2f", r.getTotalCredito()));
        lblKilosTotal.setText(String.format("%.3f KG", r.getTotalKilosVendidos()));
    }

    @FXML
    private void onVolver() {
        navegador.mostrarReporteVentas();
    }
}
