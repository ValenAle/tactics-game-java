package org.ayed.tft.combate;

import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.tablero.Tablero;

/**
 * Muestra el estado de un combate por consola.
 * <p>
 * Dibuja el tablero, la vida de cada campeón agrupada por bando y las últimas
 * acciones ocurridas.
 */
public class VisualCombate {

    private static final int LONGITUD_BARRA_VIDA = 10;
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
        int i;
        int j;
        Campeon campeon;
        String celda;

        System.out.print("     ");
        for (j = 0; j < columnas; j++) {
            System.out.print(j + "     ");
        }
        System.out.println();

        for (i = 0; i < filas; i++) {
            if (i == mitad) {
                System.out.println("   ---------------------------------------------");
            }

            System.out.print(i + "  ");
            for (j = 0; j < columnas; j++) {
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

        int i;
        int j;
        Campeon campeon;
        String abrev;
        String barra;
        int vidaActual;
        int vidaMaxima;

        for (i = filaInicio; i < filaFin; i++) {
            for (j = 0; j < tablero.obtenerColumnas(); j++) {
                campeon = tablero.obtener(i, j);

                if (campeon != null) {
                    abrev = obtenerAbreviatura(campeon.obtenerNombre());

                    if (campeon.estaVivo()) {
                        vidaActual = campeon.obtenerVidaActual();
                        vidaMaxima = campeon.obtenerEstadistica(Estadistica.VIDA);
                        barra = armarBarraVida(vidaActual, vidaMaxima);

                        System.out.printf("  %s %-12s (%d,%d) %s %d/%d%n", abrev, campeon.obtenerNombre(), i, j, barra, vidaActual, vidaMaxima);
                    } else {
                        System.out.printf("  %s %-12s (%d,%d) DERROTADO%n", abrev, campeon.obtenerNombre(), i, j);
                    }
                }
            }
        }
        System.out.println();
    }

    /**
     * Genera la barra de vida de 10 segmentos proporcionales con almohadillas y guiones.
     *
     * @param actual Vida actual del campeón.
     * @param maxima Vida máxima del campeón.
     * @return texto representativo de la barra, por ejemplo [######----].
     */
    private static String armarBarraVida(int actual, int maxima) {
        StringBuilder barra = new StringBuilder("[");
        int llenos = 0;
        int k;

        if (maxima > 0) {
            llenos = (actual * LONGITUD_BARRA_VIDA) / maxima;
            if (llenos > LONGITUD_BARRA_VIDA) {
                llenos = LONGITUD_BARRA_VIDA;
            } else if (llenos < 0) {
                llenos = 0;
            }
        }

        for (k = 0; k < llenos; k++) {
            barra.append("#");
        }
        for (k = llenos; k < LONGITUD_BARRA_VIDA; k++) {
            barra.append("-");
        }
        barra.append("]");

        return barra.toString();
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

}