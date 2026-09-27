package org.ayed.tft.ejercito;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.Tienda;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import org.json.JSONObject;
import org.json.JSONArray;
import java.nio.file.Files;
import java.nio.file.Paths;


public class ManejoArchivos {
    private static final int CANTIDAD_OBJETOS_MAX = 5;
    private static final int CANTIDAD_COPIAS_NECESARIAS = 3;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;
    private static final int ESPACIOS_JSON = 2;

    private static JSONObject armarJSONObjeto(Objeto objeto) {
        if (objeto == null) {
            return null;
        }
        JSONObject jsonObjeto = new JSONObject();
        jsonObjeto.put("nombre", objeto.obtenerNombre());
        Estadistica[] estadisticas = Estadistica.values();
        for (int i = 0; i < estadisticas.length; i++) {
            if (objeto.obtenerBonificacion(estadisticas[i]) > 0) {
                jsonObjeto.put("estadistica", estadisticas[i].toString());
                jsonObjeto.put("bonificacion", objeto.obtenerBonificacion(estadisticas[i]));
            }
        }
        return jsonObjeto;
    }

    private static JSONArray armarJSONObjetos(Campeon campeon) {
        if (campeon == null) {
            return null;
        }
        JSONArray jsonObjetos = new JSONArray();
        for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
            jsonObjetos.put(armarJSONObjeto(campeon.obtenerObjeto(i)));
        }
        return jsonObjetos;
    }

    private static JSONObject armarJSONCampeon(Campeon campeon) {
        if (campeon == null) {
            return null;
        }
        JSONObject jsonCampeon = new JSONObject();
        jsonCampeon.put("nombre", campeon.obtenerNombre());
        jsonCampeon.put("estrellas", campeon.obtenerEstrellas());
        jsonCampeon.put("objetos", armarJSONObjetos(campeon));

        return jsonCampeon;
    }

    private static JSONArray armarJSONCampeonesBanco(Ejercito ejercito) {
        JSONArray jsonCampeones = new JSONArray();
        for (int i = 0; i < ejercito.obtenerCapacidadDelBanco(); i++) {
            if (ejercito.obtenerDelBanco(i) != null) {
                JSONObject jsonCampeon = armarJSONCampeon(ejercito.obtenerDelBanco(i));
                jsonCampeon.put("posicion", i);
                jsonCampeones.put(jsonCampeon);
            }
        }
        return jsonCampeones;
    }

    private static JSONArray armarJSONTablero(Ejercito ejercito) {
        JSONArray jsonTablero = new JSONArray();
        for (int i = 0; i < ejercito.obtenerFilasDelTablero(); i++) {
            for (int j = 0; j < ejercito.obtenerColumnasDelTablero(); j++) {
                if (ejercito.obtenerDelTablero(i, j) != null) {
                    JSONObject jsonCampeon = armarJSONCampeon(ejercito.obtenerDelTablero(i, j));
                    jsonCampeon.put("fila", i);
                    jsonCampeon.put("columna", j);
                    jsonTablero.put(jsonCampeon);
                }
            }
        }
        return jsonTablero;
    }

    private static JSONArray armarJSONInventario(Ejercito ejercito) {
        JSONArray jsonInventario = new JSONArray();
        for (int i = 0; i < CANTIDAD_OBJETOS_MAX; i++) {
            try {
                Objeto objeto = ejercito.obtenerObjeto(i);
                if (objeto != null) {
                    jsonInventario.put(armarJSONObjeto(objeto));
                }
            } catch (PosicionInvalidaException e) {
            }
        }
        return jsonInventario;
    }

    private static JSONArray armarJSONReserva(Tienda tienda) {
        JSONArray jsonReserva = new JSONArray();
        VectorDinamico<String> nombres = tienda.obtenerNombresCatalogo();
        for (int i = 0; i < nombres.tamanio(); i++) {
            String nombre = nombres.obtener(i);
            JSONObject jsonItemReserva = new JSONObject();
            jsonItemReserva.put("nombre", nombre);
            jsonItemReserva.put("copias", tienda.obtenerCopiasDisponibles(nombre));
            jsonReserva.put(jsonItemReserva);
        }
        return jsonReserva;
    }


    public static void guardar(String ruta, Ejercito ejercito, Tienda tienda) {
        if (ruta == null || ruta.isEmpty()) {
            throw new IllegalArgumentException("La ruta no puede ser nula ni vacia");
        }

        try (BufferedWriter guardarArchivo = new BufferedWriter(new FileWriter(ruta))) {
            JSONObject json = new JSONObject();
            json.put("oro", ejercito.obtenerOro());
            json.put("nivel", ejercito.obtenerNivel());
            json.put("banco", armarJSONCampeonesBanco(ejercito));
            json.put("tablero", armarJSONTablero(ejercito));
            json.put("inventario", armarJSONInventario(ejercito));
            json.put("reserva", armarJSONReserva(tienda));
            guardarArchivo.write(json.toString(ESPACIOS_JSON));
        } catch (IOException e) {
            throw new RuntimeException("Error al escribir el archivo: " + ruta, e);
        }
    }




    private static Objeto reconstruirObjeto(JSONObject jsonObjeto) {
        String nombre = jsonObjeto.getString("nombre");
        String estadistica = jsonObjeto.getString("estadistica");
        int bonificacion = jsonObjeto.getInt("bonificacion");
        return new Componente(nombre, Estadistica.valueOf(estadistica), bonificacion);
    }

    private static VectorDinamico<Objeto> reconstruirObjetos(JSONArray jsonArrayObjetos) {
        VectorDinamico<Objeto> objetos = new VectorDinamico<>();
        for (int i = 0; i < jsonArrayObjetos.length(); i++) {
            objetos.agregar(reconstruirObjeto(jsonArrayObjetos.getJSONObject(i)));
        }
        return objetos;
    }

    private static Campeon reconstruirCampeon(JSONObject jsonCampeon, Catalogo catalogo) {
        String nombre = jsonCampeon.getString("nombre");
        int estrellas = jsonCampeon.getInt("estrellas");
        JSONArray jsonArrayObjetos = jsonCampeon.getJSONArray("objetos");
        
        Campeon campeonOriginal = catalogo.obtener(nombre);
        Campeon campeonReconstruido = new Campeon(campeonOriginal);
        for (int i = 0; i < estrellas - 1; i++) {
            campeonReconstruido.subirEstrella();
        }
        VectorDinamico<Objeto> objetos = reconstruirObjetos(jsonArrayObjetos);
        for (int i = 0; i < objetos.tamanio(); i++) {
            campeonReconstruido.equipar(objetos.obtener(i));
        }
        return campeonReconstruido;
    }

    private static void reconstruirBanco(JSONArray jsonArrayBanco, Banco banco, Catalogo catalogo) {
        for (int i = 0; i < jsonArrayBanco.length(); i++) {
            JSONObject campeonJson = jsonArrayBanco.getJSONObject(i);
            int posicion = campeonJson.getInt("posicion");
            Campeon campeon = reconstruirCampeon(campeonJson, catalogo);
            banco.colocarPosicion(posicion, campeon);
        }
    }

    private static void reconstruirTablero(JSONArray jsonArrayTablero, Tablero tablero, Catalogo catalogo) {
        for (int i = 0; i < jsonArrayTablero.length(); i++) {
            JSONObject campeonJson = jsonArrayTablero.getJSONObject(i);
            int fila = campeonJson.getInt("fila");
            int columna = campeonJson.getInt("columna");
            Campeon campeon = reconstruirCampeon(campeonJson, catalogo);
            tablero.colocar(fila, columna, campeon);
        }
    }

    private static void reconstruirInventario(JSONArray jsonArrayInventario, Ejercito ejercito) {
        for (int i = 0; i < jsonArrayInventario.length(); i++) {
            JSONObject objetoJson = jsonArrayInventario.getJSONObject(i);
            Objeto objeto = reconstruirObjeto(objetoJson);
            ejercito.agregarObjeto(objeto);
        }
    }

    private static void reconstruirReserva(JSONArray jsonArrayReserva, Tienda tienda) {
        for (int i = 0; i < jsonArrayReserva.length(); i++) {
            JSONObject itemReservaJson = jsonArrayReserva.getJSONObject(i);
            String nombre = itemReservaJson.getString("nombre");
            int copias = itemReservaJson.getInt("copias");
            tienda.establecerCopiasDisponibles(nombre, copias);
        }
    }

    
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

        try {
            String contenido = Files.readString(Paths.get(ruta));
            JSONObject json = new JSONObject(contenido);
            Banco banco = new Banco(CAPACIDAD_BANCO);
            Tablero tablero = new Tablero(FILAS_TABLERO, COLUMNAS_TABLERO);
            Tienda tienda = new Tienda(catalogo, rng);
            Ejercito ejercito = new Ejercito(tienda, banco, tablero);

            int oroGuardado = json.getInt("oro");
            ejercito.agregarOro(oroGuardado);
            int nivelGuardado = json.getInt("nivel");
            for(int i = 1; i < nivelGuardado; i++) {
                ejercito.subirNivel();
            }

            JSONArray bancoJSON = json.getJSONArray("banco");
            reconstruirBanco(bancoJSON, banco, catalogo);

            JSONArray tableroJSON = json.getJSONArray("tablero");
            reconstruirTablero(tableroJSON, tablero, catalogo);

            JSONArray inventarioJSON = json.getJSONArray("inventario");
            reconstruirInventario(inventarioJSON, ejercito);

            JSONArray reservaJSON = json.getJSONArray("reserva");
            reconstruirReserva(reservaJSON, tienda);

            return ejercito;

        } catch (IOException e) {
            throw new ArchivoNoExistenteException("El archivo no existe o no pudo ser leido.");
        }
    }
}