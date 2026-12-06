package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.HistorialEstadoRecurso;
import hn.unah.choluteca.lab.model.KitComponente;
import hn.unah.choluteca.lab.model.Recurso;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class RecursoDAO extends BaseDAO {

    public List<Recurso> listar(String filtro, Integer idCategoria, Integer idCustodio,
                                String estadoOperativo, boolean soloActivos) throws SQLException {
        List<Recurso> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_recursos_listar(?, ?, ?, ?, ?)}")) {
            cs.setString(1, filtro);
            setNullableInt(cs, 2, idCategoria);
            setNullableInt(cs, 3, idCustodio);
            cs.setString(4, estadoOperativo);
            cs.setBoolean(5, soloActivos);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Recurso r = new Recurso();
                    r.setIdRecurso(rs.getInt("id_recurso"));
                    r.setNumeroInventario(rs.getString("numero_inventario"));
                    r.setNombre(rs.getString("nombre"));
                    r.setDescripcion(rs.getString("descripcion"));
                    r.setIdCategoria(rs.getInt("id_categoria"));
                    r.setCategoriaNombre(rs.getString("categoria_nombre"));
                    r.setIdCustodio(rs.getInt("id_custodio"));
                    r.setCustodioNombre(rs.getString("custodio_nombre"));
                    r.setCustodioArea(rs.getString("custodio_area"));
                    r.setEsKit(rs.getBoolean("es_kit"));
                    r.setCantidadTotal(rs.getInt("cantidad_total"));
                    r.setCantidadDisponible(rs.getInt("cantidad_disponible"));
                    r.setEstadoFisico(rs.getString("estado_fisico"));
                    r.setEstadoOperativo(rs.getString("estado_operativo"));
                    r.setUbicacion(rs.getString("ubicacion"));
                    r.setFechaAdquisicion(getLocalDate(rs, "fecha_adquisicion"));
                    r.setVidaUtilMeses(getNullableInt(rs, "vida_util_meses"));
                    r.setMesesUsoActual(getNullableInt(rs, "meses_uso_actual"));
                    r.setObservacionesFisicas(rs.getString("observaciones_fisicas"));
                    r.setImagenRuta(rs.getString("imagen_ruta"));
                    r.setActivo(rs.getBoolean("activo"));
                    r.setCantidadComponentesKit(rs.getInt("cantidad_componentes_kit"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    public int crear(Recurso r, int idCustodioEjecuta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_recursos_crear(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, r.getNumeroInventario());
            cs.setString(2, r.getNombre());
            cs.setString(3, r.getDescripcion());
            cs.setInt(4, r.getIdCategoria());
            cs.setInt(5, r.getIdCustodio());
            cs.setBoolean(6, r.isEsKit());
            cs.setInt(7, r.getCantidadTotal());
            cs.setString(8, r.getEstadoFisico());
            cs.setString(9, r.getUbicacion());
            setNullableDate(cs, 10, r.getFechaAdquisicion());
            setNullableInt(cs, 11, r.getVidaUtilMeses());
            cs.setString(12, r.getObservacionesFisicas());
            cs.setString(13, r.getImagenRuta());
            cs.setInt(14, idCustodioEjecuta);
            cs.registerOutParameter(15, Types.INTEGER);
            cs.execute();
            return cs.getInt(15);
        }
    }

    public void actualizar(Recurso r, int idCustodioEjecuta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_recursos_actualizar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, r.getIdRecurso());
            cs.setString(2, r.getNumeroInventario());
            cs.setString(3, r.getNombre());
            cs.setString(4, r.getDescripcion());
            cs.setInt(5, r.getIdCategoria());
            cs.setInt(6, r.getIdCustodio());
            cs.setBoolean(7, r.isEsKit());
            cs.setInt(8, r.getCantidadTotal());
            cs.setString(9, r.getEstadoFisico());
            cs.setString(10, r.getUbicacion());
            setNullableDate(cs, 11, r.getFechaAdquisicion());
            setNullableInt(cs, 12, r.getVidaUtilMeses());
            cs.setString(13, r.getObservacionesFisicas());
            cs.setString(14, r.getImagenRuta());
            cs.setInt(15, idCustodioEjecuta);
            cs.execute();
        }
    }

    public void cambiarEstado(int idRecurso, String nuevoEstadoOperativo, String nuevoEstadoFisico,
                              String motivo, int idCustodioEjecuta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_recursos_cambiar_estado(?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idRecurso);
            cs.setString(2, nuevoEstadoOperativo);
            cs.setString(3, nuevoEstadoFisico);
            cs.setString(4, motivo);
            cs.setInt(5, idCustodioEjecuta);
            cs.execute();
        }
    }

    public List<KitComponente> listarComponentesKit(int idRecurso) throws SQLException {
        List<KitComponente> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_kit_componentes_listar(?)}")) {
            cs.setInt(1, idRecurso);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    KitComponente k = new KitComponente();
                    k.setIdComponente(rs.getInt("id_componente"));
                    k.setIdRecurso(rs.getInt("id_recurso"));
                    k.setNombreComponente(rs.getString("nombre_componente"));
                    k.setCantidadIncluida(rs.getInt("cantidad_incluida"));
                    k.setObservaciones(rs.getString("observaciones"));
                    list.add(k);
                }
            }
        }
        return list;
    }

    public int agregarComponenteKit(int idRecurso, String nombreComponente, int cantidadIncluida,
                                    String observaciones, int idCustodioEjecuta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_kit_componentes_agregar(?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idRecurso);
            cs.setString(2, nombreComponente);
            cs.setInt(3, cantidadIncluida);
            cs.setString(4, observaciones);
            cs.setInt(5, idCustodioEjecuta);
            cs.registerOutParameter(6, Types.INTEGER);
            cs.execute();
            return cs.getInt(6);
        }
    }

    public void eliminarComponenteKit(int idComponente, int idCustodioEjecuta) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_kit_componentes_eliminar(?, ?)}")) {
            cs.setInt(1, idComponente);
            cs.setInt(2, idCustodioEjecuta);
            cs.execute();
        }
    }

    public List<HistorialEstadoRecurso> listarHistorial(int idRecurso) throws SQLException {
        List<HistorialEstadoRecurso> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_recurso_historial_listar(?)}")) {
            cs.setInt(1, idRecurso);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    HistorialEstadoRecurso h = new HistorialEstadoRecurso();
                    h.setIdHistorial(rs.getInt("id_historial"));
                    h.setIdRecurso(rs.getInt("id_recurso"));
                    h.setEstadoOperativoAnterior(rs.getString("estado_operativo_anterior"));
                    h.setEstadoOperativoNuevo(rs.getString("estado_operativo_nuevo"));
                    h.setEstadoFisicoAnterior(rs.getString("estado_fisico_anterior"));
                    h.setEstadoFisicoNuevo(rs.getString("estado_fisico_nuevo"));
                    h.setMotivo(rs.getString("motivo"));
                    h.setIdCustodio(getNullableInt(rs, "id_custodio"));
                    h.setCustodioNombre(rs.getString("custodio_nombre"));
                    h.setFechaCambio(getLocalDateTime(rs, "fecha_cambio"));
                    list.add(h);
                }
            }
        }
        return list;
    }
}
