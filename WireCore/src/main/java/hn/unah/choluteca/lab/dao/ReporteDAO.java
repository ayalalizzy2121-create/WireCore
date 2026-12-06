package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.AuditoriaInventario;
import hn.unah.choluteca.lab.model.DashboardResumen;
import hn.unah.choluteca.lab.model.Recurso;
import hn.unah.choluteca.lab.model.ReporteAuditoriaItem;
import hn.unah.choluteca.lab.model.ReportePrestamoActivo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO extends BaseDAO {

    public DashboardResumen obtenerResumenDashboard(Integer idCustodio) throws SQLException {
        DashboardResumen resumen = new DashboardResumen();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_dashboard_resumen(?)}")) {
            setNullableInt(cs, 1, idCustodio);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    resumen.setRecursosDisponibles(rs.getInt("recursos_disponibles"));
                    resumen.setRecursosPrestados(rs.getInt("recursos_prestados"));
                    resumen.setRecursosReparacion(rs.getInt("recursos_reparacion"));
                    resumen.setPrestamosActivos(rs.getInt("prestamos_activos"));
                    resumen.setPrestamosVencidos(rs.getInt("prestamos_vencidos"));
                    resumen.setIncidenciasAbiertas(rs.getInt("incidencias_abiertas"));
                }
            }
        }
        return resumen;
    }

    public List<Recurso> disponibilidadPorCustodio(Integer idCategoria, Integer idCustodio) throws SQLException {
        List<Recurso> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_reporte_disponibilidad_por_custodio(?, ?)}")) {
            setNullableInt(cs, 1, idCategoria);
            setNullableInt(cs, 2, idCustodio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Recurso r = new Recurso();
                    r.setIdRecurso(rs.getInt("id_recurso"));
                    r.setNumeroInventario(rs.getString("numero_inventario"));
                    r.setNombre(rs.getString("nombre"));
                    r.setCategoriaNombre(rs.getString("categoria_nombre"));
                    r.setCustodioNombre(rs.getString("custodio_nombre"));
                    r.setCustodioArea(rs.getString("custodio_area"));
                    r.setEsKit(rs.getBoolean("es_kit"));
                    r.setCantidadTotal(rs.getInt("cantidad_total"));
                    r.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                    r.setEstadoFisico(rs.getString("estado_fisico"));
                    r.setEstadoOperativo(rs.getString("estado_operativo"));
                    r.setUbicacion(rs.getString("ubicacion"));
                    r.setImagenRuta(rs.getString("imagen_ruta"));
                    r.setActivo(true);
                    list.add(r);
                }
            }
        }
        return list;
    }

    public List<ReportePrestamoActivo> prestamosActivosQuienTiene(boolean soloVencidos, Integer idCustodio) throws SQLException {
        List<ReportePrestamoActivo> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_reporte_prestamos_activos_quien_tiene(?, ?)}")) {
            cs.setBoolean(1, soloVencidos);
            setNullableInt(cs, 2, idCustodio);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    ReportePrestamoActivo item = new ReportePrestamoActivo();
                    item.setIdPrestamo(rs.getInt("id_prestamo"));
                    item.setCodigoPrestamo(rs.getString("codigo_prestamo"));
                    item.setEstadoPrestamo(rs.getString("estado_prestamo"));
                    item.setFechaHoraSalida(getLocalDateTime(rs, "fecha_hora_salida"));
                    item.setFechaHoraLimite(getLocalDateTime(rs, "fecha_hora_limite"));
                    item.setEstaVencido(rs.getBoolean("esta_vencido"));
                    item.setMinutosRetraso(rs.getLong("minutos_retraso"));
                    item.setSolicitanteTipo(rs.getString("solicitante_tipo"));
                    item.setSolicitanteIdentificador(rs.getString("solicitante_identificador"));
                    item.setSolicitanteNombre(rs.getString("solicitante_nombre"));
                    item.setSolicitanteCarrera(rs.getString("solicitante_carrera"));
                    item.setDocenteResponsableNombre(rs.getString("docente_responsable_nombre"));
                    item.setNumeroInventario(rs.getString("numero_inventario"));
                    item.setRecursoNombre(rs.getString("recurso_nombre"));
                    item.setCategoriaNombre(rs.getString("categoria_nombre"));
                    item.setCustodioRecursoNombre(rs.getString("custodio_recurso_nombre"));
                    item.setCantidadPrestada(rs.getInt("cantidad_prestada"));
                    item.setEstadoFisicoEntrega(rs.getString("estado_fisico_entrega"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public List<ReporteAuditoriaItem> auditoriaInventario(Integer idCustodio, String estadoOperativo) throws SQLException {
        List<ReporteAuditoriaItem> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_reporte_auditoria_inventario(?, ?)}")) {
            setNullableInt(cs, 1, idCustodio);
            cs.setString(2, estadoOperativo);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    ReporteAuditoriaItem it = new ReporteAuditoriaItem();
                    it.setIdRecurso(rs.getInt("id_recurso"));
                    it.setNumeroInventario(rs.getString("numero_inventario"));
                    it.setNombre(rs.getString("nombre"));
                    it.setCategoriaNombre(rs.getString("categoria_nombre"));
                    it.setCustodioNombre(rs.getString("custodio_nombre"));
                    it.setCustodioArea(rs.getString("custodio_area"));
                    it.setCantidadTotal(rs.getInt("cantidad_total"));
                    it.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                    it.setEstadoFisico(rs.getString("estado_fisico"));
                    it.setEstadoOperativo(rs.getString("estado_operativo"));
                    it.setUbicacion(rs.getString("ubicacion"));
                    it.setFechaAdquisicion(getLocalDate(rs, "fecha_adquisicion"));
                    it.setVidaUtilMeses(getNullableInt(rs, "vida_util_meses"));
                    it.setMesesUsoActual(getNullableInt(rs, "meses_uso_actual"));
                    it.setObservacionesFisicas(rs.getString("observaciones_fisicas"));
                    list.add(it);
                }
            }
        }
        return list;
    }

    public String registrarLevantamientoAuditoria(String auditorNombre, String origenComision,
                                                 Integer idCustodioResponsable, String observaciones) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_auditoria_registrar_levantamiento(?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, auditorNombre);
            cs.setString(2, origenComision);
            setNullableInt(cs, 3, idCustodioResponsable);
            cs.setString(4, observaciones);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.registerOutParameter(6, Types.VARCHAR);
            cs.execute();
            return cs.getString(6);
        }
    }

    public List<AuditoriaInventario> listarAuditorias() throws SQLException {
        List<AuditoriaInventario> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_auditorias_listar()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                AuditoriaInventario a = new AuditoriaInventario();
                a.setIdAuditoria(rs.getInt("id_auditoria"));
                a.setCodigoAuditoria(rs.getString("codigo_auditoria"));
                a.setFechaAuditoria(getLocalDateTime(rs, "fecha_auditoria"));
                a.setAuditorNombre(rs.getString("auditor_nombre"));
                a.setOrigenComision(rs.getString("origen_comision"));
                a.setIdCustodioResponsable(getNullableInt(rs, "id_custodio_responsable"));
                a.setCustodioNombre(rs.getString("custodio_nombre"));
                a.setTotalRecursosVerificados(rs.getInt("total_recursos_verificados"));
                a.setTotalConNovedades(rs.getInt("total_con_novedades"));
                a.setObservaciones(rs.getString("observaciones"));
                list.add(a);
            }
        }
        return list;
    }
}
