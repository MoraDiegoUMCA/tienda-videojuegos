package tienda.servicio;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.util.Map;

import tienda.config.Constantes;
import tienda.modelo.Cliente;
import tienda.repositorio.ClienteRepositorio;
import tienda.util.ErrorHttp;
import tienda.util.Seguridad;

/**
 * Registro e inicio de sesión. Las contraseñas se guardan con hash + sal.
 */
public class AuthServicio {

    private final ClienteRepositorio repositorio = new ClienteRepositorio();

    public Cliente registrar(Map<String, String> campos) throws SQLException {
        String nombre = valor(campos, "nombre");
        String correo = valor(campos, "correo").toLowerCase();
        String clave = campos.get("clave");

        if (nombre.length() < 2 || nombre.length() > 80) {
            throw ErrorHttp.validacion("El nombre debe tener entre 2 y 80 caracteres");
        }
        if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || correo.length() > 120) {
            throw ErrorHttp.validacion("El correo no es válido");
        }
        if (clave == null || clave.length() < 6 || clave.length() > 100) {
            throw ErrorHttp.validacion("La contraseña debe tener al menos 6 caracteres");
        }
        // El rol siempre es CLIENTE al registrarse; nunca se toma del navegador.
        return crearUsuario(nombre, correo, clave, Constantes.ROL_CLIENTE);
    }

    public Cliente iniciarSesion(Map<String, String> campos) throws SQLException {
        String correo = valor(campos, "correo").toLowerCase();
        String clave = campos.get("clave");
        if (correo.isEmpty() || clave == null || clave.isEmpty()) {
            throw ErrorHttp.validacion("Escriba el correo y la contraseña");
        }
        Cliente cliente = repositorio.buscarPorCorreo(correo);
        // Mismo mensaje si falla el correo o la clave, para no revelar qué usuarios existen
        if (cliente == null || !Seguridad.verificar(clave, cliente.getContrasenaHash(), cliente.getSalt())) {
            throw new ErrorHttp(401, "Correo o contraseña incorrectos");
        }
        return cliente;
    }

    /** Crea el administrador y un cliente de prueba la primera vez que arranca el sistema. */
    public void crearUsuariosDePrueba() throws SQLException {
        if (repositorio.buscarPorCorreo("admin@tienda.com") == null) {
            crearUsuario("Administrador", "admin@tienda.com", "Admin123", Constantes.ROL_ADMIN);
        }
        if (repositorio.buscarPorCorreo("cliente@tienda.com") == null) {
            crearUsuario("Cliente de Prueba", "cliente@tienda.com", "Cliente123", Constantes.ROL_CLIENTE);
        }
    }

    private Cliente crearUsuario(String nombre, String correo, String clave, String rol) throws SQLException {
        String salt = Seguridad.generarSalt();
        Cliente nuevo = new Cliente(0, nombre, correo, Seguridad.hash(clave, salt), salt, rol, LocalDateTime.now());
        try {
            nuevo.setId(repositorio.insertar(nuevo));
        } catch (SQLIntegrityConstraintViolationException e) {
            throw ErrorHttp.conflicto("Ya existe una cuenta con ese correo");
        }
        return nuevo;
    }

    private String valor(Map<String, String> campos, String clave) {
        String v = campos.get(clave);
        if (v == null) {
            return "";
        }
        return v.trim();
    }
}
