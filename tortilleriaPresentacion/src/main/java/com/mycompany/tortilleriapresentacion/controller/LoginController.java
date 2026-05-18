package com.mycompany.tortilleriapresentacion.controller;

import com.mycompany.tortilleriapresentacion.app.Navegador;
import javafx.fxml.FXML;

/** Pantalla de inicio de sesión: avanza al punto de venta. */
public class LoginController {

    private final Navegador navegador;

    public LoginController(Navegador navegador) {
        this.navegador = navegador;
    }

    @FXML
    private void onIniciarSesion() {
        navegador.mostrarVenta();
    }
}
