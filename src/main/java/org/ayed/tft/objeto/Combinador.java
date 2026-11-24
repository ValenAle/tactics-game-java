package org.ayed.tft.objeto;

import org.ayed.tda.diccionario.DiccionarioOrdenado;
import org.ayed.tda.comparador.Comparador;

/**
 * Combinaciones de componentes conocidas.
 * <p>
 * Cada combinación asocia un par de componentes con el objeto que producen. El
 * par no está ordenado: combinar A con B y combinar B con A dan el mismo
 * resultado.
 */
public class Combinador {
    private DiccionarioOrdenado<String, String> combinaciones;
    private final static String SEPARADOR = "|";

    /**
     * Constructor de Combinador.
     * <p>
     * Crea un combinador sin ninguna combinación conocida.
     */
    public Combinador() {
        this.combinaciones = new DiccionarioOrdenado<String, String>(new ComparadorStrings());
    }

    /**
     * Comparador alfabético para las claves de combinaciones.
     */
    private static class ComparadorStrings implements Comparador<String> {
        @Override
        public int comparar(String dato1, String dato2) {
            return dato1.compareTo(dato2);
        }
    }

    /**
     * Agrega una combinación.
     * <p>
     * Si ya existe una combinación para ese par de componentes, se reemplaza.
     *
     * @param primero          Primer componente de la combinación.
     *                         No puede ser nulo.
     * @param segundo          Segundo componente de la combinación.
     *                         No puede ser nulo.
     * @param nombreResultante Nombre del objeto que produce la combinación.
     *                         No puede ser nulo ni vacío.
     * @throws IllegalArgumentException si algún componente es nulo, o el nombre es nulo o vacío.
     */
    public void agregar(Componente primero, Componente segundo, String nombreResultante) {
        if (primero == null || segundo == null || nombreResultante == null || nombreResultante.isEmpty()){
            throw new IllegalArgumentException("Componentes y nombre no pueden ser nulos, y nombre no puede ser vacío");
        }

        String clave = armarClave(primero, segundo);
        this.combinaciones.agregar(clave, nombreResultante);
    }

    /**
     * Ordena los nombres de los componentes y los concatena.
     */
    private String armarClave(Componente primero, Componente segundo){
        String nombre1 = primero.obtenerNombre();
        String nombre2 = segundo.obtenerNombre();
        String temporal;

        if (nombre1.compareTo(nombre2) > 0){
            temporal = nombre1;
            nombre1 = nombre2;
            nombre2 = temporal;
        }
        return nombre2 + SEPARADOR + nombre1;
    }

    /**
     * Combina dos componentes en el objeto que les corresponde.
     *
     * @param primero Primer componente a combinar.
     *                No puede ser nulo.
     * @param segundo Segundo componente a combinar.
     *                No puede ser nulo.
     * @return el objeto que producen.
     * @throws IllegalArgumentException si algún componente es nulo.
     * @throws CombinacionNoEncontradaException si no hay una combinación para ese par de componentes.
     */
    public Objeto combinar(Componente primero, Componente segundo) {
        if (primero == null || segundo == null){
            throw new IllegalArgumentException("Componentes no pueden ser nulos");
        }

        String clave = armarClave(primero, segundo);
        String nombreObjeto = this.combinaciones.obtenerValor(clave);
        
        if (nombreObjeto == null){
            throw new CombinacionNoEncontradaException("No hay una combinación para ese par de componentes");
        }

        return new ObjetoCombinado(nombreObjeto, primero, segundo);
    }
}
