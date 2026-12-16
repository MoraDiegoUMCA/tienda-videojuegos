package tienda.dto;

import tienda.util.ConJson;
import tienda.util.Json;

public class CategoriaDto implements ConJson {

    private final int id;
    private final String nombre;

    public CategoriaDto(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    @Override
    public String aJson() {
        return Json.objeto("id", id, "nombre", nombre);
    }
}
