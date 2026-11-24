package org.ayed.tft.ejercito;

import org.ayed.tft.campeon.Rasgo;

public class EstadoRasgo {  
    private final Rasgo rasgos;
    private final int cantidad;
    
    public EstadoRasgo(Rasgo rasgos, int cantidad) {
        if (rasgos == null) {
            throw new IllegalArgumentException("El rasgo no puede ser nulo.");
        }
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad debe ser no negativa.");
        }
        this.rasgos = rasgos;
        this.cantidad = cantidad;
    }

    public Rasgo obtenerRasgo() {
        return this.rasgos;
    }

    public int obtenerCantidad() {
        return this.cantidad;
    }
    
    public boolean activo() {
        return this.cantidad >= this.rasgos.obtenerMinimo();
    }
}
