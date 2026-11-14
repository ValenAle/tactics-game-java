package org.ayed.tft.ejercito;

import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.tienda.Tienda;
import org.ayed.tda.vector.VectorEstatico;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Componente;

/**
 * Ejército del jugador.
 * <p>
 * Coordina la tienda, el banco, el tablero, el inventario de objetos y el oro.
 * Es el único punto por el que pasan las operaciones de la fase de preparación:
 * comprar, vender, refrescar la tienda, desplegar y replegar campeones, y
 * equipar objetos.
 * <p>
 * El jugador solamente puede desplegar en su mitad del tablero, y a lo sumo
 * tantos campeones como indique su nivel.
 */
public class Ejercito {
    private Tienda tienda;
    private Banco banco;
    private Tablero tablero;
    private int oro;
    private int nivel;
    private VectorEstatico<Objeto> inventario;
    private static final int CANTIDAD_OBJETOS_MAX = 5;
    private static final int CANTIDAD_COPIAS_NECESARIAS = 3;
    private static final int ORO_INICIO = 0;
    private static final int NIVEL_INICIO = 1;
    private static final int COSTO_REFRESCO = 2;
    

    /**
     * Constructor de Ejercito.
     * <p>
     * El ejército arranca en nivel uno, sin oro y sin objetos.
     *
     * @param tienda  Tienda en la que compra el jugador.
     *                No puede ser nula.
     * @param banco   Banco de campeones del jugador.
     *                No puede ser nulo.
     * @param tablero Tablero sobre el que despliega el jugador.
     *                No puede ser nulo.
     * @throws IllegalArgumentException si algún parámetro es nulo.
     */
    public Ejercito(Tienda tienda, Banco banco, Tablero tablero) {
        if (tienda == null || banco == null || tablero == null) {
            throw new IllegalArgumentException("Los parametros no pueden ser nulos");
        }
        this.tienda = tienda;
        this.banco = banco;
        this.tablero = tablero;
        this.oro = ORO_INICIO;
        this.nivel = NIVEL_INICIO;
        this.inventario = new VectorEstatico<Objeto>(CANTIDAD_OBJETOS_MAX);
    }

    /**
     * Obtiene el oro del jugador.
     *
     * @return la cantidad de oro disponible.
     */
    public int obtenerOro() {
        return this.oro;
    }

    /**
     * Suma oro al jugador.
     *
     * @param cantidad Oro a sumar.
     *                 No puede ser negativa.
     * @throws IllegalArgumentException si la cantidad es negativa.
     */
    public void agregarOro(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        this.oro += cantidad;
    }

    /**
     * Obtiene el nivel del jugador.
     *
     * @return el nivel actual, que es también el máximo de campeones desplegables.
     */
    public int obtenerNivel() {
        return this.nivel;
    }

    /**
     * Sube al jugador un nivel, permitiéndole desplegar un campeón más.
     */
    public void subirNivel() {
        this.nivel++;
    }

    /**
     * Cuenta la cantidad de copias idénticas a un campeón que posee el jugador,
     * considerando tanto las ubicadas en el banco como en el tablero.
     * <p>
     * Dos copias se consideran idénticas si coinciden en nombre y cantidad de estrellas.
     *
     * @param campeon Campeón de referencia a buscar.
     *                No puede ser nulo.
     * @return la cantidad total de copias iguales encontradas.
     */
    private int contarCopiasIguales(Campeon campeon) {
        int contador = 0;
        Campeon campeonEnBanco;
        Campeon campeonEnTablero;
        for (int i = 0; i < this.banco.obtenerCapacidad(); i++) {
            campeonEnBanco = this.banco.obtener(i);
            if (campeonEnBanco != null) {
                if (campeonEnBanco.obtenerNombre().equals(campeon.obtenerNombre()) && campeonEnBanco.obtenerEstrellas() == campeon.obtenerEstrellas()) {
                    contador++;
                }
            }
        }
        
        for (int fila = 0; fila < this.tablero.obtenerFilas(); fila++) {
            for (int col = 0; col < this.tablero.obtenerColumnas(); col++) {
                campeonEnTablero = this.tablero.obtener(fila, col);
                if (campeonEnTablero != null && campeonEnTablero.obtenerNombre().equals(campeon.obtenerNombre()) && campeonEnTablero.obtenerEstrellas() == campeon.obtenerEstrellas()) {
                    contador++;
                }
            }
        }
        return contador;
    }

