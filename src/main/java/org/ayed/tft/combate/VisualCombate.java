package org.ayed.tft.combate;

import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.ejercito.EstadoRasgo;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tda.iterador.Iterador;
import org.ayed.tft.tablero.Posicion;

/**
 * Muestra el estado de un combate por consola.
 * <p>
 * Dibuja el tablero, la vida de cada campeón agrupada por bando y las últimas
 * acciones ocurridas.
 */
public class VisualCombate {

    /**
     * Dibuja la matriz del tablero con coordenadas y las secciones de
     * estado de vida de cada bando.
     *
     * @param tablero Tablero con los campeones desplegados.
     */
    public static void imprimirTablero(Tablero tablero) {
        if (tablero != null) {
            imprimirMatriz(tablero);
        }
    }

    /**
     * Imprime por consola el estado de vida y la posición de todos los campeones
     * agrupados por bando (enemigos y aliados).
     *
     * @param combate Combate del que se obtienen los aliados y enemigos.
     */
    public static void imprimirBandos(Combate combate) {
        if (combate != null) {
            imprimirBando(combate, combate.obtenerEnemigos(), "ENEMIGOS");
            imprimirBando(combate, combate.obtenerAliados(), "ALIADOS");
        }
    }

    /**
     * Imprime las acciones ocurridas durante el último ciclo.
     *
     * @param eventos Lista de textos con los ataques y habilidades ejecutadas.
     */
    public static void imprimirEventos(Lista<String> eventos) {
        System.out.println("ACCIONES");
        Iterador<String> iterador;

        if (eventos != null && !eventos.vacio()) {
            iterador = eventos.iterador();
            while (iterador.haySiguiente()) {
                System.out.println("  " + iterador.dato());
                iterador.siguiente();
            }
        } else {
            System.out.println("  (Sin acciones)");
        }
        System.out.println();
    }

    /**
     * Imprime el mensaje final con el resultado del enfrentamiento.
     *
     * @param resultado Estado final obtenido del combate.
     */
    public static void imprimirResultado(Resultado resultado) {
        String texto = switch (resultado) {
            case GANAN_ALIADOS -> "¡VICTORIA! Ganan los aliados";
            case GANAN_ENEMIGOS -> "DERROTA. Ganan los enemigos";
            case EMPATE -> "EMPATE. Se agotaron los ciclos";
            case EN_CURSO -> "El combate sigue en curso";
        };
        System.out.println("\n******** " + texto + " ********\n");
    }

    /**
     * Imprime la cuadrícula del tablero con índices de filas y columnas.
     *
     * @param tablero Tablero a dibujar.
     */
    private static void imprimirMatriz(Tablero tablero) {
        int filas = tablero.obtenerFilas();
        int columnas = tablero.obtenerColumnas();
        int mitad = filas / 2;
        Campeon campeon;
        String celda;

        System.out.print("     ");
        for (int j = 0; j < columnas; j++) {
            System.out.print(j + "     ");
        }
        System.out.println();

        for (int i = 0; i < filas; i++) {
            if (i == mitad) {
                System.out.println("   ---------------------------------------------");
            }

            System.out.print(i + "  ");
            for (int j = 0; j < columnas; j++) {
                campeon = tablero.obtener(i, j);

                if (campeon == null) {
                    celda = ".     ";
                } else if (!campeon.estaVivo()) {
                    celda = "x     ";
                } else {
                    celda = String.format("%-7s", campeon.obtenerNombre());
                }
                System.out.print(celda);
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * Imprime por consola el estado de cada campeón de un bando, mostrando su
     * nombre completo, posición actual en el tablero y barra de vida (o estado derrotado).
     *
     * @param combate Instancia de combate para consultar las posiciones de los campeones.
     * @param bando   Lista con los campeones que pertenecen al bando a mostrar.
     * @param titulo  Etiqueta o nombre del bando (ej. "ENEMIGOS" o "ALIADOS").
     */
    private static void imprimirBando(Combate combate, Lista<Campeon> bando, String titulo) {
        System.out.println(titulo);

        Campeon campeon;
        Posicion posicion;
        int vidaActual;
        int vidaMaxima;
        Iterador<Campeon> iterador = bando.iterador();

        while (iterador.haySiguiente()) {
            campeon = iterador.dato();
            posicion = combate.obtenerPosicion(campeon);
            if (campeon.estaVivo()) {
                vidaActual = campeon.obtenerVidaActual();
                vidaMaxima = campeon.obtenerEstadistica(Estadistica.VIDA);

                System.out.printf("  %-12s (%d,%d) %d/%d%n", campeon.obtenerNombre(), posicion.obtenerFila(), posicion.obtenerColumna(), vidaActual, vidaMaxima);
            } else {
                System.out.printf("  %-12s (%d,%d) DERROTADO%n", campeon.obtenerNombre(), posicion.obtenerFila(), posicion.obtenerColumna());
            }
            iterador.siguiente();
        }
        System.out.println();
    }

    /**
     * Dibuja por consola el estado completo del ciclo actual del combate.
     *
     * @param combate Instancia de combate a visualizar. No puede ser nula.
     */
    public static void mostrarEstado(Combate combate) {
        if (combate != null) {
            System.out.println("=================== CICLO " + combate.obtenerCiclosActuales() + " ===================\n");
            imprimirTablero(combate.obtenerTablero());
            imprimirBandos(combate);
            imprimirEventos(combate.obtenerEventos());
        }
    }

    /**
     * Imprime por consola la lista de sinergias y su estado de activación.
     *
     * @param sinergias Lista con el estado de cada rasgo.
     */
    public static void imprimirSinergias(Lista<EstadoRasgo> sinergias) {
        EstadoRasgo estado;
        int cantidad;
        int minimo;
        String nombreRasgo;
        String nombre;
        String textoActivo;
        System.out.println("SINERGIAS");
        if (sinergias != null && !sinergias.vacio()) {
            for (int i = 0; i < sinergias.tamanio(); i++) {
                estado = sinergias.dato(i);
                cantidad = estado.obtenerCantidad();
                minimo = estado.obtenerRasgo().obtenerMinimo();
                nombreRasgo = estado.obtenerRasgo().name();
                nombre = nombreRasgo.charAt(0) + nombreRasgo.substring(1).toLowerCase();
                if (estado.activo()) {
                    textoActivo = " (activo)";
                } else {
                    textoActivo = "";
                }
                System.out.println("  " + cantidad + "/" + minimo + " " + nombre + textoActivo);
            }
        } else {
            System.out.println("  (Sin sinergias)");
        }
        System.out.println();
    }
}