package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.Incidencia;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class IncidenciaDAO extends BaseDAO {

    public List<Incidencia> listar(String estadoIncidencia, String tipoIncidencia, Integer idCustodio) throws SQLException {
        List<Incidencia> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_incidencias_listar(?, ?, ?)}")) {
            cs.setString(1, estadoIncidencia);
            cs.setString(2, tipoIncidencia);
            setNullableInt(cs, 3, idCustodio);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Incidencia inc = new Incidencia();
                    inc.setIdIncidencia(rs.getInt("id_incidencia"));
                    inc.setIdPrestamo(getNullableInt(rs, "id_prestamo"));
                    inc.setCodigoPrestamo(rs.getString("codigo_prestamo"));
                    inc.setIdDetallePrestamo(getNullableInt(rs, "id_detalle_prestamo"));
                    inc.setIdRecurso(rs.getInt("id_recurso"));
                    inc.setNumeroInventario(rs.getString("numero_inventario"));
                    inc.setRecursoNombre(rs.getString("recurso_nombre"));
                    inc.setIdCustodioRecurso(rs.getInt("id_custodio_recurso"));
                    inc.setIdResponsableUsuario(getNullableInt(rs, "id_responsable_usuario"));
                    inc.setResponsableIdentificador(rs.getString("responsable_identificador"));
                    inc.setResponsableNombre(rs.getString("responsable_nombre"));
                    inc.setResponsableTipo(rs.getString("responsable_tipo"));
                    inc.setResponsableCorreo(rs.getString("responsable_correo"));
                    inc.setIdCustodioRegistra(rs.getInt("id_custodio_registra"));
                    inc.setCustodioRegistraNombre(rs.getString("custodio_registra_nombre"));
                    inc.setTipoIncidencia(rs.getString("tipo_incidencia"));
                    inc.setSeveridad(rs.getString("severidad"));
                    inc.setDescripcion(rs.getString("descripcion"));
                    inc.setAccionInventario(rs.getString("accion_inventario"));
                    inc.setResolucionRequerida(rs.getString("resolucion_requerida"));
                    inc.setMontoEstimado(rs.getBigDecimal("monto_estimado"));
                    inc.setEstadoIncidencia(rs.getString("estado_incidencia"));
                    inc.setFechaReporte(getLocalDateTime(rs, "fecha_reporte"));
                    inc.setFechaResolucion(getLocalDateTime(rs, "fecha_resolucion"));
                    inc.setObservacionesResolucion(rs.getString("observaciones_resolucion"));
                    list.add(inc);
                }
            }
        }
        return list;
    }

    public int registrarManual(int idRecurso, Integer idResponsableUsuario, int idCustodioRegistra,
                               String tipoIncidencia, String severidad, String descripcion,
                               String accionInventario, String resolucionRequerida, BigDecimal montoEstimado) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_incidencia_registrar_manual(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idRecurso);
            setNullableInt(cs, 2, idResponsableUsuario);
            cs.setInt(3, idCustodioRegistra);
            cs.setString(4, tipoIncidencia);
            cs.setString(5, severidad);
            cs.setString(6, descripcion);
            cs.setString(7, accionInventario);
            cs.setString(8, resolucionRequerida);
            if (montoEstimado == null) {
                cs.setNull(9, Types.DECIMAL);
            } else {
                cs.setBigDecimal(9, montoEstimado);
            }
            cs.registerOutParameter(10, Types.INTEGER);
            cs.execute();
            return cs.getInt(10);
        }
    }

    public void resolver(int idIncidencia, int idCustodioResuelve, String nuevoEstado,
                         String resolucionRequerida, BigDecimal montoEstimado,
                         String observacionesResolucion, boolean restaurarRecursoDisponible) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_incidencia_resolver(?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, idIncidencia);
            cs.setInt(2, idCustodioResuelve);
            cs.setString(3, nuevoEstado);
            cs.setString(4, resolucionRequerida);
            if (montoEstimado == null) {
                cs.setNull(5, Types.DECIMAL);
            } else {
                cs.setBigDecimal(5, montoEstimado);
            }
            cs.setString(6, observacionesResolucion);
            cs.setBoolean(7, restaurarRecursoDisponible);
            cs.execute();
        }
    }
}
