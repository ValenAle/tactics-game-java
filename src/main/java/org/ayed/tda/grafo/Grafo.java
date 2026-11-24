package org.ayed.tda.grafo;

import java.util.HashMap;
import java.util.Map;

import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.diccionario.Diccionario;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Lista;
/**
 * Esta implementación de Grafo representa un grafo no
 * dirigido.
 * Admite tipo genérico para indicarle el tipo de dato
 * de los vértices. Esto permite agregar datos/comportamiento
 * a los vértices (por ejemplo, si queremos buscar un AEM en
 * un contexto de red social), además de permitir la
 * implementación del algoritmo A*, donde la heurística se
 * define a partir de los vértices.
 */
public class Grafo<T> {
    protected final Map<T, Map<T, Integer>> adyacencias;
    protected static final int INFINITO = 99999; // Ajustar si es necesario.
    protected static final int SIN_PESO = 1; // Ajustar si es necesario.

    /**
     * Constructor de Grafo.
     */
    public Grafo() {
        adyacencias = new HashMap<>();
    }

    /**
     * Constructor de copia de Grafo.
     *
     * @param grafo Grafo a copiar.
     *              No puede ser nulo.
     * @throws ExcepcionGrafo si el grafo es nulo.
     */
    public Grafo(Grafo<T> grafo) {
        if (grafo == null) {
            throw new ExcepcionGrafo("El grafo no puede ser nulo.");
        }
        adyacencias = new HashMap<>();
        for (T vertice : grafo.adyacencias.keySet()) {
            adyacencias.put(vertice, new HashMap<>(grafo.obtenerAdyacentes(vertice)));
        }
    }

    /**
     * Agrega un vértice no existente al grafo.
     *
     * @param vertice Vértice a agregar.
     *                No puede ser nulo.
     *                No puede existir previamente en el grafo.
     * @throws ExcepcionGrafo si el vértice es nulo,
     *                        o si ya existía en el grafo.
     */
    public void agregarVertice(T vertice) {
        if (vertice == null) {
            throw new ExcepcionGrafo("El vértice no puede ser nulo.");
        }
        if (adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice ya existe.");
        }
        adyacencias.put(vertice, new HashMap<>());
    }

    /**
     * Elimina un vértice del grafo, junto con todas las
     * adyacencias.
     *
     * @param vertice Vértice a eliminar.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si el vértice no existe en el grafo.
     */
    public void eliminarVertice(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice no existe.");
        }
        adyacencias.remove(vertice);
        for (Map<T, Integer> adyacente : adyacencias.values()) {
            adyacente.remove(vertice);
        }
    }

    /**
     * Agrega una arista al grafo. Sobreescribe una arista anterior,
     * si existía.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo.
     */
    public void agregarArista(T origen, T destino, int peso) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        obtenerAdyacentes(origen).put(destino, peso);
        obtenerAdyacentes(destino).put(origen, peso);
    }

    /**
     * Elimina una arista del grafo. Si no existe, no hace nada.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo.
     */
    public void eliminarArista(T origen, T destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        obtenerAdyacentes(origen).remove(destino);
        obtenerAdyacentes(destino).remove(origen);
    }

    /**
     * Obtiene una arista existente del grafo.
     *
     * @param origen  Vértice origen.
     *                Debe existir en el grafo.
     * @param destino Vértice destino.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si alguno de los dos vértices no
     *                        existe en el grafo, o si la arista
     *                        no existe en el grafo.
     */
    public int obtenerArista(T origen, T destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no es válida.");
        }
        if (!obtenerAdyacentes(origen).containsKey(destino)) {
            throw new ExcepcionGrafo("La arista no existe.");
        }
        return obtenerAdyacentes(origen).get(destino);
    }

    /**
     * Obtiene las adyacencias de un vértice existente del grafo.
     *
     * @param vertice Vértice a obtener.
     *                Debe existir en el grafo.
     * @throws ExcepcionGrafo si el vértice no existe en el grafo.
     */
    public Map<T, Integer> obtenerAdyacentes(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            throw new ExcepcionGrafo("El vértice no existe.");
        }
        return adyacencias.get(vertice);
    }

    /**
     * Obtiene el camino más corto entre dos vértices, medido en cantidad de
     * aristas, usando BFS.
     * 
     * @param origen Vértice desde el que se parte
     *               Debe existir en el grafo.
     * @param destino Vértice al que se quiere llegar
     *                Debe existir en el grafo.
     * @return la lista de vértices del camino.
     * @throws ExcepcionGrafo si el origen o el destino no existen en el grafo.
     */
    public Lista<T> camino(T origen, T destino) {
        if (!adyacencias.containsKey(origen) || !adyacencias.containsKey(destino)) {
            throw new ExcepcionGrafo("Origen o Destino no existen en el grafo");
        }

        Lista<T> camino = new Lista<>();

        if (origen.equals(destino)) {
            camino.agregar(origen);
            return camino;
        }

        int cantidadVertices = adyacencias.size();
        Cola<T> cola = new Cola<>();
        Conjunto<T> visitados = new Conjunto<>(cantidadVertices);
        Diccionario<T, T> vinoDesde = new Diccionario<>(cantidadVertices);

        visitados.agregar(origen);
        cola.agregar(origen);
        boolean encontrado = false;
        T lugar;
        T actual;

        while (!cola.vacio() && !encontrado) {
            lugar = cola.eliminar();
            for (T adyacencia : obtenerAdyacentes(lugar).keySet()) {
                if (visitados.agregar(adyacencia)) {
                    vinoDesde.agregar(adyacencia, lugar);
                    cola.agregar(adyacencia);
                    if (adyacencia.equals(destino)) {
                        encontrado = true;
                    }
                }
            }
        }

        if (encontrado) {
            actual = destino;
            while (!actual.equals(origen)) {
                camino.agregar(actual, 0);
                actual = vinoDesde.obtenerValor(actual);
            }
            camino.agregar(origen, 0);
        }
        return camino;
    }

}
