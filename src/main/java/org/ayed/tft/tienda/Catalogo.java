package org.ayed.tft.tienda;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;

/**
 * Catálogo de campeones disponibles en la partida.
 * <p>
 * Guarda una única definición por campeón, identificada por su nombre.
 */
public class Catalogo {
    
    private VectorDinamico<Campeon> campeones;
    /**
     * Constructor de Catalogo.
     * <p>
     * Crea un catálogo vacío.
     */
    public Catalogo() {
        this.campeones = new VectorDinamico<Campeon>();
    }

    /**
     * Agrega un campeón al catálogo.
     * <p>
     * Si ya existe un campeón con ese nombre, se reemplaza su definición.
     *
     * @param campeon Campeón a agregar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public void agregar(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }

        int i = 0;
        boolean actualizado = false;

        while (i < this.campeones.tamanio() && !actualizado) {
            if (this.campeones.obtener(i).obtenerNombre().equals(campeon.obtenerNombre())) {
                this.campeones.cambiar(i, campeon);
                actualizado = true;
            } else {
                i++;
            } 
        }

        if (!actualizado) {
            this.campeones.agregar(campeon);
        }
    }

    /**
     * Obtiene la definición de un campeón por su nombre.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return el campeón con ese nombre.
     * @throws IllegalArgumentException      si el nombre es nulo.
     * @throws CampeonNoEncontradoException  si no hay un campeón con ese nombre.
     */
    public Campeon obtener(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre no puede ser nulo");
        }

        int i = 0;
        boolean encontrado = false;
        Campeon campeonBuscado = null;

        while (i < this.campeones.tamanio() && !encontrado) {
            if (this.campeones.obtener(i).obtenerNombre().equals(nombre)) {
                campeonBuscado = this.campeones.obtener(i);
                encontrado = true;
            } else {
                i++;
            }
        }

        if (!encontrado) {
            throw new CampeonNoEncontradoException("No se encontro un campeon con ese nombre");
        }
        return campeonBuscado;
    }

    /**
     * Obtiene la cantidad de campeones del catálogo.
     *
     * @return la cantidad de campeones distintos.
     */
    public int obtenerCantidad() {
        return this.campeones.tamanio();
    }

    /**
     * Obtiene la cantidad de campeones del catálogo que tienen una rareza dada.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @return la cantidad de campeones de esa rareza.
     * @throws IllegalArgumentException si la rareza es nula.
     */
    public int obtenerCantidad(Rareza rareza) {
        if (rareza == null) {
            throw new IllegalArgumentException("La rareza no puede ser nula");
        }
        int contadorRareza = 0;
        for (int i = 0; i < this.campeones.tamanio(); i++) {
            if (this.campeones.obtener(i).obtenerRareza() == rareza) {
                contadorRareza++;
            }
        }
        return contadorRareza;
    }

    /**
     * Obtiene un campeón de una rareza dada por su posición dentro de esa rareza.
     *
     * @param rareza Rareza a consultar.
     *               No puede ser nula.
     * @param indice Posición dentro de esa rareza.
     *               Debe estar entre 0 y obtenerCantidad(rareza) - 1.
     * @return el campeón en esa posición.
     * @throws IllegalArgumentException  si la rareza es nula.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(Rareza rareza, int indice) {
        if (rareza == null) {
            throw new IllegalArgumentException("La rareza no puede ser nula");
        }

        Campeon campeonBuscado = null;
        int contadorRareza = 0;
        int i = 0;
        boolean encontrado = false;
        Campeon actual;

        while (i < this.campeones.tamanio() && !encontrado) {
            actual = this.campeones.obtener(i);
            if (actual.obtenerRareza() == rareza) {
                if (contadorRareza == indice) {
                    campeonBuscado = actual;
                    encontrado = true;
                } else {
                    contadorRareza++;
                }
            }
            if (!encontrado) {
                i++;
            }
        }

        if (!encontrado) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango");
        }
        return campeonBuscado;
    }
}
