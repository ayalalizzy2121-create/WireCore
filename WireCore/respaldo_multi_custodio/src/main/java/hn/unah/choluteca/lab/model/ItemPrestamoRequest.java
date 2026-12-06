package hn.unah.choluteca.lab.model;

/**
 * Ítem de solicitud para registrar un préstamo multi-ítem mediante JSON en procedimiento almacenado.
 */
public class ItemPrestamoRequest {
    private int idRecurso;
    private String numeroInventario;
    private String recursoNombre;
    private int cantidad;
    private String estadoFisicoEntrega;
    private boolean accesoriosVerificados;
    private String observacionesEntrega;

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getNumeroInventario() { return numeroInventario; }
    public void setNumeroInventario(String numeroInventario) { this.numeroInventario = numeroInventario; }

    public String getRecursoNombre() { return recursoNombre; }
    public void setRecursoNombre(String recursoNombre) { this.recursoNombre = recursoNombre; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getEstadoFisicoEntrega() { return estadoFisicoEntrega; }
    public void setEstadoFisicoEntrega(String estadoFisicoEntrega) { this.estadoFisicoEntrega = estadoFisicoEntrega; }

    public boolean isAccesoriosVerificados() { return accesoriosVerificados; }
    public void setAccesoriosVerificados(boolean accesoriosVerificados) { this.accesoriosVerificados = accesoriosVerificados; }

    public String getObservacionesEntrega() { return observacionesEntrega; }
    public void setObservacionesEntrega(String observacionesEntrega) { this.observacionesEntrega = observacionesEntrega; }
}
