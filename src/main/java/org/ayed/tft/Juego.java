package org.ayed.tft;

import java.util.Scanner;

import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.combate.Combate;
import org.ayed.tft.combate.Resultado;
import org.ayed.tft.combate.VisualCombate;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.Tienda;
import org.ayed.tda.lista.Lista;
import org.ayed.tft.ejercito.Banco;
import org.ayed.tft.ejercito.Sinergias;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.ejercito.ManejoArchivos;

/**
 * Menú de consola del juego. Cada opción es un método; las operaciones que
 * fallan avisan con un mensaje y el programa sigue funcionando.
 */
public class Juego {

    private static final int CICLO_MS = 400;
    private static final int CICLOS_MAXIMOS = 1000;
    private static final int ORO_VICTORIA = 5;
    private static final int ORO_INICIAL = 30;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;
    private static final int RONDA_FINAL = 10;
    private static final int NIVEL_MAXIMO = 10;
    private static final String[] ENEMIGOS = {"Garen", "Ashe", "Annie", "Darius", "Lux", "Jinx", "Yasuo", "Zed", "Ahri", "Shen"};

    private Scanner entrada;
    private Ejercito ejercito;
    private Catalogo catalogo;
    private Lista<Componente> componentes;
    private Combinador combinador;
    private Sinergias sinergias;
    private RNG rng;
    private int ronda;

    /**
     * Crea el juego por consola e inicia el ejército inicial en la ronda 1.
     *
     * @param catalogo    catálogo de campeones disponible.
     * @param componentes lista de componentes iniciales.
     * @param combinador  combinador de componentes.
     * @param sinergias   evaluador de sinergias del ejército.
     * @param rng         generador de números aleatorios.
     */
    public Juego(Catalogo catalogo, Lista<Componente> componentes, Combinador combinador, Sinergias sinergias, RNG rng) {
        if (catalogo == null || componentes == null || combinador == null || sinergias == null || rng == null) {
            throw new IllegalArgumentException("Ningún argumento puede ser nulo.");
        }

        this.entrada = new Scanner(System.in);
        this.catalogo = catalogo;
        this.componentes = new Lista<>(componentes);
        this.combinador = combinador;
        this.sinergias = sinergias;
        this.rng = rng;
        reiniciarPartida();
    }

