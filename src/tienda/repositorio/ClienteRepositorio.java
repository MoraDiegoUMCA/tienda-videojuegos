package tienda.repositorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import tienda.db.Conexion;
import tienda.modelo.Cliente;

public class ClienteRepositorio {

    public Cliente buscarPorCorreo(String correo) throws SQLException {
        String sql = "SELECT id, nombre, correo, contrasena_hash, salt, rol, fecha_registro FROM clientes WHERE correo = ?";
        try (Connection c = Conexion.obtener(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp fecha = rs.getTimestamp("fecha_registro");
                    return new Cliente(rs.getInt("id"), rs.getString("nombre"), rs.getString("correo"),
                            rs.getString("contrasena_hash"), rs.getString("salt"), rs.getString("rol"),
                            fecha.toLocalDateTime());
                }
            }
        }
        return null;
    }

    public int insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, correo, contrasena_hash, salt, rol) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Conexion.obtener();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getContrasenaHash());
            ps.setString(4, cliente.getSalt());
            ps.setString(5, cliente.getRol());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }
}
