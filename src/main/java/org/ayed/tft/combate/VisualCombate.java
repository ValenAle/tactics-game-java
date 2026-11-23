package org.ayed.tft.combate;

import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.ejercito.EstadoRasgo;

/**
 * Muestra el estado de un combate por consola.
 * <p>
 * Dibuja el tablero, la vida de cada campeón agrupada por bando y las últimas
 * acciones ocurridas.
 */
public class VisualCombate {

    private static final int LARGO_ABREVIATURA = 3;

    /**
     * Dibuja la matriz del tablero con coordenadas y las secciones de
     * estado de vida de cada bando.
     *
     * @param tablero Tablero con los campeones desplegados.
     */
    public static void imprimirTablero(Tablero tablero) {
        if (tablero != null) {
            imprimirMatriz(tablero);
            imprimirListasBandos(tablero);
        }
    }

    /**
     * Imprime las acciones ocurridas durante el último ciclo.
     *
     * @param eventos Lista de textos con los ataques y habilidades ejecutadas.
     */
    public static void imprimirEventos(Lista<String> eventos) {
        int i;
        System.out.println("ACCIONES");

        if (eventos != null && !eventos.vacio()) {
            for (i = 0; i < eventos.tamanio(); i++) {
                System.out.println("  " + eventos.dato(i));
            }
        } else {
            System.out.println("  (Sin acciones en este ciclo)");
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
                    celda = String.format("%-6s", obtenerAbreviatura(campeon.obtenerNombre()));
                }
                System.out.print(celda);
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * Imprime las secciones agrupadas ENEMIGOS y ALIADOS.
     *
     * @param tablero Tablero de donde consultar las unidades.
     */
    private static void imprimirListasBandos(Tablero tablero) {
        int mitad = tablero.obtenerFilas() / 2;
        imprimirBando(tablero, 0, mitad, "ENEMIGOS");
        imprimirBando(tablero, mitad, tablero.obtenerFilas(), "ALIADOS");
    }

    /**
     * Recorre un rango de filas e imprime la barra de vida de cada unidad presente.
     *
     * @param tablero    Tablero a inspeccionar.
     * @param filaInicio Fila inicial del bando.
     * @param filaFin    Fila límite (excluyente).
     * @param titulo     Etiqueta del bando.
     */
    private static void imprimirBando(Tablero tablero, int filaInicio, int filaFin, String titulo) {
        System.out.println(titulo);

        Campeon campeon;
        String abrev;
        int vidaActual;
        int vidaMaxima;

        for (int i = filaInicio; i < filaFin; i++) {
            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                campeon = tablero.obtener(i, j);

                if (campeon != null) {
                    abrev = obtenerAbreviatura(campeon.obtenerNombre());

                    if (campeon.estaVivo()) {
                        vidaActual = campeon.obtenerVidaActual();
                        vidaMaxima = campeon.obtenerEstadistica(Estadistica.VIDA);

                        System.out.printf("  %s %-12s (%d,%d) %d/%d%n", abrev, campeon.obtenerNombre(), i, j, vidaActual, vidaMaxima);
                    } else {
                        System.out.printf("  %s %-12s (%d,%d) DERROTADO%n", abrev, campeon.obtenerNombre(), i, j);
                    }
                }
            }
        }
        System.out.println();
    }


    /**
     * Obtiene las primeras tres letras del nombre de una unidad.
     *
     * @param nombre Nombre original.
     * @return abreviatura de 3 caracteres.
     */
    private static String obtenerAbreviatura(String nombre) {
        String resultado;
        if (nombre == null || nombre.isEmpty()) {
            resultado = "   ";
        } else if (nombre.length() >= LARGO_ABREVIATURA) {
            resultado = nombre.substring(0, LARGO_ABREVIATURA);
        } else {
            resultado = String.format("%-3s", nombre);
        }
        return resultado;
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