    /**
     * Ejecuta el bucle principal del juego: muestra el menú, lee comandos y
     * llama al método correspondiente hasta que el usuario elige salir.
     * Los errores de ejecución se muestran por consola y no detienen el bucle.
     */
    public void iniciar() {
        boolean salir = false;
        String comando;
        while (!salir) {
            mostrarMenu();
            comando = entrada.nextLine().trim().toLowerCase();
            try {
                switch (comando) {
                    case "comprar" -> comprar();
                    case "vender" -> vender();
                    case "banco" -> mostrarBanco();
                    case "tablero" -> mostrarTablero();
                    case "inventario" -> mostrarInventario();
                    case "refrescar" -> refrescar();
                    case "desplegar" -> desplegar();
                    case "replegar" -> replegar();
                    case "sinergias" -> mostrarSinergias();
                    case "equipar" -> equipar(); 
                    case "combinar" -> combinar();
                    case "combatir" -> combatir();
                    case "guardar" -> guardar();
                    case "cargar" -> cargar();
                    case "salir" -> salir = true;
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        if (this.ronda > RONDA_FINAL) {
            System.out.println("\nHas completado las 10 rondas y ganado la partida.");
        }
        System.out.println("\n--- JUEGO TERMINADO ---\nOro final: " + this.ejercito.obtenerOro());
        entrada.close();
    }

    /**
     * Crea un ejército nuevo desde la ronda 1 con su tienda, banco, tablero,
     * el oro inicial y los componentes cargados en el inventario.
     */
    private void reiniciarPartida() {
        Tienda tienda = new Tienda(this.catalogo, this.rng);
        Banco banco = new Banco(CAPACIDAD_BANCO);
        Tablero tablero = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);

        this.ejercito = new Ejercito(tienda, banco, tablero);
        this.ejercito.agregarOro(ORO_INICIAL);

        for (int i = 0; i < this.componentes.tamanio(); i++) {
            this.ejercito.agregarObjeto(this.componentes.dato(i));
        }
        this.ronda = 1;
    }

    /**
     * Muestra por consola el oro, nivel y opciones disponibles.
     */
    private void mostrarMenu() {
        System.out.println("\nOro: " + ejercito.obtenerOro() + " | Nivel: " + ejercito.obtenerNivel());
        System.out.println("Opciones:\n"
                + "  - comprar\n"
                + "  - vender\n"
                + "  - banco\n"
                + "  - tablero\n"
                + "  - inventario\n"
                + "  - refrescar\n"
                + "  - desplegar\n"
                + "  - replegar\n"
                + "  - sinergias\n"
                + "  - equipar\n"
                + "  - combinar\n"
                + "  - combatir\n"
                + "  - guardar\n"
                + "  - cargar\n"
                + "  - salir");
        System.out.print("Ingrese una opcion: ");
    }

    /**
     * Solicita un número entero mediante la entrada estándar. Si el usuario
     * ingresa un valor no válido, vuelve a solicitarlo.
     *
     * @param mensaje texto que se muestra antes de leer el número.
     * @return el entero ingresado por el usuario.
     */
    private int leerEntero(String mensaje) {
        Integer valor = null;
        while (valor == null) {
            System.out.print(mensaje);
            try {
                valor = Integer.parseInt(entrada.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Error: ingrese un numero entero.");
            }
        }
        return valor;
    }

    /**
     * Muestra las ofertas actuales disponibles en la tienda
     */
    private void listarOfertas() {
        Tienda tienda = ejercito.obtenerTienda();
        Campeon oferta;
        for (int i = 0; i < tienda.obtenerCantidadOfertas(); i++) {
            oferta = tienda.obtenerOferta(i);
            System.out.println("  " + i + ": " + (oferta != null ? oferta.obtenerNombre() : "[Vacia]"));
        }
    }

    /**
     * Muestra los campeones alojados en el banco del jugador.
     */
    private void listarBanco() {
        Campeon campeonesBanco;
        for (int i = 0; i < ejercito.obtenerCapacidadDelBanco(); i++) {
            campeonesBanco = ejercito.obtenerDelBanco(i);

            if (campeonesBanco != null) {
                System.out.println("  " + i + ": " + campeonesBanco.obtenerNombre() + " (" + campeonesBanco.obtenerEstrellas() + " estrellas)");
            } else {
                System.out.println("  " + i + ": [Vacio]");
            }
        }
    }

    /**
     * Muestra las sinergias activas y presentes según los campeones desplegados en el tablero.
     */
    private void mostrarSinergias() {
        Lista<Campeon> aliados = obtenerAliados(this.ejercito.obtenerTablero());
        VisualCombate.imprimirSinergias(this.sinergias.calcular(aliados));
    }

    /**
     * Muestra los objetos disponibles en el inventario
     */
    private void listarInventario() {
        Objeto obj;
        for (int i = 0; i < ejercito.obtenerCantidadObjetos(); i++) {
            obj = ejercito.obtenerObjeto(i);
            System.out.println("  " + i + ": " + obj.obtenerNombre());
        }
    }

    /**
     * Solicita una oferta al usuario y compra el campeon correspondiente.
     */
    private void comprar() {
        System.out.println("Ofertas actuales:");
        listarOfertas();
        ejercito.comprar(leerEntero("Numero de oferta a comprar: "));
        System.out.println("¡Campeon comprado con exito!");
    }

    /**
     * Refresca las ofertas de la tienda a cambio de oro.
     */
    private void refrescar() {
        ejercito.refrescarTienda();
        System.out.println("Tienda refrescada. Ofertas actuales:");
        listarOfertas();
    }

    /**
     * Vende un campeon ubicado en el tablero o en el banco.
     */
    private void vender() {
        System.out.print("Vender del tablero o del banco? (tablero/banco): ");
        String opcion = entrada.nextLine().trim().toLowerCase();
        if (opcion.equals("tablero")) {
            ejercito.venderDelTablero(leerEntero("Fila (4 a 7): "), leerEntero("Columna (0 a 7): "));
            System.out.println("¡Campeon vendido con exito!");
        } else if (opcion.equals("banco")) {
            listarBanco();
            ejercito.venderDelBanco(leerEntero("Indice del banco: "));
            System.out.println("¡Campeon vendido con exito!");
        } else {
            System.out.println("Opcion invalida.");
        }
    }

    /**
     * Mueve un campeon desde el banco hacia una celda del tablero.
     */
    private void desplegar() {
        listarBanco();
        int indice = leerEntero("Numero de campeon a desplegar: ");
        int fila = leerEntero("Fila destino (4 a 7): ");
        int columna = leerEntero("Columna destino (0 a 7): ");
        ejercito.desplegar(indice, fila, columna);
        System.out.println("¡Campeon desplegado con exito!");
    }

    /**
     * Mueve un campeon desde el tablero de vuelta al banco.
     */
    private void replegar() {
        int fila = leerEntero("Fila origen (4 a 7): ");
        int columna = leerEntero("Columna origen (0 a 7): ");
        ejercito.replegar(fila, columna);
        System.out.println("¡Campeon replegado con exito!");
    }

    /**
     * Equipa un objeto del inventario a un campeon del tablero.
     */
    private void equipar() {
        if (ejercito.obtenerCantidadObjetos() == 0) {
            System.out.println("No hay objetos disponibles para equipar.");
            return;
        }
        listarInventario();
        int indice = leerEntero("Numero de objeto a equipar: ");
        int fila = leerEntero("Fila del campeon (4 a 7): ");
        int columna = leerEntero("Columna del campeon (0 a 7): ");
        ejercito.equiparDesdeInventario(indice, fila, columna);
        System.out.println("¡Objeto equipado con exito!");
    }

    /**
     * Combina dos componentes del inventario en un objeto combinado.
     */
    private void combinar() {
        if (ejercito.obtenerCantidadObjetos() < 2) {
            System.out.println("Hacen falta al menos dos objetos para combinar.");
            return;
        }
        listarInventario();
        int primerComponente = leerEntero("Primer componente: ");
        int segundoComponente = leerEntero("Segundo componente: ");
        ejercito.combinarObjetos(primerComponente, segundoComponente, combinador);
        System.out.println("¡Objetos combinados con exito!");
    }

    /**
     * Guarda el estado actual de la partida en un archivo.
     */
    private void guardar() {
        System.out.print("Nombre del archivo: ");
        String ruta = entrada.nextLine().trim();
        ejercito.guardar(ruta);
        ManejoArchivos.guardarRonda(ruta, this.ronda);
        System.out.println("Juego guardado correctamente.");
    }

    /**
     * Carga el estado de una partida guardada previamente.
     */
    private void cargar() {
        System.out.print("Nombre del archivo: ");
        String ruta = entrada.nextLine().trim();
        this.ejercito = Ejercito.cargar(ruta, this.catalogo, this.rng);
        this.ronda = ManejoArchivos.cargarRonda(ruta, this.ejercito.obtenerNivel());
        System.out.println("Juego cargado correctamente (Ronda: " + this.ronda + ").");
    }

    /**
     * Prepara el tablero, simula la ronda de combate e informa el resultado.
     */
    private void combatir() {
        Tablero tablero = this.ejercito.obtenerTablero();
        if (!hayCampeonesEnMitad(tablero, tablero.obtenerFilas() / 2, tablero.obtenerFilas())) {
            System.out.println("Error: despliega al menos un campeon antes de combatir.");
            return;
        }

        Lista<Campeon> aliados = obtenerAliados(tablero);
        this.sinergias.aplicar(aliados);
        VisualCombate.imprimirSinergias(this.sinergias.calcular(aliados));
        colocarEnemigos(tablero);

        try {
            Combate combate = new Combate(tablero, this.rng, CICLOS_MAXIMOS);
            System.out.println("=========== ESTADO INICIAL ===========");
            VisualCombate.imprimirTablero(tablero);

            while (combate.obtenerResultado() == Resultado.EN_CURSO) {
                combate.avanzar();
                if (!combate.obtenerEventos().vacio()) {
                    VisualCombate.mostrarEstado(combate);
                }
                pausar(CICLO_MS);
            }

            Resultado resultado = combate.obtenerResultado();
            VisualCombate.imprimirResultado(resultado);
            resolverRonda(resultado);
        } finally {
            retirarEnemigos(tablero);
            this.sinergias.quitar(aliados);
            reiniciarAliados(tablero);
        }
    }

    /**
     * Comprueba si hay al menos un campeón en las filas indicadas del tablero.
     *
     * @param tablero tablero que se inspecciona.
     * @param desde primera fila incluida.
     * @param hasta última fila excluida.
     * @return {@code true} si encuentra un campeón en ese rango; {@code false}
     *         en caso contrario.
     */
    private boolean hayCampeonesEnMitad(Tablero tablero, int desde, int hasta) {
        boolean hay = false;
        for (int i = desde; i < hasta && !hay; i++) {
            for (int j = 0; j < tablero.obtenerColumnas() && !hay; j++) {
                hay = tablero.obtener(i, j) != null;
            }
        }
        return hay;
    }

    /**
     * Recorre la mitad inferior del tablero y devuelve todos los campeones aliados desplegados.
     *
     * @param tablero Tablero a consultar.
     * @return Lista con los campeones aliados presentes.
     */
    private Lista<Campeon> obtenerAliados(Tablero tablero) {
        Campeon campeon;
        Lista<Campeon> aliados = new Lista<Campeon>();
        int mitad = tablero.obtenerFilas() / 2;
        for (int i = mitad; i < tablero.obtenerFilas(); i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                campeon = tablero.obtener(i, j);
                if (campeon != null) {
                    aliados.agregar(campeon);
                }
            }
        }
        return aliados;
    }

    /**
     * Crea y coloca en el tablero los campeones enemigos definidos para el juego.
     *
     * @param tablero tablero donde se ubicarán los enemigos.
     */
    private void colocarEnemigos(Tablero tablero) {
        Campeon enemigo;
        String nombre;
        int columna;
        int fila;

        for (int i = 0; i < this.ronda; i++) {
            nombre = ENEMIGOS[i % ENEMIGOS.length];
            fila = i / tablero.obtenerColumnas();
            columna = i % tablero.obtenerColumnas();

            enemigo = new Campeon(catalogo.obtener(nombre));
            tablero.colocar(fila, columna, enemigo);
        }
    }

    /**
     * Resuelve las consecuencias del combate según el resultado obtenido:
     *
     * @param resultado Resultado final del combate.
     */
    private void resolverRonda(Resultado resultado) {
        if (resultado == Resultado.GANAN_ALIADOS) {
            this.ejercito.agregarOro(ORO_VICTORIA);
            if (this.ejercito.obtenerNivel() < NIVEL_MAXIMO) {
                this.ejercito.subirNivel();
            }
            this.ronda++;
        } else if (resultado == Resultado.EMPATE) {
            this.ronda++;
        } else if (resultado == Resultado.GANAN_ENEMIGOS) {
            System.out.println("\n--- DERROTA: El ejército fue destruido. Reiniciando partida... ---");
            reiniciarPartida();
        }
    }

    /**
     * Quita del tablero todos los campeones ubicados en la mitad superior.
     *
     * @param tablero tablero del que se retirarán los campeones.
     */
    private void retirarEnemigos(Tablero tablero) {
        for (int i = 0; i < tablero.obtenerFilas() / 2; i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                if (tablero.obtener(i, j) != null) {
                    tablero.quitar(i, j);
                }
            }
        }
    }

    /**
     * Reinicia a los campeones ubicados en la mitad inferior del tablero,
     * restaurando su vida y reiniciando su maná.
     *
     * @param tablero tablero cuyos campeones aliados se reiniciarán.
     */
    private void reiniciarAliados(Tablero tablero) {
        for (int i = tablero.obtenerFilas() / 2; i < tablero.obtenerFilas(); i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                if (tablero.obtener(i, j) != null) {
                    tablero.obtener(i, j).reiniciar();
                }
            }
        }
    }

    /**
     * Suspende temporalmente la ejecución del hilo actual. Si la espera se
     * interrumpe, restaura el estado de interrupción del hilo.
     *
     * @param milisegundos duración de la pausa, en milisegundos.
     */
    private void pausar(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Muestra los campeones que estan en el banco.
     */
    private void mostrarBanco() {
        System.out.println("Banco:");
        listarBanco();
    }

    /**
     * Muestra el tablero con los campeones desplegados.
     */
    private void mostrarTablero() {
        VisualCombate.imprimirTablero(ejercito.obtenerTablero());
    }

    /**
     * Muestra los objetos del inventario del jugador.
     */
    private void mostrarInventario() {
        if (ejercito.obtenerCantidadObjetos() == 0) {
            System.out.println("El inventario esta vacio.");
        } else {
            System.out.println("Inventario:");
            listarInventario();
        }
    }
}