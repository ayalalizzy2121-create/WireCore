package hn.unah.choluteca.lab.model;

public class KitComponente {
    private int idComponente;
    private int idRecurso;
    private String nombreComponente;
    private int cantidadIncluida;
    private String observaciones;

    public int getIdComponente() { return idComponente; }
    public void setIdComponente(int idComponente) { this.idComponente = idComponente; }

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getNombreComponente() { return nombreComponente; }
    public void setNombreComponente(String nombreComponente) { this.nombreComponente = nombreComponente; }

    public int getCantidadIncluida() { return cantidadIncluida; }
    public void setCantidadIncluida(int cantidadIncluida) { this.cantidadIncluida = cantidadIncluida; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
