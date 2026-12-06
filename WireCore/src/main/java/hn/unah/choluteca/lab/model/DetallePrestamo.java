package hn.unah.choluteca.lab.model;

import java.time.LocalDateTime;

public class DetallePrestamo {
    private int idDetalle;
    private int idPrestamo;
    private int idRecurso;
    private String numeroInventario;
    private String recursoNombre;
    private String categoriaNombre;
    private int idCustodioRecurso;
    private String custodioRecursoNombre;
    private int cantidadPrestada;
    private int cantidadDevuelta;
    private String estadoFisicoEntrega;
    private boolean accesoriosVerificadosEntrega;
    private String observacionesEntrega;
    private String estadoFisicoDevolucion;
    private Boolean accesoriosVerificadosDevolucion;
    private String observacionesDevolucion;
    private boolean devuelto;
    private LocalDateTime fechaDevolucionItem;

    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }

    public int getIdPrestamo() { return idPrestamo; }
    public void setIdPrestamo(int idPrestamo) { this.idPrestamo = idPrestamo; }

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getNumeroInventario() { return numeroInventario; }
    public void setNumeroInventario(String numeroInventario) { this.numeroInventario = numeroInventario; }

    public String getRecursoNombre() { return recursoNombre; }
    public void setRecursoNombre(String recursoNombre) { this.recursoNombre = recursoNombre; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public int getIdCustodioRecurso() { return idCustodioRecurso; }
    public void setIdCustodioRecurso(int idCustodioRecurso) { this.idCustodioRecurso = idCustodioRecurso; }

    public String getCustodioRecursoNombre() { return custodioRecursoNombre; }
    public void setCustodioRecursoNombre(String custodioRecursoNombre) { this.custodioRecursoNombre = custodioRecursoNombre; }

    public int getCantidadPrestada() { return cantidadPrestada; }
    public void setCantidadPrestada(int cantidadPrestada) { this.cantidadPrestada = cantidadPrestada; }

    public int getCantidadDevuelta() { return cantidadDevuelta; }
    public void setCantidadDevuelta(int cantidadDevuelta) { this.cantidadDevuelta = cantidadDevuelta; }

    public String getEstadoFisicoEntrega() { return estadoFisicoEntrega; }
    public void setEstadoFisicoEntrega(String estadoFisicoEntrega) { this.estadoFisicoEntrega = estadoFisicoEntrega; }

    public boolean isAccesoriosVerificadosEntrega() { return accesoriosVerificadosEntrega; }
    public void setAccesoriosVerificadosEntrega(boolean accesoriosVerificadosEntrega) { this.accesoriosVerificadosEntrega = accesoriosVerificadosEntrega; }

    public String getObservacionesEntrega() { return observacionesEntrega; }
    public void setObservacionesEntrega(String observacionesEntrega) { this.observacionesEntrega = observacionesEntrega; }

    public String getEstadoFisicoDevolucion() { return estadoFisicoDevolucion; }
    public void setEstadoFisicoDevolucion(String estadoFisicoDevolucion) { this.estadoFisicoDevolucion = estadoFisicoDevolucion; }

    public Boolean getAccesoriosVerificadosDevolucion() { return accesoriosVerificadosDevolucion; }
    public void setAccesoriosVerificadosDevolucion(Boolean accesoriosVerificadosDevolucion) { this.accesoriosVerificadosDevolucion = accesoriosVerificadosDevolucion; }

    public String getObservacionesDevolucion() { return observacionesDevolucion; }
    public void setObservacionesDevolucion(String observacionesDevolucion) { this.observacionesDevolucion = observacionesDevolucion; }

    public boolean isDevuelto() { return devuelto; }
    public void setDevuelto(boolean devuelto) { this.devuelto = devuelto; }

    public LocalDateTime getFechaDevolucionItem() { return fechaDevolucionItem; }
    public void setFechaDevolucionItem(LocalDateTime fechaDevolucionItem) { this.fechaDevolucionItem = fechaDevolucionItem; }
}
