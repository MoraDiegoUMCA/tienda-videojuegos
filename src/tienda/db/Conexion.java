package tienda.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import tienda.config.Configuracion;

/**
 * Abre conexiones JDBC a MySQL usando los datos de config.properties.
 */
public final class Conexion {

    private Conexion() {
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                Configuracion.texto("db.url"),
                Configuracion.texto("db.usuario"),
                Configuracion.texto("db.clave"));
    }
}
