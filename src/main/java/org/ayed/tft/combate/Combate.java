package org.ayed.tft.combate;

import org.ayed.tda.colaPrioridad.ColaPrioridad;
import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tablero.Posicion;
import org.ayed.tda.grafo.Grafo;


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
    private Lista<String> eventos;
    private ColaPrioridad<EquiposCombate> colaPrioridad;
    private Campeon[][] posicionesIniciales;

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
        this.eventos = new Lista<String>();
        this.colaPrioridad = new ColaPrioridad<EquiposCombate>(new ComparadorPrioridades());

        int mitad = tablero.obtenerFilas() / 2;

        Campeon campeon;
        int cicloInicial;
        Equipo equipoCorrespondiente;

        this.posicionesIniciales = new Campeon[tablero.obtenerFilas()][tablero.obtenerColumnas()];

        for (int i = 0; i < tablero.obtenerFilas(); i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                campeon = tablero.obtener(i, j);
                this.posicionesIniciales[i][j] = campeon;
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
            this.eventos = new Lista<String>();
            boolean hayCiclos = true;
            EquiposCombate proximoCiclo;

            while (!this.colaPrioridad.vacio() && hayCiclos && obtenerResultado() == Resultado.EN_CURSO){
                proximoCiclo = this.colaPrioridad.siguiente();

                if (proximoCiclo.obtenerCiclo() == this.ciclosActuales){
                    this.colaPrioridad.eliminar();
                    ejecutarTurno(proximoCiclo);
                } else {
                    hayCiclos = false;
                }
            }
        }

        if (obtenerResultado() != Resultado.EN_CURSO) {
            restaurarPosicionesIniciales();
        }
    }

    /**
     * Restaura a todos los campeones a sus posiciones originales en el tablero.
     * Si se finalizo el combate.
     */
    private void restaurarPosicionesIniciales() {
        Campeon inicial;
        for (int i = 0; i < this.tablero.obtenerFilas(); i++) {
            for (int j = 0; j < this.tablero.obtenerColumnas(); j++) {
                if (this.tablero.obtener(i, j) != null) {
                    this.tablero.quitar(i, j);
                }
            }
        }

        for (int i = 0; i < this.tablero.obtenerFilas(); i++) {
            for (int j = 0; j < this.tablero.obtenerColumnas(); j++) {
                inicial = this.posicionesIniciales[i][j];
                if (inicial != null) {
                    this.tablero.colocar(i, j, inicial);
                }
            }
        }
    }

    /**
     * Ejecuta la accion de un campeon vivo.
     * Si el campeon no esta vivo, no hace nada.
     *
     * @param turno Turno a ejecutar, con el campeón, su bando y su ciclo.
     */
    private void ejecutarTurno(EquiposCombate turno) {
        Campeon campeonActual = turno.obtenerCampeon();
        int proximoCiclo;
        Campeon objetivo;
        Posicion posicionActual;
        Posicion posicionObjetivo;
        int distancia;
        int rango;

        if (campeonActual.estaVivo()) {
            posicionActual = buscarPosicion(campeonActual);

            objetivo = turno.obtenerObjetivo();
            if (objetivo == null || !objetivo.estaVivo()) {
                objetivo = elegirObjetivo(posicionActual, turno.obtenerEquipo());
            }
            
            posicionObjetivo = buscarPosicion(objetivo);
            distancia = calcularDistancia(posicionActual, posicionObjetivo);
            rango = campeonActual.obtenerEstadistica(Estadistica.RANGO);
            
            if (distancia <= rango) {
                campeonActual.atacar(objetivo, this.rng);
                registrarAtaque(turno.obtenerEquipo(), campeonActual, "ataca a" ,objetivo);

                if (campeonActual.obtenerMana() >= campeonActual.obtenerEstadistica(Estadistica.MANA_MAXIMO) && obtenerResultado() == Resultado.EN_CURSO) {
                    campeonActual.lanzarHabilidad(objetivo, this.rng);
                    registrarAtaque(turno.obtenerEquipo(), campeonActual, "lanza habilidad a" ,objetivo);
                }
            } else {
                moverHacia(turno.obtenerEquipo(), campeonActual, posicionActual, posicionObjetivo);
            }
            
            proximoCiclo = this.ciclosActuales + campeonActual.obtenerEstadistica(Estadistica.CADENCIA);
            this.colaPrioridad.agregar(new EquiposCombate(campeonActual, turno.obtenerEquipo(), proximoCiclo, objetivo));
        }
    }

    /**
     * Mueve a el campeón hacia la posición de destino, siguiendo el camino más corto
     * encontrado en el tablero. Si no existe un camino disponible se queda en el lugar.
     * 
     * @param origen Posición actual del campeón que se desplaza.
     * @param destino Posición de la celda a la que se quiere llegar.
     * @param origen Posición actual del campeón.
     * @param destino Posición de la celda a la que se quiere llegar.
     */
    private void moverHacia(Equipo equipo, Campeon campeon, Posicion origen, Posicion destino) {
        Grafo<Posicion> grafo = this.tablero.construirGrafo(origen, destino);
        Lista<Posicion> camino = grafo.camino(origen, destino);
        Posicion siguiente;

        if (camino.tamanio() >= 2) {
            siguiente = camino.dato(1);
            this.tablero.mover(origen.obtenerFila(), origen.obtenerColumna(), siguiente.obtenerFila(), siguiente.obtenerColumna());
            this.eventos.agregar("[" + equipo + "] " + campeon.obtenerNombre() + " se mueve a (" + siguiente.obtenerFila() + ", " + siguiente.obtenerColumna() + ")");
        }
    }

    /**
     * Elige al enemigo vivo más cercano a la posición dada.
     * 
     * @param posicionActual Posición actual del campeón que busca un objetivo.
     * @param equipoAtacante Equipo que ataca.
     * @return un campeon vivo del equipo oponente.
     */
    private Campeon elegirObjetivo(Posicion posicionActual, Equipo equipoAtacante){
        Lista<Campeon> campeonesOponentes;
        Campeon mejorObjetivo;
        int mejorDistancia;
        Campeon oponente;
        Posicion posOponente;
        int distancia;

        if (equipoAtacante == Equipo.ALIADO){
            campeonesOponentes = this.enemigos;
        } else {
            campeonesOponentes = this.aliados;
        }

        mejorObjetivo = null;
        mejorDistancia = Integer.MAX_VALUE;

        for (int i = 0; i < campeonesOponentes.tamanio(); i++){
            oponente = campeonesOponentes.dato(i);
            if (oponente.estaVivo()){
                posOponente = buscarPosicion(oponente);
                if (posOponente != null) {
                    distancia = calcularDistancia(posicionActual, posOponente);
                    if (distancia < mejorDistancia) {
                        mejorDistancia = distancia;
                        mejorObjetivo = oponente;
                    }
                }
            }
        }

        return mejorObjetivo;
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

    /**
     * Registra un ataque en la lista de eventos.
     *
     * @param equipo Equipo que ataca.
     * @param atacante Campeon que ataca.
     * @param accion Accion realizada.
     * @param objetivo Campeon objetivo.
     */
    private void registrarAtaque(Equipo equipo, Campeon atacante, String accion, Campeon objetivo){
        this.eventos.agregar("[" + equipo + "] " + atacante.obtenerNombre() + " " + accion + " " + objetivo.obtenerNombre() + " (vida restante: " + objetivo.obtenerVidaActual() + ")");
        if (!objetivo.estaVivo()) {
            this.eventos.agregar(objetivo.obtenerNombre() + " fue derrotado");
        }
    }

    /**
     * Obtiene la lista de eventos ocurridos en el combate.
     *
     * @return Lista de eventos.
     */
    public Lista<String> obtenerEventos(){
        return new Lista<String>(this.eventos);
    }

    /**
     * Obtiene el tablero donde se desarrolla el combate.
     *
     * @return el tablero del combate.
     */
    public Tablero obtenerTablero() {
        return this.tablero;
    }

    /**
     * Obtiene la cantidad de ciclos transcurridos en el combate.
     * 
     * @return la cantidad de ciclos actuales.
     */
    public int obtenerCiclosActuales() {
        return this.ciclosActuales;
    }

    /**
     * Busca la posición de un campeon en el tablero.
     * 
     * @param campeon Campeon a buscar.
     * @return la posicion del campeon, o null si no se encuentra.
     */
    private Posicion buscarPosicion(Campeon campeon) {
        Posicion resultado = null;
        for (int i = 0; i < tablero.obtenerFilas() && resultado == null; i++) {
            for (int j = 0; j < tablero.obtenerColumnas() && resultado == null; j++) {
                if (tablero.obtener(i, j) == campeon) {
                    resultado = new Posicion(i, j);
                }
            }
        }

        return resultado;
    }

    /**
     * Calcula la distancia en celdas (Manhattan) entre dos posiciones.
     * 
     * @param origen Posicion inicial.
     * @param destino Posicion final.
     * @return la distancia total entre ambas posiciones.
     */
    private int calcularDistancia(Posicion origen, Posicion destino) {
        int filas = Math.abs(origen.obtenerFila() - destino.obtenerFila());
        int columnas = Math.abs(origen.obtenerColumna() - destino.obtenerColumna());
        return filas + columnas;
    }

    /**
     * Obtiene una copia de la lista de campeones aliados que participan en el combate.
     *
     * @return una lista con los campeones aliados.
     */
    public Lista<Campeon> obtenerAliados() {
        return new Lista<>(this.aliados);
    }

    /**
     * Obtiene una copia de la lista de campeones enemigos que participan en el combate.
     *
     * @return una lista con los campeones enemigos.
     */
    public Lista<Campeon> obtenerEnemigos() {
        return new Lista<>(this.enemigos);
    }

    /**
     * Obtiene la posición actual de un campeón en el tablero durante el combate.
     *
     * @param campeon Campeón cuya posición se desea consultar.
     * @return la posición actual del campeón en el tablero, o {@code null} si no se encuentra.
     */
    public Posicion obtenerPosicion(Campeon campeon) {
        return buscarPosicion(campeon);
    }
}
