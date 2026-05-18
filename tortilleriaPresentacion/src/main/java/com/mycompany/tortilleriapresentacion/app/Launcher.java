package com.mycompany.tortilleriapresentacion.app;

/**
 * Punto de entrada para ejecución por classpath (Maven exec / NetBeans Run).
 * No extiende Application a propósito: así la JVM no exige los módulos JavaFX
 * en el module-path y evita el error "JavaFX runtime components are missing".
 */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
