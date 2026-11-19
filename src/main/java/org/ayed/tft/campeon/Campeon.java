package org.ayed.tft.campeon;

import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.rng.RNG;
import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tda.vector.VectorDinamico;

/**
 * Campeón del juego.
 * <p>
 * Lleva estadísticas base que escalan con su cantidad de estrellas, hasta tres
 * objetos equipados que las bonifican, y el estado que necesita para combatir:
 * vida actual y maná acumulado, entre otros.
 */
public class Campeon {

    private String nombre;
    private Rareza rareza;
    private Estadisticas base;
    private int estrella;
    private int mana;
    private int vidaActual;
    private VectorEstatico<Objeto> objetos;
    private VectorDinamico<String> rasgos;
    private final int[] bonificacionesRasgos = new int[Estadistica.values().length];
    private static final int MAX_OBJETOS = 3;
    private static final int MAX_ESTRELLAS = 3;
    private static final int ESTRELLA_INICIO = 1;
    private static final int MANA_INICIO = 0;
    private static final int MIN_VARIACION_DANIO = -20;
    private static final int MAX_VARIACION_DANIO = 20;
    private static final int DANIO_AUMENTO_MANA = 10;
    private static final int PORCENTAJE_DANIO = 100;

    /**
     * Constructor de Campeon.
     * <p>
     * El campeón se crea con una estrella, con la vida completa, sin maná, y
     * con todas las estadísticas base que sean necesarias.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo ni vacío.
     * @param rareza Rareza del campeón.
     *               No puede ser nula.
     * @param base   Estadísticas base, sin escalar y sin objetos.
     *               No puede ser nula.
     * @throws IllegalArgumentException si el nombre es nulo o vacío, o la rareza o
     *                                  las
     *                                  estadísticas son nulas.
     */
    public Campeon(String nombre, Rareza rareza, Estadisticas base) {
        this(nombre, rareza, base, new VectorDinamico<String>());
    }

    /**
     * Constructor de copia de Campeon.
     * <p>
     * Crea un campeón con el mismo nombre, rareza, estadísticas base y cantidad de
     * estrellas que el original, con la vida completa, sin maná y sin objetos.
     *
     * @param campeon Campeón a copiar.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si el campeón es nulo.
     */
    public Campeon(Campeon campeon) {
        if (campeon == null) {
            throw new IllegalArgumentException("Campeón no puede ser nulo.");
        }
        this.nombre = campeon.obtenerNombre();
        this.rareza = campeon.obtenerRareza();
        this.base = campeon.base;
        this.estrella = campeon.obtenerEstrellas();
        this.mana = MANA_INICIO;
        this.objetos = new VectorEstatico<Objeto>(MAX_OBJETOS);
        this.vidaActual = this.obtenerEstadistica(Estadistica.VIDA);
        this.rasgos = new VectorDinamico<String>(campeon.rasgos);
    }

    public Campeon(String nombre, Rareza rareza, Estadisticas base, VectorDinamico<String> rasgos) {
        if (nombre == null || nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni vacio.");
        }
        if (rareza == null) {
            throw new IllegalArgumentException("La rareza no puede ser nula.");
        }
        if (base == null) {
            throw new IllegalArgumentException("Las estadisticas no pueden ser nulas.");
        }
        if (rasgos == null) {
            throw new IllegalArgumentException("Los rasgos no pueden ser nulos.");
        }

        this.nombre = nombre;
        this.rareza = rareza;
        this.base = base;
        this.estrella = ESTRELLA_INICIO;
        this.mana = MANA_INICIO;
        this.vidaActual = base.obtenerValor(Estadistica.VIDA);
        this.objetos = new VectorEstatico<Objeto>(MAX_OBJETOS);
        this.rasgos = new VectorDinamico<String>(rasgos);
    }

    /**
     * Obtiene el nombre del campeón.
     *
     * @return el nombre del campeón.
     */
    public String obtenerNombre() {
        return this.nombre;
    }

    /**
     * Obtiene la rareza del campeón.
     *
     * @return la rareza del campeón.
     */
    public Rareza obtenerRareza() {
        return this.rareza;
    }

    /**
     * Obtiene la cantidad de estrellas del campeón.
     *
     * @return la cantidad de estrellas, entre una y el máximo que un campeón
     *         puede alcanzar.
     */
    public int obtenerEstrellas() {
        return this.estrella;
    }

    /**
     * Sube al campeón una estrella.
     * <p>
     * El campeón queda con la vida completa y sin maná.
     *
     * @throws IllegalStateException si el campeón ya alcanzó el máximo de
     *                               estrellas.
     */
    public void subirEstrella() {
        if (this.estrella == MAX_ESTRELLAS) {
            throw new IllegalStateException("El campeón ya alcanzó el máximo de estrellas.");
        }
        this.estrella++;
        this.mana = MANA_INICIO;
        this.vidaActual = this.obtenerEstadistica(Estadistica.VIDA);
    }

