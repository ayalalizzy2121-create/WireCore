package hn.unah.choluteca.lab.model;

import java.time.LocalDateTime;

public class ReportePrestamoActivo {
    private int idPrestamo;
    private String codigoPrestamo;
    private String estadoPrestamo;
    private LocalDateTime fechaHoraSalida;
    private LocalDateTime fechaHoraLimite;
    private boolean estaVencido;
    private long minutosRetraso;
    private String solicitanteTipo;
    private String solicitanteIdentificador;
    private String solicitanteNombre;
    private String solicitanteCarrera;
    private String docenteResponsableNombre;
    private String numeroInventario;
    private String recursoNombre;
    private String categoriaNombre;
    private String custodioRecursoNombre;
    private int cantidadPrestada;
    private String estadoFisicoEntrega;

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public String getCodigoPrestamo() { return codigoPrestamo; }
    public void setCodigoPrestamo(String codigoPrestamo) { this.codigoPrestamo = codigoPrestamo; }

    public String getEstadoPrestamo() { return estadoPrestamo; }
    public void setEstadoPrestamo(String estadoPrestamo) { this.estadoPrestamo = estadoPrestamo; }

    public LocalDateTime getFechaHoraSalida() { return fechaHoraSalida; }
    public void setFechaHoraSalida(LocalDateTime fechaHoraSalida) { this.fechaHoraSalida = fechaHoraSalida; }

    public LocalDateTime getFechaHoraLimite() { return fechaHoraLimite; }
    public void setFechaHoraLimite(LocalDateTime fechaHoraLimite) { this.fechaHoraLimite = fechaHoraLimite; }

    public boolean isEstaVencido() { return estaVencido; }
    public void setEstaVencido(boolean estaVencido) { this.estaVencido = estaVencido; }

    public long getMinutosRetraso() { return minutosRetraso; }
    public void setMinutosRetraso(long minutosRetraso) { this.minutosRetraso = minutosRetraso; }

    public String getSolicitanteTipo() { return solicitanteTipo; }
    public void setSolicitanteTipo(String solicitanteTipo) { this.solicitanteTipo = solicitanteTipo; }

    public String getSolicitanteIdentificador() { return solicitanteIdentificador; }
    public void setSolicitanteIdentificador(String solicitanteIdentificador) { this.solicitanteIdentificador = solicitanteIdentificador; }

    public String getSolicitanteNombre() { return solicitanteNombre; }
    public void setSolicitanteNombre(String solicitanteNombre) { this.solicitanteNombre = solicitanteNombre; }

    public String getSolicitanteCarrera() { return solicitanteCarrera; }
    public void setSolicitanteCarrera(String solicitanteCarrera) { this.solicitanteCarrera = solicitanteCarrera; }

    public String getDocenteResponsableNombre() { return docenteResponsableNombre; }
    public void setDocenteResponsableNombre(String docenteResponsableNombre) { this.docenteResponsableNombre = docenteResponsableNombre; }

    public String getNumeroInventario() { return numeroInventario; }
    public void setNumeroInventario(String numeroInventario) { this.numeroInventario = numeroInventario; }

    public String getRecursoNombre() { return recursoNombre; }
    public void setRecursoNombre(String recursoNombre) { this.recursoNombre = recursoNombre; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public String getCustodioRecursoNombre() { return custodioRecursoNombre; }
    public void setCustodioRecursoNombre(String custodioRecursoNombre) { this.custodioRecursoNombre = custodioRecursoNombre; }

    public int getCantidadPrestada() { return cantidadPrestada; }
    public void setCantidadPrestada(int cantidadPrestada) { this.cantidadPrestada = cantidadPrestada; }

    public String getEstadoFisicoEntrega() { return estadoFisicoEntrega; }
    public void setEstadoFisicoEntrega(String estadoFisicoEntrega) { this.estadoFisicoEntrega = estadoFisicoEntrega; }
}
