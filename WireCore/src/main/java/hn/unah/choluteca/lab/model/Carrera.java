package hn.unah.choluteca.lab.model;

public class Carrera {
    private int idCarrera;
    private String codigoCarrera;
    private String nombre;
    private boolean esCarreraSistemas;
    private boolean activo;

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public String getCodigoCarrera() { return codigoCarrera; }
    public void setCodigoCarrera(String codigoCarrera) { this.codigoCarrera = codigoCarrera; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public boolean isEsCarreraSistemas() { return esCarreraSistemas; }
    public void setEsCarreraSistemas(boolean esCarreraSistemas) { this.esCarreraSistemas = esCarreraSistemas; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombre + (esCarreraSistemas ? " (Sistemas)" : "");
    }
}
