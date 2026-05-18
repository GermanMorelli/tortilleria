package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Ticket de venta de solo lectura; regresa al punto de venta. */
public class TicketController {

    private final Navegador navegador;
    private final double kilos;
    private final double precioKg;
    private final double total;

    @FXML private Label lblFecha;
    @FXML private Label lblCantidad;
    @FXML private Label lblPrecio;
    @FXML private Label lblTotal;

    public TicketController(Navegador navegador, double kilos, double precioKg, double total) {
        this.navegador = navegador;
        this.kilos = kilos;
        this.precioKg = precioKg;
        this.total = total;
    }

    @FXML
    private void initialize() {
        lblFecha.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm:ss")));
        lblCantidad.setText(String.format("%.3f KG", kilos));
        lblPrecio.setText(String.format("$ %.2f", precioKg));
        lblTotal.setText(String.format("$ %.2f", total));
    }

    @FXML
    private void onContinuar() {
        navegador.mostrarVenta();
    }
}
