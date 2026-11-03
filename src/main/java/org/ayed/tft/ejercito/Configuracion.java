package org.ayed.tft.ejercito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.ayed.tda.lista.Lista;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.objeto.Combinador;
import org.ayed.tft.objeto.Componente;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Carga campeones, componentes y combinaciones desde archivos JSON.
 */
public class Configuracion {

    private static final String CLAVE_CAMPEONES = "campeones";
    private static final String CLAVE_COMPONENTES = "componentes";
    private static final String CLAVE_COMBINACIONES = "combinaciones";

    /**
     * Carga el catálogo de campeones.
     *
     * @param ruta Ruta del archivo. No puede ser nula.
     * @return los campeones definidos en el archivo.
     * @throws IOException              si no se puede leer el archivo.
     * @throws IllegalArgumentException si el JSON o algún campeón es inválido;
     *                                  el mensaje indica la posición.
     */
    public static Lista<Campeon> cargarCampeones(String ruta) throws IOException {
        Lista<Campeon> campeones = new Lista<Campeon>();
        JSONArray arreglo = leerArreglo(ruta, CLAVE_CAMPEONES);

        for (int i = 0; i < arreglo.length(); i++) {
            try {
                JSONObject c = arreglo.getJSONObject(i);
                Estadisticas base = new Estadisticas(
                        c.getInt("vida"), c.getInt("danio"), c.getInt("rango"),
                        c.getInt("cadencia"), c.getInt("manaMaximo"),
                        c.getInt("manaPorAtaque"));
                campeones.agregar(new Campeon(
                        c.getString("nombre"),
                        Rareza.valueOf(c.getString("rareza").toUpperCase()),
                        base));
            } catch (JSONException | IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Campeón #" + (i + 1) + " inválido: " + e.getMessage());
            }
        }
        return campeones;
    }

    /**
     * Carga los componentes del juego.
     *
     * @param ruta Ruta del archivo. No puede ser nula.
     * @return los componentes definidos en el archivo.
     * @throws IOException              si no se puede leer el archivo.
     * @throws IllegalArgumentException si el JSON o algún componente es inválido.
     */
    public static Lista<Componente> cargarComponentes(String ruta) throws IOException {
        Lista<Componente> componentes = new Lista<Componente>();
        JSONArray arreglo = leerArreglo(ruta, CLAVE_COMPONENTES);

        for (int i = 0; i < arreglo.length(); i++) {
            try {
                JSONObject c = arreglo.getJSONObject(i);
                componentes.agregar(new Componente(
                        c.getString("nombre"),
                        Estadistica.valueOf(c.getString("estadistica").toUpperCase()),
                        c.getInt("bonificacion")));
            } catch (JSONException | IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Componente #" + (i + 1) + " inválido: " + e.getMessage());
            }
        }
        return componentes;
    }

    /**
     * Carga las combinaciones en un Combinador.
     *
     * @param ruta        Ruta del archivo. No puede ser nula.
     * @param componentes Componentes ya cargados. No puede ser nulo.
     * @return un Combinador con todas las combinaciones del archivo.
     * @throws IOException              si no se puede leer el archivo.
     * @throws IllegalArgumentException si el JSON es inválido o nombra un
     *                                  componente inexistente.
     */
    public static Combinador cargarCombinaciones(String ruta, Lista<Componente> componentes) 
        throws IOException {
        Combinador combinador = new Combinador();
        JSONArray arreglo = leerArreglo(ruta, CLAVE_COMBINACIONES);

        for (int i = 0; i < arreglo.length(); i++) {
            try {
                JSONObject c = arreglo.getJSONObject(i);
                combinador.agregar(
                        buscarComponente(componentes, c.getString("primero")),
                        buscarComponente(componentes, c.getString("segundo")),
                        c.getString("resultado"));
            } catch (JSONException | IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Combinación #" + (i + 1) + " inválida: " + e.getMessage());
            }
        }
        return combinador;
    }

    /** 
     * Abre el archivo una sola vez y devuelve el arreglo indicado. 
     */
    private static JSONArray leerArreglo(String ruta, String clave) throws IOException {
        String contenido = Files.readString(Paths.get(ruta));
        try {
            return new JSONObject(contenido).getJSONArray(clave);
        } catch (JSONException e) {
            throw new IllegalArgumentException(
                    "JSON inválido en '" + ruta + "': " + e.getMessage());
        }
    }

    /**
     * Busca un componente por su nombre dentro de una lista de componentes.
     * @param componentes Lista de componentes disponibles.
     * @param nombre      Nombre del componente a buscar.
     * @return El componente encontrado.
     * @throws IllegalArgumentException si no se encuentra ningún componente con ese nombre.
     */
    private static Componente buscarComponente(Lista<Componente> componentes, String nombre) {
        Componente encontrado = null;
        int i = 0;
        while (i < componentes.tamanio() && encontrado == null) {
            if (componentes.dato(i).obtenerNombre().equals(nombre)) {
                encontrado = componentes.dato(i);
            }
            i++;
        }
        if (encontrado == null) {
            throw new IllegalArgumentException("el componente '" + nombre + "' no existe");
        }
        return encontrado;
    }
}
