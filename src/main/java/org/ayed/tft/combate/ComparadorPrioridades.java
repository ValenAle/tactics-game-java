package org.ayed.tft.combate;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tda.tupla.Tupla;

/**
 * Clase que implementa el comparador de prioridades.
 * Se encarga de comparar las tuplas de la cola de prioridad.
 */
public class ComparadorPrioridades implements Comparador<EquiposCombate> {

    /**
     * Compara dos tuplas y devuelve el resultado según su valor.
     *
     * @param dato1 Tupla a comparar.
     * @param dato2 Tupla a comparar.
     * @return Resultado de la comparación.
     */
    @Override
    public int comparar(EquiposCombate dato1, EquiposCombate dato2) {
        return Integer.compare(dato2.obtenerCiclo(), dato1.obtenerCiclo());
    }

}
