package tienda.repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import tienda.db.Conexion;
import tienda.modelo.Videojuego;

/**
 * CRUD de videojuegos con JDBC. Todas las consultas usan PreparedStatement
 * (parámetros ?), así los datos del usuario nunca se pegan al SQL (evita inyección SQL).
 */
public class VideojuegoRepositorio {

    private static final String SELECT_BASE =
            "SELECT v.id, v.nombre, v.descripcion, v.precio, v.stock, v.imagen, v.id_categoria, "
            + "v.plataforma, v.valoracion, c.nombre AS categoria FROM videojuegos v JOIN categorias c ON c.id = v.id_categoria ";

    public List<Videojuego> buscar(String texto, int idCategoria, String plataforma) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        sql.append("WHERE 1 = 1 ");
        boolean hayTexto = texto != null && !texto.isBlank();
        if (hayTexto) {
            sql.append("AND (v.nombre LIKE ? OR v.descripcion LIKE ?) ");
        }
        if (idCategoria > 0) {
            sql.append("AND v.id_categoria = ? ");
        }
        boolean hayPlataforma = plataforma != null && !plataforma.isBlank();
        if (hayPlataforma) {
            sql.append("AND v.plataforma = ? ");
        }
        sql.append("ORDER BY v.nombre");

        List<Videojuego> resultado = new ArrayList<>();
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int posicion = 1;
            if (hayTexto) {
                String patron = "%" + texto.trim() + "%";
                ps.setString(posicion++, patron);
                ps.setString(posicion++, patron);
            }
            if (idCategoria > 0) {
                ps.setInt(posicion++, idCategoria);
            }
            if (hayPlataforma) {
                ps.setString(posicion, plataforma.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(leer(rs));
                }
            }
        }
        return resultado;
    }

    public Videojuego buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE v.id = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leer(rs);
                }
            }
        }
        return null;
    }

    public int insertar(Videojuego v) throws SQLException {
        String sql = "INSERT INTO videojuegos (nombre, descripcion, precio, stock, id_categoria, plataforma, valoracion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getNombre());
            ps.setString(2, v.getDescripcion());
            ps.setBigDecimal(3, v.getPrecio());
            ps.setInt(4, v.getStock());
            ps.setInt(5, v.getIdCategoria());
            ps.setString(6, v.getPlataforma());
            ps.setBigDecimal(7, v.getValoracion());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    public boolean actualizar(Videojuego v) throws SQLException {
        String sql = "UPDATE videojuegos SET nombre = ?, descripcion = ?, precio = ?, stock = ?, id_categoria = ?, plataforma = ?, valoracion = ? WHERE id = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getNombre());
            ps.setString(2, v.getDescripcion());
            ps.setBigDecimal(3, v.getPrecio());
            ps.setInt(4, v.getStock());
            ps.setInt(5, v.getIdCategoria());
            ps.setString(6, v.getPlataforma());
            ps.setBigDecimal(7, v.getValoracion());
            ps.setInt(8, v.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public void actualizarImagen(int id, String nombreArchivo) throws SQLException {
        String sql = "UPDATE videojuegos SET imagen = ? WHERE id = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombreArchivo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM videojuegos WHERE id = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Videojuego leer(ResultSet rs) throws SQLException {
        return new Videojuego(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
                rs.getBigDecimal("precio"), rs.getInt("stock"), rs.getString("imagen"),
                rs.getInt("id_categoria"), rs.getString("categoria"),
                rs.getString("plataforma"), rs.getBigDecimal("valoracion"));
    }
}
