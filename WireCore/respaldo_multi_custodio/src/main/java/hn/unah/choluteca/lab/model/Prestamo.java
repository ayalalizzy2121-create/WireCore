package hn.unah.choluteca.lab.model;

import java.time.LocalDateTime;

public class Prestamo {
    private int idPrestamo;
    private String codigoPrestamo;
    private int idSolicitante;
    private String solicitanteTipo;
    private String solicitanteIdentificador;
    private String solicitanteNombre;
    private String solicitanteCorreo;
    private String solicitanteCarrera;
    private Integer idDocenteResponsable;
    private String docenteResponsableNombre;
    private String docenteResponsableCorreo;
    private int idCustodioAutoriza;
    private String custodioAutorizaNombre;
    private LocalDateTime fechaHoraSalida;
    private LocalDateTime fechaHoraLimite;
    private LocalDateTime fechaHoraDevolucionReal;
    private boolean esExcepcionMultidia;
    private String justificacionExcepcion;
    private String proposito;
    private String estadoPrestamo;
    private String observacionesGenerales;
    private int totalItems;
    private int itemsPendientes;

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public String getCodigoPrestamo() { return codigoPrestamo; }
    public void setCodigoPrestamo(String codigoPrestamo) { this.codigoPrestamo = codigoPrestamo; }

    public int getIdSolicitante() { return idSolicitante; }
    public void setIdSolicitante(int idSolicitante) { this.idSolicitante = idSolicitante; }

    public String getSolicitanteTipo() { return solicitanteTipo; }
    public void setSolicitanteTipo(String solicitanteTipo) { this.solicitanteTipo = solicitanteTipo; }

    public String getSolicitanteIdentificador() { return solicitanteIdentificador; }
    public void setSolicitanteIdentificador(String solicitanteIdentificador) { this.solicitanteIdentificador = solicitanteIdentificador; }

    public String getSolicitanteNombre() { return solicitanteNombre; }
    public void setSolicitanteNombre(String solicitanteNombre) { this.solicitanteNombre = solicitanteNombre; }

    public String getSolicitanteCorreo() { return solicitanteCorreo; }
    public void setSolicitanteCorreo(String solicitanteCorreo) { this.solicitanteCorreo = solicitanteCorreo; }

    public String getSolicitanteCarrera() { return solicitanteCarrera; }
    public void setSolicitanteCarrera(String solicitanteCarrera) { this.solicitanteCarrera = solicitanteCarrera; }

    public Integer getIdDocenteResponsable() { return idDocenteResponsable; }
    public void setIdDocenteResponsable(Integer idDocenteResponsable) { this.idDocenteResponsable = idDocenteResponsable; }

    public String getDocenteResponsableNombre() { return docenteResponsableNombre; }
    public void setDocenteResponsableNombre(String docenteResponsableNombre) { this.docenteResponsableNombre = docenteResponsableNombre; }

    public String getDocenteResponsableCorreo() { return docenteResponsableCorreo; }
    public void setDocenteResponsableCorreo(String docenteResponsableCorreo) { this.docenteResponsableCorreo = docenteResponsableCorreo; }

    public int getIdCustodioAutoriza() { return idCustodioAutoriza; }
    public void setIdCustodioAutoriza(int idCustodioAutoriza) { this.idCustodioAutoriza = idCustodioAutoriza; }

    public String getCustodioAutorizaNombre() { return custodioAutorizaNombre; }
    public void setCustodioAutorizaNombre(String custodioAutorizaNombre) { this.custodioAutorizaNombre = custodioAutorizaNombre; }

    public LocalDateTime getFechaHoraSalida() { return fechaHoraSalida; }
    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) { this.fechaHoraSalida = fechaHoraSalida; }

    public LocalDateTime getFechaHoraLimite() { return fechaHoraLimite; }
    public void setFechaHoraLimite(LocalDateTime fechaHoraLimite) { this.fechaHoraLimite = fechaHoraLimite; }

    public LocalDateTime getFechaHoraDevolucionReal() { return fechaHoraDevolucionReal; }
    public void setFechaHoraDevolucionReal(LocalDateTime fechaHoraDevolucionReal) { this.fechaHoraDevolucionReal = fechaHoraDevolucionReal; }

    public boolean isEsExcepcionMultidia() { return esExcepcionMultidia; }
    public void setEsExcepcionMultidia(boolean esExcepcionMultidia) { this.esExcepcionMultidia = esExcepcionMultidia; }

    public String getJustificacionExcepcion() { return justificacionExcepcion; }
    public void setJustificacionExcepcion(String justificacionExcepcion) { this.justificacionExcepcion = justificacionExcepcion; }

    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }

    public String getEstadoPrestamo() { return estadoPrestamo; }
    public void setEstadoPrestamo(String estadoPrestamo) { this.estadoPrestamo = estadoPrestamo; }

    public String getObservacionesGenerales() { return observacionesGenerales; }
    public void setObservacionesGenerales(String observacionesGenerales) { this.observacionesGenerales = observacionesGenerales; }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }

    public int getItemsPendientes() { return itemsPendientes; }
    public void setItemsPendientes(int itemsPendientes) { this.itemsPendientes = itemsPendientes; }
}
