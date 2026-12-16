package tienda.modelo;

import java.math.BigDecimal;

/**
 * Una línea de un pedido: cuántas unidades de un videojuego y a qué precio se vendieron.
 */
public class DetallePedido {

    private final int idVideojuego;
    private final String nombreVideojuego;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public DetallePedido(int idVideojuego, String nombreVideojuego, int cantidad, BigDecimal precioUnitario) {
        this.idVideojuego = idVideojuego;
        this.nombreVideojuego = nombreVideojuego;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public int getIdVideojuego() {
        return idVideojuego;
    }

    public String getNombreVideojuego() {
        return nombreVideojuego;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
