package tienda.repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tienda.db.Conexion;

/**
 * Lee las conexiones manuales entre videojuegos (tabla recomendaciones).
 */
public class RecomendacionRepositorio {

    /** Cada elemento es un par {idVideojuegoA, idVideojuegoB}. */
    public List<int[]> listarPares() throws SQLException {
        String sql = "SELECT id_videojuego_a, id_videojuego_b FROM recomendaciones";
        List<int[]> pares = new ArrayList<>();
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                pares.add(new int[]{rs.getInt(1), rs.getInt(2)});
            }
        }
        return pares;
    }
}
