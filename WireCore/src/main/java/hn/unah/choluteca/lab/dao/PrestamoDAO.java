package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.DetallePrestamo;
import hn.unah.choluteca.lab.model.ItemPrestamoRequest;
import hn.unah.choluteca.lab.model.Prestamo;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO extends BaseDAO {

    public String registrarPrestamoCompleto(
            int idSolicitante,
            Integer idDocenteResponsable,
            int idCustodioAutoriza,
            LocalDateTime fechaHoraSalida,
            LocalDateTime fechaHoraLimite,
            boolean esExcepcionMultidia,
            String justificacionExcepcion,
            String proposito,
            String observaciones,
            boolean permitirOverrideBloqueo,
            List<ItemPrestamoRequest> items
    ) throws SQLException {
        String itemsJson = serializeItemsToJson(items);

        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_prestamo_registrar_completo(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idSolicitante);
            setNullableInt(cs, 2, idDocenteResponsable);
            cs.setInt(3, idCustodioAutoriza);
            setNullableTimestamp(cs, 4, fechaHoraSalida);
            setNullableTimestamp(cs, 5, fechaHoraLimite);
            cs.setBoolean(6, esExcepcionMultidia);
            cs.setString(7, justificacionExcepcion);
            cs.setString(8, proposito);
            cs.setString(9, observaciones);
            cs.setBoolean(10, permitirOverrideBloqueo);
            cs.setString(11, itemsJson);
            cs.registerOutParameter(12, Types.INTEGER);
            cs.registerOutParameter(13, Types.VARCHAR);
            cs.execute();
            return cs.getString(13);
        }
    }

    public void devolverItem(
            int idDetalle,
            int idCustodioRecibe,
            int cantidadDevuelta,
            String estadoFisicoDevolucion,
            boolean accesoriosVerificados,
            String observacionesDevolucion,
            boolean registrarIncidencia,
            String tipoIncidencia,
            String severidad,
            String descripcionIncidencia,
            String accionInventario,
            String resolucionRequerida,
            BigDecimal montoEstimado
    ) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_prestamo_devolver_item(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idDetalle);
            cs.setInt(2, idCustodioRecibe);
            cs.setInt(3, cantidadDevuelta);
            cs.setString(4, estadoFisicoDevolucion);
            cs.setBoolean(5, accesoriosVerificados);
            cs.setString(6, observacionesDevolucion);
            cs.setBoolean(7, registrarIncidencia);
            cs.setString(8, tipoIncidencia);
            cs.setString(9, severidad);
            cs.setString(10, descripcionIncidencia);
            cs.setString(11, accionInventario);
            cs.setString(12, resolucionRequerida);
            if (montoEstimado == null) {
                cs.setNull(13, Types.DECIMAL);
            } else {
                cs.setBigDecimal(13, montoEstimado);
            }
            cs.execute();
        }
    }

    public void cancelar(int idPrestamo, int idCustodioEjecuta, String motivo) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_prestamo_cancelar(?, ?, ?)}")) {
            cs.setInt(1, idPrestamo);
            cs.setInt(2, idCustodioEjecuta);
            cs.setString(3, motivo);
            cs.execute();
        }
    }

    public List<Prestamo> listar(String filtro, String estadoPrestamo, Integer idCustodio) throws SQLException {
        List<Prestamo> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_prestamos_listar(?, ?, ?)}")) {
            cs.setString(1, filtro);
            cs.setString(2, estadoPrestamo);
            setNullableInt(cs, 3, idCustodio);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Prestamo p = new Prestamo();
                    p.setIdPrestamo(rs.getInt("id_prestamo"));
                    p.setCodigoPrestamo(rs.getString("codigo_prestamo"));
                    p.setIdSolicitante(rs.getInt("id_solicitante"));
                    p.setSolicitanteTipo(rs.getString("solicitante_tipo"));
                    p.setSolicitanteIdentificador(rs.getString("solicitante_identificador"));
                    p.setSolicitanteNombre(rs.getString("solicitante_nombre"));
                    p.setSolicitanteCorreo(rs.getString("solicitante_correo"));
                    p.setSolicitanteCarrera(rs.getString("solicitante_carrera"));
                    p.setIdDocenteResponsable(getNullableInt(rs, "id_docente_responsable"));
                    p.setDocenteResponsableNombre(rs.getString("docente_responsable_nombre"));
                    p.setDocenteResponsableCorreo(rs.getString("docente_responsable_correo"));
                    p.setIdCustodioAutoriza(rs.getInt("id_custodio_autoriza"));
                    p.setCustodioAutorizaNombre(rs.getString("custodio_autoriza_nombre"));
                    p.setFechaHoraSalida(getLocalDateTime(rs, "fecha_hora_salida"));
                    p.setFechaHoraLimite(getLocalDateTime(rs, "fecha_hora_limite"));
                    p.setFechaHoraDevolucionReal(getLocalDateTime(rs, "fecha_hora_devolucion_real"));
                    p.setEsExcepcionMultidia(rs.getBoolean("es_excepcion_multidia"));
                    p.setJustificacionExcepcion(rs.getString("justificacion_excepcion"));
                    p.setProposito(rs.getString("proposito"));
                    p.setEstadoPrestamo(rs.getString("estado_prestamo"));
                    p.setObservacionesGenerales(rs.getString("observaciones_generales"));
                    p.setTotalItems(rs.getInt("total_items"));
                    p.setItemsPendientes(rs.getInt("items_pendientes"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    public List<DetallePrestamo> listarDetalle(int idPrestamo) throws SQLException {
        List<DetallePrestamo> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_prestamo_detalle_listar(?)}")) {
            cs.setInt(1, idPrestamo);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    DetallePrestamo d = new DetallePrestamo();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPrestamo(rs.getInt("id_prestamo"));
                    d.setIdRecurso(rs.getInt("id_recurso"));
                    d.setNumeroInventario(rs.getString("numero_inventario"));
                    d.setRecursoNombre(rs.getString("recurso_nombre"));
                    d.setCategoriaNombre(rs.getString("categoria_nombre"));
                    d.setIdCustodioRecurso(rs.getInt("id_custodio_recurso"));
                    d.setCustodioRecursoNombre(rs.getString("custodio_recurso_nombre"));
                    d.setCantidadPrestada(rs.getInt("cantidad_prestada"));
                    d.setCantidadDevuelta(rs.getInt("cantidad_devuelta"));
                    d.setEstadoFisicoEntrega(rs.getString("estado_fisico_entrega"));
                    d.setAccesoriosVerificadosEntrega(rs.getBoolean("accesorios_verificados_entrega"));
                    d.setObservacionesEntrega(rs.getString("observaciones_entrega"));
                    d.setEstadoFisicoDevolucion(rs.getString("estado_fisico_devolucion"));
                    d.setAccesoriosVerificadosDevolucion(getNullableBoolean(rs, "accesorios_verificados_devolucion"));
                    d.setObservacionesDevolucion(rs.getString("observaciones_devolucion"));
                    d.setDevuelto(rs.getBoolean("devuelto"));
                    d.setFechaDevolucionItem(getLocalDateTime(rs, "fecha_devolucion_item"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    private static String serializeItemsToJson(List<ItemPrestamoRequest> items) {
        if (items == null || items.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (ItemPrestamoRequest it : items) {
            if (it == null) {
                continue;
            }
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('{')
              .append("\"idRecurso\":").append(it.getIdRecurso()).append(',')
              .append("\"cantidad\":").append(it.getCantidad()).append(',')
              .append("\"estadoFisicoEntrega\":").append(jsonString(it.getEstadoFisicoEntrega())).append(',')
              .append("\"accesoriosVerificados\":").append(it.isAccesoriosVerificados()).append(',')
              .append("\"observacionesEntrega\":").append(jsonString(it.getObservacionesEntrega()))
              .append('}');
        }
        sb.append(']');
        return sb.toString();
    }

    private static String jsonString(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(value.length() + 8);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
