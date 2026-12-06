package hn.unah.choluteca.lab.model;

public class Custodio {
    private int idCustodio;
    private String codigoEmpleado;
    private String nombreCompleto;
    private String cargo;
    private String areaAsignada;
    private String correo;
    private String usuarioLogin;
    private String passwordHash;
    private String passwordSalt;
    private String rol;
    private boolean activo;

    public Custodio() {
    }

    public Custodio(int idCustodio, String nombreCompleto) {
        this.idCustodio = idCustodio;
        this.nombreCompleto = nombreCompleto;
    }

    public int getIdCustodio() { return idCustodio; }
    public void setIdCustodio(int idCustodio) { this.idCustodio = idCustodio; }

    public String getCodigoEmpleado() { return codigoEmpleado; }
    public void setCodigoEmpleado(String codigoEmpleado) { this.codigoEmpleado = codigoEmpleado; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public String getAreaAsignada() { return areaAsignada; }
    public void setAreaAsignada(String areaAsignada) { this.areaAsignada = areaAsignada; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getUsuarioLogin() { return usuarioLogin; }
    public void setUsuarioLogin(String usuarioLogin) { this.usuarioLogin = usuarioLogin; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombreCompleto;
    }
}
