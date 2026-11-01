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
        int valor = switch (this) {
            case COMUN -> COSTO_COMUN;
            case POCO_COMUN -> COSTO_POCO_COMUN;
            case RARA -> COSTO_RARA;
            case EPICA -> COSTO_EPICA;
            case LEGENDARIA -> COSTO_LEGENDARIA;
        };
        return valor;
    }

    /**
     * Obtiene cuántas copias de cada campeón de esta rareza tiene la reserva de la
     * tienda al comenzar la partida.
     *
     * @return la cantidad de copias iniciales.
     */
    public int obtenerCopiasIniciales() {
        int valor = switch (this) {
            case COMUN -> COPIAS_COMUN;
            case POCO_COMUN -> COPIAS_POCO_COMUN;
            case RARA -> COPIAS_RARA;
            case EPICA -> COPIAS_EPICA;
            case LEGENDARIA -> COPIAS_LEGENDARIA;
        };
        return valor;
    }
}
