package cierreCaja;

/**
 * Mediador del cierre de caja. Mantiene el corte temporal y delega en
 * {@link FachadaCaja}. Sin dependencias de UI: la navegación vive en
 * el Navegador (JavaFX).
 */
public class ControlPresentacionCierre {

    private final FachadaCaja fachada = new FachadaCaja();
    private CorteCajaDTO corteTemporal;

    public double[] obtenerTotalesDelDia() {
        return fachada.obtenerTotalesDia();
    }

    /** Calcula el corte con el efectivo físico contado y lo deja en memoria. */
    public CorteCajaDTO procesarConteo(double efectivoFisico) {
        this.corteTemporal = fachada.calcularCierre(efectivoFisico);
        return this.corteTemporal;
    }

    public CorteCajaDTO getCorteTemporal() {
        return corteTemporal;
    }

    /** Persiste el corte. Devuelve true si se guardó correctamente. */
    public boolean finalizarCorte() {
        return fachada.procesarCierre(this.corteTemporal);
    }
}
