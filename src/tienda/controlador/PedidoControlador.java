package tienda.controlador;

import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;

import tienda.config.Constantes;
import tienda.mapper.Mapper;
import tienda.modelo.Pedido;
import tienda.servicio.PedidoServicio;
import tienda.util.ErrorHttp;
import tienda.util.Http;
import tienda.util.Json;
import tienda.util.Sesion;

/**
 * Rutas (requieren sesión):
 *   POST /api/pedidos   campo "items" = "1:2,3:1"  -> crea el pedido del usuario con sesión
 *   GET  /api/pedidos   el CLIENTE ve los suyos; el ADMIN ve todos
 */
public class PedidoControlador extends ControladorBase {

    private final PedidoServicio servicio = new PedidoServicio();

    @Override
    protected void manejar(HttpExchange x) throws Exception {
        Sesion sesion = Http.exigirSesion(x);
        String metodo = x.getRequestMethod();

        if (metodo.equals("POST")) {
            Map<String, String> campos = Http.formulario(x);
            // El cliente del pedido sale de la SESIÓN, no de lo que envíe el navegador
            int id = servicio.crearPedido(sesion.getIdCliente(), campos.get("items"));
            Http.json(x, 201, Json.objeto("idPedido", id, "mensaje", "Pedido confirmado"));
        } else if (metodo.equals("GET")) {
            List<Pedido> pedidos;
            if (sesion.getRol().equals(Constantes.ROL_ADMIN)) {
                pedidos = servicio.listarTodos();
            } else {
                pedidos = servicio.listarDeCliente(sesion.getIdCliente());
            }
            Http.json(x, 200, Json.lista(Mapper.lista(pedidos, p -> Mapper.aDto(p))));
        } else {
            throw ErrorHttp.metodoNoPermitido();
        }
    }
}
