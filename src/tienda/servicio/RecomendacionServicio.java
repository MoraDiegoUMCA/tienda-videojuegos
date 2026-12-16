package tienda.servicio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import tienda.config.Constantes;
import tienda.modelo.Videojuego;
import tienda.repositorio.RecomendacionRepositorio;
import tienda.repositorio.VideojuegoRepositorio;
import tienda.util.ErrorHttp;

/**
 * Arma el grafo con los videojuegos de la base de datos y pide las recomendaciones.
 * Aristas: (1) misma categoría, automáticas; (2) pares manuales de la tabla recomendaciones.
 */
public class RecomendacionServicio {

    private final VideojuegoRepositorio videojuegos = new VideojuegoRepositorio();
    private final RecomendacionRepositorio manuales = new RecomendacionRepositorio();

    public List<Videojuego> recomendar(int idJuego) throws SQLException {
        ArrayList<Videojuego> todos = new ArrayList<>(videojuegos.buscar(null, 0, null));

        GrafoRecomendaciones grafo = new GrafoRecomendaciones(todos);
        if (grafo.posicion(idJuego) < 0) {
            throw ErrorHttp.noEncontrado("El videojuego no existe");
        }
        grafo.conectarMismaCategoria();
        for (int[] par : manuales.listarPares()) {
            grafo.conectarPorId(par[0], par[1]);
        }
        return grafo.recomendar(idJuego, Constantes.CANTIDAD_RECOMENDACIONES);
    }
}
