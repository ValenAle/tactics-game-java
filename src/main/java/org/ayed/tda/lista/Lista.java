package org.ayed.tda.lista;

import org.ayed.tda.iterador.Iterador;

public class Lista<T> {
    Nodo<T> primero;
    Nodo<T> ultimo;
    int cantidadDatos;

    /**
     * Constructor de Lista.
     */
    public Lista() {
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de Lista.
     *
     * @param lista Lista a copiar.
     *              No puede ser nula.
     * @throws ExcepcionLista si la lista es nula.
     */
    public Lista(Lista<T> lista) {
        if (lista == null) {
            throw new ExcepcionLista("La lista no puede ser nula");
        }
        this.primero = null;
        this.ultimo = null;
        this.cantidadDatos = 0;

        Nodo<T> nodoActual = lista.primero;
        while (nodoActual != null) {
            agregar(nodoActual.dato);
            nodoActual = nodoActual.siguiente;
        }
    }

    /**
     * Agrega un dato al final de la lista.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        Nodo<T> nodoNuevo;
        if (vacio()) {
            this.primero = new Nodo<>(dato);
            this.ultimo = this.primero;
        } else {
            nodoNuevo = new Nodo<>(dato, this.ultimo, null);
            this.ultimo.siguiente = nodoNuevo;
            this.ultimo = nodoNuevo;
        }
        this.cantidadDatos++;
    }

    /**
     * Agrega un dato a la lista en el índice indicado.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * agregar(4, 1);
     * >> 0 -> 4 -> 1 -> 5 -> 3
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void agregar(T dato, int indice) {
        if (indice < 0 || indice > tamanio()) {
            throw new ExcepcionLista("El indice no puede ser negativo ni mayor al tamaño de la lista.");
        }

        Nodo<T> nodoNuevo;
        Nodo<T> nodoActual;

        if (indice == tamanio()) {
            agregar(dato);
        } else if (indice == 0) {
            nodoNuevo = new Nodo<>(dato, null, this.primero);
            this.primero.anterior = nodoNuevo;
            this.primero = nodoNuevo;
            cantidadDatos++;
        } else {
            nodoActual = this.primero;
            for (int i = 0; i < indice; i++) {
                nodoActual = nodoActual.siguiente;
            }
            nodoNuevo = new Nodo<>(dato, nodoActual.anterior, nodoActual);
            nodoActual.anterior.siguiente = nodoNuevo;
            nodoActual.anterior = nodoNuevo;
            cantidadDatos++;
        }
    }

    /**
     * Elimina el último dato de la lista
     *
     * @return el dato eliminado.
     * @throws ExcepcionLista si la lista está vacía.
     */
    public T eliminar() {
        if (vacio()) {
            throw new ExcepcionLista("La lista esta vacia");
        }

        Nodo<T> actual = this.ultimo;
        T datoEliminado = actual.dato;
        if (actual.anterior != null) {
            this.ultimo = actual.anterior;
            this.ultimo.siguiente = null;
        } else {
            this.ultimo = null;
            this.primero = null;
        }
        cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Elimina el dato de la lista en el índice indicado por parámetro.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * >> 0 -> 1 -> 5 -> 3
     * eliminar(1);
     * >> 0 -> 5 -> 3
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato eliminado.
     */
    public T eliminar(int indice) {
        if (indice < 0 || indice >= tamanio()) {
            throw new ExcepcionLista("El indice no puede ser negativo ni mayor al tamaño de la lista.");
        }

        Nodo<T> actual = this.primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }

        T datoEliminado = actual.dato;

        if (actual.anterior == null) {
            this.primero = actual.siguiente;
            if (this.primero != null) {
                this.primero.anterior = null;
            } else {
                this.ultimo = null;
            }
        } else if (actual.siguiente == null) {
            this.ultimo = actual.anterior;
            if (this.ultimo != null) {
                this.ultimo.siguiente = null;
            } else {
                this.primero = null;
            }
        } else {
            actual.anterior.siguiente = actual.siguiente;
            actual.siguiente.anterior = actual.anterior;
        }

        cantidadDatos--;
        return datoEliminado;
    }

    /**
     * Obtiene el dato de la lista en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @return el dato en el índice indicado.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public T dato(int indice) {
        if (indice < 0 || indice >= tamanio()) {
            throw new ExcepcionLista("El indice no puede ser negativo ni mayor al tamaño de la lista.");
        }

        Nodo<T> datoObtener = this.primero;
        for (int i = 0; i < indice; i++) {
            datoObtener = datoObtener.siguiente;
        }

        return datoObtener.dato;
    }

    /**
     * Modifica el dato de la lista en el índice indicado
     * por el dato indicado por parámetro.
     *
     * @param indice Índice del dato a modificar.
     *               No puede ser negativo.
     *               No puede ser mayor o igual que el tamaño de la lista.
     * @throws ExcepcionLista si el índice no es válido.
     */
    public void modificarDato(T dato, int indice) {
        if (indice < 0 || indice >= tamanio()) {
            throw new ExcepcionLista("El indice no puede ser negativo ni mayor al tamaño de la lista.");
        }

        Nodo<T> actual = this.primero;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        actual.dato = dato;
    }

    /**
     * Obtiene el tamaño de la lista.
     *
     * @return el tamaño de la lista.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si la lista está vacía.
     *
     * @return true si la lista está vacía.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el primer dato de la lista.
     *
     * @return el iterador.
     * @see Iterador
     */
    public Iterador<T> iterador() {
        IteradorLista<T> iterador = new IteradorLista<T>(this);
        return iterador;
    }

    /**
     * Obtiene un iterador bidireccional posicionado
     * en el índice indicado por parámetro.
     *
     * @param indice Índice del nodo inicial del iterador.
     *               No puede ser negativo.
     *               No puede ser mayor que el tamaño de la lista.
     * @return el iterador.
     * @throws ExcepcionLista si el índice no es válido.
     * @see Iterador
     */
    public Iterador<T> iterador(int indice) {
        if (indice < 0 || indice > tamanio()) {
            throw new ExcepcionLista("El indice no puede ser negativo ni mayor al tamaño de la lista.");
        }
        IteradorLista<T> iterador = new IteradorLista<T>(this, indice);
        return iterador;
    }
}
