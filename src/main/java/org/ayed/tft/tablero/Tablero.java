package org.ayed.tft.tablero;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tda.matriz.Matriz;

/**
 * Tablero de combate.
 * <p>
 * Es una grilla rectangular en la que cada celda aloja a lo sumo un campeón.
 */
public class Tablero {
    private int filas;
    private int columnas;
    private Matriz<Campeon> celdas;
    /**
     * Constructor de Tablero.
     *
     * @param filas    Cantidad de filas.
     *                 Debe ser mayor a cero.
     * @param columnas Cantidad de columnas.
     *                 Debe ser mayor a cero.
     * @throws IllegalArgumentException si alguna dimensión no es mayor a cero.
     */
    public Tablero(int filas, int columnas) {
        if (filas <= 0 || columnas <= 0){
            throw new IllegalArgumentException("Las dimensiones deben ser mayor a cero");
        }
        this.filas = filas;
        this.columnas = columnas;
        this.celdas = new Matriz<Campeon>(filas, columnas);
    }

    /**
     * Coloca un campeón en la celda indicada.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException  si el campeón es nulo.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     * @throws EspacioOcupadoException   si la celda ya aloja un campeón.
     */
    public void colocar(int fila, int columna, Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }

        if (fila < 0 || fila >= obtenerFilas() || columna < 0 || columna >= obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion esta fuera del tablero");
        }

        if (celdas.elemento(fila, columna) != null) {
            throw new EspacioOcupadoException("La posicion ya esta ocupada");
        }

        celdas.asignar(fila, columna, campeon);
    }

    /**
     * Obtiene el campeón que ocupa la celda indicada, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtener(int fila, int columna) {
        if (fila < 0 || fila >= obtenerFilas() || columna < 0 || columna >= obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion esta fuera del tablero");
        }
        return celdas.elemento(fila, columna);
    }

    /**
     * Quita el campeón que ocupa la celda indicada, dejándola vacía.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilas() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnas() - 1.
     * @return el campeón que ocupaba esa celda.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     */
    public Campeon quitar(int fila, int columna) {
        if (fila < 0 || fila >= obtenerFilas() || columna < 0 || columna >= obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion esta fuera del tablero");
        }
        if (celdas.elemento(fila, columna) == null) {
            throw new PosicionInvalidaException("La posicion esta vacia");
        }

        Campeon campeon = celdas.elemento(fila, columna);
        celdas.asignar(fila, columna, null);
        return campeon;
    }

    /**
     * Mueve un campeón de una celda a otra.
     * <p>
     * La celda de origen queda vacía y la de destino pasa a alojar al campeón.
     *
     * @param filaOrigen     Fila de origen. Debe estar dentro del tablero y estar ocupada.
     * @param columnaOrigen  Columna de origen. Debe estar dentro del tablero.
     * @param filaDestino    Fila de destino. Debe estar dentro del tablero.
     * @param columnaDestino Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si alguna celda está fuera del tablero o la de
     *                                   origen está vacía.
     * @throws EspacioOcupadoException   si la celda de destino ya aloja un campeón.
     */
    public void mover(int filaOrigen, int columnaOrigen, int filaDestino, int columnaDestino) {
        if (filaOrigen < 0 || filaOrigen >= obtenerFilas() || columnaOrigen < 0 || columnaOrigen >= obtenerColumnas() || filaDestino < 0 || filaDestino >= obtenerFilas() || columnaDestino < 0 || columnaDestino >= obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion esta fuera del tablero");
        }
        if (celdas.elemento(filaOrigen, columnaOrigen) == null) {
            throw new PosicionInvalidaException("La posicion de origen esta vacia");
        }
        if (celdas.elemento(filaDestino, columnaDestino) != null) {
            throw new EspacioOcupadoException("La posicion de destino esta ocupada");
        }

        Campeon campeonPosicionNueva = celdas.elemento(filaOrigen, columnaOrigen);
        celdas.asignar(filaOrigen, columnaOrigen, null);
        celdas.asignar(filaDestino, columnaDestino, campeonPosicionNueva);
    }

    /**
     * Obtiene la cantidad de filas del tablero.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilas() {
        return celdas.filas();
    }

    /**
     * Obtiene la cantidad de columnas del tablero.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnas() {
        return celdas.columnas();
    }

    /**
     * Obtiene la cantidad de campeones que hay sobre el tablero.
     *
     * @return la cantidad de celdas ocupadas.
     */
    public int obtenerCantidad() {
        int cantidadCampeones = 0;
        for (int i = 0; i < obtenerFilas(); i++) {
            for (int j = 0; j < obtenerColumnas(); j++) {
                if (celdas.elemento(i,j) != null) {
                    cantidadCampeones++;
                }
            }
        }
        return cantidadCampeones;
    }
}
