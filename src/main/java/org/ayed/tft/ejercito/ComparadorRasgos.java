package org.ayed.tft.ejercito;

import org.ayed.tda.comparador.Comparador;

/**
 * Otorga mayor prioridad a aquellos rasgos que cuentan con una mayor
 * cantidad de campeones distintos en el tablero.
 */
public class ComparadorRasgos implements Comparador<EstadoRasgo> {
    private final int positivo = 1;
    private final int negativo = -1;
    private final int igual = 0;

    @Override
    public int comparar(EstadoRasgo dato1, EstadoRasgo dato2) {
        int resultado;
        if (dato1.obtenerCantidad() > dato2.obtenerCantidad()) {
            resultado = positivo;
        } else if (dato1.obtenerCantidad() < dato2.obtenerCantidad()) {
            resultado = negativo;
        } else {
            resultado = igual;
        }

        return resultado;
    }
}
