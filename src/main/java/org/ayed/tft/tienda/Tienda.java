package org.ayed.tft.tienda;

import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.rng.RNG;

/**
 * Tienda de campeones.
 * <p>
 * Ofrece una cantidad fija de campeones tomados de una reserva compartida de
 * copias. Una copia sale de la reserva únicamente cuando se compra, y vuelve a
 * ella cuando el jugador vende el campeón: la cantidad total de copias de cada
 * campeón se conserva a lo largo de toda la partida.
 * <p>
 * Un mismo campeón puede aparecer en más de una oferta del mismo refresco.
 */
public class Tienda {
    private static final int CANTIDAD_OFERTAS = 5;
    private static final int CANTIDAD_RAREZAS = 5;
    private Catalogo catalogo;
    private RNG rng;
    private VectorEstatico<Campeon> ofertas;
    private VectorEstatico<VectorEstatico<Integer>> reserva;

    /**
     * Constructor de Tienda.
     * <p>
     * La reserva arranca con tantas copias de cada campeón del catálogo como
     * indique su rareza, y la tienda queda refrescada.
     *
     * @param catalogo Catálogo del que salen los campeones ofrecidos.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad con la que se sortean las ofertas.
     *                 No puede ser nula.
     * @throws IllegalArgumentException si el catálogo o la fuente de aleatoriedad son nulos.
     */
    public Tienda(Catalogo catalogo, RNG rng) {
        if (catalogo == null) {
            throw new IllegalArgumentException("El catalogo no puede ser nulo");
        }
        if (rng == null) {
            throw new IllegalArgumentException("La fuente de aleatoriedad no puede ser nula");
        }
        this.catalogo = catalogo;
        this.rng = rng;
        this.ofertas = new VectorEstatico<Campeon>(CANTIDAD_OFERTAS);
        this.reserva = new VectorEstatico<VectorEstatico<Integer>>(CANTIDAD_RAREZAS);

        Rareza[] rarezas = Rareza.values();

        for (int i = 0; i < rarezas.length; i++) {
            Rareza rareza = rarezas[i];
            int cantidadRareza = catalogo.obtenerCantidad(rareza);
            VectorEstatico<Integer> cantidades = new VectorEstatico<Integer>(cantidadRareza);

            for (int j = 0; j < cantidadRareza; j++) {
                int copiasIniciales = rareza.obtenerCopiasIniciales();
                cantidades.asignar(j, copiasIniciales);
            }

            this.reserva.asignar(i, cantidades);
        }
        this.refrescar();
    }

    /**
     * Vuelve a sortear los campeones que la tienda ofrece.
     * <p>
     * Cada oferta se resuelve sorteando primero una rareza entre las que todavía
     * tienen copias disponibles, y después un campeón entre los de esa rareza que
     * tienen copias. Una oferta queda vacía solamente si ningún campeón del
     * catálogo tiene copias disponibles.
     */
    public void refrescar() {
        // TODO: Completar.
    }

    /**
     * Obtiene la cantidad de campeones que la tienda ofrece a la vez.
     *
     * @return la cantidad de ofertas.
     */
    public int obtenerCantidadOfertas() {
        // TODO: Completar.
        return 0;
    }

    /**
     * Obtiene el campeón que la tienda ofrece en la oferta indicada, sin comprarlo.
     *
     * @param indice Oferta a consultar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1.
     * @return el campeón ofrecido, o null si la oferta está vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     */
    public Campeon obtenerOferta(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Compra el campeón ofrecido en la oferta indicada.
     * <p>
     * Descuenta una copia de la reserva y deja la oferta vacía. No verifica el oro
     * del jugador ni el espacio disponible: eso es responsabilidad de quien compra.
     *
     * @param indice Oferta a comprar.
     *               Debe estar entre 0 y obtenerCantidadOfertas() - 1 y no estar vacía.
     * @return el campeón comprado.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     */
    public Campeon comprar(int indice) {
        // TODO: Completar.
        return null;
    }

    /**
     * Devuelve a la reserva las copias que representa un campeón.
     * <p>
     * Un campeón de una estrella devuelve una copia, uno de dos estrellas devuelve
     * tres, y uno de tres estrellas devuelve nueve.
     *
     * @param campeon Campeón a devolver.
     *                No puede ser nulo y debe pertenecer al catálogo.
     * @throws IllegalArgumentException     si el campeón es nulo.
     * @throws CampeonNoEncontradoException si el campeón no pertenece al catálogo.
     */
    public void devolver(Campeon campeon) {
        // TODO: Completar.
    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo.
     */
    public int obtenerCopiasDisponibles(String nombre) {
        // TODO: Completar.
        return 0;
    }
}
