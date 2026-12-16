package tienda;

import java.io.File;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;

import tienda.config.Configuracion;
import tienda.controlador.ArchivosControlador;
import tienda.controlador.AuthControlador;
import tienda.controlador.PedidoControlador;
import tienda.controlador.ReporteControlador;
import tienda.controlador.VideojuegoControlador;
import tienda.db.Conexion;
import tienda.servicio.AuthServicio;
import tienda.servicio.ImagenesLocales;

/**
 * Punto de entrada: lee la configuración, comprueba la conexión a MySQL,
 * registra las rutas y arranca el servidor HTTP.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Configuracion.cargar("config.properties");

        try (Connection c = Conexion.obtener()) {
            System.out.println("Conexión a MySQL correcta: " + c.getMetaData().getURL());
        }
        new AuthServicio().crearUsuariosDePrueba();

        int puerto = Configuracion.entero("servidor.puerto", 8080);
        File web = new File("web");
        // Carpeta de imágenes: por defecto "uploads"; se puede cambiar en config.properties
        File uploads = new File(Configuracion.texto("imagenes.carpeta", "uploads"));
        ImagenesLocales.configurar(uploads);
        uploads.mkdirs();

        HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", puerto), 0);
        VideojuegoControlador videojuegos = new VideojuegoControlador(uploads);

        servidor.createContext("/api/categorias", videojuegos.categorias());
        servidor.createContext("/api/videojuegos", videojuegos);
        servidor.createContext("/api/auth", new AuthControlador());
        servidor.createContext("/api/pedidos", new PedidoControlador());
        servidor.createContext("/api/admin/excel", new ReporteControlador());
        servidor.createContext("/uploads", new ArchivosControlador(uploads, "/uploads", "x"));
        servidor.createContext("/", new ArchivosControlador(web, "", "index.html"));

        servidor.setExecutor(Executors.newFixedThreadPool(8));
        servidor.start();
        System.out.println("Tienda lista en http://localhost:" + puerto);
    }
}
