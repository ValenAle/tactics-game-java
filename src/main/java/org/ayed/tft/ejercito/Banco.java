package org.ayed.tft.ejercito;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tda.vector.VectorEstatico;

/**
 * Banco de campeones del jugador.
 * <p>
 * Guarda los campeones que el jugador compró pero no desplegó en el tablero.
 * Tiene una capacidad fija: las posiciones libres pueden estar intercaladas
 * entre posiciones ocupadas.
 */
public class Banco {

    private int capacidad;
    private VectorEstatico<Campeon> campeones;
    
    /**
     * Constructor de Banco.
     *
     * @param capacidad Cantidad de posiciones del banco.
     *                  Debe ser mayor a cero.
     * @throws IllegalArgumentException si la capacidad no es mayor a cero.
     */
    public Banco(int capacidad) {
        if (capacidad <= 0){
            throw new IllegalArgumentException("La capacidad no puede ser menor a 0");
        }

        this.capacidad = capacidad;
        this.campeones = new VectorEstatico<Campeon>(capacidad);
    }

    /**
     * Coloca un campeón en la primera posición libre del banco.
     *
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @return la posición en la que quedó colocado.
     * @throws IllegalArgumentException si el campeón es nulo.
     * @throws BancoLlenoException      si no hay ninguna posición libre.
     */
    public int colocar(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }

        int contadorPosicion = 0;
        boolean colocado = false;
        while (contadorPosicion < campeones.tamanio() && !colocado) {
            if (campeones.obtener(contadorPosicion) == null) {
                campeones.asignar(contadorPosicion, campeon);
                colocado = true;
            } else {
                contadorPosicion++;
            }
        }

        if (!colocado) {
            throw new BancoLlenoException("No hay ninguna posicion libre");
        }

        return contadorPosicion;
    }

    /**
     * Obtiene el campeón que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición a consultar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtener(int indice) {
        if (indice < 0 || indice >= obtenerCapacidad()) {
            throw new PosicionInvalidaException("El indice no puede estar fuera de rango");
        }
        Campeon campeon = campeones.obtener(indice);
        return campeon;
    }

    /**
     * Quita del banco el campeón que ocupa la posición indicada, dejándola libre.
     *
     * @param indice Posición a liberar.
     *               Debe estar entre 0 y obtenerCapacidad() - 1 y estar ocupada.
     * @return el campeón que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public Campeon quitar(int indice) {
        if (indice < 0 || indice >= obtenerCapacidad()) {
            throw new PosicionInvalidaException("El indice no puede estar fuera de rango");
        }
        if (campeones.obtener(indice) == null) {
            throw new PosicionInvalidaException("La posicion tiene que estar ocupada");
        }
        Campeon campeon = campeones.obtener(indice);
        campeones.asignar(indice, null);
        return campeon;
    }

    /**
     * Obtiene la cantidad de posiciones del banco.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidad() {
        return campeones.tamanio();
    }

    /**
     * Obtiene la cantidad de campeones que hay en el banco.
     *
     * @return la cantidad de posiciones ocupadas.
     */
    public int obtenerCantidad() {
        int posicionesOcupadas = 0;
        for (int i = 0; i < obtenerCapacidad(); i++) {
            if (campeones.obtener(i) != null) {
                posicionesOcupadas++;
            }
        }
        return posicionesOcupadas;
    }
    
    /**
     * Coloca un campeón en la posición indicada del banco
     *
     * @param posicion Posición del banco donde se colocará el campeón.
     *                 Debe estar entre 0 y obtenerCapacidad() - 1.
     * @param campeon Campeón a colocar.
     *                No puede ser nulo.
     * @throws PosicionInvalidaException si la posición está fuera de rango.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public void colocarPosicion (int posicion, Campeon campeon){
        if (posicion < 0 || posicion >= obtenerCapacidad()) {
            throw new PosicionInvalidaException("El indice no puede estar fuera de rango");
        }
        if (campeon == null) {
            throw new IllegalArgumentException("El campeon no puede ser nulo");
        }
        campeones.asignar(posicion, campeon);
    }
}