package org.ayed.tda.lista;

public class Cola<T> {
    private Nodo<T> primero;
    private Nodo<T> ultimo;
    private int cantidadDatos;

    /**
     * Constructor de Cola.
     */
    public Cola() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Cola.
     *
     * @param cola Cola a copiar.
     *             No puede ser nula.
     * @throws ExcepcionLista si la cola es nula.
     */
    public Cola(Cola<T> cola) {
        if (cola == null) {
            throw new ExcepcionLista("La cola no puede ser nula.");
        }

        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;

        Nodo<T> nodoActual = cola.primero;
        while (nodoActual != null) {
            agregar(nodoActual.dato);
            nodoActual = nodoActual.anterior;
        }
    }

    /**
     * Agrega el dato al final de la cola.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nuevoNodo;

        if (vacio()) {
            this.primero = new Nodo<>(dato);
            this.ultimo = this.primero;
        } else {
            nuevoNodo = new Nodo<>(dato, null, this.primero);
            this.ultimo.anterior = nuevoNodo;
            this.ultimo = nuevoNodo;
        }
        this.cantidadDatos++;
    }

    /**
     * Elimina el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("La cola no puede estar vacía");
        }

        Nodo<T> actual = this.primero;
        T datoEliminado = actual.dato;
        
        if (actual.anterior != null) {
            this.primero = actual.anterior;
            this.primero.siguiente = null;
        } else {
            this.ultimo = null;
            this.primero = null;
        }
        this.cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el siguiente dato de la cola (FIFO).
     *
     * @return el siguiente dato de la cola.
     * @throws ExcepcionLista si la cola está vacía.
     */
    public T siguiente() {
        if (vacio()) {
            throw new ExcepcionLista("La cola no puede estar vacía.");
        }
        return this.primero.dato;
    }

    /**
     * Obtiene el tamaño de la cola.
     *
     * @return el tamaño de la cola.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la cola está vacía.
     *
     * @return true si la cola está vacía.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
}
