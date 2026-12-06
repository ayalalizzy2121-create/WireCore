package hn.unah.choluteca.lab.model;

public class DashboardResumen {
    private int recursosDisponibles;
    private int recursosPrestados;
    private int recursosReparacion;
    private int prestamosActivos;
    private int prestamosVencidos;
    private int incidenciasAbiertas;

    public int getRecursosDisponibles() { return recursosDisponibles; }
    public void setRecursosDisponibles(int recursosDisponibles) { this.recursosDisponibles = recursosDisponibles; }

    public int getRecursosPrestados() { return recursosPrestados; }
    public void setRecursosPrestados(int recursosPrestados) { this.recursosPrestados = recursosPrestados; }

    public int getRecursosReparacion() { return recursosReparacion; }
    public void setRecursosReparacion(int recursosReparacion) { this.recursosReparacion = recursosReparacion; }

    public int getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }

    public int getPrestamosVencidos() { return prestamosVencidos; }
    public void setPrestamosVencidos(int prestamosVencidos) { this.prestamosVencidos = prestamosVencidos; }

    public int getIncidenciasAbiertas() { return incidenciasAbiertas; }
    public void setIncidenciasAbiertas(int incidenciasAbiertas) { this.incidenciasAbiertas = incidenciasAbiertas; }
}
