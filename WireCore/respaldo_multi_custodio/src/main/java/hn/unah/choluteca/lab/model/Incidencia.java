package hn.unah.choluteca.lab.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Incidencia {
    private int idIncidencia;
    private Integer idPrestamo;
    private String codigoPrestamo;
    private Integer idDetallePrestamo;
    private int idRecurso;
    private String numeroInventario;
    private String recursoNombre;
    private int idCustodioRecurso;
    private Integer idResponsableUsuario;
    private String responsableIdentificador;
    private String responsableNombre;
    private String responsableTipo;
    private String responsableCorreo;
    private int idCustodioRegistra;
    private String custodioRegistraNombre;
    private String tipoIncidencia;
    private String severidad;
    private String descripcion;
    private String accionInventario;
    private String resolucionRequerida;
    private BigDecimal montoEstimado;
    private String estadoIncidencia;
    private LocalDateTime fechaReporte;
    private LocalDateTime fechaResolucion;
    private String observacionesResolucion;

    public int getIdIncidencia() { return idIncidencia; }
    public void setIdIncidencia(int idIncidencia) { this.idIncidencia = idIncidencia; }

    public Integer getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(Integer idPrestamo) { this.idPrestamo = idPrestamo; }

    public String getCodigoPrestamo() { return codigoPrestamo; }
    public void setCodigoPrestamo(String codigoPrestamo) { this.codigoPrestamo = codigoPrestamo; }

    public Integer getIdDetallePrestamo() { return idDetallePrestamo; }
    public void setIdDetallePrestamo(Integer idDetallePrestamo) { this.idDetallePrestamo = idDetallePrestamo; }

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getNumeroInventario() { return numeroInventario; }
    public void setNumeroInventario(String numeroInventario) { this.numeroInventario = numeroInventario; }

    public String getRecursoNombre() { return recursoNombre; }
    public void setRecursoNombre(String recursoNombre) { this.recursoNombre = recursoNombre; }

    public int getIdCustodioRecurso() { return idCustodioRecurso; }
    public void setIdCustodioRecurso(int idCustodioRecurso) { this.idCustodioRecurso = idCustodioRecurso; }

    public Integer getIdResponsableUsuario() { return idResponsableUsuario; }
    public void setIdResponsableUsuario(Integer idResponsableUsuario) { this.idResponsableUsuario = idResponsableUsuario; }

    public String getResponsableIdentificador() { return responsableIdentificador; }
    public void setResponsableIdentificador(String responsableIdentificador) { this.responsableIdentificador = responsableIdentificador; }

    public String getResponsableNombre() { return responsableNombre; }
    public void setResponsableNombre(String responsableNombre) { this.responsableNombre = responsableNombre; }

    public String getResponsableTipo() { return responsableTipo; }
    public void setResponsableTipo(String responsableTipo) { this.responsableTipo = responsableTipo; }

    public String getResponsableCorreo() { return responsableCorreo; }
    public void setResponsableCorreo(String responsableCorreo) { this.responsableCorreo = responsableCorreo; }

    public int getIdCustodioRegistra() { return idCustodioRegistra; }
    public void setIdCustodioRegistra(int idCustodioRegistra) { this.idCustodioRegistra = idCustodioRegistra; }

    public String getCustodioRegistraNombre() { return custodioRegistraNombre; }
    public void setCustodioRegistraNombre(String custodioRegistraNombre) { this.custodioRegistraNombre = custodioRegistraNombre; }

    public String getTipoIncidencia() { return tipoIncidencia; }
    public void setTipoIncidencia(String tipoIncidencia) { this.tipoIncidencia = tipoIncidencia; }

    public String getSeveridad() { return severidad; }
    public void setSeveridad(String severidad) { this.severidad = severidad; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getAccionInventario() { return accionInventario; }
    public void setAccionInventario(String accionInventario) { this.accionInventario = accionInventario; }

    public String getResolucionRequerida() { return resolucionRequerida; }
    public void setResolucionRequerida(String resolucionRequerida) { this.resolucionRequerida = resolucionRequerida; }

    public BigDecimal getMontoEstimado() { return montoEstimado; }
    public void setMontoEstimado(BigDecimal montoEstimado) { this.montoEstimado = montoEstimado; }

    public String getEstadoIncidencia() { return estadoIncidencia; }
    public void setEstadoIncidencia(String estadoIncidencia) { this.estadoIncidencia = estadoIncidencia; }

    public LocalDateTime getFechaReporte() { return fechaReporte; }
    public void setFechaReporte(LocalDateTime fechaReporte) { this.fechaReporte = fechaReporte; }

    public LocalDateTime getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(LocalDateTime fechaResolucion) { this.fechaResolucion = fechaResolucion; }

    public String getObservacionesResolucion() { return observacionesResolucion; }
    public void setObservacionesResolucion(String observacionesResolucion) { this.observacionesResolucion = observacionesResolucion; }
}
