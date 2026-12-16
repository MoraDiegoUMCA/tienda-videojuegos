package tienda.dto;

import java.math.BigDecimal;
import java.util.List;

import tienda.util.ConJson;
import tienda.util.Json;

/**
 * DTO: pedido listo para enviarse al navegador.
 */
public class PedidoDto implements ConJson {

    private final int id;
    private final String cliente;
    private final String fecha;
    private final BigDecimal total;
    private final String estado;
    private final List<LineaDto> lineas;

    public PedidoDto(int id, String cliente, String fecha, BigDecimal total, String estado, List<LineaDto> lineas) {
        this.id = id;
        this.cliente = cliente;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
        this.lineas = lineas;
    }

    @Override
    public String aJson() {
        return Json.objeto("id", id, "cliente", cliente, "fecha", fecha, "total", total,
                "estado", estado, "lineas", lineas);
    }

    public static class LineaDto implements ConJson {

        private final String videojuego;
        private final int cantidad;
        private final BigDecimal precioUnitario;
        private final BigDecimal subtotal;

        public LineaDto(String videojuego, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
            this.videojuego = videojuego;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
            this.subtotal = subtotal;
        }

        @Override
        public String aJson() {
            return Json.objeto("videojuego", videojuego, "cantidad", cantidad,
                    "precioUnitario", precioUnitario, "subtotal", subtotal);
        }
    }
}
