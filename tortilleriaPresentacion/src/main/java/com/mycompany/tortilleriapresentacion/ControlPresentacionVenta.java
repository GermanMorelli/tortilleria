package com.mycompany.tortilleriapresentacion;

import com.mycompany.tortilleriadtos.DetalleVentaDTO;
import com.mycompany.tortilleriadtos.VentaDTO;
import com.mycompany.tortilleriadtos.VentaLocalDTO;
import com.mycompany.tortillerianegocio.FachadaVenta;
import com.mycompany.tortillerianegocio.IFachadaVentas;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Mediador de la capa de presentación de ventas. Mantiene el estado del
 * carrito y delega la lógica de negocio en {@link IFachadaVentas}.
 *
 * Ya NO conoce la UI: la navegación entre pantallas vive en Navegador
 * (JavaFX). Esta clase no importa nada de Swing/AWT.
 */
public class ControlPresentacionVenta {

    private final IFachadaVentas fachada = new FachadaVenta();
    private final List<DetalleVentaDTO> carritoActual = new ArrayList<>();
    private double totalActual = 0.0;

    /** Resultado de un intento de cobro; lleva los datos del ticket. */
    public record ResultadoCobro(boolean exito, double kilos, double precioKg, double total) {}

    public void agregarProducto(String nombre, String tipoProducto, double kilos) {
        double subtotal = fachada.calcularTotal(kilos);
        carritoActual.add(new DetalleVentaDTO(nombre, tipoProducto, kilos, subtotal));
        totalActual += subtotal;
    }

    public double getTotalActual() {
        return totalActual;
    }

    public List<DetalleVentaDTO> getCarritoActual() {
        return carritoActual;
    }

    public ResultadoCobro solicitarCobro(double efectivoRecibido, String metodoPago) {
        VentaDTO ventaNueva =
                new VentaLocalDTO(0, totalActual, new Date(), metodoPago, carritoActual);

        boolean exito = fachada.confirmarVentaLocal(ventaNueva, efectivoRecibido);
        if (!exito) {
            return new ResultadoCobro(false, 0, 0, 0);
        }

        double kilosTotales = 0.0;
        for (DetalleVentaDTO producto : carritoActual) {
            kilosTotales += producto.getCantidadKilos();
        }
        double totalDeLaVenta = totalActual;
        double precioPorKg = (kilosTotales > 0) ? (totalDeLaVenta / kilosTotales) : 0;

        carritoActual.clear();
        totalActual = 0.0;
        return new ResultadoCobro(true, kilosTotales, precioPorKg, totalDeLaVenta);
    }

    public List<VentaDTO> obtenerTodasLasVentas() {
        return fachada.obtenerTodasLasVentas();
    }

    public boolean cancelarVenta(int idVenta) {
        return fachada.cancelarVenta(idVenta);
    }
}
