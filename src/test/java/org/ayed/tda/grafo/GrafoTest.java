package org.ayed.tda.grafo;

import org.ayed.tda.lista.Lista;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(value = 10, unit = TimeUnit.SECONDS,
        threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
@Tag("entrega3")
public class GrafoTest {
    private Grafo<Integer> grafo;

    @BeforeEach
    void crearGrafo() {
        grafo = new Grafo<>();
    }

    @Test
    void Grafo_origen_igual_a_destino_devuelve_solo_origen() {
        grafo.agregarVertice(1);
        Lista<Integer> resultado = grafo.camino(1, 1);
        assertEquals(1, resultado.tamanio());
        assertEquals(1, resultado.dato(0));
    }

    @Test
    void Grafo_origen_inexistente_lanza_excepcion() {
        grafo.agregarVertice(2);
        assertThrows(ExcepcionGrafo.class, () -> grafo.camino(1, 2));
    }

    @Test
    void Grafo_destino_inexistente_lanza_excepcion() {
        grafo.agregarVertice(1);
        assertThrows(ExcepcionGrafo.class, () -> grafo.camino(1, 2));
    }

    @Test
    void Grafo_camino_sin_conexion_entre_vertices_devuelve_lista_vacia() {
        grafo.agregarVertice(1);
        grafo.agregarVertice(2);
        grafo.agregarVertice(5);
        grafo.agregarVertice(6);
        grafo.agregarArista(1, 2, 1);
        grafo.agregarArista(5, 6, 1);

        Lista<Integer> resultado = grafo.camino(1, 6);
        assertTrue(resultado.vacio());
    }

    @Test
    void Grafo_camino_directo() {
        grafo.agregarVertice(1);
        grafo.agregarVertice(2);
        grafo.agregarVertice(3);
        grafo.agregarArista(1, 2, 1);
        grafo.agregarArista(2, 3, 1);

        Lista<Integer> resultado = grafo.camino(1, 3);
        assertEquals(3, resultado.tamanio());
        assertEquals(1, resultado.dato(0));
        assertEquals(2, resultado.dato(1));
        assertEquals(3, resultado.dato(2));
    }

    @Test
    void Grafo_elige_camino_mas_corto_entre_dos() {
        grafo.agregarVertice(1);
        grafo.agregarVertice(2);
        grafo.agregarVertice(3);
        grafo.agregarArista(1, 3, 1);
        grafo.agregarArista(1, 2, 1);
        grafo.agregarArista(2, 3, 1);

        Lista<Integer> resultado = grafo.camino(1, 3);
        assertEquals(2, resultado.tamanio());
        assertEquals(1, resultado.dato(0));
        assertEquals(3, resultado.dato(1));
    }

    @Test
    void Grafo_camino_con_ciclo_no_se_cuelga() {
        grafo.agregarVertice(1);
        grafo.agregarVertice(2);
        grafo.agregarVertice(3);
        grafo.agregarVertice(4);
        grafo.agregarArista(1, 2, 1);
        grafo.agregarArista(2, 3, 1);
        grafo.agregarArista(3, 1, 1);
        grafo.agregarArista(3, 4, 1);

        Lista<Integer> resultado = grafo.camino(1, 4);

        assertEquals(3, resultado.tamanio());
        assertEquals(1, resultado.dato(0));
        assertEquals(3, resultado.dato(1));
        assertEquals(4, resultado.dato(2));
    }

    @Test
    void Grafo_camino_rodea_obtaculo_de_la_grilla() {
        for (int i = 0; i <= 8; i++) {
            if (i != 1) {
                grafo.agregarVertice(i);
            }
        }

        grafo.agregarArista(3, 4, 1);
        grafo.agregarArista(4, 5, 1);
        grafo.agregarArista(6, 7, 1);
        grafo.agregarArista(7, 8, 1);
        grafo.agregarArista(0, 3, 1);
        grafo.agregarArista(3, 6, 1);
        grafo.agregarArista(4, 7, 1);
        grafo.agregarArista(2, 5, 1);
        grafo.agregarArista(5, 8, 1);

        Lista<Integer> resultado = grafo.camino(0, 2);

        assertEquals(5, resultado.tamanio());
        assertEquals(0, resultado.dato(0));
        assertEquals(3, resultado.dato(1));
        assertEquals(4, resultado.dato(2));
        assertEquals(5, resultado.dato(3));
        assertEquals(2, resultado.dato(4));
    }
}
