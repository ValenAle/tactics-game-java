package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;

/**
 * Rasgo al que pertenecen los campeones.
 * Los rasgos se activan cuando hay al menos la cantidad minima
 * de campeones distintos desplegados y bonifica la estadística de todo el bando.
 */
public enum Rasgo {
    LUCHADOR(3, Estadistica.VIDA, 150),
    ARQUERO(2, Estadistica.DANIO, 15),
    MAGO(3, Estadistica.MANA_POR_ATAQUE, 5),
    INVENTOR(2, Estadistica.RANGO, 1),
    CAZADOR(2, Estadistica.DANIO, 10);

    private final int minimo;
    private final Estadistica estadistica;
    private final int bonificacion;

    /**
     * Constructor del rasgo.
     * 
     * @param minimo cantidad mínima de campeones distintos requeridos para activar el rasgo.
     * @param estadistica estadística que bonifica a los campeones al activarse.
     * @param bonificacion valor numérico que se suma a la estadística. 
     */
    private Rasgo(int minimo, Estadistica estadistica, int bonificacion) {
        this.minimo = minimo;
        this.estadistica = estadistica;
        this.bonificacion = bonificacion;
    }

    /**
     * Obtiene la cantidad mínima de campeones necesarios para activar el rasgo
     * 
     * @return la cantidad mínima requerida.
     */
    public int obtenerMinimo() {
        return this.minimo;
    }

    /**
     * Obtiene la estadística que bonifica este rasgo cuando está activo.
     * 
     * @return la estadística asociada. 
     */
    public Estadistica obtenerEstadistica() {
        return this.estadistica;
    }

    /**
     * Obtiene el valor numérico de la bonificación que otorga el rasgo.
     * 
     * @return el valor de la bonificación.
     */
    public int obtenerBonificacion() {
        return this.bonificacion;
    }
}
