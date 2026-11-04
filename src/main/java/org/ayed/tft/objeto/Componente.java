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
        int bonificacion = 0;
        if (estadistica == this.estadistica){
            bonificacion = this.bonificacion;
        }
        return bonificacion;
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
        boolean resultado = false;
        Componente otroComponente;
        if (this == otro) {
            resultado = true;
        } else if (otro != null && otro instanceof Componente) {
            otroComponente = (Componente) otro;
            resultado = this.estadistica == otroComponente.estadistica && this.bonificacion == otroComponente.bonificacion && this.nombre.equals(otroComponente.nombre);
        }
        return resultado;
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
        int hash = nombre.hashCode();
        hash = 31 * hash + this.estadistica.hashCode();
        return 31 * hash + this.bonificacion;
    }
}
