package tienda.servicio;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Map;

import tienda.config.Constantes;
import tienda.modelo.Categoria;
import tienda.modelo.Videojuego;
import tienda.repositorio.CategoriaRepositorio;
import tienda.repositorio.VideojuegoRepositorio;
import tienda.util.ErrorHttp;

/**
 * Reglas de negocio de los videojuegos: validaciones y llamadas al repositorio.
 */
public class VideojuegoServicio {

    private final VideojuegoRepositorio repositorio = new VideojuegoRepositorio();
    private final CategoriaRepositorio categorias = new CategoriaRepositorio();

    public List<Videojuego> buscar(String texto, String categoria, String plataforma) throws SQLException {
        int idCategoria = 0;
        if (categoria != null && !categoria.isBlank()) {
            try {
                idCategoria = Integer.parseInt(categoria.trim());
            } catch (NumberFormatException e) {
                throw ErrorHttp.validacion("La categoría no es válida");
            }
        }
        return repositorio.buscar(texto, idCategoria, plataforma);
    }

    public List<Categoria> listarCategorias() throws SQLException {
        return categorias.listar();
    }

    public Videojuego obtener(int id) throws SQLException {
        Videojuego v = repositorio.buscarPorId(id);
        if (v == null) {
            throw ErrorHttp.noEncontrado("El videojuego no existe");
        }
        return v;
    }

    public Videojuego crear(Map<String, String> campos) throws SQLException {
        Videojuego nuevo = validar(0, campos);
        int id = repositorio.insertar(nuevo);
        return obtener(id);
    }

    public Videojuego actualizar(int id, Map<String, String> campos) throws SQLException {
        obtener(id);
        Videojuego cambios = validar(id, campos);
        repositorio.actualizar(cambios);
        return obtener(id);
    }

    public void eliminar(int id) throws SQLException {
        obtener(id);
        try {
            repositorio.eliminar(id);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw ErrorHttp.conflicto("No se puede eliminar: el videojuego ya aparece en pedidos");
        }
    }

    public void guardarImagen(int id, String nombreArchivo) throws SQLException {
        repositorio.actualizarImagen(id, nombreArchivo);
    }

    /** Valida los datos del formulario. Si algo está mal, responde 400 con un mensaje claro. */
    private Videojuego validar(int id, Map<String, String> campos) throws SQLException {
        String nombre = texto(campos, "nombre");
        String descripcion = texto(campos, "descripcion");
        if (nombre.isEmpty()) {
            throw ErrorHttp.validacion("El nombre es obligatorio");
        }
        if (nombre.length() > 100) {
            throw ErrorHttp.validacion("El nombre no puede pasar de 100 caracteres");
        }
        if (descripcion.length() > 500) {
            throw ErrorHttp.validacion("La descripción no puede pasar de 500 caracteres");
        }

        BigDecimal precio;
        try {
            precio = new BigDecimal(texto(campos, "precio"));
        } catch (NumberFormatException e) {
            throw ErrorHttp.validacion("El precio debe ser un número");
        }
        if (precio.signum() <= 0 || precio.compareTo(new BigDecimal("10000000")) > 0) {
            throw ErrorHttp.validacion("El precio debe ser mayor que 0");
        }

        int stock;
        int idCategoria;
        try {
            stock = Integer.parseInt(texto(campos, "stock"));
            idCategoria = Integer.parseInt(texto(campos, "idCategoria"));
        } catch (NumberFormatException e) {
            throw ErrorHttp.validacion("El stock y la categoría deben ser números enteros");
        }
        if (stock < 0 || stock > 100000) {
            throw ErrorHttp.validacion("El stock debe estar entre 0 y 100000");
        }
        if (!categorias.existe(idCategoria)) {
            throw ErrorHttp.validacion("La categoría no existe");
        }

        String plataforma = texto(campos, "plataforma");
        boolean plataformaValida = false;
        for (String p : Constantes.PLATAFORMAS) {
            if (p.equals(plataforma)) {
                plataformaValida = true;
            }
        }
        if (!plataformaValida) {
            throw ErrorHttp.validacion("La plataforma no es válida");
        }

        BigDecimal valoracion;
        try {
            valoracion = new BigDecimal(texto(campos, "valoracion"));
        } catch (NumberFormatException e) {
            throw ErrorHttp.validacion("La valoración debe ser un número");
        }
        if (valoracion.signum() < 0 || valoracion.compareTo(new BigDecimal("5")) > 0) {
            throw ErrorHttp.validacion("La valoración debe estar entre 0 y 5");
        }
        return new Videojuego(id, nombre, descripcion, precio, stock, null, idCategoria, null, plataforma, valoracion);
    }

    private String texto(Map<String, String> campos, String clave) {
        String valor = campos.get(clave);
        if (valor == null) {
            return "";
        }
        return valor.trim();
    }
}
