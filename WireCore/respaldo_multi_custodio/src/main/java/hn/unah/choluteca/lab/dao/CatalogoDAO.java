package hn.unah.choluteca.lab.dao;

import hn.unah.choluteca.lab.config.ConexionBD;
import hn.unah.choluteca.lab.model.Carrera;
import hn.unah.choluteca.lab.model.CategoriaRecurso;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CatalogoDAO extends BaseDAO {

    public List<Carrera> listarCarreras() throws SQLException {
        List<Carrera> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_carreras_listar()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Carrera c = new Carrera();
                c.setIdCarrera(rs.getInt("id_carrera"));
                c.setCodigoCarrera(rs.getString("codigo_carrera"));
                c.setNombre(rs.getString("nombre"));
                c.setEsCarreraSistemas(rs.getBoolean("es_carrera_sistemas"));
                c.setActivo(rs.getBoolean("activo"));
                list.add(c);
            }
        }
        return list;
    }

    public List<CategoriaRecurso> listarCategorias() throws SQLException {
        List<CategoriaRecurso> list = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             CallableStatement cs = conn.prepareCall("{CALL sp_categorias_listar()}");
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                CategoriaRecurso cat = new CategoriaRecurso();
                cat.setIdCategoria(rs.getInt("id_categoria"));
                cat.setNombre(rs.getString("nombre"));
                cat.setDescripcion(rs.getString("descripcion"));
                cat.setActivo(rs.getBoolean("activo"));
                list.add(cat);
            }
        }
        return list;
    }
}
