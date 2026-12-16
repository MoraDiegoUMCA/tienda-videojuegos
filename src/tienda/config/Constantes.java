package tienda.config;

/**
 * Valores fijos de la aplicación (static final), tal como se vio en la clase Constantes del curso.
 */
public final class Constantes {

    private Constantes() {
    }

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";

    public static final String ESTADO_CONFIRMADO = "CONFIRMADO";

    public static final String COOKIE_SESION = "TIENDA_SESION";
    public static final long SESION_MAX_INACTIVIDAD_MS = 30L * 60 * 1000; // 30 minutos

    public static final long IMAGEN_MAX_BYTES = 2L * 1024 * 1024; // 2 MB
    public static final int FORMULARIO_MAX_BYTES = 64 * 1024;
    public static final int MAX_CANTIDAD_POR_PRODUCTO = 99;
    public static final int MAX_PRODUCTOS_POR_PEDIDO = 50;

    public static final int PBKDF2_ITERACIONES = 100_000;

    public static final String[] PLATAFORMAS = {"PS5", "Nintendo Switch", "Xbox Series X/S", "PC"};
    public static final int CANTIDAD_RECOMENDACIONES = 2;
}
