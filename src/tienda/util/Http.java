package tienda.util;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import tienda.config.Constantes;

/**
 * Funciones de ayuda para leer solicitudes y escribir respuestas HTTP.
 */
public final class Http {

    private Http() {
    }

    // ---------- Respuestas ----------

    public static void json(HttpExchange x, int estado, String json) throws IOException {
        enviar(x, estado, "application/json; charset=UTF-8", json.getBytes(StandardCharsets.UTF_8));
    }

    public static void error(HttpExchange x, int estado, String mensaje) throws IOException {
        json(x, estado, Json.objeto("error", mensaje));
    }

    public static void enviar(HttpExchange x, int estado, String tipo, byte[] datos) throws IOException {
        x.getResponseHeaders().set("Content-Type", tipo);
        x.getResponseHeaders().set("Cache-Control", "no-store");
        x.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        if (datos.length == 0) {
            x.sendResponseHeaders(estado, -1);
            return;
        }
        x.sendResponseHeaders(estado, datos.length);
        try (OutputStream salida = x.getResponseBody()) {
            salida.write(datos);
        }
    }

    // ---------- Solicitudes ----------

    public static String cuerpoTexto(HttpExchange x) throws IOException {
        byte[] bytes = x.getRequestBody().readNBytes(Constantes.FORMULARIO_MAX_BYTES + 1);
        if (bytes.length > Constantes.FORMULARIO_MAX_BYTES) {
            throw ErrorHttp.validacion("La solicitud es demasiado grande");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static byte[] cuerpoBytes(HttpExchange x, long maximo) throws IOException {
        return x.getRequestBody().readNBytes((int) (maximo + 1));
    }

    /** Lee los campos de un formulario (application/x-www-form-urlencoded). */
    public static Map<String, String> formulario(HttpExchange x) throws IOException {
        return interpretar(cuerpoTexto(x));
    }

    /** Lee los parámetros de la dirección (?q=...&categoria=...). */
    public static Map<String, String> consulta(HttpExchange x) {
        return interpretar(x.getRequestURI().getRawQuery());
    }

    private static Map<String, String> interpretar(String texto) {
        Map<String, String> campos = new HashMap<>();
        if (texto == null || texto.isEmpty()) {
            return campos;
        }
        for (String par : texto.split("&")) {
            String[] partes = par.split("=", 2);
            String clave = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
            String valor = "";
            if (partes.length == 2) {
                valor = URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
            }
            campos.put(clave, valor);
        }
        return campos;
    }

    /** Devuelve los segmentos de la ruta que siguen al prefijo. Ej: /api/videojuegos/5 -> ["5"]. */
    public static String[] segmentos(HttpExchange x, String prefijo) {
        String ruta = x.getRequestURI().getPath();
        String resto = "";
        if (ruta.length() > prefijo.length()) {
            resto = ruta.substring(prefijo.length());
        }
        List<String> partes = new ArrayList<>();
        for (String parte : resto.split("/")) {
            if (!parte.isEmpty()) {
                partes.add(parte);
            }
        }
        return partes.toArray(new String[0]);
    }

    public static int entero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw ErrorHttp.validacion("El valor de " + campo + " no es válido");
        }
    }

    // ---------- Cookies y sesión ----------

    public static String leerCookie(HttpExchange x, String nombre) {
        String cabecera = x.getRequestHeaders().getFirst("Cookie");
        if (cabecera != null) {
            for (String parte : cabecera.split(";")) {
                String[] par = parte.trim().split("=", 2);
                if (par.length == 2 && par[0].equals(nombre)) {
                    return par[1];
                }
            }
        }
        return null;
    }

    public static void ponerCookieSesion(HttpExchange x, String id) {
        x.getResponseHeaders().add("Set-Cookie", Constantes.COOKIE_SESION + "=" + id
                + "; Path=/; HttpOnly; SameSite=Strict");
    }

    public static void borrarCookieSesion(HttpExchange x) {
        x.getResponseHeaders().add("Set-Cookie", Constantes.COOKIE_SESION
                + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Strict");
    }

    public static String idSesion(HttpExchange x) {
        return leerCookie(x, Constantes.COOKIE_SESION);
    }

    /** Sesión del usuario que hace la solicitud, o null si no ha iniciado sesión. */
    public static Sesion sesionActual(HttpExchange x) {
        return Sesiones.obtener(idSesion(x));
    }

    public static Sesion exigirSesion(HttpExchange x) {
        Sesion sesion = sesionActual(x);
        if (sesion == null) {
            throw ErrorHttp.noAutenticado();
        }
        return sesion;
    }

    /** Exige sesión iniciada y un rol concreto. Esta validación se hace en el servidor. */
    public static Sesion exigirRol(HttpExchange x, String rol) {
        Sesion sesion = exigirSesion(x);
        if (!sesion.getRol().equals(rol)) {
            throw ErrorHttp.prohibido();
        }
        return sesion;
    }
}
