package tienda.controlador;

import com.sun.net.httpserver.HttpExchange;

import tienda.mapper.Mapper;
import tienda.modelo.Cliente;
import tienda.servicio.AuthServicio;
import tienda.util.ErrorHttp;
import tienda.util.Http;
import tienda.util.Json;
import tienda.util.Sesion;
import tienda.util.Sesiones;

/**
 * Rutas:
 *   POST /api/auth/registro   crea un cliente
 *   POST /api/auth/login      inicia sesión (crea cookie HttpOnly)
 *   POST /api/auth/logout     cierra sesión
 *   GET  /api/auth/yo         datos del usuario con sesión
 */
public class AuthControlador extends ControladorBase {

    private final AuthServicio servicio = new AuthServicio();

    @Override
    protected void manejar(HttpExchange x) throws Exception {
        String[] partes = Http.segmentos(x, "/api/auth");
        if (partes.length != 1) {
            throw ErrorHttp.noEncontrado("Ruta no encontrada");
        }
        String accion = partes[0];

        if (accion.equals("registro")) {
            exigirMetodo(x, "POST");
            Cliente nuevo = servicio.registrar(Http.formulario(x));
            iniciar(x, nuevo, 201);
        } else if (accion.equals("login")) {
            exigirMetodo(x, "POST");
            Cliente cliente = servicio.iniciarSesion(Http.formulario(x));
            iniciar(x, cliente, 200);
        } else if (accion.equals("logout")) {
            exigirMetodo(x, "POST");
            Sesiones.cerrar(Http.idSesion(x));
            Http.borrarCookieSesion(x);
            Http.json(x, 200, Json.objeto("mensaje", "Sesión cerrada"));
        } else if (accion.equals("yo")) {
            exigirMetodo(x, "GET");
            Sesion sesion = Http.exigirSesion(x);
            Http.json(x, 200, Json.objeto("id", sesion.getIdCliente(), "nombre", sesion.getNombre(),
                    "rol", sesion.getRol()));
        } else {
            throw ErrorHttp.noEncontrado("Ruta no encontrada");
        }
    }

    /** Cierra cualquier sesión anterior y crea una nueva con un identificador nuevo. */
    private void iniciar(HttpExchange x, Cliente cliente, int estado) throws Exception {
        Sesiones.cerrar(Http.idSesion(x));
        Sesion sesion = new Sesion(cliente.getId(), cliente.getNombre(), cliente.getRol());
        Http.ponerCookieSesion(x, Sesiones.crear(sesion));
        Http.json(x, estado, Mapper.aDto(cliente).aJson());
    }
}
