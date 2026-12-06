package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.Custodio;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CustodioDAO extends BaseDAO {

    public List<Custodio> listar() throws SQLException {
        List<Custodio> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_custodios_listar()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Custodio c = new Custodio();
                c.setIdCustodio(rs.getInt("id_custodio"));
                c.setCodigoEmpleado(rs.getString("codigo_empleado"));
                c.setNombreCompleto(rs.getString("nombre_completo"));
                c.setCargo(rs.getString("cargo"));
                c.setAreaAsignada(rs.getString("area_asignada"));
                c.setCorreo(rs.getString("correo"));
                c.setUsuarioLogin(rs.getString("usuario_login"));
                c.setRol(rs.getString("rol"));
                c.setActivo(rs.getBoolean("activo"));
                list.add(c);
            }
        }
        return list;
    }

    public int guardar(Custodio custodio) throws SQLException {
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_custodios_guardar(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}")) {
            setNullableInt(cs, 1, custodio.getIdCustodio());
            cs.setString(2, custodio.getCodigoEmpleado());
            cs.setString(3, custodio.getNombreCompleto());
            cs.setString(4, custodio.getCargo());
            cs.setString(5, custodio.getAreaAsignada());
            cs.setString(6, custodio.getCorreo());
            cs.setString(7, custodio.getUsuarioLogin());
            cs.setString(8, custodio.getPasswordHash());
            cs.setString(9, custodio.getPasswordSalt());
            cs.setString(10, custodio.getRol());
            cs.setBoolean(11, custodio.isActivo());
            cs.registerOutParameter(12, Types.INTEGER);
            cs.execute();
            return cs.getInt(12);
        }
    }
}
