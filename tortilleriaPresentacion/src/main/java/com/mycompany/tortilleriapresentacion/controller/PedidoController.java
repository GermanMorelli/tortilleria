package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriadtos.PedidoDTO;
import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import pedidoDomicilio.FachadaPedido;

/** Registro de un pedido a domicilio. */
public class PedidoController {

    private static final double PRECIO_UNITARIO = 20.0;

    private final Navegador navegador;
    private final FachadaPedido fachada = new FachadaPedido();

    @FXML private TextField txtProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtDireccion;

    public PedidoController(Navegador navegador) {
        this.navegador = navegador;
    }

    @FXML
    private void onConfirmar() {
        String producto = txtProducto.getText().trim();
        String direccion = txtDireccion.getText().trim();
        if (producto.isEmpty() || direccion.isEmpty()) {
            mostrar(Alert.AlertType.WARNING, "Datos incompletos",
                    "Indique el producto y la dirección.");
            return;
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException ex) {
            mostrar(Alert.AlertType.ERROR, "Cantidad inválida",
                    "La cantidad debe ser un número entero.");
            return;
        }
        if (cantidad <= 0) {
            mostrar(Alert.AlertType.WARNING, "Cantidad inválida",
                    "La cantidad debe ser mayor a cero.");
            return;
        }

        double total = cantidad * PRECIO_UNITARIO;
        final int cant = cantidad;
        navegador.async(
                () -> fachada.procesarPedido(new PedidoDTO(producto, cant, direccion, total)),
                ok -> {
                    mostrar(Alert.AlertType.INFORMATION, "Pedido registrado",
                            "Venta a domicilio registrada.\n\n"
                            + "Producto: " + producto
                            + "\nCantidad: " + cant
                            + "\nDirección: " + direccion
                            + String.format("%nTotal: $ %.2f", total));
                    navegador.mostrarVenta();
                },
                err -> mostrar(Alert.AlertType.ERROR, "Sin conexión a datos",
                        "No se pudo registrar el pedido. Verifique que MongoDB esté disponible."));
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
