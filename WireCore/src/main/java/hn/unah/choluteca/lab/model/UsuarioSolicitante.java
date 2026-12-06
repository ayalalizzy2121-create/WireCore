package hn.unah.choluteca.lab.model;

public class UsuarioSolicitante {
    private int idUsuario;
    private String tipoUsuario;
    private String identificadorInstitucional;
    private String nombreCompleto;
    private Integer idCarrera;
    private String carreraNombre;
    private boolean esCarreraSistemas;
    private String correo;
    private String telefono;
    private boolean activo;
    private int prestamosActivos;
    private int prestamosVencidos;
    private int incidenciasPendientes;

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getIdentificadorInstitucional() { return identificadorInstitucional; }
    public void setIdentificadorInstitucional(String identificadorInstitucional) { this.identificadorInstitucional = identificadorInstitucional; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public Integer getIdCarrera() { return idCarrera; }
    public void setIdCarrera(Integer idCarrera) { this.idCarrera = idCarrera; }

    public String getCarreraNombre() { return carreraNombre; }
    public void setCarreraNombre(String carreraNombre) { this.carreraNombre = carreraNombre; }

    public boolean isEsCarreraSistemas() { return esCarreraSistemas; }
    public void setEsCarreraSistemas(boolean esCarreraSistemas) { this.esCarreraSistemas = esCarreraSistemas; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getPrestamosActivos() { return prestamosActivos; }
    public void setPrestamosActivos(int prestamosActivos) { this.prestamosActivos = prestamosActivos; }

    public int getPrestamosVencidos() { return prestamosVencidos; }
    public void setPrestamosVencidos(int prestamosVencidos) { this.prestamosVencidos = prestamosVencidos; }

    public int getIncidenciasPendientes() { return incidenciasPendientes; }
    public void setIncidenciasPendientes(int incidenciasPendientes) { this.incidenciasPendientes = incidenciasPendientes; }

    @Override
    public String toString() {
        if (carreraNombre != null && !carreraNombre.isBlank()) {
            return identificadorInstitucional + " — " + nombreCompleto + " (" + carreraNombre + ")";
        }
        return identificadorInstitucional + " — " + nombreCompleto;
    }
}
