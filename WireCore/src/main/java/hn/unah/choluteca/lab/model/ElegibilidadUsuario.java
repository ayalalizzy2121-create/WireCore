package hn.unah.choluteca.lab.model;

public class ElegibilidadUsuario {
    private int idUsuario;
    private String tipoUsuario;
    private String identificadorInstitucional;
    private String nombreCompleto;
    private boolean activo;
    private String carreraNombre;
    private boolean esCarreraSistemas;
    private boolean requiereDocenteResponsable;
    private int prestamosActivos;
    private int prestamosVencidos;
    private int incidenciasAbiertas;

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getIdentificadorInstitucional() { return identificadorInstitucional; }
    public void setIdentificadorInstitucional(String identificadorInstitucional) { this.identificadorInstitucional = identificadorInstitucional; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getCarreraNombre() { return carreraNombre; }
    public void setCarreraNombre(String carreraNombre) { this.carreraNombre = carreraNombre; }

    public boolean isEsCarreraSistemas() { return esCarreraSistemas; }
    public void setEsCarreraSistemas(boolean esCarreraSistemas) { this.esCarreraSistemas = esCarreraSistemas; }

    public boolean isRequiereDocenteResponsable() { return requiereDocenteResponsable; }
    public void setRequiereDocenteResponsable(boolean requiereDocenteResponsable) { this.requiereDocenteResponsable = requiereDocenteResponsable; }

    public int getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }

    public int getPrestamosVencidos() { return prestamosVencidos; }
    public void setPrestamosVencidos(int prestamosVencidos) { this.prestamosVencidos = prestamosVencidos; }

    public int getIncidenciasAbiertas() { return incidenciasAbiertas; }
    public void setIncidenciasAbiertas(int incidenciasAbiertas) { this.incidenciasAbiertas = incidenciasAbiertas; }

    public boolean tieneBloqueo() {
        return !activo || prestamosVencidos > 0 || incidenciasAbiertas > 0;
    }
}
