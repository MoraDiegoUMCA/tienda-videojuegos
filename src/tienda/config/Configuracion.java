package tienda.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Lee el archivo config.properties (datos de conexión a MySQL y puerto del servidor).
 * Ese archivo NO se sube a Git porque contiene la contraseña de MySQL.
 */
public final class Configuracion {

    private static final Properties propiedades = new Properties();

    private Configuracion() {
    }

    public static void cargar(String ruta) {
        try (InputStream entrada = new FileInputStream(ruta)) {
            propiedades.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ruta
                    + ". Copie config.example.properties como config.properties y complete sus datos.", e);
        }
    }

    public static String texto(String clave) {
        String valor = propiedades.getProperty(clave);
        if (valor == null) {
            throw new IllegalStateException("Falta la propiedad '" + clave + "' en config.properties");
        }
        return valor.trim();
    }

    public static String texto(String clave, String porDefecto) {
        String valor = propiedades.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        return valor.trim();
    }

    public static int entero(String clave, int porDefecto) {
        String valor = propiedades.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            return porDefecto;
        }
        return Integer.parseInt(valor.trim());
    }
}
