package tienda.util;

/**
 * Error que se convierte en una respuesta HTTP con su código de estado
 * (400 validación, 401 sin sesión, 403 sin permiso, 404 no existe, 409 conflicto).
 */
public class ErrorHttp extends RuntimeException {

    private final int estado;

    public ErrorHttp(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public int getEstado() {
        return estado;
    }

    public static ErrorHttp validacion(String mensaje) {
        return new ErrorHttp(400, mensaje);
    }

    public static ErrorHttp noAutenticado() {
        return new ErrorHttp(401, "Debe iniciar sesión");
    }

    public static ErrorHttp prohibido() {
        return new ErrorHttp(403, "No tiene permiso para esta acción");
    }

    public static ErrorHttp noEncontrado(String mensaje) {
        return new ErrorHttp(404, mensaje);
    }

    public static ErrorHttp metodoNoPermitido() {
        return new ErrorHttp(405, "Método no permitido");
    }

    public static ErrorHttp conflicto(String mensaje) {
        return new ErrorHttp(409, mensaje);
    }
}
