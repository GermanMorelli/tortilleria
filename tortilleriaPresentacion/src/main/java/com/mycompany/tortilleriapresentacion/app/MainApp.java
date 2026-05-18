package com.mycompany.tortilleriapresentacion.app;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX de la Tortillería. Sustituye al antiguo arranque Swing
 * (TortilleriaPresentacion + UITheme). Abre la pantalla de inicio de sesión.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Navegador navegador = new Navegador(stage);
        stage.setMinWidth(440);
        stage.setMinHeight(320);
        navegador.mostrarLogin();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
