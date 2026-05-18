package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import java.time.YearMonth;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Captura <b>simulada</b> de los datos de una tarjeta de débito/crédito.
 * No se conecta a ninguna pasarela real: valida el formato de los campos
 * y, si son correctos, aprueba el pago de forma ficticia y registra la
 * venta con el método elegido.
 */
public class PagoTarjetaController {

    private final Navegador navegador;
    private final ControlPresentacionVenta mediador;
    private final String metodoPago;
    private final String etiqueta;

    @FXML private Label lblTitulo;
    @FXML private Label lblTotal;
    @FXML private TextField txtNumero;
    @FXML private TextField txtTitular;
    @FXML private TextField txtVencimiento;
    @FXML private PasswordField txtCvv;

    public PagoTarjetaController(Navegador navegador, String metodoPago, String etiqueta) {
        this.navegador = navegador;
        this.mediador = navegador.ventas();
        this.metodoPago = metodoPago;
        this.etiqueta = etiqueta;
    }

    @FXML
    private void initialize() {
        lblTitulo.setText("Pago con tarjeta de " + etiqueta);
        lblTotal.setText("Total a cobrar: $" + String.format("%.2f", mediador.getTotalActual()));
    }

    @FXML
    private void onPagar() {
        String numero = txtNumero.getText().trim().replaceAll("[\\s-]", "");
        String titular = txtTitular.getText().trim();
        String vencimiento = txtVencimiento.getText().trim();
        String cvv = txtCvv.getText().trim();

        if (!numero.matches("\\d{13,19}")) {
            mostrar(Alert.AlertType.ERROR, "Tarjeta inválida",
                    "El número de tarjeta debe tener entre 13 y 19 dígitos.");
            return;
        }
        if (titular.isEmpty()) {
            mostrar(Alert.AlertType.ERROR, "Datos incompletos",
                    "Indique el nombre del titular de la tarjeta.");
            return;
        }
        if (!vencimiento.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            mostrar(Alert.AlertType.ERROR, "Vencimiento inválido",
                    "Use el formato MM/AA (por ejemplo 08/27).");
            return;
        }
        if (vencida(vencimiento)) {
            mostrar(Alert.AlertType.ERROR, "Tarjeta vencida",
                    "La tarjeta está vencida. No se puede procesar el pago.");
            return;
        }
        if (!cvv.matches("\\d{3,4}")) {
            mostrar(Alert.AlertType.ERROR, "CVV inválido",
                    "El CVV debe tener 3 o 4 dígitos.");
            return;
        }

        double total = mediador.getTotalActual();
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Pago con tarjeta");
        confirm.setHeaderText("Cobro de $" + String.format("%.2f", total)
                + " con tarjeta de " + etiqueta);
        confirm.setContentText("Tarjeta terminada en " + numero.substring(numero.length() - 4)
                + ". ¿Aprobar el pago?");
        confirm.showAndWait().ifPresent(boton -> {
            if (boton.getButtonData().isCancelButton()) {
                return;
            }
            navegador.async(
                    () -> mediador.solicitarCobro(total, metodoPago),
                    r -> {
                        if (r.exito()) {
                            navegador.mostrarTicket(r.kilos(), r.precioKg(), r.total());
                        } else {
                            mostrar(Alert.AlertType.ERROR, "Pago Rechazado",
                                    "No se pudo procesar el pago con tarjeta.");
                        }
                    },
                    err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                            "No se pudo procesar el cobro. Verifique que MongoDB esté disponible."));
        });
    }

    @FXML
    private void onVolver() {
        navegador.mostrarSeleccionMetodoPago();
    }

    /** Compara MM/AA contra el mes actual (siglo 20xx). */
    private boolean vencida(String mmaa) {
        int mes = Integer.parseInt(mmaa.substring(0, 2));
        int anio = 2000 + Integer.parseInt(mmaa.substring(3, 5));
        return YearMonth.of(anio, mes).isBefore(YearMonth.now());
    }

    private void mostrar(Alert.AlertType tipo, String titulo, String msg) {
        Alert a = new Alert(tipo);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
