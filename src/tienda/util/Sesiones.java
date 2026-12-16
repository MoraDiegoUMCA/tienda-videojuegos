package tienda.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro de sesiones activas: relaciona el identificador de la cookie con su Sesion.
 * Es el equivalente simple de lo que hace HttpSession en un contenedor Servlet.
 */
public final class Sesiones {

    private static final Map<String, Sesion> SESIONES = new ConcurrentHashMap<>();

    private Sesiones() {
    }

    public static String crear(Sesion sesion) {
        limpiarVencidas();
        String id = Seguridad.nuevoIdSesion();
        SESIONES.put(id, sesion);
        return id;
    }

    /** Devuelve la sesión si existe y no ha vencido; si no, null. */
    public static Sesion obtener(String id) {
        if (id == null) {
            return null;
        }
        Sesion sesion = SESIONES.get(id);
        if (sesion == null) {
            return null;
        }
        if (sesion.vencida()) {
            SESIONES.remove(id);
            return null;
        }
        sesion.renovar();
        return sesion;
    }

    public static void cerrar(String id) {
        if (id != null) {
            SESIONES.remove(id);
        }
    }

    private static void limpiarVencidas() {
        for (Map.Entry<String, Sesion> entrada : SESIONES.entrySet()) {
            if (entrada.getValue().vencida()) {
                SESIONES.remove(entrada.getKey());
            }
        }
    }
}
