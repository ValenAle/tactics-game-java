package org.ayed.tda.lista;

public class Pila<T> {
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Pila.
     */
    public Pila() {
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Pila.
     *
     * @param pila Pila a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la pila es nula.
     */
    public Pila(Pila<T> pila) {
        if (pila == null) {
            throw new ExcepcionLista("La pila no puede ser nula");
        }
        this.ultimo = null;
        this.cantidadDatos = 0;
        agregarDatos(pila.ultimo);
    }

    /**
     * Metodo auxiliar para copiar los datos de una pila a otra.
     * 
     * @param nodoActual Nodo de la pila a copiar.
     */
    private void agregarDatos(Nodo<T> nodoActual) {
        if (nodoActual == null) {
            return;
        }
        agregarDatos(nodoActual.anterior);
        this.agregar(nodoActual.dato);
    }

    /**
     * Agrega el dato al final de la pila.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nodoNuevo;

        if (vacio()) {
            this.ultimo = new Nodo<>(dato);
        } else {
            nodoNuevo = new Nodo<>(dato, this.ultimo, null);
            this.ultimo.siguiente = nodoNuevo;
            this.ultimo = nodoNuevo;
        }
        this.cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("La pila no puede estar vacía");
        }

        Nodo<T> actual = this.ultimo;
        T datoEliminado = actual.dato;
        if (actual.anterior != null) {
            this.ultimo = actual.anterior;
            this.ultimo.siguiente = null;
        } else {
            this.ultimo = null;
        }
        this.cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el siguiente dato de la pila (LIFO).
     *
     * @return el siguiente dato de la pila.
     * @throws ExcepcionLista si la pila está vacía.
     */
    public T siguiente() {
        if (vacio()) {
            throw new ExcepcionLista("La pila no puede estar vacía");
        }
        return this.ultimo.dato;
    }

    /**
     * Obtiene el tamaño de la pila.
     *
     * @return el tamaño de la pila.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la pila está vacía.
     *
     * @return true si la pila está vacía.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
}
