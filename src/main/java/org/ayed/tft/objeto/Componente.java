package org.ayed.tft.objeto;

import org.ayed.tft.Estadistica;

/**
 * Objeto básico, que bonifica una única estadística.
 * <p>
 * Dos componentes pueden combinarse para formar un objeto más poderoso, que
 * ocupa un único espacio en el campeón que lo lleva.
 */
public class Componente implements Objeto {
    private String nombre;
    private Estadistica estadistica;
    private int bonificacion;
    /**
     * Constructor de Componente.
     *
     * @param nombre       Nombre del componente.
     *                     No puede ser nulo ni vacío.
     * @param estadistica  Estadística que bonifica.
     *                     No puede ser nula.
     * @param bonificacion Cantidad que suma a esa estadística.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la estadística es nula.
     */
    public Componente(String nombre, Estadistica estadistica, int bonificacion) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre no debe ser nulo o vacio");
        }
        if (estadistica == null) {
            throw new IllegalArgumentException("La estdistica no debe ser nula");
        }
        this.nombre = nombre;
        this.estadistica = estadistica;
        this.bonificacion = bonificacion;
    }

    @Override
    public String obtenerNombre() {
        return this.nombre;
    }

    @Override
    public int obtenerBonificacion(Estadistica estadistica) {
        if (estadistica == this.estadistica){
            return this.bonificacion;
        }
        return 0;
    }

    /**
     * Compara este componente con otro objeto.
     * <p>
     * Dos componentes son iguales si bonifican la misma estadística en la misma
     * cantidad y llevan el mismo nombre.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo componente, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (otro == null || !(otro instanceof Componente)) return false;
        Componente otroComponente = (Componente) otro;
        return this.estadistica == otroComponente.estadistica && this.bonificacion == otroComponente.bonificacion && this.nombre.equals(otroComponente.nombre);
    }

    /**
     * Calcula el código de hash del componente.
     * <p>
     * Dos componentes iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        int resultado = 17;
        resultado = 31 * resultado + nombre.hashCode();
        resultado = 31 * resultado + estadistica.hashCode();
        resultado = 31 * resultado + bonificacion;
        return resultado;
    }
}
