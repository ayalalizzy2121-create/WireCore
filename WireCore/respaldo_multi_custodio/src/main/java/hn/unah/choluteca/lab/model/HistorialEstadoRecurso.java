package hn.unah.choluteca.lab.model;

import java.time.LocalDateTime;

public class HistorialEstadoRecurso {
    private int idHistorial;
    private int idRecurso;
    private String estadoOperativoAnterior;
    private String estadoOperativoNuevo;
    private String estadoFisicoAnterior;
    private String estadoFisicoNuevo;
    private String motivo;
    private Integer idCustodio;
    private String custodioNombre;
    private LocalDateTime fechaCambio;

    public int getIdHistorial() { return idHistorial; }
    public void setIdHistorial(int idHistorial) { this.idHistorial = idHistorial; }

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getEstadoOperativoAnterior() { return estadoOperativoAnterior; }
    public void setEstadoOperativoAnterior(String estadoOperativoAnterior) { this.estadoOperativoAnterior = estadoOperativoAnterior; }

    public String getEstadoOperativoNuevo() { return estadoOperativoNuevo; }
    public void setEstadoOperativoNuevo(String estadoOperativoNuevo) { this.estadoOperativoNuevo = estadoOperativoNuevo; }

    public String getEstadoFisicoAnterior() { return estadoFisicoAnterior; }
    public void setEstadoFisicoAnterior(String estadoFisicoAnterior) { this.estadoFisicoAnterior = estadoFisicoAnterior; }

    public String getEstadoFisicoNuevo() { return estadoFisicoNuevo; }
    public void setEstadoFisicoNuevo(String estadoFisicoNuevo) { this.estadoFisicoNuevo = estadoFisicoNuevo; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public Integer getIdCustodio() { return idCustodio; }
    public void setIdCustodio(Integer idCustodio) { this.idCustodio = idCustodio; }

    public String getCustodioNombre() { return custodioNombre; }
    public void setCustodioNombre(String custodioNombre) { this.custodioNombre = custodioNombre; }

    public LocalDateTime getFechaCambio() { return fechaCambio; }
    public void setFechaCambio(LocalDateTime fechaCambio) { this.fechaCambio = fechaCambio; }
}
