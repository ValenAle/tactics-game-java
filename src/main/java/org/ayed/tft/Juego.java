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

/**
 * Menú de consola del juego. Cada opción es un método; las operaciones que
 * fallan avisan con un mensaje y el programa sigue funcionando.
 */
public class Juego {

    private static final int CICLO_MS = 1000 / 60;
    private static final int CICLOS_MAXIMOS = 1000;
    private static final int ORO_VICTORIA = 5;
    private static final String[] ENEMIGOS = {"Garen", "Ashe"};
    private static final int[][] POSICIONES_ENEMIGOS = {{0, 2}, {1, 4}};

    private Scanner entrada;
    private Ejercito ejercito;
    private Catalogo catalogo;
    private Combinador combinador;
    private RNG rng;

    /**
     * Crea el juego por consola con el ejército, el catálogo, el combinador
     * de objetos y el generador aleatorio indicados.
     *
     * @param ejercito ejército cuyo estado modificará el juego.
     * @param catalogo catálogo de campeones disponible.
     * @param combinador combinador de componentes.
     * @param rng generador de números aleatorios utilizado durante la partida.
     */
    public Juego(Ejercito ejercito, Catalogo catalogo, Combinador combinador, RNG rng) {
        this.entrada = new Scanner(System.in);
        this.ejercito = ejercito;
        this.catalogo = catalogo;
        this.combinador = combinador;
        this.rng = rng;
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
                    case "refrescar" -> refrescar();
                    case "desplegar" -> desplegar();
                    case "replegar" -> replegar();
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
        System.out.println("\n--- JUEGO TERMINADO ---\nOro final: " + ejercito.obtenerOro());
        entrada.close();
    }

    /**
     * Muestra por consola el oro, nivel y opciones disponibles.
     */
    private void mostrarMenu() {
        System.out.println("\nOro: " + ejercito.obtenerOro() + " | Nivel: " + ejercito.obtenerNivel());
        System.out.println("Opciones:\n"
                + "  - comprar\n"
                + "  - vender\n"
                + "  - refrescar\n"
                + "  - desplegar\n"
                + "  - replegar\n"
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
        Campeon c;
        for (int i = 0; i < ejercito.obtenerCapacidadDelBanco(); i++) {
            c = ejercito.obtenerDelBanco(i);
            System.out.println("  " + i + ": " + (c != null ? c.obtenerNombre() : "[Vacio]"));
        }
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
        ejercito.guardar(entrada.nextLine().trim());
        System.out.println("Juego guardado correctamente.");
    }

    /**
     * Carga el estado de una partida guardada previamente.
     */
    private void cargar() {
        System.out.print("Nombre del archivo: ");
        this.ejercito = Ejercito.cargar(entrada.nextLine().trim(), catalogo, rng);
        System.out.println("Juego cargado correctamente.");
    }

    /**
     * Prepara el tablero, simula la ronda de combate e informa el resultado.
     */
    private void combatir() {
        Tablero tablero = ejercito.obtenerTablero();
        if (!hayCampeonesEnMitad(tablero, tablero.obtenerFilas() / 2, tablero.obtenerFilas())) {
            System.out.println("Error: despliega al menos un campeon antes de combatir.");
            return;
        }
        colocarEnemigos(tablero);
        try {
            Combate combate = new Combate(tablero, rng, CICLOS_MAXIMOS);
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
            if (resultado == Resultado.GANAN_ALIADOS) {
                ejercito.agregarOro(ORO_VICTORIA);
            }
        } finally {
            retirarEnemigos(tablero);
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
     * Crea y coloca en el tablero los campeones enemigos definidos para el juego.
     *
     * @param tablero tablero donde se ubicarán los enemigos.
     */
    private void colocarEnemigos(Tablero tablero) {
        Campeon enemigo;
        for (int i = 0; i < ENEMIGOS.length; i++) {
            enemigo = new Campeon(catalogo.obtener(ENEMIGOS[i]));
            tablero.colocar(POSICIONES_ENEMIGOS[i][0], POSICIONES_ENEMIGOS[i][1], enemigo);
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
}