    /**
     * Compra el campeón que la tienda ofrece en la oferta indicada y lo coloca en el banco.
     * <p>
     * Al incorporarse el campeón, tres copias de un mismo campeón con la misma
     * cantidad de estrellas, estén donde estén, se combinan en una sola con una
     * estrella más, y esa combinación puede volver a disparar otra (hasta el máximo).
     * Los objetos que llevaran las copias combinadas vuelven al inventario del jugador.
     * <p>
     * La operación es atómica: si el jugador no tiene oro suficiente o no hay lugar
     * en el banco, no se descuenta oro, no se consume la copia de la reserva y la
     * oferta de la tienda queda intacta.
     *
     * @param oferta Oferta de la tienda a comprar.
     *               Debe estar entre cero y la cantidad de ofertas de la tienda
     *               menos uno, y no estar vacía.
     * @throws PosicionInvalidaException si la oferta está fuera de rango.
     * @throws OfertaVaciaException      si la oferta está vacía.
     * @throws OroInsuficienteException  si el jugador no tiene oro para pagarlo.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void comprar(int oferta) {
        if (oferta < 0 || oferta >= this.tienda.obtenerCantidadOfertas()) {
            throw new PosicionInvalidaException("La oferta esta fuera de rango");
        }
        if (this.tienda.obtenerOferta(oferta) == null) {
            throw new OfertaVaciaException("La oferta esta vacia");
        }
        
        Campeon ofrecido = this.tienda.obtenerOferta(oferta);
        int costo = ofrecido.obtenerRareza().obtenerCosto();
        if (costo > obtenerOro()) {
            throw new OroInsuficienteException("No hay oro suficiente");
        }
        
        if (this.banco.obtenerCantidad() == obtenerCapacidadDelBanco()) {
            throw new BancoLlenoException("El banco esta lleno");
        }

        this.oro -= costo;
        Campeon campeonComprado = this.tienda.comprar(oferta);
        this.banco.colocar(campeonComprado);

        Campeon campeonBuscado = campeonComprado;
        VectorEstatico<Campeon> iguales;
        int encontrados;
        Campeon campeonEnBanco;
        Campeon campeonEnTablero;
        Objeto objetoVendido;
        Campeon nuevo;

        while (contarCopiasIguales(campeonBuscado) >= CANTIDAD_COPIAS_NECESARIAS) {
            iguales = new VectorEstatico<Campeon>(CANTIDAD_COPIAS_NECESARIAS);
            encontrados = 0;

            for (int i = 0; i < this.banco.obtenerCapacidad(); i++) {
                campeonEnBanco = this.banco.obtener(i);
                if (campeonEnBanco != null) {
                    if (campeonEnBanco.obtenerNombre().equals(campeonBuscado.obtenerNombre()) && campeonEnBanco.obtenerEstrellas() == campeonBuscado.obtenerEstrellas() && encontrados < CANTIDAD_COPIAS_NECESARIAS) {
                        iguales.asignar(encontrados, campeonEnBanco);
                        encontrados++;
                        this.banco.quitar(i);
                    }
                }
            }

            for (int fila = 0; fila < this.tablero.obtenerFilas(); fila++) {
                for (int col = 0; col < this.tablero.obtenerColumnas(); col++) {
                    campeonEnTablero = this.tablero.obtener(fila, col);
                    if (campeonEnTablero != null && campeonEnTablero.obtenerNombre().equals(campeonBuscado.obtenerNombre()) && campeonEnTablero.obtenerEstrellas() == campeonBuscado.obtenerEstrellas() && encontrados < CANTIDAD_COPIAS_NECESARIAS) {
                        iguales.asignar(encontrados, campeonEnTablero);
                        encontrados++;
                        this.tablero.quitar(fila, col);
                    }
                }
            }

            for (int i = 0; i < iguales.tamanio(); i++) {
                while (iguales.obtener(i).obtenerCantidadObjetos() > 0) {
                    objetoVendido = iguales.obtener(i).desequipar(0);
                    if (objetoVendido != null) {
                        this.agregarObjeto(objetoVendido);
                    }
                }
            }

            nuevo = new Campeon(iguales.obtener(0));
            nuevo.subirEstrella();
            this.banco.colocar(nuevo);
            campeonBuscado = nuevo;
        }
    }

    /**
     * Vende el campeón que está en la posición indicada del banco.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y la capacidad del banco menos uno, y estar ocupada.
     * @throws PosicionInvalidaException si el índice está fuera de rango o la posición está libre.
     */
    public void venderDelBanco(int indice) {
        if (indice < 0 || indice >= this.banco.obtenerCapacidad() || this.banco.obtener(indice) == null) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango o esta vacia");
        }

