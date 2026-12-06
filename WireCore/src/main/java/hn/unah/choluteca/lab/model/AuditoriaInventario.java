package hn.unah.choluteca.lab.model;

import java.time.LocalDateTime;

public class AuditoriaInventario {
    private int idAuditoria;
    private String codigoAuditoria;
    private LocalDateTime fechaAuditoria;
    private String auditorNombre;
    private String origenComision;
    private Integer idCustodioResponsable;
    private String custodioNombre;
    private int totalRecursosVerificados;
    private int totalConNovedades;
    private String observaciones;

    public int getIdAuditoria() { return idAuditoria; }
    public void setIdAuditoria(int idAuditoria) { this.idAuditoria = idAuditoria; }

    public String getCodigoAuditoria() { return codigoAuditoria; }
    public void setCodigoAuditoria(String codigoAuditoria) { this.codigoAuditoria = codigoAuditoria; }

    public LocalDateTime getFechaAuditoria() { return fechaAuditoria; }
    public void setFechaAuditoria(LocalDateTime fechaAuditoria) { this.fechaAuditoria = fechaAuditoria; }

    public String getAuditorNombre() { return auditorNombre; }
    public void setAuditorNombre(String auditorNombre) { this.auditorNombre = auditorNombre; }

    public String getOrigenComision() { return origenComision; }
    public void setOrigenComision(String origenComision) { this.origenComision = origenComision; }

    public Integer getIdCustodioResponsable() { return idCustodioResponsable; }
    public void setIdCustodioResponsable(Integer idCustodioResponsable) { this.idCustodioResponsable = idCustodioResponsable; }

    public String getCustodioNombre() { return custodioNombre; }
    public void setCustodioNombre(String custodioNombre) { this.custodioNombre = custodioNombre; }

    public int getTotalRecursosVerificados() { return totalRecursosVerificados; }
    public void setTotalRecursosVerificados(int totalRecursosVerificados) { this.totalRecursosVerificados = totalRecursosVerificados; }

    public int getTotalConNovedades() { return totalConNovedades; }
    public void setTotalConNovedades(int totalConNovedades) { this.totalConNovedades = totalConNovedades; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