    /**
     * Obtiene el valor efectivo de una estadística.
     * <p>
     * Es el valor base escalado por la cantidad de estrellas, más la suma de las
     * bonificaciones de todos los objetos equipados.
     *
     * @param estadistica Estadística a consultar.
     *                    No puede ser nula.
     * @return el valor efectivo de esa estadística.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public int obtenerEstadistica(Estadistica estadistica) {
        if (estadistica == null) {
            throw new IllegalArgumentException("La estadistica no puede ser nula.");
        }
        int valor = base.obtenerValor(estadistica);
        if (estadistica == Estadistica.VIDA || estadistica == Estadistica.DANIO) {
            for (int i = 1; i < estrella; i++) {
                valor = valor * 2;
            }
        }
        for (int i = 0; i < objetos.tamanio(); i++) {
            if (objetos.obtener(i) != null) {
                valor += objetos.obtener(i).obtenerBonificacion(estadistica);
            }
        }

        valor += this.bonificacionesRasgos[estadistica.ordinal()];

        return valor;
    }

    /**
     * Equipa un objeto al campeón.
     *
     * @param objeto Objeto a equipar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     * @throws ObjetosLlenosException   si el campeón ya lleva la cantidad máxima de
     *                                  objetos.
     */
    public void equipar(Objeto objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo");
        }
        if (this.obtenerCantidadObjetos() == MAX_OBJETOS) {
            throw new ObjetosLlenosException("Alcanzo el limite de la cantidad de objetos");
        }
        int posicion = 0;
        while (objetos.obtener(posicion) != null){
            posicion++;
        }
        objetos.asignar(posicion, objeto);
    }

    /**
     * Quita del campeón el objeto que ocupa la posición indicada.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto que ocupaba esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto desequipar(int indice) {
        if (indice < 0 || indice >= obtenerCantidadObjetos()) {
            throw new PosicionInvalidaException("La posicion esta fuera del rango");
        }
        int cantidad = this.obtenerCantidadObjetos();
        Objeto objetoDesequipado = obtenerObjeto(indice);
        for (int i = indice; i < cantidad - 1; i++) {
            objetos.asignar(i, objetos.obtener(i + 1));
        }
        objetos.limpiar(cantidad - 1);
        return objetoDesequipado;
    }

    /**
     * Obtiene la cantidad de objetos que el campeón lleva equipados.
     *
     * @return la cantidad de objetos equipados.
     */
    public int obtenerCantidadObjetos() {
        int cantidadObjetos = 0;
        while (cantidadObjetos < objetos.tamanio() && objetos.obtener(cantidadObjetos) != null){
            cantidadObjetos++;
        }
        return cantidadObjetos;
    }


    /**
     * Obtiene el objeto que ocupa la posición indicada, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
        if (indice < 0 || indice >= obtenerCantidadObjetos()){
            throw new PosicionInvalidaException("La posicion esta fuera del rango");
        }
        return objetos.obtener(indice);
    }

    /**
     * Obtiene la cantidad de rasgos que posee el campeón.
     * 
     * @return la cantidad de rasgos.
     */
    public int obtenerCantidadRasgos() {
        return this.rasgos.tamanio();
    }

    /**
     * Obtiene el nombre del rasgo en la posición indicada.
     *
     * @param indice Posición del ragos.
     *               Debe estar entre 0 y obtenerCantidadRasgos() - 1.
     * @return el nombre del rasgo en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public String obtenerRasgo(int indice) {
        if (indice < 0 || indice >= obtenerCantidadRasgos()){
            throw new PosicionInvalidaException("La posicion esta fuera del rango");
        }
        return this.rasgos.obtener(indice);
    }

    /**
     * Suma una bonificación a una estadística.
     * 
     * @param estadistica Estadística a la que se le suma la bonificación.
     *                    No puede ser nula.
     * @param bonificacion Bonificación a sumar.
     * @throws IllegalArgumentException si la estadística es nula.
     */
    public void agregarBonificacionRasgo(Estadistica estadistica, int bonificacion) {
        if (estadistica == null) {
            throw new IllegalArgumentException("La estadística no puede ser nula.");
        }
        this.bonificacionesRasgos[estadistica.ordinal()] += bonificacion;
    }

    /**
     * Quita todas las bonificaciones que le otorga los rasgos al campeón.
     */
    public void quitarBonificacionesRasgos() {
        for (int i = 0; i < this.bonificacionesRasgos.length; i++) {
            this.bonificacionesRasgos[i] = 0;
        }
    }

    /**
     * Devuelve al campeón a su estado inicial de combate.
     * <p>
     * La vida vuelve a su valor máximo y el maná acumulado vuelve a cero. No altera
     * las estrellas del campeón ni los objetos que lleva equipados.
     */
    public void reiniciar() {
        this.vidaActual = this.obtenerEstadistica(Estadistica.VIDA);
        this.mana = MANA_INICIO;
    }

    /**
     * Obtiene la vida que le queda al campeón.
     *
     * @return la vida actual, nunca menor a cero.
     */
    public int obtenerVidaActual() {
        return vidaActual;
    }

    /**
     * Descuenta daño de la vida del campeón.
     * <p>
     * La vida nunca queda por debajo de cero.
     *
     * @param danio Daño a descontar.
     *              No puede ser negativo.
     * @throws IllegalArgumentException si el daño es negativo.
     */
    public void recibirDanio(int danio) {
        if (danio < 0) {
            throw new IllegalArgumentException("El daño no puede ser negativo");
        }
        this.vidaActual -= danio;
        if (this.vidaActual < 0) {
            this.vidaActual = 0;
        }
    }

    /**
     * Indica si el campeón sigue en combate.
     *
     * @return true si le queda vida, false si fue derrotado.
     */
    public boolean estaVivo() {
        return vidaActual > 0;
    }

    /**
     * Obtiene el maná acumulado por el campeón.
     *
     * @return el maná actual.
     */
    public int obtenerMana() {
        return mana;
    }

    /**
     * Ataca a otro campeón.
     * <p>
     * Descuenta al objetivo el daño del campeón, afectado por una variación
     * aleatoria, y suma al atacante el maná que gana por atacar.
     *
     * @param objetivo Campeón atacado.
     *                 No puede ser nulo y debe estar vivo.
     * @param rng      Fuente de aleatoriedad con la que se calcula la variación de
     *                 daño.
     *                 No puede ser nula.
     * @throws IllegalArgumentException si el objetivo o la fuente de aleatoriedad
     *                                  son nulos.
     * @throws IllegalStateException    si el campeón atacante fue derrotado.
     */
    public void atacar(Campeon objetivo, RNG rng) {
        if (objetivo == null || rng == null){
            throw new IllegalArgumentException("El objetivo o la fuente de aleatoriedad no pueden ser nulos");
        }
        if (!objetivo.estaVivo()){
            throw new IllegalStateException("El objetivo debe estar vivo para ser atacado");
        }
        if (!this.estaVivo()){
            throw new IllegalStateException("El campeón atacante debe estar vivo para atacar");
        }

        this.mana += this.obtenerEstadistica(Estadistica.MANA_POR_ATAQUE);
        int manaMaximo = this.obtenerEstadistica(Estadistica.MANA_MAXIMO);
        if (this.mana >= manaMaximo) {
            this.mana = manaMaximo;
        }

        int danio = this.obtenerEstadistica(Estadistica.DANIO);
        int variacion = rng.entero(MIN_VARIACION_DANIO, MAX_VARIACION_DANIO);
        int danioFinal = danio + (danio * variacion / PORCENTAJE_DANIO);
        objetivo.recibirDanio(danioFinal);
    }

    /**
     * Lanza la habilidad especial del campeón contra otro campeón.
     *
     * @param objetivo Campeón objetivo de la habilidad.
     * @param rng      Fuente de aleatoriedad.
     * 
     * @throws IllegalArgumentException si el objetivo o la fuente de aleatoriedad son nulos.
     * @throws IllegalStateException si el campeón atacante o el objetivo no están vivos.
     */
    public void lanzarHabilidad(Campeon objetivo, RNG rng) {
        if (objetivo == null || rng == null) {
            throw new IllegalArgumentException("El objetivo o la fuente de aleatoriedad no pueden ser nulos");
        }
        if (!this.estaVivo()){
            throw new IllegalStateException("El campeón atacante debe estar vivo para lanzar habilidad");
        }
        if (!objetivo.estaVivo()){
            throw new IllegalStateException("El objetivo debe estar vivo para lanzar habilidad");
        }
        
        int danio = this.obtenerEstadistica(Estadistica.DANIO);
        int variacion = rng.entero(MIN_VARIACION_DANIO, MAX_VARIACION_DANIO);
        int danioFinal = danio + (danio * variacion / PORCENTAJE_DANIO);
        objetivo.recibirDanio(danioFinal);
        this.mana = MANA_INICIO;
    }
    
    /**
     * Compara este campeón con otro objeto.
     * <p>
     * Dos campeones son iguales si tienen el mismo nombre y la misma cantidad de
     * estrellas.
     *
     * @param otro Objeto a comparar.
     * @return true si representan el mismo campeón, false en caso contrario.
     */
    @Override
    public boolean equals(Object otro) {
        boolean resultado;
        Campeon otroCampeon;
        if (this == otro) {
            resultado = true;
        } else if (otro == null || !(otro instanceof Campeon)) {
            resultado = false;
        } else {
            otroCampeon = (Campeon) otro;
            resultado = this.estrella == otroCampeon.estrella && this.nombre.equals(otroCampeon.nombre);
        }
        return resultado; 
    }

    /**
     * Calcula el código de hash del campeón.
     * <p>
     * Dos campeones iguales deben devolver el mismo código de hash.
     *
     * @return el código de hash.
     */
    @Override
    public int hashCode() {
        int hash = nombre.hashCode();
        return 31 * hash + this.estrella;
    }
}