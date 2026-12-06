package hn.unah.choluteca.lab.model;

import java.time.LocalDate;

public class Recurso {
    private int idRecurso;
    private String numeroInventario;
    private String nombre;
    private String descripcion;
    private int idCategoria;
    private String categoriaNombre;
    private int idCustodio;
    private String custodioNombre;
    private String custodioArea;
    private boolean esKit;
    private int cantidadTotal;
    private int cantidadDisponible;
    private String estadoFisico;
    private String estadoOperativo;
    private String ubicacion;
    private LocalDate fechaAdquisicion;
    private Integer vidaUtilMeses;
    private Integer mesesUsoActual;
    private String observacionesFisicas;
    private String imagenRuta;
    private boolean activo;
    private int cantidadComponentesKit;

    public int getIdRecurso() { return idRecurso; }
    public void setIdRecurso(int idRecurso) { this.idRecurso = idRecurso; }

    public String getNumeroInventario() { return numeroInventario; }
    public void setNumeroInventario(String numeroInventario) { this.numeroInventario = numeroInventario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }

    public int getIdCustodio() { return idCustodio; }
    public void setIdCustodio(int idCustodio) { this.idCustodio = idCustodio; }

    public String getCustodioNombre() { return custodioNombre; }
    public void setCustodioNombre(String custodioNombre) { this.custodioNombre = custodioNombre; }

    public String getCustodioArea() { return custodioArea; }
    public void setCustodioArea(String custodioArea) { this.custodioArea = custodioArea; }

    public boolean isEsKit() { return esKit; }
    public void setEsKit(boolean esKit) { this.esKit = esKit; }

    public int getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(int cantidadTotal) { this.cantidadTotal = cantidadTotal; }

    public int getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(int cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public String getEstadoFisico() { return estadoFisico; }
    public void setEstadoFisico(String estadoFisico) { this.estadoFisico = estadoFisico; }

    public String getEstadoOperativo() { return estadoOperativo; }
    public void setEstadoOperativo(String estadoOperativo) { this.estadoOperativo = estadoOperativo; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public LocalDate getFechaAdquisicion() { return fechaAdquisicion; }
    public void setFechaAdquisicion(LocalDate fechaAdquisicion) { this.fechaAdquisicion = fechaAdquisicion; }

    public Integer getVidaUtilMeses() { return vidaUtilMeses; }
    public void setVidaUtilMeses(Integer vidaUtilMeses) { this.vidaUtilMeses = vidaUtilMeses; }

    public Integer getMesesUsoActual() { return mesesUsoActual; }
    public void setMesesUsoActual(Integer mesesUsoActual) { this.mesesUsoActual = mesesUsoActual; }

    public String getObservacionesFisicas() { return observacionesFisicas; }
    public void setObservacionesFisicas(String observacionesFisicas) { this.observacionesFisicas = observacionesFisicas; }

    public String getImagenRuta() { return imagenRuta; }
    public void setImagenRuta(String imagenRuta) { this.imagenRuta = imagenRuta; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getCantidadComponentesKit() { return cantidadComponentesKit; }
    public void setCantidadComponentesKit(int cantidadComponentesKit) { this.cantidadComponentesKit = cantidadComponentesKit; }

    @Override
    public String toString() {
        return "[" + numeroInventario + "] " + nombre + " (Disp: " + cantidadDisponible + ")";
    }
}
