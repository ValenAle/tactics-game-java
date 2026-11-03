package org.ayed;

import java.io.IOException;

import org.ayed.tda.lista.Lista;
import org.ayed.tft.Juego;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.ejercito.Banco;
import org.ayed.tft.ejercito.Configuracion;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.rng.RNGConSemilla;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.Tienda;

public class Main {

    private static final String RUTA_CAMPEONES = "src/main/java/org/ayed/tft/ejercito/Campeones.json";
    private static final String RUTA_COMPONENTE = "src/main/java/org/ayed/tft/ejercito/Componentes.json";
    private static final String RUTA_COMBINACION = "src/main/java/org/ayed/tft/ejercito/Combinaciones.json";
    private static final long SEMILLA = 48925L;
    private static final int ORO_INICIAL = 30;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;

    public static void main(String[] args) {
        try {
            Catalogo catalogo = new Catalogo();
            Lista<Campeon> campeones = Configuracion.cargarCampeones(RUTA_CAMPEONES);
            for (int i = 0; i < campeones.tamanio(); i++) {
                catalogo.agregar(campeones.dato(i));
            }
            Lista<Componente> componentes = Configuracion.cargarComponentes(RUTA_COMPONENTE);
            Combinador combinador = Configuracion.cargarCombinaciones(RUTA_COMBINACION, componentes);

            RNG rng = new RNGConSemilla(SEMILLA);
            Ejercito ejercito = new Ejercito(new Tienda(catalogo, rng), new Banco(CAPACIDAD_BANCO), new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO));
            ejercito.agregarOro(ORO_INICIAL);
            for (int i = 0; i < componentes.tamanio(); i++) {
                ejercito.agregarObjeto(componentes.dato(i));
            }
            new Juego(ejercito, catalogo, combinador, rng).iniciar();
        } catch (IOException | RuntimeException e) {
            System.out.println("Error al iniciar el juego: " + e.getMessage());
        }
    }
}