package tienda.repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tienda.db.Conexion;
import tienda.modelo.Categoria;

public class CategoriaRepositorio {

    public List<Categoria> listar() throws SQLException {
        String sql = "SELECT id, nombre FROM categorias ORDER BY nombre";
        List<Categoria> resultado = new ArrayList<>();
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.add(new Categoria(rs.getInt("id"), rs.getString("nombre")));
            }
        }
        return resultado;
    }

    public boolean existe(int id) throws SQLException {
        String sql = "SELECT 1 FROM categorias WHERE id = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
