package tienda.controlador;

import java.io.IOException;
import java.sql.SQLException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import tienda.util.ErrorHttp;
import tienda.util.Http;

/**
 * Clase base de los controladores: atrapa los errores en un solo lugar
 * y los convierte en respuestas HTTP con el código correcto.
 */
public abstract class ControladorBase implements HttpHandler {

    protected abstract void manejar(HttpExchange x) throws Exception;

    @Override
    public void handle(HttpExchange x) throws IOException {
        try {
            manejar(x);
        } catch (ErrorHttp e) {
            Http.error(x, e.getEstado(), e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error de base de datos: " + e.getMessage());
            Http.error(x, 500, "Error en la base de datos");
        } catch (Exception e) {
            e.printStackTrace();
            Http.error(x, 500, "Error interno del servidor");
        } finally {
            x.close();
        }
    }

    protected void exigirMetodo(HttpExchange x, String metodo) {
        if (!x.getRequestMethod().equals(metodo)) {
            throw ErrorHttp.metodoNoPermitido();
        }
    }
}
