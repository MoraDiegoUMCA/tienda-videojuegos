package tienda.util;

import tienda.config.Constantes;

/**
 * Datos de un usuario con sesión iniciada. Vive en la memoria del servidor.
 */
public class Sesion {

    private final int idCliente;
    private final String nombre;
    private final String rol;
    private long ultimaActividad;

    public Sesion(int idCliente, String nombre, String rol) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.rol = rol;
        this.ultimaActividad = System.currentTimeMillis();
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public void renovar() {
        ultimaActividad = System.currentTimeMillis();
    }

    public boolean vencida() {
        return System.currentTimeMillis() - ultimaActividad >= Constantes.SESION_MAX_INACTIVIDAD_MS;
    }
}
