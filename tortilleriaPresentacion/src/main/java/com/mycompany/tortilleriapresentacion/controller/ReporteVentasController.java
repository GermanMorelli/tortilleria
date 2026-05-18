package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import reporte.ControlPresentacionReporte;
import reporte.ReporteVentasDTO;
import reporte.VentaLineaDTO;
import java.text.SimpleDateFormat;

/** Resumen del reporte: KPIs, gráficas nativas y detalle. */
public class ReporteVentasController {

    private final Navegador navegador;
    private final ControlPresentacionReporte mediador;

    @FXML private Label lblPeriodo;
    @FXML private Label lblIngresos;
    @FXML private Label lblKilos;
    @FXML private BarChart<String, Number> chartProductos;
    @FXML private PieChart chartMetodos;
    @FXML private TableView<VentaLineaDTO> tabla;
    @FXML private TableColumn<VentaLineaDTO, Number> colFolio;
    @FXML private TableColumn<VentaLineaDTO, String> colFecha;
    @FXML private TableColumn<VentaLineaDTO, String> colProducto;
    @FXML private TableColumn<VentaLineaDTO, Number> colKilos;
    @FXML private TableColumn<VentaLineaDTO, String> colTotal;
    @FXML private TableColumn<VentaLineaDTO, String> colMetodo;

    public ReporteVentasController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.reporte();
    }

    @FXML
    private void initialize() {
        ReporteVentasDTO r = mediador.getReporteActual();
        if (r == null) {
            return;
        }

        lblPeriodo.setText("Periodo: " + r.getFechaInicio() + "  a  " + r.getFechaFin());
        lblIngresos.setText(String.format("$ %.2f", r.getTotalIngresos()));
        lblKilos.setText(String.format("%.3f KG", r.getTotalKilosVendidos()));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Ingresos");
        serie.getData().add(new XYChart.Data<>("Tortilla", r.getIngresosTortilla()));
        serie.getData().add(new XYChart.Data<>("Masa", r.getIngresosMasa()));
        chartProductos.getData().setAll(java.util.List.of(serie));
        chartProductos.setLegendVisible(false);

        chartMetodos.getData().setAll(FXCollections.observableArrayList(
                new PieChart.Data("Efectivo", r.getTotalEfectivo()),
                new PieChart.Data("Débito", r.getTotalDebito()),
                new PieChart.Data("Crédito", r.getTotalCredito())));

        colFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colKilos.setCellValueFactory(new PropertyValueFactory<>("kilos"));
        colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodoPago"));
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getFecha() == null ? "" : fmt.format(d.getValue().getFecha())));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(
                String.format("$%.2f", d.getValue().getTotal())));

        if (r.getLineas() != null) {
            tabla.setItems(FXCollections.observableArrayList(r.getLineas()));
        }
    }

    @FXML
    private void onVerResultados() {
        navegador.mostrarResultadosPeriodo();
    }

    @FXML
    private void onVolver() {
        navegador.mostrarConfigReporte();
    }
}
