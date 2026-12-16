package tienda.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Modelo: un pedido de un cliente con sus líneas de detalle.
 */
public class Pedido {

    private int id;
    private final int idCliente;
    private final String nombreCliente;
    private final LocalDateTime fecha;
    private final BigDecimal total;
    private final String estado;
    private final List<DetallePedido> detalles;

    public Pedido(int id, int idCliente, String nombreCliente, LocalDateTime fecha,
                  BigDecimal total, String estado, List<DetallePedido> detalles) {
        this.id = id;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.fecha = fecha;
        this.total = total;
        this.estado = estado;
        this.detalles = detalles;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }
}