        Campeon vendido = this.banco.quitar(indice);
        Objeto objetoVendido;

        while (vendido.obtenerCantidadObjetos() > 0) {
            objetoVendido = vendido.desequipar(0);
            if (objetoVendido != null) {
                this.agregarObjeto(objetoVendido);
            }
        }
        this.tienda.devolver(vendido);
        this.oro += vendido.obtenerRareza().obtenerCosto() * vendido.obtenerEstrellas();
    }

    /**
     * Vende el campeón que está en la celda indicada del tablero.
     * <p>
     * Devuelve al jugador el oro que corresponde a la rareza y las estrellas del
     * campeón, devuelve sus copias a la reserva de la tienda, y sus objetos
     * equipados al inventario del jugador.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     */
    public void venderDelTablero(int fila, int columna) {
        if (fila < 0 || fila >= this.tablero.obtenerFilas() || columna < 0 || columna >= this.tablero.obtenerColumnas() || this.tablero.obtener(fila, columna) == null) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango o esta vacia");
        }

        if (fila < this.tablero.obtenerFilas() / 2) {
            throw new ZonaNoPermitidaException("La posicion no pertenece a la mitad del jugador");
        }

        Campeon vendido = this.tablero.quitar(fila, columna);
        Objeto objetoVendido;
        while (vendido.obtenerCantidadObjetos() > 0) {
            objetoVendido = vendido.desequipar(0);
            if (objetoVendido != null) {
                this.agregarObjeto(objetoVendido);
            }
        }
        this.tienda.devolver(vendido);
        this.oro += vendido.obtenerRareza().obtenerCosto() * vendido.obtenerEstrellas();
    }

    /**
     * Refresca la tienda a cambio de oro.
     *
     * @throws OroInsuficienteException si el jugador no tiene oro suficiente para
     *                                  refrescarla.
     */
    public void refrescarTienda() {
        if (this.oro < COSTO_REFRESCO) {
            throw new OroInsuficienteException("No hay oro suficiente");
        }
        this.oro -= COSTO_REFRESCO;
        this.tienda.refrescar();
    }

    /**
     * Mueve un campeón del banco a una celda del tablero.
     *
     * @param indiceBanco Posición del banco.
     *                    Debe estar dentro del banco y estar ocupada.
     * @param fila        Fila de destino. Debe estar dentro de la mitad del jugador.
     * @param columna     Columna de destino. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException   si la posición del banco o la celda no son válidas.
     * @throws ZonaNoPermitidaException    si la celda no pertenece a la mitad del jugador.
     * @throws EspacioOcupadoException     si la celda ya aloja un campeón.
     * @throws LimiteDeUnidadesException   si el jugador ya tiene desplegados tantos
     *                                     campeones como su nivel.
     */
    public void desplegar(int indiceBanco, int fila, int columna) {
        if (indiceBanco < 0 || indiceBanco >= this.banco.obtenerCapacidad() || this.banco.obtener(indiceBanco) == null) {
            throw new PosicionInvalidaException("La posicion del banco esta fuera de rango o esta vacia");
        }
        if (fila < 0 || fila >= this.tablero.obtenerFilas() || columna < 0 || columna >= this.tablero.obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion del tablero esta fuera de rango");
        }
        if (fila < this.tablero.obtenerFilas() / 2) {
            throw new ZonaNoPermitidaException("La posicion no pertenece a la mitad del jugador");
        }
        if (this.tablero.obtener(fila, columna) != null) {
            throw new EspacioOcupadoException("La posicion del tablero esta ocupada");
        }
        if (this.tablero.obtenerCantidad() >= obtenerNivel()) {
            throw new LimiteDeUnidadesException("Ya tienes desplegados tantos campeones como tu nivel");
        }

        Campeon campeon = this.banco.quitar(indiceBanco);
        this.tablero.colocar(fila, columna, campeon);
    }

    /**
     * Mueve un campeón del tablero al banco.
     *
     * @param fila    Fila de la celda. Debe estar dentro de la mitad del jugador.
     * @param columna Columna de la celda. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si la celda está fuera del tablero o está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws BancoLlenoException       si no hay lugar en el banco.
     */
    public void replegar(int fila, int columna) {
        if (fila < 0 || fila >= this.tablero.obtenerFilas() || columna < 0 || columna >= this.tablero.obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion del tablero esta fuera de rango");
        }
        if (fila < this.tablero.obtenerFilas() / 2) {
            throw new ZonaNoPermitidaException("La posicion no pertenece a la mitad del jugador");
        }
        if (this.tablero.obtener(fila, columna) == null) {
            throw new PosicionInvalidaException("La posicion del tablero esta vacia");
        }
        if (this.banco.obtenerCantidad() >= this.banco.obtenerCapacidad()) {
            throw new BancoLlenoException("El banco esta lleno");
        }

        Campeon campeon = this.tablero.quitar(fila, columna);
        this.banco.colocar(campeon);
    }

    /**
     * Agrega un objeto al inventario del jugador.
     *
     * @param objeto Objeto a agregar.
     *               No puede ser nulo.
     * @throws IllegalArgumentException si el objeto es nulo.
     */
    public void agregarObjeto(Objeto objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo");
        }

        int i = 0;
        boolean agregado = false;
        while (i < this.inventario.tamanio() && !agregado) {
            if (this.inventario.obtener(i) == null) {
                this.inventario.asignar(i, objeto);
                agregado = true;
            } else {
                i++;
            }
        }
    }

    /**
     * Equipa un objeto del inventario a un campeón del tablero.
     * <p>
     * El objeto sale del inventario del jugador.
     *
     * @param indiceObjeto Posición del objeto en el inventario.
     *                     Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @param fila         Fila del campeón. Debe estar dentro de la mitad del jugador.
     * @param columna      Columna del campeón. Debe estar dentro del tablero.
     * @throws PosicionInvalidaException si el índice o la celda no son válidos, o la
     *                                   celda está vacía.
     * @throws ZonaNoPermitidaException  si la celda no pertenece a la mitad del jugador.
     * @throws ObjetosLlenosException    si el campeón ya lleva la cantidad máxima de
     *                                   objetos.
     */
    public void equiparDesdeInventario(int indiceObjeto, int fila, int columna) {
        if (indiceObjeto < 0 || indiceObjeto >= this.inventario.tamanio() || this.inventario.obtener(indiceObjeto) == null) {
            throw new PosicionInvalidaException("La posicion del objeto esta fuera de rango o esta vacia");
        }
        if (fila < 0 || fila >= this.tablero.obtenerFilas() || columna < 0 || columna >= this.tablero.obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion del tablero esta fuera de rango");
        }
        if (fila < this.tablero.obtenerFilas() / 2) {
            throw new ZonaNoPermitidaException("La posicion no pertenece a la mitad del jugador");
        }
        Campeon campeon = this.tablero.obtener(fila, columna);
        if (campeon == null) {
            throw new PosicionInvalidaException("La posicion del tablero esta vacia");
        }
        Objeto objeto = this.inventario.obtener(indiceObjeto);
        campeon.equipar(objeto);
        this.quitarDelInventario(indiceObjeto);       
    }

    /**
     * Obtiene la cantidad de objetos que hay en el inventario del jugador.
     *
     * @return la cantidad de objetos sin equipar.
     */
    public int obtenerCantidadObjetos() {
        int cant = 0;
        for (int i = 0; i < this.inventario.tamanio(); i++) {
            if (this.inventario.obtener(i) != null) {
                cant++;
            }
        }
        return cant;
    }

    /**
     * Obtiene un objeto del inventario del jugador, sin quitarlo.
     *
     * @param indice Posición del objeto.
     *               Debe estar entre 0 y obtenerCantidadObjetos() - 1.
     * @return el objeto en esa posición.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Objeto obtenerObjeto(int indice) {
        if (indice < 0 || indice >= this.inventario.tamanio() || this.inventario.obtener(indice) == null) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango o esta vacia");
        }
        return this.inventario.obtener(indice);
    }

    /**
     * Obtiene la cantidad de posiciones que tiene el banco del jugador.
     *
     * @return la capacidad del banco.
     */
    public int obtenerCapacidadDelBanco() {
        return banco.obtenerCapacidad();
    }

    /**
     * Obtiene el campeón que ocupa una posición del banco, sin quitarlo.
     *
     * @param indice Posición del banco.
     *               Debe estar entre 0 y obtenerCapacidadDelBanco() - 1.
     * @return el campeón en esa posición, o null si está libre.
     * @throws PosicionInvalidaException si el índice está fuera de rango.
     */
    public Campeon obtenerDelBanco(int indice) {
        if (indice < 0 || indice >= this.banco.obtenerCapacidad()) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango o esta vacia");
        }
        return this.banco.obtener(indice);
    }

    /**
     * Obtiene la cantidad de filas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de filas.
     */
    public int obtenerFilasDelTablero() {
        return tablero.obtenerFilas();
    }

    /**
     * Obtiene la cantidad de columnas del tablero sobre el que juega el jugador.
     *
     * @return la cantidad de columnas.
     */
    public int obtenerColumnasDelTablero() {
        return tablero.obtenerColumnas();
    }

    /**
     * Obtiene el campeón que ocupa una celda del tablero, sin quitarlo.
     *
     * @param fila    Fila de la celda. Debe estar entre 0 y obtenerFilasDelTablero() - 1.
     * @param columna Columna de la celda. Debe estar entre 0 y obtenerColumnasDelTablero() - 1.
     * @return el campeón en esa celda, o null si está vacía.
     * @throws PosicionInvalidaException si la celda está fuera del tablero.
     */
    public Campeon obtenerDelTablero(int fila, int columna) {
        if (fila < 0 || fila >= this.tablero.obtenerFilas() || columna < 0 || columna >= this.tablero.obtenerColumnas()) {
            throw new PosicionInvalidaException("La posicion esta fuera de rango");
        }
        return this.tablero.obtener(fila, columna);
    }

    /**
     * Obtiene cuántas copias de un campeón quedan en la reserva de la tienda.
     *
     * @param nombre Nombre del campeón.
     *               No puede ser nulo.
     * @return la cantidad de copias disponibles.
     * @throws IllegalArgumentException     si el nombre es nulo.
     * @throws CampeonNoEncontradoException si no hay un campeón con ese nombre en el catálogo.
     */
    public int obtenerCopiasEnReserva(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre no puede ser nulo.");
        }
        return this.tienda.obtenerCopiasDisponibles(nombre);
    }


    /**
     * Guarda el estado completo del ejército en un archivo.
     * <p>
     * Se guarda el oro, el nivel, los campeones del banco y del tablero con sus
     * posiciones, estrellas y objetos equipados, los objetos del inventario y las
     * copias que quedan en la reserva de la tienda.
     *
     * @param ruta Ruta del archivo a escribir.
     *             No puede ser nula ni vacía.
     * @throws IllegalArgumentException si la ruta es nula o vacía.
     */
    public void guardar(String ruta) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede ser nula ni vacia");
        }
        ManejoArchivos.guardar(ruta, this, this.tienda);
    }

    /**
     * Reconstruye un ejército a partir de un archivo guardado.
     *
     * @param ruta      Ruta del archivo a leer.
     *                  No puede ser nula ni vacía y debe existir.
     * @param catalogo  Catálogo con el que se resuelven los campeones guardados.
     *                  No puede ser nulo.
     * @param rng Fuente de aleatoriedad para la tienda reconstruida.
     *                  No puede ser nula.
     * @return el ejército reconstruido.
     * @throws IllegalArgumentException     si algún parámetro es nulo, o la ruta es vacía.
     * @throws ArchivoNoExistenteException  si el archivo no existe o no puede leerse.
     * @throws CampeonNoEncontradoException si el archivo menciona un campeón que no está
     *                                      en el catálogo.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng) { 
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede ser nula ni vacia");
        }
        if (catalogo == null) {
            throw new IllegalArgumentException("El catalogo no puede ser nulo");
        }
        if (rng == null) {
            throw new IllegalArgumentException("La fuente de aleatoriedad no puede ser nula");
        }
        return ManejoArchivos.cargar(ruta, catalogo, rng);
    }

    /**
     * Combina dos componentes del inventario y agrega el resultado al mismo.
     * @param indiceA    Posicion del primer componente.
     * @param indiceB    Posicion del segundo componente.
     * @param combinador Combinador con las recetas disponibles.
     * @throws IllegalArgumentException si el combinador es nulo, los indices son iguales
     *                                  o alguno de los objetos no es un componente.
     * @throws PosicionInvalidaException si algun indice esta fuera de rango.
     */
    public void combinarObjetos(int indiceA, int indiceB, Combinador combinador) {
        if (combinador == null) {
            throw new IllegalArgumentException("El combinador no puede ser nulo");
        }
        if (indiceA == indiceB) {
            throw new IllegalArgumentException("Hay que elegir dos objetos distintos");
        }
        Objeto objetoA = obtenerObjeto(indiceA);
        Objeto objetoB = obtenerObjeto(indiceB);
        if (!(objetoA instanceof Componente) || !(objetoB instanceof Componente)) {
            throw new IllegalArgumentException("Solo se pueden combinar componentes");
        }

        Objeto resultado = combinador.combinar((Componente) objetoA, (Componente) objetoB);

        quitarDelInventario(Math.max(indiceA, indiceB));
        quitarDelInventario(Math.min(indiceA, indiceB));
        agregarObjeto(resultado);
    }

    /**
     * Metodo  que devuelve el tablero del jugador 
     */
    public Tablero obtenerTablero() {
        return this.tablero;  
    }

    /**
     * Metodo que devuelve la tienda del jugador
     */
    public Tienda obtenerTienda() {
        return this.tienda;
    }

    /**
     * Metodo para quitar un objeto del Inventario
     */
    private void quitarDelInventario(int indice) {
        int cantidad = obtenerCantidadObjetos();
        for (int i = indice; i < cantidad - 1; i++) {
            this.inventario.asignar(i, this.inventario.obtener(i + 1));
        }
        this.inventario.limpiar(cantidad - 1);
    }
}