package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.ElegibilidadUsuario;
import hn.unah.choluteca.lab.model.UsuarioSolicitante;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO extends BaseDAO {

    public List<UsuarioSolicitante> listar(String filtro, String tipoUsuario, boolean soloActivos) throws SQLException {
        List<UsuarioSolicitante> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_usuarios_listar(?, ?, ?)}")) {
            cs.setString(1, filtro);
            cs.setString(2, tipoUsuario);
            cs.setBoolean(3, soloActivos);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    UsuarioSolicitante u = new UsuarioSolicitante();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setTipoUsuario(rs.getString("tipo_usuario"));
                    u.setIdentificadorInstitucional(rs.getString("identificador_institucional"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setIdCarrera(getNullableInt(rs, "id_carrera"));
                    u.setCarreraNombre(rs.getString("carrera_nombre"));
                    u.setEsCarreraSistemas(rs.getBoolean("es_carrera_sistemas"));
                    u.setCorreo(rs.getString("correo"));
                    u.setTelefono(rs.getString("telefono"));
                    u.setActivo(rs.getBoolean("activo"));
                    u.setPrestamosActivos(rs.getInt("prestamos_activos"));
                    u.setPrestamosVencidos(rs.getInt("prestamos_vencidos"));
                    u.setIncidenciasPendientes(rs.getInt("incidencias_pendientes"));
                    list.add(u);
                }
            }
        }
        return list;
    }

    public int crear(UsuarioSolicitante u) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_usuarios_crear(?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setString(1, u.getTipoUsuario());
            cs.setString(2, u.getIdentificadorInstitucional());
            cs.setString(3, u.getNombreCompleto());
            setNullableInt(cs, 4, u.getIdCarrera());
            cs.setString(5, u.getCorreo());
            cs.setString(6, u.getTelefono());
            cs.registerOutParameter(7, Types.INTEGER);
            cs.execute();
            return cs.getInt(7);
        }
    }

    public void actualizar(UsuarioSolicitante u) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_usuarios_actualizar(?, ?, ?, ?, ?, ?, ?, ?)}")) {
            cs.setInt(1, u.getIdUsuario());
            cs.setString(2, u.getTipoUsuario());
            cs.setString(3, u.getIdentificadorInstitucional());
            cs.setString(4, u.getNombreCompleto());
            setNullableInt(cs, 5, u.getIdCarrera());
            cs.setString(6, u.getCorreo());
            cs.setString(7, u.getTelefono());
            cs.setBoolean(8, u.isActivo());
            cs.execute();
        }
    }

    public Optional<ElegibilidadUsuario> verificarElegibilidad(int idUsuario) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_usuarios_verificar_elegibilidad(?)}")) {
            cs.setInt(1, idUsuario);
            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                ElegibilidadUsuario e = new ElegibilidadUsuario();
                e.setIdUsuario(rs.getInt("id_usuario"));
                e.setTipoUsuario(rs.getString("tipo_usuario"));
                e.setIdentificadorInstitucional(rs.getString("identificador_institucional"));
                e.setNombreCompleto(rs.getString("nombre_completo"));
                e.setActivo(rs.getBoolean("activo"));
                e.setCarreraNombre(rs.getString("carrera_nombre"));
                e.setEsCarreraSistemas(rs.getBoolean("es_carrera_sistemas"));
                e.setRequiereDocenteResponsable(rs.getBoolean("requiere_docente_responsable"));
                e.setPrestamosActivos(rs.getInt("prestamos_activos"));
                e.setPrestamosVencidos(rs.getInt("prestamos_vencidos"));
                e.setIncidenciasAbiertas(rs.getInt("incidencias_abiertas"));
                return Optional.of(e);
            }
        }
    }
}
