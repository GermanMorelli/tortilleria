package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriadtos.DetalleVentaDTO;
import com.mycompany.tortilleriadtos.VentaDTO;
import com.mycompany.tortilleriadtos.VentaLocalDTO;
import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import java.text.SimpleDateFormat;
import java.util.Optional;

/** Detalle de una venta con opción de cancelarla. */
public class TicketCancelacionController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;
    private final VentaDTO venta;

    @FXML private Label lblFolio;
    @FXML private Label lblFecha;
    @FXML private Label lblKilos;
    @FXML private Label lblPrecio;
    @FXML private Label lblTotal;
    @FXML private Label lblMetodo;

    public TicketCancelacionController(Navegador navegador, VentaDTO venta) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
        this.venta = venta;
    }

    @FXML
    private void initialize() {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

        double kilos = 0;
        if (venta.getCarrito() != null) {
            for (DetalleVentaDTO d : venta.getCarrito()) {
                kilos += d.getCantidadKilos();
            }
        }
        double precioKg = kilos > 0 ? venta.getMontoTotal() / kilos : 0;
        String metodo = (venta instanceof VentaLocalDTO vl && vl.getMetodoPago() != null)
                ? vl.getMetodoPago() : venta.getTipoVenta();

        lblFolio.setText("Folio: " + venta.getIdVenta());
        lblFecha.setText(venta.getFechaHora() == null ? "" : fmt.format(venta.getFechaHora()));
        lblKilos.setText(String.format("%.3f KG", kilos));
        lblPrecio.setText(String.format("$ %.2f", precioKg));
        lblTotal.setText(String.format("$ %.2f", venta.getMontoTotal()));
        lblMetodo.setText(metodo);
    }

    @FXML
    private void onCancelarVenta() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancelar venta");
        confirm.setHeaderText("¿Cancelar la venta con folio " + venta.getIdVenta() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> r = confirm.showAndWait();
        if (r.isEmpty() || r.get() != ButtonType.OK) {
            return;
        }

        navegador.async(
                () -> mediador.cancelarVenta(venta.getIdVenta()),
                exito -> {
                    Alert res = new Alert(exito ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
                    res.setTitle(exito ? "Venta cancelada" : "Error");
                    res.setHeaderText(null);
                    res.setContentText(exito
                            ? "La venta fue cancelada correctamente."
                            : "No se pudo cancelar la venta.");
                    res.showAndWait();
                    if (exito) {
                        navegador.mostrarCancelacion();
                    }
                },
                err -> {
                    Alert a = new Alert(Alert.AlertType.ERROR);
                    a.setTitle("Sin conexión a datos");
                    a.setHeaderText(null);
                    a.setContentText("No se pudo cancelar la venta. Verifique que MongoDB esté disponible.");
                    a.showAndWait();
                });
    }

    @FXML
    private void onVolver() {
        navegador.mostrarCancelacion();
    }
}
