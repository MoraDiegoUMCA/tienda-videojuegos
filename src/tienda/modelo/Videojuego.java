package tienda.modelo;

import java.math.BigDecimal;

/**
 * Modelo: representa una fila de la tabla videojuegos.
 */
public class Videojuego {

    private int id;
    private final String nombre;
    private final String descripcion;
    private final BigDecimal precio;
    private final int stock;
    private String imagen;
    private final int idCategoria;
    private final String nombreCategoria;

    public Videojuego(int id, String nombre, String descripcion, BigDecimal precio, int stock,
                      String imagen, int idCategoria, String nombreCategoria) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }
}
