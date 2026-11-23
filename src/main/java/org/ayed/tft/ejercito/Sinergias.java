package org.ayed.tft.ejercito;

import org.ayed.tda.conjunto.Conjunto;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tda.lista.Lista;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Rasgo;
import org.ayed.tft.ejercito.EstadoRasgo;
import org.ayed.tda.colaPrioridad.ColaPrioridad;

/**
 * Administrador y evaluador de sinergias del ejército.
 * Permite calcular qué rasgos están activos o presentes en un ejército dado,
 * contabilizando solamente los campeones distintos por cada rasgo y ordenando los
 * resultados en una cola de prioridad.
 */
public class Sinergias {

    /**
     * Cuenta cuántos campeones distintos poseen el rasgo indicado. Dos
     * campeones con el mismo nombre se cuentan como uno solo.
     * 
     * @param rasgos Rasgo a consultar.
     * @param campeones Lista de campeones a evaluar.
     * @return cantidad de campeones únicos que poseen el rasgo.
     */
    private int contarDistintos(Rasgo rasgos, Lista<Campeon> campeones) {
        Conjunto<String> nombres = new Conjunto<>(Math.max(1, campeones.tamanio()));
        Iterador<Campeon> iterador = campeones.iterador();
        Campeon campeon;

        while (iterador.haySiguiente()) {
            campeon = iterador.dato();
            if (tieneRasgo(campeon, rasgos)) {
                nombres.agregar(campeon.obtenerNombre());
            }
            iterador.siguiente();
        }

        return nombres.tamanio();
    }

    /**
     * Verifica si un campeón posee un rasgo determinado por su nombre.
     * 
     * @param campeon Campeón a consultar.
     * @param nombreRasgo Nombre del rasgo buscado.
     * @return true si el campeón posee el rasgo, false en caso contrario.
     */
    private boolean tieneRasgo(Campeon campeon, Rasgo rasgos) {
        boolean encontrado = false;
        int i = 0;

        while (i < campeon.obtenerCantidadRasgos() && !encontrado) {
            if (campeon.obtenerRasgo(i) == rasgos) {
                encontrado = true;
            }
            i++;
        }

        return encontrado;
    }

    /**
     * Evalúa el estado de todos los rasgos según los campeones provistos.
     * 
     * @param campeones Lista de campeones desplegados. No puede ser nula.
     * @return lista ordenada con el estado de cada rasgo presente.
     * @throws IllegalArgumentException si la lista de campeones es nula.
     */
    public Lista<EstadoRasgo> calcular(Lista<Campeon> campeones) {
        if (campeones == null) {
            throw new IllegalArgumentException("Los campeones no pueden ser nulos.");
        }
       
        Lista<EstadoRasgo> resultado = new Lista<EstadoRasgo>();
        ColaPrioridad<EstadoRasgo> cola = new ColaPrioridad<>(new ComparadorRasgos());
        Rasgo[] todosLosRasgos = Rasgo.values();
        int contador;
        Rasgo rasgos;

        for (int i = 0; i < todosLosRasgos.length; i++) {
            rasgos = todosLosRasgos[i];
            contador = contarDistintos(rasgos, campeones);

            if (contador > 0) {
                cola.agregar(new EstadoRasgo(rasgos, contador));
            }
        }

        while (!cola.vacio()) {
            resultado.agregar(cola.eliminar());
        }
        
        return resultado;    
    }

    /**
     * Quita las bonificaciones de rasgos de todos los campeones de la lista.
     * 
     * @param campeones Lista de campeones a limpiar. No puede ser nulo.
     * @throws IllegalArgumentException si la lista de campeones es nula.
     */
    public void quitar(Lista<Campeon> campeones) {
        if (campeones == null) {
            throw new IllegalArgumentException("Los campeones no pueden ser nulos.");
        }

        Iterador<Campeon> iterador = campeones.iterador();
        while(iterador.haySiguiente()) {
            iterador.dato().quitarBonificacionesRasgos();
            iterador.siguiente();
        }
    }

    /**
     * Aplica las bonificaciones de los rasgos activos a todos los campeones.
     * 
     * @param campeones Lista de campeones. No puede ser nulo.
     * @throws IllegalArgumentException si la lista de campeones es nula.
     */
    public void aplicar(Lista<Campeon> campeones) {
        if (campeones == null) {
            throw new IllegalArgumentException("Los campeones no pueden ser nulos.");
        }

        quitar(campeones);
        Lista<EstadoRasgo> rasgosActivos = calcular(campeones);
        Iterador<EstadoRasgo> iteradorEstados = rasgosActivos.iterador();
        EstadoRasgo estado;
        Iterador<Campeon> iteradorCampeones = campeones.iterador();
        Rasgo rasgos;

        while(iteradorEstados.haySiguiente()) {
            estado = iteradorEstados.dato();
            if (estado.activo()) {
                rasgos = estado.obtenerRasgo();
                while (iteradorCampeones.haySiguiente()) {
                    iteradorCampeones.dato().agregarBonificacionRasgo(rasgos.obtenerEstadistica(), rasgos.obtenerBonificacion());
                    iteradorCampeones.siguiente();
                }
            }
            iteradorEstados.siguiente();
        }
    }
}
