package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;

/**
 * Asocia a cada campeon con su equipo y el ciclo en el que se encuentra.
 */
public class EquiposCombate {
    private Campeon campeon;
    private Equipo equipo;
    private int ciclo;
    private Campeon objetivo;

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
        this.objetivo = null;
    }

    /**
     * Constructor de EquiposCombate con objetivo filajo.
     * 
     * @param campeon Campeon.
     * @param equipo Equipo.
     * @param ciclo Ciclo en el que le toca actuar.
     * @param objetivo Campeon fijado como objetivo actual.
     */
    public EquiposCombate(Campeon campeon, Equipo equipo, int ciclo, Campeon objetivo) {
        this.campeon = campeon;
        this.equipo = equipo;
        this.ciclo = ciclo;
        this.objetivo = objetivo;
    }

    /**
     * Obtiene el objetivo actual del campeon.
     * 
     * @return Campeon objetivo, o null si no tiene uno asignado.
     */
    public Campeon obtenerObjetivo() {
        return objetivo;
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
