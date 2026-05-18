package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;

/** Confirmación de cierre exitoso; regresa al punto de venta. */
public class TurnoCerradoController {

    private final Navegador navegador;

    public TurnoCerradoController(Navegador navegador) {
        this.navegador = navegador;
    }

    @FXML
    private void onContinuar() {
        navegador.mostrarVenta();
    }
}
