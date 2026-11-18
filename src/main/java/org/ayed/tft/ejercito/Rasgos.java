package org.ayed.tft.ejercito;

import org.ayed.tft.Estadistica;

/**
 * Rasgo al que pertenecen los campeones.
 * Cuando hay al menos una cantidad minima de campeones se activa el rasgo 
 * y todos los campeones obtienen la bonificacion.
 */
public class Rasgos {
    private final String nombre;
    private final int minimo;
    private final Estadistica estadistica;
    private final int bonificacion;

    /**
     * Constructor de Rasgo
     * 
     * @param nombre Nombre del rasgo
     *               No puede ser nulo ni vacío
     * @param minimo Cantidad de campeones distintos necesaria para activarlo.
     *               Debe ser mayor a cero.
     * @param estadistica Estadística que bonifica.
     *                    No puede ser nula.
     * @param bonificacion Cantidad que suma a esa estadística.
     * @throws IllegalArgumentException Si el nombre es nulo o vacío, el mínimo
     *                                  no es mayor a cero, o la estadística es nula.
     */
    public Rasgos(String nombre, int minimo, Estadistica estadistica, int bonificacion) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacio.");
        }
        if (minimo <= 0) {
            throw new IllegalArgumentException("El minimo debe ser mayor a cero");
        }
        if (estadistica == null) {
            throw new IllegalArgumentException("La estadistica no puede ser nula");
        }

        this.nombre = nombre;
        this.minimo = minimo;
        this.estadistica = estadistica;
        this.bonificacion = bonificacion;
    }

    /**
     * Obtiene el nombre del rasgo.
     * 
     * @return el nombre.
     */
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la cantidad de campeones distintos necesaria para activar el juego.
     * 
     * @return el mínimo.
     */
    public int obtenerMinimo() {
        return this.minimo;
    }

    /**
     * Obtiene la estadística que bonifica el juego.
     * 
     * @return la estadística.
     */
    public Estadistica obtenerEstadistica() {
        return this.estadistica;
    }

    /**
     * Obtiene cuánto suma el rasgo a la estadística.
     * 
     * @return la bonificación.
     */
    public int obtenerBonificacion() {
        return this.bonificacion;
    }
}
