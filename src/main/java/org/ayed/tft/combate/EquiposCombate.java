package org.ayed.tft.combate;

import org.ayed.tft.campeon.Campeon;

public class EquiposCombate {
    private Campeon campeon;
    private Equipo equipo;
    private int ciclo;

    public EquiposCombate(Campeon campeon, Equipo equipo, int ciclo) {
        this.campeon = campeon;
        this.equipo = equipo;
        this.ciclo = ciclo;
    }

    public Campeon obtenerCampeon() {
        return campeon;
    }

    public Equipo obtenerEquipo() {
        return equipo;
    }

    public int obtenerCiclo() {
        return ciclo;
    }
}
