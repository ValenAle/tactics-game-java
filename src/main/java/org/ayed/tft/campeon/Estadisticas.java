package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;

/**
 * Conjunto de estadísticas base de un campeón.
 * <p>
 * Representa los valores del campeón sin objetos equipados y sin escalado por
 * estrellas.
 */
public class Estadisticas {

    private int vida;
    private int danio;
    private int rango;
    private int cadencia;
    private int manaMaximo;
    private int manaPorAtaque;

    /**
     * Constructor de Estadisticas.
     *
     * @param vida          Puntos de vida máximos. Debe ser mayor a cero.
     * @param danio         Daño por ataque. Debe ser mayor a cero.
     * @param rango         Alcance en celdas. Debe ser mayor a cero.
     * @param cadencia      Ciclos entre acciones. Debe ser mayor a cero.
     * @param manaMaximo    Maná necesario para lanzar la habilidad. No puede ser negativo.
     * @param manaPorAtaque Maná ganado por ataque. No puede ser negativo.
     * @throws IllegalArgumentException si algún valor no cumple su precondición.
     */
    public Estadisticas(int vida, int danio, int rango, int cadencia,
                        int manaMaximo, int manaPorAtaque) {
        if (vida <= 0) {
            throw new IllegalArgumentException("La vida debe ser mayor a 0.");
        }
        if (danio <= 0) {
            throw new IllegalArgumentException("El daño debe ser mayor a 0.");
        }
        if (rango <= 0) {
            throw new IllegalArgumentException("El rango debe ser mayor a 0.");
        }
        if (cadencia <= 0) {
            throw new IllegalArgumentException("La cadencia debe ser mayor a 0.");
        }
        if (manaMaximo < 0) {
            throw new IllegalArgumentException("El mana maximo no puede ser negativo.");
        }
        if (manaPorAtaque < 0) {
            throw new IllegalArgumentException("El mana por ataque no puede ser negativo.");
        }
        this.vida = vida;
        this.danio = danio;
        this.rango = rango;
        this.cadencia = cadencia;
        this.manaMaximo = manaMaximo;
        this.manaPorAtaque = manaPorAtaque;
    }

    /**
     * Obtiene el valor base de una estadística.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor base de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerValor(Estadistica estadistica) {
        if (estadistica == null){
            throw new IllegalArgumentException("La estadistica no puede ser nula.");
        }
        int valor;
        switch (estadistica){
            case VIDA:
                valor = vida;
                break;
            case DANIO:
                valor = danio;
                break;
            case RANGO:
                valor = rango;
                break;
            case CADENCIA:
                valor = cadencia;
                break;
            case MANA_MAXIMO:
                valor = manaMaximo;
                break;
            case MANA_POR_ATAQUE:
                valor = manaPorAtaque;
                break;
            default:
                valor = 0;
        }
        return valor;
    }
}
