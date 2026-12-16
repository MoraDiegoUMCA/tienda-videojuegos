package tienda.modelo;

import java.time.LocalDateTime;

/**
 * Modelo: usuario de la tienda. El rol define si es ADMIN o CLIENTE.
 */
public class Cliente {

    private int id;
    private final String nombre;
    private final String correo;
    private final String contrasenaHash;
    private final String salt;
    private final String rol;
    private final LocalDateTime fechaRegistro;

    public Cliente(int id, String nombre, String correo, String contrasenaHash, String salt,
                   String rol, LocalDateTime fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.salt = salt;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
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

    public String getCorreo() {
        return correo;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public String getSalt() {
        return salt;
    }

    public String getRol() {
        return rol;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
