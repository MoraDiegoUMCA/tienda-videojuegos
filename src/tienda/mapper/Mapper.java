package tienda.mapper;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import tienda.dto.CategoriaDto;
import tienda.dto.PedidoDto;
import tienda.dto.UsuarioDto;
import tienda.dto.VideojuegoDto;
import tienda.modelo.Categoria;
import tienda.modelo.Cliente;
import tienda.modelo.DetallePedido;
import tienda.modelo.Pedido;
import tienda.modelo.Videojuego;

/**
 * Mapper: convierte los objetos del modelo (base de datos) en DTO (lo que ve el navegador).
 */
public final class Mapper {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Mapper() {
    }

    public static VideojuegoDto aDto(Videojuego v) {
        return new VideojuegoDto(v.getId(), v.getNombre(), v.getDescripcion(), v.getPrecio(),
                v.getStock(), v.getImagen(), v.getIdCategoria(), v.getNombreCategoria(),
                v.getPlataforma(), v.getValoracion());
    }

    public static CategoriaDto aDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre());
    }

    public static UsuarioDto aDto(Cliente c) {
        return new UsuarioDto(c.getId(), c.getNombre(), c.getCorreo(), c.getRol());
    }

    public static PedidoDto aDto(Pedido p) {
        List<PedidoDto.LineaDto> lineas = new ArrayList<>();
        for (DetallePedido d : p.getDetalles()) {
            lineas.add(new PedidoDto.LineaDto(d.getNombreVideojuego(), d.getCantidad(),
                    d.getPrecioUnitario(), d.getSubtotal()));
        }
        return new PedidoDto(p.getId(), p.getNombreCliente(), p.getFecha().format(FORMATO_FECHA),
                p.getTotal(), p.getEstado(), lineas);
    }

    public static <T, R> List<R> lista(List<T> origen, java.util.function.Function<T, R> funcion) {
        List<R> resultado = new ArrayList<>();
        for (T elemento : origen) {
            resultado.add(funcion.apply(elemento));
        }
        return resultado;
    }
}
