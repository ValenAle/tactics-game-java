package org.ayed.tft.campeon;

/**
 * Rareza de un campeón.
 * <p>
 * Determina cuánto cuesta comprarlo en la tienda, cuánto se recupera al venderlo,
 * y cuántas copias suyas existen en la reserva de la tienda: cuanto más rara,
 * menos copias hay.
 */
public enum Rareza {
    
    COMUN,
    POCO_COMUN,
    RARA,
    EPICA,
    LEGENDARIA;
    
    private static final int COSTO_COMUN = 1;
    private static final int COSTO_POCO_COMUN = 2;
    private static final int COSTO_RARA = 3;
    private static final int COSTO_EPICA = 4;
    private static final int COSTO_LEGENDARIA = 5;

    private static final int COPIAS_COMUN = 36;
    private static final int COPIAS_POCO_COMUN = 28;
    private static final int COPIAS_RARA = 22;
    private static final int COPIAS_EPICA = 13;
    private static final int COPIAS_LEGENDARIA = 9;

    /**
     * Obtiene el costo en oro de un campeón de esta rareza.
     *
     * @return el costo en oro.
     */
    public int obtenerCosto() {
        int valor;
        switch (this) {
            case COMUN:
                valor = COSTO_COMUN;
                break;
            case POCO_COMUN:
                valor = COSTO_POCO_COMUN;
                break;
            case RARA:
                valor = COSTO_RARA;
                break;
            case EPICA:
                valor = COSTO_EPICA;
                break;
            case LEGENDARIA:
                valor = COSTO_LEGENDARIA;
                break;
            default:
                valor = 0;
        }
        return valor;
    }

    /**
     * Obtiene cuántas copias de cada campeón de esta rareza tiene la reserva de la
     * tienda al comenzar la partida.
     *
     * @return la cantidad de copias iniciales.
     */
    public int obtenerCopiasIniciales() {
        int valor;
        switch (this) {
            case COMUN:
                valor = COPIAS_COMUN;
                break;
            case POCO_COMUN:
                valor = COPIAS_POCO_COMUN;
                break;
            case RARA:
                valor = COPIAS_RARA;
                break;
            case EPICA:
                valor = COPIAS_EPICA;
                break;
            case LEGENDARIA:
                valor = COPIAS_LEGENDARIA;
                break;
            default:
                valor = 0;
        }
        return valor;
    }
}
