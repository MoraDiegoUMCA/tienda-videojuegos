package tienda.servicio;

import java.io.File;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tienda.modelo.Videojuego;

/**
 * Conecta automáticamente las imágenes de una carpeta con los videojuegos.
 * La regla: el nombre del archivo (sin extensión) debe ser el nombre del juego.
 * Se ignoran mayúsculas, tildes, espacios y signos. Ej: "Astro Bot.jpg", "astro-bot.png".
 * Si el juego ya tiene una imagen subida desde el panel admin, esa tiene prioridad.
 */
public final class ImagenesLocales {

    private static File carpeta = new File("uploads");

    private ImagenesLocales() {
    }

    public static void configurar(File nuevaCarpeta) {
        carpeta = nuevaCarpeta;
    }

    /** Deja solo letras y números en minúscula, sin tildes: "Ratchet & Clank!" -> "ratchetclank". */
    static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private static boolean esImagen(String nombre) {
        String n = nombre.toLowerCase();
        return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp");
    }

    /** Si un videojuego no tiene imagen en la base de datos, busca una en la carpeta por su nombre. */
    public static void completar(List<Videojuego> juegos) {
        File[] archivos = carpeta.listFiles();
        if (archivos == null) {
            return;
        }
        Map<String, String> porNombre = new HashMap<>();
        for (File archivo : archivos) {
            String nombre = archivo.getName();
            if (archivo.isFile() && esImagen(nombre)) {
                porNombre.put(normalizar(nombre.substring(0, nombre.lastIndexOf('.'))), nombre);
            }
        }
        for (Videojuego v : juegos) {
            if (v.getImagen() == null || v.getImagen().isEmpty()) {
                String encontrada = porNombre.get(normalizar(v.getNombre()));
                if (encontrada != null) {
                    v.setImagen(encontrada);
                }
            }
        }
    }
}
