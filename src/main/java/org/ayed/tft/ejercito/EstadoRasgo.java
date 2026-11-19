package org.ayed.tft.ejercito;


public class EstadoRasgo {  
    private final Rasgos rasgo;
    private final int cantidad;
    
    public EstadoRasgo(Rasgos rasgo, int cantidad) {
        if (rasgo == null) {
            throw new IllegalArgumentException("El rasgo no puede ser nulo.");
        }
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad debe ser no negativa.");
        }
        this.rasgo = rasgo;
        this.cantidad = cantidad;
    }

    public Rasgos obtenerRasgo() {
        return this.rasgo;
    }

    public int obtenerCantidad() {
        return this.cantidad;
    }
    
    public boolean activo() {
        return this.cantidad >= this.rasgo.obtenerMinimo();
    }
}
