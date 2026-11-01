package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Objeto que resulta de combinar dos componentes.
 * <p>
 * Ocupa un único espacio en el campeón que lo lleva y bonifica
 * la suma de las estadísticas que aportan ambos componentes.
 */

public class ObjetoCombinado implements Objeto {
    private String nombre;
    private Componente primero;
    private Componente segundo;

    /**
     * Constructor de ObjetoCombinado.
     *
     * @param nombre Nombre del objeto combinado.
     * @param primero Primer componente.
     * @param segundo Segundo componente.
     */
    public ObjetoCombinado(String nombre, Componente primero, Componente segundo){
        this.nombre = nombre;
        this.primero = primero;
        this.segundo = segundo;
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {
        return this.primero.obtenerBonificacion(estadistica) + this.segundo.obtenerBonificacion(estadistica);
    }
}
