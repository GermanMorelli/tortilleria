package reporte;

import java.time.LocalDate;

/**
 * Mediador de reportes. Delega en {@link FachadaReporte} y guarda el último
 * reporte generado. Sin dependencias de UI (la navegación vive en Navegador).
 */
public class ControlPresentacionReporte {

    private final FachadaReporte negocio = new FachadaReporte();
    private ReporteVentasDTO reporteActual;

    /** Genera y guarda el reporte del periodo. Puede lanzar si falla la BD. */
    public ReporteVentasDTO generarReporte(LocalDate fechaInicio, LocalDate fechaFin) {
        this.reporteActual = negocio.generarReporte(fechaInicio, fechaFin);
        return this.reporteActual;
    }

    public ReporteVentasDTO getReporteActual() {
        return reporteActual;
    }
}
