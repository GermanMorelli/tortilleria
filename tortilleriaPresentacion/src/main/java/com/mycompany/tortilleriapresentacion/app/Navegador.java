package com.mycompany.tortilleriapresentacion.app;

import cierreCaja.ControlPresentacionCierre;
import com.mycompany.tortilleriadtos.VentaDTO;
import com.mycompany.tortilleriapresentacion.ControlPresentacionVenta;
import com.mycompany.tortilleriapresentacion.controller.CancelacionController;
import com.mycompany.tortilleriapresentacion.controller.CierrePrincipalController;
import com.mycompany.tortilleriapresentacion.controller.ConteoEfectivoController;
import com.mycompany.tortilleriapresentacion.controller.LoginController;
import com.mycompany.tortilleriapresentacion.controller.MetodoPagoController;
import com.mycompany.tortilleriapresentacion.controller.PagoTarjetaController;
import com.mycompany.tortilleriapresentacion.controller.PedidoController;
import com.mycompany.tortilleriapresentacion.controller.ReporteIncidenteController;
import com.mycompany.tortilleriapresentacion.controller.RevisionCorteController;
import com.mycompany.tortilleriapresentacion.controller.SeleccionMetodoPagoController;
import com.mycompany.tortilleriapresentacion.controller.TicketCancelacionController;
import com.mycompany.tortilleriapresentacion.controller.TicketController;
import com.mycompany.tortilleriapresentacion.controller.ConfigReporteController;
import com.mycompany.tortilleriapresentacion.controller.ReporteVentasController;
import com.mycompany.tortilleriapresentacion.controller.ResultadosPeriodoController;
import com.mycompany.tortilleriapresentacion.controller.TurnoCerradoController;
import com.mycompany.tortilleriapresentacion.controller.VentaController;
import reporte.ControlPresentacionReporte;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Router central: intercambia escenas sobre un único Stage y mantiene el
 * mediador de ventas vivo durante toda la sesión. Reemplaza la navegación
 * basada en JFrame.dispose()/setVisible() del código Swing eliminado.
 */
public class Navegador {

    private final Stage stage;
    private final ControlPresentacionVenta ventas = new ControlPresentacionVenta();
    private ControlPresentacionCierre cierre;
    private final ControlPresentacionReporte reporte = new ControlPresentacionReporte();

    public Navegador(Stage stage) {
        this.stage = stage;
    }

    public ControlPresentacionVenta ventas() {
        return ventas;
    }

    public ControlPresentacionCierre cierre() {
        if (cierre == null) {
            cierre = new ControlPresentacionCierre();
        }
        return cierre;
    }

    public ControlPresentacionReporte reporte() {
        return reporte;
    }

    public void mostrarLogin() {
        cambiar("/fxml/login.fxml", new LoginController(this), "Tortillería — Inicio de sesión");
    }

    public void mostrarVenta() {
        cambiar("/fxml/venta.fxml", new VentaController(this), "Punto de Venta - Tortillería");
    }

    public void mostrarSeleccionMetodoPago() {
        cambiar("/fxml/seleccionMetodoPago.fxml",
                new SeleccionMetodoPagoController(this), "Método de Pago");
    }

    public void mostrarMetodoPago() {
        cambiar("/fxml/metodoPago.fxml", new MetodoPagoController(this), "Cobro en Efectivo");
    }

    public void mostrarPagoTarjeta(String metodoPago, String etiqueta) {
        cambiar("/fxml/pagoTarjeta.fxml",
                new PagoTarjetaController(this, metodoPago, etiqueta), "Pago con Tarjeta");
    }

    public void mostrarTicket(double kilos, double precioKg, double total) {
        cambiar("/fxml/ticket.fxml", new TicketController(this, kilos, precioKg, total), "Ticket de Venta");
    }

    public void mostrarCancelacion() {
        cambiar("/fxml/cancelacion.fxml", new CancelacionController(this), "Cancelación de Ventas");
    }

