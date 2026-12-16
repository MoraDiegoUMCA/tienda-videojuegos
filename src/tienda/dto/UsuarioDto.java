package tienda.dto;

import tienda.util.ConJson;
import tienda.util.Json;

/**
 * DTO: datos públicos del usuario. Nunca incluye el hash ni la sal de la contraseña.
 */
public class UsuarioDto implements ConJson {

    private final int id;
    private final String nombre;
    private final String correo;
    private final String rol;

    public UsuarioDto(int id, String nombre, String correo, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    @Override
    public String aJson() {
        return Json.objeto("id", id, "nombre", nombre, "correo", correo, "rol", rol);
    }
}
