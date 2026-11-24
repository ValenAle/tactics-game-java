package org.ayed.tft.tablero;

/**
 * Posición de una celda del tablero
 * Se identifica por su fila y su columna.
 */
public class Posicion {
    private static final int FACTOR_HASH = 31;
    private final int fila;
    private final int columna;

    /**
     * Constructor de Posición
     * 
     * @param fila Fila
     * @param columna Columna
     */
    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /**
     * Obtiene la fila de la celda
     * 
     * @return fila
     */
    public int obtenerFila() {
        return fila;
    }

    /**
     * Obtiene la columna de la celda
     * 
     * @return columna
     */
    public int obtenerColumna() {
        return columna;
    }

    /**
     * Compara esa posición con otro objeto
     * Dos posiciones son iguales si tienen la misma fila y
     * la misma columna
     * 
     * @param otro Objeto a comparar
     * @return true si son iguales false en caso contrario
     */
    @Override 
    public boolean equals(Object otro) {
        boolean resultado;
        if (this == otro) {
            resultado = true;
        } else if (otro == null || !(otro instanceof Posicion)) {
            resultado = false;
        } else {
            Posicion otraPosicion = (Posicion) otro;
            resultado = this.fila == otraPosicion.fila && this.columna == otraPosicion.columna;
        }

        return resultado;
    }

    /**
     * Calcula el código de hash de la posición
     * Dos posiciones iguales devuelven el mismo código de Hash
     * 
     * @return el código de hash
     */
    @Override 
    public int hashCode() {
        return FACTOR_HASH * fila + columna;
    }
}
