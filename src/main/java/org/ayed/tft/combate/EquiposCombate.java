package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;

/**
 * Asocia a cada campeon con su equipo y el ciclo en el que se encuentra.
 */
public class EquiposCombate {
    private Campeon campeon;
    private Equipo equipo;
    private int ciclo;

    /**
     * Constructor de EquiposCombate.
     * 
     * @param campeon Campeon.
     * @param equipo Equipo.
     * @param ciclo Ciclo.
     */
    public EquiposCombate(Campeon campeon, Equipo equipo, int ciclo) {
        this.campeon = campeon;
        this.equipo = equipo;
        this.ciclo = ciclo;
    }

    /**
     * Obtiene el campeon.
     * 
     * @return Campeon.
     */
    public Campeon obtenerCampeon() {
        return campeon;
    }

    /**
     * Obtiene el equipo.
     * 
     * @return Equipo.
     */
    public Equipo obtenerEquipo() {
        return equipo;
    }

    /**
     * Obtiene el ciclo.
     * 
     * @return Ciclo.
     */
    public int obtenerCiclo() {
        return ciclo;
    }
}
