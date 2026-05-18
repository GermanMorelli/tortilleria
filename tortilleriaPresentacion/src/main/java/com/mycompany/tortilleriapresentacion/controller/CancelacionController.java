package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriadtos.DetalleVentaDTO;
import com.mycompany.tortilleriadtos.VentaDTO;
import com.mycompany.tortilleriadtos.VentaLocalDTO;
import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.text.SimpleDateFormat;

/** Lista todas las ventas para poder consultar y cancelar una. */
public class CancelacionController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;

    @FXML private TableView<VentaFila> tabla;
    @FXML private TableColumn<VentaFila, Number> colFolio;
    @FXML private TableColumn<VentaFila, String> colFecha;
    @FXML private TableColumn<VentaFila, Number> colKilos;
    @FXML private TableColumn<VentaFila, String> colTotal;
    @FXML private TableColumn<VentaFila, String> colMetodo;
    @FXML private Button btnVerTicket;

    private final ObservableList<VentaFila> filas = FXCollections.observableArrayList();

    public CancelacionController(Navegador navegador) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
    }

    @FXML
    private void initialize() {
        colFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colKilos.setCellValueFactory(new PropertyValueFactory<>("kilos"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodo"));
        tabla.setItems(filas);
        btnVerTicket.disableProperty().bind(
                tabla.getSelectionModel().selectedItemProperty().isNull());
        cargarVentas();
    }

    private void cargarVentas() {
        filas.clear();
        navegador.async(
                mediador::obtenerTodasLasVentas,
                ventas -> {
                    for (VentaDTO v : ventas) {
                        filas.add(new VentaFila(v));
                    }
                },
                err -> {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Sin conexión a datos");
                    a.setHeaderText("No se pudieron cargar las ventas.");
                    a.setContentText("Verifique que la base de datos (MongoDB) esté disponible.");
                    a.showAndWait();
                });
    }

    @FXML
    private void onVerTicket() {
        VentaFila sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Sin selección");
            a.setHeaderText(null);
            a.setContentText("Seleccione una venta de la tabla.");
            a.showAndWait();
            return;
        }
        navegador.mostrarTicketCancelacion(sel.getVenta());
    }

    @FXML
    private void onVolver() {
        navegador.mostrarVenta();
    }

    /** Fila de la tabla: adapta un VentaDTO a propiedades legibles. */
    public static class VentaFila {
        private static final SimpleDateFormat FMT = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        private final VentaDTO venta;

        public VentaFila(VentaDTO venta) {
            this.venta = venta;
        }

        public VentaDTO getVenta() {
            return venta;
        }

        public int getFolio() {
            return venta.getIdVenta();
        }

        public String getFecha() {
            return venta.getFechaHora() == null ? "" : FMT.format(venta.getFechaHora());
        }

        public double getKilos() {
            double k = 0;
            if (venta.getCarrito() != null) {
                for (DetalleVentaDTO d : venta.getCarrito()) {
                    k += d.getCantidadKilos();
                }
            }
            return k;
        }

        public String getTotal() {
            return String.format("$%.2f", venta.getMontoTotal());
        }

        public String getMetodo() {
            if (venta instanceof VentaLocalDTO vl && vl.getMetodoPago() != null) {
                return vl.getMetodoPago();
            }
            return venta.getTipoVenta();
        }
    }
}
