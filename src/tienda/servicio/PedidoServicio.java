package tienda.servicio;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tienda.config.Constantes;
import tienda.modelo.Pedido;
import tienda.repositorio.PedidoRepositorio;
import tienda.util.ErrorHttp;

public class PedidoServicio {

    private final PedidoRepositorio repositorio = new PedidoRepositorio();

    /**
     * Recibe el carrito como texto "idJuego:cantidad,idJuego:cantidad" (ej. "1:2,3:1"),
     * lo valida y crea el pedido. Solo viaja id y cantidad: el precio lo pone el servidor.
     */
    public int crearPedido(int idCliente, String carrito) throws SQLException {
        if (carrito == null || carrito.isBlank()) {
            throw ErrorHttp.validacion("El carrito está vacío");
        }
        Map<Integer, Integer> items = new LinkedHashMap<>();
        for (String parte : carrito.split(",")) {
            String[] par = parte.trim().split(":");
            if (par.length != 2) {
                throw ErrorHttp.validacion("El carrito tiene un formato inválido");
            }
            int id;
            int cantidad;
            try {
                id = Integer.parseInt(par[0].trim());
                cantidad = Integer.parseInt(par[1].trim());
            } catch (NumberFormatException e) {
                throw ErrorHttp.validacion("El carrito tiene un formato inválido");
            }
            if (cantidad < 1 || cantidad > Constantes.MAX_CANTIDAD_POR_PRODUCTO) {
                throw ErrorHttp.validacion("La cantidad debe estar entre 1 y " + Constantes.MAX_CANTIDAD_POR_PRODUCTO);
            }
            Integer anterior = items.get(id);
            if (anterior == null) {
                items.put(id, cantidad);
            } else {
                items.put(id, Math.min(anterior + cantidad, Constantes.MAX_CANTIDAD_POR_PRODUCTO));
            }
        }
        if (items.size() > Constantes.MAX_PRODUCTOS_POR_PEDIDO) {
            throw ErrorHttp.validacion("Demasiados productos en un mismo pedido");
        }
        return repositorio.crear(idCliente, items);
    }

    public List<Pedido> listarDeCliente(int idCliente) throws SQLException {
        return repositorio.listar(idCliente);
    }

    public List<Pedido> listarTodos() throws SQLException {
        return repositorio.listar(0);
    }
}
