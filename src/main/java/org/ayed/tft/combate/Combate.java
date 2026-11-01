package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;

/**
 * Combate entre los campeones desplegados sobre un tablero.
 * <p>
 * Al comenzar, los campeones de la mitad superior del tablero forman el bando
 * enemigo y los de la mitad inferior el bando aliado. Cada campeón conserva su
 * bando durante todo el combate, aunque se desplace a la otra mitad.
 * <p>
 * El combate avanza en ciclos discretos. Un campeón vuelve a actuar recién
 * cuando pasaron tantos ciclos como indica su cadencia, de modo que ningún
 * campeón puede quedar postergado indefinidamente.
 */
public class Combate {
    private Tablero tablero;
    private RNG rng;
    private int ciclosMaximos;
    private int ciclosActuales;

    private Lista<Campeon> aliados;
    private Lista<Campeon> enemigos;
    private ColaPrioridad<EquiposCombate> colaPrioridad;

    /**
     * Constructor de Combate.
     * <p>
     * Todos los campeones del tablero quedan con la vida completa y sin maná, de
     * modo que el desgaste de un combate anterior no se arrastra al siguiente.
     *
     * @param tablero       Tablero con los campeones ya desplegados.
     *                      No puede ser nulo.
     * @param rng           Fuente de aleatoriedad del combate.
     *                      No puede ser nula.
     * @param ciclosMaximos Cantidad de ciclos tras los cuales el combate empata.
     *                      Debe ser mayor a cero.
     * @throws IllegalArgumentException si el tablero o la fuente de aleatoriedad son
     *                                  nulos, o los ciclos no son mayores a cero.
     */
    public Combate(Tablero tablero, RNG rng, int ciclosMaximos) {
        if (tablero == null || rng == null || ciclosMaximos <= 0) {
            throw new IllegalArgumentException("Tablero y RNG no pueden ser nulos, y ciclosMaximos debe ser mayor a 0");
        }
        this.tablero = tablero;
        this.rng = rng;
        this.ciclosMaximos = ciclosMaximos;
        this.ciclosActuales = 0;

        this.aliados = new Lista<Campeon>();
        this.enemigos = new Lista<Campeon>();

        this.colaPrioridad = new ColaPrioridad<EquiposCombate>(new ComparadorPrioridades());

        int mitad = tablero.obtenerFilas() / 2;

        Campeon campeon;
        int cicloInicial;
        Equipo equipoCorrespondiente;

        for (int i = 0; i < tablero.obtenerFilas(); i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                campeon = tablero.obtener(i, j);
                if (campeon != null) {
                    campeon.reiniciar();
                    if (i < mitad) {
                        this.enemigos.agregar(campeon);
                    } else {
                        this.aliados.agregar(campeon);
                    }
                    cicloInicial = campeon.obtenerEstadistica(Estadistica.CADENCIA);
                    if (i < mitad){
                        equipoCorrespondiente = Equipo.ENEMIGO;
                    } else {
                        equipoCorrespondiente = Equipo.ALIADO;
                    }
                    this.colaPrioridad.agregar(new EquiposCombate(campeon, equipoCorrespondiente, cicloInicial));
                }
            }
        }
    }

    /**
     * Avanza el combate un ciclo.
     * <p>
     * Resuelve las acciones de todos los campeones que deban actuar en ese
     * instante. No tiene efecto si el combate ya terminó.
     */
    public void avanzar() {
        if (obtenerResultado() == Resultado.EN_CURSO){
            this.ciclosActuales++;

            boolean hayCiclos = true;
            EquiposCombate proximoCiclo;
            Campeon campeonActual;
            Campeon objetivo;

            while (!this.colaPrioridad.vacio() && hayCiclos && obtenerResultado() == Resultado.EN_CURSO){
                proximoCiclo = this.colaPrioridad.siguiente();

                if (proximoCiclo.obtenerCiclo() == this.ciclosActuales){
                    this.colaPrioridad.eliminar();
                    campeonActual = proximoCiclo.obtenerCampeon();
                    if (proximoCiclo.obtenerEquipo() == Equipo.ALIADO){
                        objetivo = elegirObjetivo(Equipo.ALIADO);
                    } else {
                        objetivo = elegirObjetivo(Equipo.ENEMIGO);
                    }
                    campeonActual.atacar(objetivo, this.rng);
                    if (campeonActual.estaVivo()){
                        this.colaPrioridad.agregar(new EquiposCombate(campeonActual, proximoCiclo.obtenerEquipo(), this.ciclosActuales + campeonActual.obtenerEstadistica(Estadistica.CADENCIA)));
                    }
                } else {
                    hayCiclos = false;
                }
            }
        }
    }

    /**
     * Elige al azar un objetivo vivo del equipo oponente.
     * 
     * @param equipoAtacante Equipo que ataca.
     * @return un campeon vivo del equipo oponente.
     */
    private Campeon elegirObjetivo(Equipo equipoAtacante){
        Lista<Campeon> campeonesOponentes;

        if (equipoAtacante == Equipo.ALIADO){
            campeonesOponentes = this.enemigos;
        } else {
            campeonesOponentes = this.aliados;
        }

        int contarOponentesVivos = 0;
        for (int i = 0; i < campeonesOponentes.tamanio(); i++){
            Campeon oponente = campeonesOponentes.dato(i);
            if (oponente.estaVivo()){
                contarOponentesVivos++;
            } 
        }

        int indiceAleatorio = this.rng.entero(0, contarOponentesVivos);
        int indiceActual = 0;
        int contador = 0;
        boolean encontrado = false;
        while (indiceActual < campeonesOponentes.tamanio() && !encontrado){
            Campeon oponente = campeonesOponentes.dato(indiceActual);
            if (oponente.estaVivo()){
                if (contador == indiceAleatorio){
                    encontrado = true;
                } else {
                    contador++;
                    indiceActual++;
                }
            } else {
                indiceActual++;
            }
        }
        return campeonesOponentes.dato(indiceActual);
    }

    /**
     * Verifica si hay al menos un campeon vivo en una lista de campeones.
     * 
     * @param campeones Lista de campeones a verificar.
     * @return true si hay al menos un campeon vivo, false en caso contrario.
     */
    private boolean hayCampeonesVivos(Lista<Campeon> campeones){
        boolean hayVivos = false;
        int indice = 0;
        while (indice < campeones.tamanio() && !hayVivos){
            if (campeones.dato(indice).estaVivo()){
                hayVivos = true;
            }
            indice++;
        }
        return hayVivos;
    }

    /**
     * Obtiene el estado en el que se encuentra el combate.
     *
     * @return EN_CURSO mientras queden campeones vivos en ambos bandos y no se
     *         hayan agotado los ciclos; GANAN_ALIADOS o GANAN_ENEMIGOS cuando un
     *         bando se quedó sin campeones vivos; EMPATE si se agotaron los ciclos.
     */
    public Resultado obtenerResultado() {
        Resultado resultado = Resultado.EN_CURSO;
        if (!hayCampeonesVivos(this.aliados)){
            resultado = Resultado.GANAN_ENEMIGOS;
        } else if (!hayCampeonesVivos(this.enemigos)) {
            resultado = Resultado.GANAN_ALIADOS;
        } else if (this.ciclosActuales >= this.ciclosMaximos) {
            resultado = Resultado.EMPATE;
        }
        return resultado;
    }
}
