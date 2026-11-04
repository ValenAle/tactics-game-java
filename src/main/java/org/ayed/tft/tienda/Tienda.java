package org.ayed.tft.tienda;

import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.rng.RNG;
import org.ayed.tda.vector.IndiceFueraDeRangoException;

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
    private static final int ESTRELLAS_COPIAS_BASE = 1;
    private static final int ESTRELLAS_COPIAS_DOS = 3;
    private static final int ESTRELLAS_COPIAS_TRES = 9;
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
        Rareza rareza;
        int cantidadRareza;
        int copiasIniciales;
        VectorEstatico<Integer> cantidades;

        for (int i = 0; i < rarezas.length; i++) {
            rareza = rarezas[i];
            cantidadRareza = catalogo.obtenerCantidad(rareza);
            cantidades = new VectorEstatico<Integer>(cantidadRareza);

            for (int j = 0; j < cantidadRareza; j++) {
                copiasIniciales = rareza.obtenerCopiasIniciales();
                cantidades.asignar(j, copiasIniciales);
            }

            this.reserva.asignar(i, cantidades);
        }
        this.refrescar();
    }

    /**
     * Obtiene el índice que le corresponde a una rareza en el arreglo de rarezas.
     *
     * @param rareza Rareza a consultar.
     * @return el índice que le corresponde a la rareza, o -1 si no se encuentra.
     */
    private int obtenerIndiceRareza(Rareza rareza) {
        Rareza[] rarezas = Rareza.values();
        int indice = -1;
        int i = 0;
        boolean encontrado = false;
        while (i < rarezas.length && !encontrado) {
            if (rarezas[i] == rareza) {
                indice = i;
                encontrado = true;
            } else {
                i++;
            }
        }
        return indice;
    }

    /**
     * Obtiene la posición de un campeón dentro de su rareza en el catálogo.
     *
     * @param campeon Campeón a buscar.
     * @return el índice del campeón dentro de su rareza, o -1 si no se encuentra.
     */
    private int obtenerIndiceCampeones(Campeon campeon) {
        Rareza rarezaCampeon = campeon.obtenerRareza();
        int indice = -1;
        int i = 0;
        boolean encontrado = false;
        while (i < catalogo.obtenerCantidad(rarezaCampeon) && !encontrado) {
            if (catalogo.obtener(rarezaCampeon, i).obtenerNombre().equals(campeon.obtenerNombre())) {
                indice = i;
                encontrado = true;
            } else {
                i++;
            }
        }
        return indice;
    }

    /**
     * Determina si queda al menos una copia disponible en la reserva para la rareza indicada.
     *
     * @param rareza Rareza a consultar.
     * @return true si hay al menos una copia disponible de algún campeón de esa rareza, false en caso contrario.
     */
    private boolean hayCopiasDisponiblesRareza(Rareza rareza) {
        int indice = obtenerIndiceRareza(rareza);
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indice);
        boolean hayCopias = false;
        int i = 0;
        while (i < cantidadDeRareza.tamanio() && !hayCopias) {
            if (cantidadDeRareza.obtener(i) > 0) {
                hayCopias = true;
            } else {
                i++;
            }
        }
        return hayCopias;
    }

    /**
     * Determina si un campeón particular cuenta con copias disponibles en la reserva.
     *
     * @param rareza        Rareza a la que pertenece el campeón.
     * @param indiceCampeon Posición del campeón dentro de esa rareza.
     *                      Debe estar entre 0 y la cantidad de campeones de esa rareza menos uno.
     * @return true si queda al menos una copia disponible de ese campeón, false en caso contrario.
     * @throws IndiceFueraDeRangoException si el índice está fuera de rango.
     */
    private boolean hayCopiasDisponiblesCampeones(Rareza rareza, int indiceCampeon) {
        int indiceRareza = obtenerIndiceRareza(rareza);
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indiceRareza);
        boolean hayCopias = false;
        if (cantidadDeRareza.obtener(indiceCampeon) > 0) {
            hayCopias = true;
        }
        return hayCopias;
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
        Rareza[] rarezas = Rareza.values();
        VectorDinamico<Rareza> candidatasRareza;
        Rareza rareza;
        int indiceAleatorioRareza;
        Rareza rarezaAleatoria;
        VectorDinamico<Campeon> candidatasCampeones;
        int indiceAleatorioCampeon;
        Campeon campeonAleatorio;

        for (int k = 0; k < this.ofertas.tamanio(); k++) {
            candidatasRareza = new VectorDinamico<Rareza>();
            
            for (int i = 0; i < rarezas.length; i++) {
                rareza = rarezas[i];
                if (hayCopiasDisponiblesRareza(rareza)) {
                    candidatasRareza.agregar(rareza);
                }
            }
            if (candidatasRareza.tamanio() == 0) {
                this.ofertas.asignar(k, null);
            } else {
                indiceAleatorioRareza = rng.entero(0, candidatasRareza.tamanio());
                rarezaAleatoria = candidatasRareza.obtener(indiceAleatorioRareza);
                candidatasCampeones = new VectorDinamico<Campeon>();
                for (int i = 0; i < catalogo.obtenerCantidad(rarezaAleatoria); i++) {
                    if (hayCopiasDisponiblesCampeones(rarezaAleatoria, i)) {
                        candidatasCampeones.agregar(catalogo.obtener(rarezaAleatoria, i));
                    }
                }
                indiceAleatorioCampeon = rng.entero(0, candidatasCampeones.tamanio());
                campeonAleatorio = candidatasCampeones.obtener(indiceAleatorioCampeon);
                this.ofertas.asignar(k, new Campeon(campeonAleatorio));
            }
        }
    }

    /**
     * Obtiene la cantidad de campeones que la tienda ofrece a la vez.
     *
     * @return la cantidad de ofertas.
     */
    public int obtenerCantidadOfertas() {
        int contadorOfertas = 0;
        for (int i = 0; i < this.ofertas.tamanio(); i++) {
            contadorOfertas++;
        }
        return contadorOfertas;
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
        if (indice < 0 || indice >= obtenerCantidadOfertas()) {
            throw new PosicionInvalidaException("La oferta esta fuera de rango.");
        }
        return this.ofertas.obtener(indice);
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
        if (indice < 0 || indice >= obtenerCantidadOfertas()) {
            throw new PosicionInvalidaException("La oferta esta fuera de rango.");
        }
        if (this.ofertas.obtener(indice) == null) {
            throw new OfertaVaciaException("La oferta esta vacia.");
        }

        Campeon campeonComprado = obtenerOferta(indice);
        Rareza rarezaCampeon = campeonComprado.obtenerRareza();
        int indiceRareza = obtenerIndiceRareza(rarezaCampeon);
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indiceRareza);
        int indiceCampeon = obtenerIndiceCampeones(campeonComprado);
        cantidadDeRareza.asignar(indiceCampeon, cantidadDeRareza.obtener(indiceCampeon) - 1);
        this.ofertas.asignar(indice, null);
        return new Campeon(campeonComprado);
    }

    /**
     * Calcula la cantidad de copias que representa un campeón según sus estrellas.
     * <p>
     * Un campeón de una estrella representa una copia, uno de dos estrellas representa
     * tres, y uno de tres estrellas representa nueve.
     *
     * @param campeon Campeón a evaluar.
     *                No puede ser nulo.
     * @return la cantidad de copias que representa el campeón.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    private int devolverCopiasEstrellas(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }
        int valor = switch (campeon.obtenerEstrellas()) {
            case 1 -> ESTRELLAS_COPIAS_BASE;
            case 2 -> ESTRELLAS_COPIAS_DOS;
            case 3 -> ESTRELLAS_COPIAS_TRES;
            default -> 0;
        };
        return valor;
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
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }
        this.catalogo.obtener(campeon.obtenerNombre());

        int indiceRareza = obtenerIndiceRareza(campeon.obtenerRareza());
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indiceRareza);
        int indiceCampeon = obtenerIndiceCampeones(campeon);
        cantidadDeRareza.asignar(indiceCampeon, cantidadDeRareza.obtener(indiceCampeon) + devolverCopiasEstrellas(campeon));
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
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre no puede ser nulo");
        }
        this.catalogo.obtener(nombre);

        Campeon campeonNombre = this.catalogo.obtener(nombre);
        int indiceRareza = obtenerIndiceRareza(campeonNombre.obtenerRareza());
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indiceRareza);
        int indiceCampeon = obtenerIndiceCampeones(campeonNombre);
        return cantidadDeRareza.obtener(indiceCampeon);
    }

    /**
     * Obtiene los nombres de todos los campeones presentes en el catálogo.
     *
     * @return un vector con los nombres de todos los campeones del catálogo.
     */
    public VectorDinamico<String> obtenerNombresCatalogo() {
        Rareza[] rarezas = Rareza.values();
        VectorDinamico<String> nombres = new VectorDinamico<String>();
        for (int i = 0; i < rarezas.length; i++) {
            Rareza rareza = rarezas[i];
            int cantidadRareza = this.catalogo.obtenerCantidad(rareza);
        
            for (int j = 0; j < cantidadRareza; j++) {
                nombres.agregar(this.catalogo.obtener(rareza, j).obtenerNombre());
            }
        }
        return nombres;
    }

    /**
     * Establece la cantidad de copias disponibles en la reserva para un campeón.
     *
     * @param nombre   Nombre del campeón.
     *                 No puede ser nulo.
     * @param cantidad Cantidad de copias a fijar.
     *                 No puede ser negativa.
     * @throws IllegalArgumentException     si el nombre es nulo o la cantidad es negativa.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo
     */
    public void establecerCopiasDisponibles(String nombre, int cantidad) {
        if (nombre == null || cantidad < 0) {
            throw new IllegalArgumentException("Nombre o cantidad invalidos.");
        }
        Campeon campeonNombre = this.catalogo.obtener(nombre);
        int indiceRareza = obtenerIndiceRareza(campeonNombre.obtenerRareza());
        VectorEstatico<Integer> cantidadDeRareza = this.reserva.obtener(indiceRareza);
        int indiceCampeon = obtenerIndiceCampeones(campeonNombre);
        cantidadDeRareza.asignar(indiceCampeon, cantidad);
    }
}