    public void mostrarTicketCancelacion(VentaDTO venta) {
        cambiar("/fxml/ticketCancelacion.fxml",
                new TicketCancelacionController(this, venta), "Detalle de Venta");
    }

    public void mostrarCierrePrincipal() {
        cierre = new ControlPresentacionCierre(); // nuevo corte por cada flujo
        cambiar("/fxml/cierrePrincipal.fxml",
                new CierrePrincipalController(this), "Cierre de Caja");
    }

    public void mostrarConteoEfectivo() {
        cambiar("/fxml/conteoEfectivo.fxml",
                new ConteoEfectivoController(this), "Conteo de Efectivo");
    }

    public void mostrarRevisionCorte() {
        cambiar("/fxml/revisionCorte.fxml",
                new RevisionCorteController(this), "Revisión del Corte");
    }

    public void mostrarReporteIncidente() {
        cambiar("/fxml/reporteIncidente.fxml",
                new ReporteIncidenteController(this), "Reporte de Incidente");
    }

    public void mostrarTurnoCerrado() {
        cambiar("/fxml/turnoCerrado.fxml",
                new TurnoCerradoController(this), "Turno Cerrado");
    }

    public void mostrarPedidoDomicilio() {
        cambiar("/fxml/pedido.fxml",
                new PedidoController(this), "Pedido a Domicilio");
    }

    public void mostrarConfigReporte() {
        cambiar("/fxml/configReporte.fxml",
                new ConfigReporteController(this), "Reportes — Configuración");
    }

    public void mostrarReporteVentas() {
        cambiar("/fxml/reporteVentas.fxml",
                new ReporteVentasController(this), "Reporte de Ventas");
    }

    public void mostrarResultadosPeriodo() {
        cambiar("/fxml/resultadosPeriodo.fxml",
                new ResultadosPeriodoController(this), "Resultados del Periodo");
    }

    /** Aviso temporal para pantallas aún no migradas a JavaFX (fases 2-5). */
    public void enConstruccion(String nombre) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("En migración");
        a.setHeaderText(nombre);
        a.setContentText("Esta pantalla se está migrando a JavaFX en una fase posterior.");
        a.showAndWait();
    }

    /**
     * Ejecuta una operación lenta (típicamente una consulta a la BD) en un
     * hilo de fondo para no congelar la UI. Mientras corre, deshabilita la
     * escena y muestra el cursor de espera. Los callbacks se ejecutan en el
     * hilo de JavaFX.
     */
    public <T> void async(Supplier<T> trabajo, Consumer<T> alExito, Consumer<Throwable> alError) {
        Scene scene = stage == null ? null : stage.getScene();
        Parent root = scene == null ? null : scene.getRoot();
        if (root != null) root.setDisable(true);
        if (scene != null) scene.setCursor(Cursor.WAIT);

        Thread t = new Thread(() -> {
            try {
                T resultado = trabajo.get();
                Platform.runLater(() -> {
                    if (root != null) root.setDisable(false);
                    if (scene != null) scene.setCursor(Cursor.DEFAULT);
                    alExito.accept(resultado);
                });
            } catch (Throwable ex) {
                Platform.runLater(() -> {
                    if (root != null) root.setDisable(false);
                    if (scene != null) scene.setCursor(Cursor.DEFAULT);
                    alError.accept(ex);
                });
            }
        }, "bd-async");
        t.setDaemon(true);
        t.start();
    }

    private void cambiar(String fxml, Object controller, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            loader.setController(controller);
            Parent root = loader.load();
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                scene.getStylesheets().add(
                        getClass().getResource("/css/styles.css").toExternalForm());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.setTitle(titulo);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Error de navegación");
            a.setHeaderText("No se pudo abrir la pantalla");
            a.setContentText(String.valueOf(e.getMessage()));
            a.showAndWait();
        }
    }
}
