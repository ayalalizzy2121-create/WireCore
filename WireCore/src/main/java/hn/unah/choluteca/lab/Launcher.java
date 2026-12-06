package hn.unah.choluteca.lab;

/**
 * Lanzador auxiliar para ejecutar la aplicación desde JARs o IDEs sin módulos explícitos.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        MainApp.main(args);
    }
}
