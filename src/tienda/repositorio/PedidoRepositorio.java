package tienda.repositorio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import tienda.config.Constantes;
import tienda.db.Conexion;
import tienda.modelo.DetallePedido;
import tienda.modelo.Pedido;
import tienda.util.ErrorHttp;

public class PedidoRepositorio {

    /**
     * Crea un pedido completo dentro de UNA transacción:
     * o se guardan el pedido, sus detalles y la rebaja de stock, o no se guarda nada (rollback).
     * Los precios se leen de la base de datos, nunca del navegador.
     */
    public int crear(int idCliente, Map<Integer, Integer> items) throws SQLException {
        try (Connection c = Conexion.obtener()) {
            c.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                List<Object[]> lineas = new ArrayList<>();

                for (Map.Entry<Integer, Integer> item : items.entrySet()) {
                    int idJuego = item.getKey();
                    int cantidad = item.getValue();

                    // FOR UPDATE bloquea la fila para que dos compras a la vez no vendan el mismo stock
                    try (PreparedStatement ps = c.prepareStatement(
                            "SELECT nombre, precio, stock FROM videojuegos WHERE id = ? FOR UPDATE")) {
                        ps.setInt(1, idJuego);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw ErrorHttp.validacion("El videojuego " + idJuego + " ya no existe");
                            }
                            String nombre = rs.getString("nombre");
                            BigDecimal precio = rs.getBigDecimal("precio");
                            int stock = rs.getInt("stock");
                            if (stock < cantidad) {
                                throw ErrorHttp.conflicto("Stock insuficiente de \"" + nombre + "\" (disponible: " + stock + ")");
                            }
                            total = total.add(precio.multiply(BigDecimal.valueOf(cantidad)));
                            lineas.add(new Object[]{idJuego, cantidad, precio});
                        }
                    }
                }

                int idPedido;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO pedidos (id_cliente, total, estado) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idCliente);
                    ps.setBigDecimal(2, total);
                    ps.setString(3, Constantes.ESTADO_CONFIRMADO);
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        idPedido = claves.getInt(1);
                    }
                }

                for (Object[] linea : lineas) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO detalle_pedido (id_pedido, id_videojuego, cantidad, precio_unitario) VALUES (?, ?, ?, ?)")) {
                        ps.setInt(1, idPedido);
                        ps.setInt(2, (Integer) linea[0]);
                        ps.setInt(3, (Integer) linea[1]);
                        ps.setBigDecimal(4, (BigDecimal) linea[2]);
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE videojuegos SET stock = stock - ? WHERE id = ?")) {
                        ps.setInt(1, (Integer) linea[1]);
                        ps.setInt(2, (Integer) linea[0]);
                        ps.executeUpdate();
                    }
                }

                c.commit();
                return idPedido;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** idCliente = 0 devuelve los pedidos de todos los clientes (uso del administrador). */
    public List<Pedido> listar(int idCliente) throws SQLException {
        String sql = "SELECT p.id, p.id_cliente, cl.nombre AS cliente, p.fecha, p.total, p.estado "
                + "FROM pedidos p JOIN clientes cl ON cl.id = p.id_cliente ";
        if (idCliente > 0) {
            sql += "WHERE p.id_cliente = ? ";
        }
        sql += "ORDER BY p.fecha DESC, p.id DESC";

        List<Pedido> resultado = new ArrayList<>();
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (idCliente > 0) {
                ps.setInt(1, idCliente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp fecha = rs.getTimestamp("fecha");
                    int id = rs.getInt("id");
                    resultado.add(new Pedido(id, rs.getInt("id_cliente"), rs.getString("cliente"),
                            fecha.toLocalDateTime(), rs.getBigDecimal("total"), rs.getString("estado"),
                            detallesDe(c, id)));
                }
            }
        }
        return resultado;
    }

    private List<DetallePedido> detallesDe(Connection c, int idPedido) throws SQLException {
        String sql = "SELECT d.id_videojuego, v.nombre, d.cantidad, d.precio_unitario "
                + "FROM detalle_pedido d JOIN videojuegos v ON v.id = d.id_videojuego WHERE d.id_pedido = ?";
        List<DetallePedido> detalles = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(new DetallePedido(rs.getInt("id_videojuego"), rs.getString("nombre"),
                            rs.getInt("cantidad"), rs.getBigDecimal("precio_unitario")));
                }
            }
        }
        return detalles;
    }
}
