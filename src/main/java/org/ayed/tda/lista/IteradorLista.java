package org.ayed.tda.lista;

import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.iterador.ExcepcionNoHayDato;
import org.ayed.tda.iterador.ExcepcionOperacionNoPermitida;

class IteradorLista<T> implements Iterador<T> {
    private Lista<T> lista;
    private Nodo<T> cursor;
    private int indice;

    /**
     * Constructor de Iter.
     *
     * @param lista Lista a iterar.
     */
    IteradorLista(Lista<T> lista) {
        this.lista = lista;
        this.cursor = lista.primero;
        this.indice = 0;
    }

    /**
     * Constructor de Iter.
     *
     * @param lista  Lista a iterar.
     * @param indice Índice inicial del iterador.
     */
    IteradorLista(Lista<T> lista, int indice) {
        this.lista = lista;
        Nodo<T> nodoActual = lista.primero;
        for (int i = 0; i < indice; i++) {
            nodoActual = nodoActual.siguiente;
        }
        this.cursor = nodoActual;
        this.indice = indice;
    }

    @Override
    public T dato() {
        if (this.cursor == null) {
            throw new ExcepcionNoHayDato("No se puede acceder al dato");
        }
        return this.cursor.dato;
    }

    @Override
    public boolean haySiguiente() {
        boolean haySiguiente;
        if (this.cursor == null) {
            haySiguiente = false;
        } else {
            haySiguiente = true;
        }
        return haySiguiente;
    }

    @Override
    public void siguiente() {
        if (!haySiguiente()) {
            throw new ExcepcionNoHayDato("No hay dato siguiente");
        }
        this.cursor = this.cursor.siguiente;
        this.indice++;
    }

    @Override
    public boolean hayAnterior() {
        boolean hayAnterior;
        if (this.cursor == null) {
            hayAnterior = this.indice > 0;
        } else {
            hayAnterior = this.cursor.anterior != null;
        }
        return hayAnterior;
    }

    @Override
    public void anterior() {
        if (!hayAnterior()) {
            throw new ExcepcionNoHayDato("No hay dato anterior");
        }
        if (this.cursor == null) {
            this.cursor = this.lista.ultimo;
        } else {
            this.cursor = this.cursor.anterior;
        }
        this.indice--;
    }

    @Override
    public void agregar(T dato) {
        lista.agregar(dato, indice);
        this.indice++;
    }

    @Override
    public void modificarDato(T dato) {
        if (this.cursor == null) {
            throw new ExcepcionNoHayDato("No se puede modificar el dato");
        }
        this.cursor.dato = dato;
    }

    @Override
    public T eliminar() {
        if (this.cursor == null) {
            throw new ExcepcionNoHayDato("No se puede eliminar el dato");
        }
        T datoEliminado = this.cursor.dato;
        this.cursor = this.cursor.siguiente;
        lista.eliminar(this.indice);
        return datoEliminado;
    }
}
