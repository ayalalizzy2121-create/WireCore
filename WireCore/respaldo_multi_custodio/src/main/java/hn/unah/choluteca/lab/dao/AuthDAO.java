package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.Custodio;
import hn.unah.choluteca.lab.util.PasswordUtil;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AuthDAO extends BaseDAO {

    public Optional<Custodio> autenticar(String usuarioLogin, String plainPassword) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_auth_obtener_custodio(?)}")) {
            cs.setString(1, usuarioLogin);
            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                boolean activo = rs.getBoolean("activo");
                if (!activo) {
                    return Optional.empty();
                }
                String hash = rs.getString("password_hash");
                String salt = rs.getString("password_salt");
                if (!PasswordUtil.verify(salt, plainPassword, hash)) {
                    return Optional.empty();
                }

                Custodio c = new Custodio();
                c.setIdCustodio(rs.getInt("id_custodio"));
                c.setCodigoEmpleado(rs.getString("codigo_empleado"));
                c.setNombreCompleto(rs.getString("nombre_completo"));
                c.setCargo(rs.getString("cargo"));
                c.setAreaAsignada(rs.getString("area_asignada"));
                c.setCorreo(rs.getString("correo"));
                c.setUsuarioLogin(rs.getString("usuario_login"));
                c.setRol(rs.getString("rol"));
                c.setActivo(true);
                return Optional.of(c);
            }
        }
    }
}
