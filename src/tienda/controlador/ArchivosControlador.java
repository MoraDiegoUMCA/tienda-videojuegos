package tienda.controlador;

import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import tienda.util.ErrorHttp;
import tienda.util.Http;

/**
 * Entrega archivos estáticos de una carpeta (la página web o las imágenes subidas).
 * Protege contra rutas como ../../config.properties.
 */
public class ArchivosControlador extends ControladorBase {

    private static final Map<String, String> TIPOS = new HashMap<>();

    static {
        TIPOS.put("html", "text/html; charset=UTF-8");
        TIPOS.put("css", "text/css; charset=UTF-8");
        TIPOS.put("js", "text/javascript; charset=UTF-8");
        TIPOS.put("png", "image/png");
        TIPOS.put("jpg", "image/jpeg");
        TIPOS.put("jpeg", "image/jpeg");
        TIPOS.put("webp", "image/webp");
        TIPOS.put("svg", "image/svg+xml");
        TIPOS.put("ico", "image/x-icon");
    }

    private final File carpeta;
    private final String prefijo;
    private final String inicio;

    /** prefijo: parte de la URL que se quita (ej. "/uploads"); inicio: archivo por defecto para "/". */
    public ArchivosControlador(File carpeta, String prefijo, String inicio) {
        this.carpeta = carpeta;
        this.prefijo = prefijo;
        this.inicio = inicio;
    }

    @Override
    protected void manejar(HttpExchange x) throws Exception {
        exigirMetodo(x, "GET");
        String ruta = x.getRequestURI().getPath();
        if (ruta.startsWith(prefijo)) {
            ruta = ruta.substring(prefijo.length());
        }
        if (ruta.isEmpty() || ruta.equals("/")) {
            ruta = "/" + inicio;
        }

        File base = carpeta.getCanonicalFile();
        File pedido = new File(base, ruta).getCanonicalFile();
        if (!pedido.getPath().startsWith(base.getPath() + File.separator)) {
            throw ErrorHttp.noEncontrado("No encontrado");
        }
        if (!pedido.isFile()) {
            throw ErrorHttp.noEncontrado("No encontrado");
        }

        String nombre = pedido.getName();
        int punto = nombre.lastIndexOf('.');
        String extension = "";
        if (punto >= 0) {
            extension = nombre.substring(punto + 1).toLowerCase();
        }
        String tipo = TIPOS.get(extension);
        if (tipo == null) {
            throw ErrorHttp.noEncontrado("No encontrado");
        }
        Http.enviar(x, 200, tipo, Files.readAllBytes(pedido.toPath()));
    }
}
