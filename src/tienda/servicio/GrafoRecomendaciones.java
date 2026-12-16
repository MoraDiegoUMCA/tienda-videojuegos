package tienda.servicio;

import java.util.ArrayList;

import tienda.modelo.Videojuego;

/**
 * Grafo NO dirigido de recomendaciones: cada vértice es un videojuego y cada arista une
 * dos juegos parecidos. Se guarda con matriz de adyacencia y con lista de adyacencia.
 * Para recomendar se recorre con BFS (anchura): primero los vecinos directos, luego los de
 * "segundo nivel", etc. Dentro de un mismo nivel se prefiere la mejor valoración.
 * Si un juego casi no tiene conexiones, se completa con los mejor valorados.
 */
public class GrafoRecomendaciones {

    private final ArrayList<Videojuego> juegos;
    private final int[][] matriz;
    private final ArrayList<ArrayList<Integer>> lista;

    public GrafoRecomendaciones(ArrayList<Videojuego> juegos) {
        this.juegos = new ArrayList<>(juegos);
        int n = this.juegos.size();
        matriz = new int[n][n];
        lista = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            lista.add(new ArrayList<>());
        }
    }

    /** Posición de un videojuego en el grafo según su id (-1 si no está). */
    public int posicion(int idJuego) {
        for (int i = 0; i < juegos.size(); i++) {
            if (juegos.get(i).getId() == idJuego) {
                return i;
            }
        }
        return -1;
    }

    /** Conecta dos juegos en los dos sentidos. */
    public void conectar(int a, int b) {
        if (a == b || matriz[a][b] == 1) {
            return;
        }
        matriz[a][b] = 1;
        matriz[b][a] = 1;
        lista.get(a).add(b);
        lista.get(b).add(a);
    }

    public void conectarPorId(int idA, int idB) {
        int a = posicion(idA);
        int b = posicion(idB);
        if (a >= 0 && b >= 0) {
            conectar(a, b);
        }
    }

    /** Conecta automáticamente todos los juegos que comparten categoría. */
    public void conectarMismaCategoria() {
        for (int i = 0; i < juegos.size(); i++) {
            for (int j = i + 1; j < juegos.size(); j++) {
                if (juegos.get(i).getIdCategoria() == juegos.get(j).getIdCategoria()) {
                    conectar(i, j);
                }
            }
        }
    }

    /**
     * Devuelve hasta "cantidad" juegos recomendados para el juego dado.
     * BFS por niveles: nivel 1 = vecinos directos, nivel 2 = vecinos de vecinos...
     */
    public ArrayList<Videojuego> recomendar(int idJuego, int cantidad) {
        ArrayList<Videojuego> resultado = new ArrayList<>();
        int inicio = posicion(idJuego);
        if (inicio < 0) {
            return resultado;
        }

        int n = juegos.size();
        int[] nivel = new int[n];
        boolean[] visitado = new boolean[n];
        int[] cola = new int[n];
        int frente = 0;
        int fin = 0;

        cola[fin] = inicio;
        fin++;
        visitado[inicio] = true;

        while (frente < fin) {
            int actual = cola[frente];
            frente++;
            for (int i = 0; i < lista.get(actual).size(); i++) {
                int vecino = lista.get(actual).get(i);
                if (!visitado[vecino]) {
                    visitado[vecino] = true;
                    nivel[vecino] = nivel[actual] + 1;
                    cola[fin] = vecino;
                    fin++;
                }
            }
        }

        // Se arma el resultado nivel por nivel, eligiendo siempre la mejor valoración disponible
        boolean[] elegido = new boolean[n];
        for (int d = 1; d < n && resultado.size() < cantidad; d++) {
            while (resultado.size() < cantidad) {
                int mejor = -1;
                for (int i = 0; i < n; i++) {
                    if (visitado[i] && !elegido[i] && nivel[i] == d && i != inicio) {
                        if (mejor == -1 || juegos.get(i).getValoracion().compareTo(juegos.get(mejor).getValoracion()) > 0) {
                            mejor = i;
                        }
                    }
                }
                if (mejor == -1) {
                    break;
                }
                elegido[mejor] = true;
                resultado.add(juegos.get(mejor));
            }
        }

        // Respaldo: si el juego tiene pocas conexiones, se completa con los mejor valorados
        while (resultado.size() < cantidad) {
            int mejor = -1;
            for (int i = 0; i < n; i++) {
                if (!elegido[i] && i != inicio) {
                    if (mejor == -1 || juegos.get(i).getValoracion().compareTo(juegos.get(mejor).getValoracion()) > 0) {
                        mejor = i;
                    }
                }
            }
            if (mejor == -1) {
                break;
            }
            elegido[mejor] = true;
            resultado.add(juegos.get(mejor));
        }
        return resultado;
    }
}
