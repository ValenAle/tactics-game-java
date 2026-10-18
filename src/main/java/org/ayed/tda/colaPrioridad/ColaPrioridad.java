package org.ayed.tda.colaPrioridad;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.vector.VectorDinamico;

public class ColaPrioridad<T> {
    // NOTA: Implementar el vector con factor-of-two
    // para tener complejidades logarítmicas.
    private VectorDinamico<T> datos;
    private Comparador<T> comparador;

    /**
     * Constructor de ColaPrioridad.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionColaPrioridad si el comparador es nulo.
     */
    public ColaPrioridad(Comparador<T> comparador) {
        if (comparador == null) {
            throw new ExcepcionColaPrioridad("El comparador no puede ser nulo.");
        }
        this.comparador = comparador;
        this.datos = new VectorDinamico<>();
    }

    /**
     * Constructor de copia de ColaPrioridad.
     *
     * @param colaPrioridad Cola a copiar.
     *                      No puede ser nula.
     * @throws ExcepcionColaPrioridad si la cola es nula.
     */
    public ColaPrioridad(ColaPrioridad<T> colaPrioridad) {
        if (colaPrioridad == null) {
            throw new ExcepcionColaPrioridad("La cola no puede ser nula.");
        }
        this.comparador = colaPrioridad.comparador;
        this.datos = new VectorDinamico<>(colaPrioridad.datos);
    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia arriba, comparando el dato actual
     * con su padre, hasta cumplir con el invariante.
     * Inicia en el último dato del vector.
     */
    private void heapificarHaciaArriba() {
        int posicionActual = tamanio() - 1;
        int nodoPadre = (posicionActual - 1) / 2;
        int comparacion = this.comparador.comparar(this.datos.obtener(posicionActual), this.datos.obtener(nodoPadre));

        while (posicionActual > 0 && comparacion < 0) { 
            T intercambioPosicionActual = this.datos.obtener(posicionActual);
            T intercambioNodoPadre = this.datos.obtener(nodoPadre);
            this.datos.cambiar(posicionActual, intercambioNodoPadre);
            this.datos.cambiar(nodoPadre, intercambioPosicionActual);

            posicionActual = nodoPadre;
            nodoPadre = (posicionActual - 1)/2;
            comparacion = this.comparador.comparar(this.datos.obtener(posicionActual), this.datos.obtener(nodoPadre));

        }
    }

    /**
     * Reordena el Heap para mantener el invariante.
     * Desplaza datos hacia abajo, comparando el dato actual
     * con el hijo con mayor prioridad, hasta cumplir con el
     * invariante. Inicia en el primer dato del vector.
     */
    private void heapificarHaciaAbajo() {
        int posicionActual = 0;
        int nodoHijoIzquierdo = (2 * posicionActual) + 1;
        int nodoHijoDerecho = (2 * posicionActual) + 2;

        while (posicionActual < tamanio()) { 
            int candidato;

            if (nodoHijoIzquierdo >= tamanio() && nodoHijoDerecho >= tamanio()) {
                return;
            } else if (nodoHijoDerecho >= tamanio()) {
                candidato = nodoHijoIzquierdo;
            } else {
                int comparacion = this.comparador.comparar(this.datos.obtener(nodoHijoIzquierdo), this.datos.obtener(nodoHijoDerecho));
                if (comparacion < 0) {
                    candidato = nodoHijoIzquierdo;
                } else {
                    candidato = nodoHijoDerecho;
                }
            }
        }
    }

    /**
     * Agrega el dato a la cola, manteniendo el invariante
     * del Heap.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        this.datos.agregar(dato);
        heapificarHaciaArriba();
    }

    /**
     * Elimina el siguiente dato de la cola (mayor prioridad),
     * manteniendo el invariante del Heap.
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionColaPrioridad("La cola no puede estar vacía.");
        }
        
        return this.datos.eliminar();
    }

    /**
     * Obtiene el siguiente dato de la cola (mayor prioridad).
     *
     * @return el dato con mayor prioridad en la cola.
     * @throws ExcepcionColaPrioridad si la cola está vacía.
     */
    public T siguiente() {
        if(vacio()) {
            throw new ExcepcionColaPrioridad("La cola no puede estar vacía.");
        }
        return this.datos.obtener(0);
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return this.datos.tamanio();
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return this.datos.vacio();
    }
}
