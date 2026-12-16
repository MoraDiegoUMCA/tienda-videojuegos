package tienda.controlador;

import java.io.File;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import com.sun.net.httpserver.HttpExchange;

import tienda.config.Constantes;
import tienda.dto.CategoriaDto;
import tienda.mapper.Mapper;
import tienda.modelo.Videojuego;
import tienda.servicio.ImagenesLocales;
import tienda.servicio.RecomendacionServicio;
import tienda.servicio.VideojuegoServicio;
import tienda.util.ErrorHttp;
import tienda.util.Http;
import tienda.util.Json;

/**
 * Rutas:
 *   GET    /api/categorias
 *   GET    /api/videojuegos?q=texto&categoria=id     (público)
 *   GET    /api/videojuegos/{id}                      (público)
 *   POST   /api/videojuegos                           (solo ADMIN)  crear
 *   PUT    /api/videojuegos/{id}                      (solo ADMIN)  actualizar
 *   DELETE /api/videojuegos/{id}                      (solo ADMIN)  eliminar
 *   POST   /api/videojuegos/{id}/imagen               (solo ADMIN)  subir imagen
 *   GET    /api/videojuegos/{id}/recomendaciones      (público)     juegos sugeridos (grafo)
 */
public class VideojuegoControlador extends ControladorBase {

    private final VideojuegoServicio servicio = new VideojuegoServicio();
    private final RecomendacionServicio recomendaciones = new RecomendacionServicio();
    private final File carpetaUploads;

    public VideojuegoControlador(File carpetaUploads) {
        this.carpetaUploads = carpetaUploads;
    }

    /** Controlador de /api/categorias */
    public ControladorBase categorias() {
        return new ControladorBase() {
            @Override
            protected void manejar(HttpExchange x) throws Exception {
                exigirMetodo(x, "GET");
                java.util.List<CategoriaDto> lista = Mapper.lista(servicio.listarCategorias(), c -> Mapper.aDto(c));
                Http.json(x, 200, Json.lista(lista));
            }
        };
    }

    @Override
    protected void manejar(HttpExchange x) throws Exception {
        String[] partes = Http.segmentos(x, "/api/videojuegos");
        String metodo = x.getRequestMethod();

        if (partes.length == 0) {
            if (metodo.equals("GET")) {
                listar(x);
            } else if (metodo.equals("POST")) {
                Http.exigirRol(x, Constantes.ROL_ADMIN);
                crear(x);
            } else {
                throw ErrorHttp.metodoNoPermitido();
            }
            return;
        }

        int id = Http.entero(partes[0], "id");

        if (partes.length == 2 && partes[1].equals("recomendaciones")) {
            exigirMetodo(x, "GET");
            java.util.List<Videojuego> sugeridos = recomendaciones.recomendar(id);
            ImagenesLocales.completar(sugeridos);
            Http.json(x, 200, Json.lista(Mapper.lista(sugeridos, v -> Mapper.aDto(v))));
            return;
        }
        if (partes.length == 2 && partes[1].equals("imagen")) {
            exigirMetodo(x, "POST");
            Http.exigirRol(x, Constantes.ROL_ADMIN);
            subirImagen(x, id);
            return;
        }
        if (partes.length != 1) {
            throw ErrorHttp.noEncontrado("Ruta no encontrada");
        }

        if (metodo.equals("GET")) {
            Videojuego uno = servicio.obtener(id);
            ImagenesLocales.completar(java.util.List.of(uno));
            Http.json(x, 200, Mapper.aDto(uno).aJson());
        } else if (metodo.equals("PUT")) {
            Http.exigirRol(x, Constantes.ROL_ADMIN);
            Videojuego actualizado = servicio.actualizar(id, Http.formulario(x));
            Http.json(x, 200, Mapper.aDto(actualizado).aJson());
        } else if (metodo.equals("DELETE")) {
            Http.exigirRol(x, Constantes.ROL_ADMIN);
            Videojuego anterior = servicio.obtener(id);
            servicio.eliminar(id);
            borrarArchivo(anterior.getImagen());
            Http.json(x, 200, Json.objeto("mensaje", "Videojuego eliminado"));
        } else {
            throw ErrorHttp.metodoNoPermitido();
        }
    }

    private void listar(HttpExchange x) throws Exception {
        Map<String, String> filtros = Http.consulta(x);
        java.util.List<Videojuego> lista = servicio.buscar(filtros.get("q"), filtros.get("categoria"), filtros.get("plataforma"));
        ImagenesLocales.completar(lista);
        Http.json(x, 200, Json.lista(Mapper.lista(lista, v -> Mapper.aDto(v))));
    }

    private void crear(HttpExchange x) throws Exception {
        Videojuego creado = servicio.crear(Http.formulario(x));
        Http.json(x, 201, Mapper.aDto(creado).aJson());
    }

    /**
     * Recibe el archivo como cuerpo de la solicitud. Se valida en el servidor:
     * tipo declarado, tamaño máximo y los primeros bytes reales del archivo (PNG o JPG).
     */
    private void subirImagen(HttpExchange x, int id) throws Exception {
        Videojuego actual = servicio.obtener(id);

        String tipo = x.getRequestHeaders().getFirst("Content-Type");
        if (tipo == null) {
            throw ErrorHttp.validacion("Falta el tipo de archivo");
        }
        tipo = tipo.toLowerCase();
        String extension;
        if (tipo.startsWith("image/png")) {
            extension = ".png";
        } else if (tipo.startsWith("image/jpeg")) {
            extension = ".jpg";
        } else {
            throw ErrorHttp.validacion("Solo se permiten imágenes PNG o JPG");
        }

        byte[] datos = Http.cuerpoBytes(x, Constantes.IMAGEN_MAX_BYTES);
        if (datos.length == 0) {
            throw ErrorHttp.validacion("El archivo está vacío");
        }
        if (datos.length > Constantes.IMAGEN_MAX_BYTES) {
            throw ErrorHttp.validacion("La imagen no puede pesar más de 2 MB");
        }
        if (!firmaCorrecta(datos, extension)) {
            throw ErrorHttp.validacion("El contenido del archivo no es una imagen " + extension.substring(1).toUpperCase() + " válida");
        }

        // El nombre lo genera el servidor: se ignora cualquier nombre que envíe el usuario
        String nombreArchivo = "juego-" + id + "-" + UUID.randomUUID().toString().substring(0, 8) + extension;
        Files.createDirectories(carpetaUploads.toPath());
        Files.write(new File(carpetaUploads, nombreArchivo).toPath(), datos);

        try {
            servicio.guardarImagen(id, nombreArchivo);
        } catch (SQLException e) {
            borrarArchivo(nombreArchivo);
            throw e;
        }
        borrarArchivo(actual.getImagen());
        Http.json(x, 200, Json.objeto("imagen", nombreArchivo));
    }

    private boolean firmaCorrecta(byte[] d, String extension) {
        if (extension.equals(".png")) {
            return d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G';
        }
        return d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF;
    }

    private void borrarArchivo(String nombre) {
        if (nombre != null && !nombre.isEmpty()) {
            new File(carpetaUploads, nombre).delete();
        }
    }
}
