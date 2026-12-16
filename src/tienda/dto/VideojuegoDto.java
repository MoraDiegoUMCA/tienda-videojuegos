package tienda.dto;

import java.math.BigDecimal;

import tienda.util.ConJson;
import tienda.util.Json;

/**
 * DTO: lo que se envía al navegador de un videojuego.
 */
public class VideojuegoDto implements ConJson {

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final BigDecimal precio;
    private final int stock;
    private final String imagen;
    private final int idCategoria;
    private final String categoria;
    private final String plataforma;
    private final BigDecimal valoracion;

    public VideojuegoDto(int id, String nombre, String descripcion, BigDecimal precio, int stock,
                         String imagen, int idCategoria, String categoria,
                         String plataforma, BigDecimal valoracion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
        this.idCategoria = idCategoria;
        this.categoria = categoria;
        this.plataforma = plataforma;
        this.valoracion = valoracion;
    }

    @Override
    public String aJson() {
        return Json.objeto("id", id, "nombre", nombre, "descripcion", descripcion, "precio", precio,
                "stock", stock, "imagen", imagen, "idCategoria", idCategoria, "categoria", categoria,
                "plataforma", plataforma, "valoracion", valoracion);
    }
}
