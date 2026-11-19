package org.ayed.tft.ejercito;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.ayed.tda.vector.VectorDinamico;
import org.ayed.tft.Estadistica;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.objeto.ObjetoCombinado;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.Tienda;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Gestor de persistencia y recuperación de partidas en formato JSON.
 * <p>
 * Coordina la serialización a disco del estado completo del juego (oro, nivel,
 * campeones del banco y del tablero con sus estrellas y objetos, inventario y
 * reserva de la tienda) y la reconstrucción íntegra de un {@link Ejercito} a partir
 * de dicho archivo.
 */
public class ManejoArchivos {
    private static final int CANTIDAD_OBJETOS_MAX = 5;
    private static final int CAPACIDAD_BANCO = 9;
    private static final int FILAS_TABLERO = 8;
    private static final int COLUMNAS_TABLERO = 8;
    private static final int ESPACIOS_JSON = 2;

    /**
     * Convierte un objeto a su representación en formato JSONObject.
     *
     * @param objeto Objeto a serializar.
     * @return el JSONObject con los datos del objeto, o null si el objeto es nulo.
     */
    private static JSONObject armarJSONObjeto(Objeto objeto) {
        JSONObject jsonObjeto = null;
        ObjetoCombinado combinado;
        Estadistica[] estadisticas;
        if (objeto != null) {
            jsonObjeto = new JSONObject();
            jsonObjeto.put("nombre", objeto.obtenerNombre());
            if (objeto instanceof ObjetoCombinado) {
                combinado = (ObjetoCombinado) objeto;
                jsonObjeto.put("primero", armarJSONObjeto(combinado.obtenerPrimero()));
                jsonObjeto.put("segundo", armarJSONObjeto(combinado.obtenerSegundo()));
            } else {
                estadisticas = Estadistica.values();
                for (int i = 0; i < estadisticas.length; i++) {
                    if (objeto.obtenerBonificacion(estadisticas[i]) != 0) {
                        jsonObjeto.put("estadistica", estadisticas[i].toString());
                        jsonObjeto.put("bonificacion", objeto.obtenerBonificacion(estadisticas[i]));
                    }
                }
            }
        }
        return jsonObjeto;
    }

    /**
     * Convierte la lista de objetos equipados de un campeón a un JSONArray.
     *
     * @param campeon Campeón cuyos objetos equipados se van a serializar.
     * @return un JSONArray con los objetos serializados, o null si el campeón es nulo.
     */
    private static JSONArray armarJSONObjetos(Campeon campeon) {
        JSONArray jsonObjetos = null;
        if (campeon != null) {
            jsonObjetos = new JSONArray();
            for (int i = 0; i < campeon.obtenerCantidadObjetos(); i++) {
                jsonObjetos.put(armarJSONObjeto(campeon.obtenerObjeto(i)));
            }
        }
        return jsonObjetos;
    }

    /**
     * Convierte un campeón a su representación en formato JSONObject, incluyendo
     * su nombre, cantidad de estrellas y objetos equipados.
     *
     * @param campeon Campeón a serializar.
     * @return el JSONObject con los datos del campeón, o null si el campeón es nulo.
     */
    private static JSONObject armarJSONCampeon(Campeon campeon) {
        JSONObject jsonCampeon = null;
        if (campeon != null) {
            jsonCampeon = new JSONObject();
            jsonCampeon.put("nombre", campeon.obtenerNombre());
            jsonCampeon.put("estrellas", campeon.obtenerEstrellas());
            jsonCampeon.put("objetos", armarJSONObjetos(campeon));
        }
        return jsonCampeon;
    }

    /**
     * Serializa los campeones que ocupan posiciones en el banco del ejército.
     *
     * @param ejercito Ejército cuyo banco se va a serializar.
     * @return un JSONArray con los campeones del banco y sus índices de posición.
     */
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

    /**
     * Serializa los campeones desplegados en el tablero del ejército.
     *
     * @param ejercito Ejército cuyo tablero se va a serializar.
     * @return un JSONArray con los campeones desplegados y sus coordenadas (fila, columna).
     */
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

    /**
     * Serializa los objetos sin equipar presentes en el inventario del ejército.
     *
     * @param ejercito Ejército cuyo inventario se va a serializar.
     * @return un JSONArray con los objetos del inventario.
     */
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

    /**
     * Serializa la cantidad de copias disponibles en la reserva de la tienda para cada campeón.
     *
     * @param tienda Tienda cuya reserva se va a serializar.
     * @return un JSONArray con los nombres de los campeones y sus copias restantes.
     */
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

    /**
     * Guarda el estado completo de una partida en un archivo con formato JSON.
     *
     * @param ruta     Ruta del archivo a escribir.
     *                 No puede ser nula ni vacía.
     * @param ejercito Ejército cuyo estado se va a guardar.
     * @param tienda   Tienda asociada a la partida.
     * @throws IllegalArgumentException si la ruta es nula o vacía.
     * @throws RuntimeException         si ocurre un error de entrada/salida al escribir el archivo.
     */
    public static void guardar(String ruta, Ejercito ejercito, Tienda tienda) {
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

    /**
     * Reconstruye un objeto a partir de su representación en formato JSONObject.
     *
     * @param jsonObjeto JSONObject con los datos del objeto.
     * @return el objeto reconstruido.
     */
    private static Objeto reconstruirObjeto(JSONObject jsonObjeto) {
        String nombre = jsonObjeto.getString("nombre");
        Objeto objeto;
        Componente primero;
        Componente segundo;
        String estadistica;
        int bonificacion;
        if (jsonObjeto.has("primero")) {
            primero = (Componente) reconstruirObjeto(jsonObjeto.getJSONObject("primero"));
            segundo = (Componente) reconstruirObjeto(jsonObjeto.getJSONObject("segundo"));
            objeto = new ObjetoCombinado(nombre, primero, segundo);
        } else {
            estadistica = jsonObjeto.getString("estadistica");
            bonificacion = jsonObjeto.getInt("bonificacion");
            objeto = new Componente(nombre, Estadistica.valueOf(estadistica), bonificacion);
        }
        return objeto;
    }

    /**
     * Reconstruye un vector dinámico de objetos a partir de un JSONArray.
     *
     * @param jsonArrayObjetos JSONArray con los objetos en formato JSON.
     * @return un vector dinámico con los objetos reconstruidos.
     */
    private static VectorDinamico<Objeto> reconstruirObjetos(JSONArray jsonArrayObjetos) {
        VectorDinamico<Objeto> objetos = new VectorDinamico<>();
        for (int i = 0; i < jsonArrayObjetos.length(); i++) {
            objetos.agregar(reconstruirObjeto(jsonArrayObjetos.getJSONObject(i)));
        }
        return objetos;
    }

    /**
     * Reconstruye un campeón a partir de un JSONObject, aplicando sus estrellas y equipándole sus objetos.
     *
     * @param jsonCampeon JSONObject con los datos del campeón.
     * @param catalogo    Catálogo con las definiciones base de los campeones.
     * @return el campeón reconstruido.
     * @throws CampeonNoEncontradoException si el nombre del campeón no figura en el catálogo.
     */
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

    /**
     * Reconstruye y coloca los campeones en el banco según los datos del JSONArray.
     *
     * @param jsonArrayBanco JSONArray con los campeones del banco.
     * @param banco          Banco donde se colocarán los campeones.
     * @param catalogo       Catálogo para resolver los campeones guardados.
     */
    private static void reconstruirBanco(JSONArray jsonArrayBanco, Banco banco, Catalogo catalogo) {
        for (int i = 0; i < jsonArrayBanco.length(); i++) {
            JSONObject campeonJson = jsonArrayBanco.getJSONObject(i);
            int posicion = campeonJson.getInt("posicion");
            Campeon campeon = reconstruirCampeon(campeonJson, catalogo);
            banco.colocarPosicion(posicion, campeon);
        }
    }

    /**
     * Reconstruye y coloca los campeones en el tablero según las coordenadas guardadas en el JSONArray.
     *
     * @param jsonArrayTablero JSONArray con los campeones del tablero.
     * @param tablero          Tablero donde se colocarán los campeones.
     * @param catalogo         Catálogo para resolver los campeones guardados.
     */
    private static void reconstruirTablero(JSONArray jsonArrayTablero, Tablero tablero, Catalogo catalogo) {
        for (int i = 0; i < jsonArrayTablero.length(); i++) {
            JSONObject campeonJson = jsonArrayTablero.getJSONObject(i);
            int fila = campeonJson.getInt("fila");
            int columna = campeonJson.getInt("columna");
            Campeon campeon = reconstruirCampeon(campeonJson, catalogo);
            tablero.colocar(fila, columna, campeon);
        }
    }

    /**
     * Reconstruye y agrega los objetos al inventario del ejército según el JSONArray.
     *
     * @param jsonArrayInventario JSONArray con los objetos del inventario.
     * @param ejercito            Ejército a cuyo inventario se incorporarán los objetos.
     */
    private static void reconstruirInventario(JSONArray jsonArrayInventario, Ejercito ejercito) {
        for (int i = 0; i < jsonArrayInventario.length(); i++) {
            JSONObject objetoJson = jsonArrayInventario.getJSONObject(i);
            Objeto objeto = reconstruirObjeto(objetoJson);
            ejercito.agregarObjeto(objeto);
        }
    }

    /**
     * Restaura las copias disponibles en la reserva de la tienda según el JSONArray.
     *
     * @param jsonArrayReserva JSONArray con las copias de cada campeón.
     * @param tienda           Tienda en la que se establecerán las cantidades de copias.
     */
    private static void reconstruirReserva(JSONArray jsonArrayReserva, Tienda tienda) {
        for (int i = 0; i < jsonArrayReserva.length(); i++) {
            JSONObject itemReservaJson = jsonArrayReserva.getJSONObject(i);
            String nombre = itemReservaJson.getString("nombre");
            int copias = itemReservaJson.getInt("copias");
            tienda.establecerCopiasDisponibles(nombre, copias);
        }
    }

    /**
     * Reconstruye un ejército y su tienda a partir de un archivo guardado en formato JSON.
     *
     * @param ruta     Ruta del archivo a leer.
     *                 No puede ser nula ni vacía y debe existir.
     * @param catalogo Catálogo con el que se resuelven los campeones guardados.
     *                 No puede ser nulo.
     * @param rng      Fuente de aleatoriedad para la tienda reconstruida.
     *                 No puede ser nula.
     * @return el ejército reconstruido con todo su estado original.
     * @throws IllegalArgumentException     si algún parámetro es nulo, o la ruta es vacía.
     * @throws ArchivoNoExistenteException  si el archivo no existe o no puede leerse.
     * @throws CampeonNoEncontradoException si el archivo menciona un campeón que no está en el catálogo.
     */
    public static Ejercito cargar(String ruta, Catalogo catalogo, RNG rng) {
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

        /**
     * Guarda el número de ronda en el archivo JSON de la partida.
     *
     * @param ruta  Ruta del archivo.
     * @param ronda Número de ronda a guardar.
     */
    public static void guardarRonda(String ruta, int ronda) {
        String contenido;
        JSONObject json;
        BufferedWriter escritor;
        try {
            contenido = Files.readString(Paths.get(ruta));
            json = new JSONObject(contenido);
            json.put("ronda", ronda);
            escritor = new BufferedWriter(new FileWriter(ruta));
            try {
                escritor.write(json.toString(ESPACIOS_JSON));
            } finally {
                escritor.close();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la ronda: " + e.getMessage());
        }
    }

        /**
     * Guarda el número de ronda en el archivo JSON de la partida.
     *
     * @param ruta  Ruta del archivo.
     * @param ronda Número de ronda a guardar.
     */
    public static void guardarRonda(String ruta, int ronda) {
        String contenido;
        JSONObject json;
        BufferedWriter escritor;
        try {
            contenido = Files.readString(Paths.get(ruta));
            json = new JSONObject(contenido);
            json.put("ronda", ronda);
            escritor = new BufferedWriter(new FileWriter(ruta));
            try {
                escritor.write(json.toString(ESPACIOS_JSON));
            } finally {
                escritor.close();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la ronda: " + e.getMessage());
        }
    }

    /**
     * Guarda el número de ronda en el archivo JSON de la partida.
     *
     * @param ruta  Ruta del archivo.
     * @param ronda Número de ronda a guardar.
     */
    public static void guardarRonda(String ruta, int ronda) {
        try {
            String contenido = Files.readString(Paths.get(ruta));
            JSONObject json = new JSONObject(contenido);
            json.put("ronda", ronda);
            BufferedWriter escritor = new BufferedWriter(new FileWriter(ruta));
            try {
                escritor.write(json.toString(ESPACIOS_JSON));
            } finally {
                escritor.close();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la ronda: " + e.getMessage());
        }
    }

    /**
     * Obtiene el número de ronda guardado en el archivo, o devuelve el valor por defecto si no existe.
     *
     * @param ruta            Ruta del archivo.
     * @param valorPorDefecto Valor a devolver si la ronda no está guardada.
     * @return el número de ronda leído o el valor por defecto.
     */
    public static int cargarRonda(String ruta, int valorPorDefecto) {
        try {
            String contenido = Files.readString(Paths.get(ruta));
            JSONObject json = new JSONObject(contenido);
            if (json.has("ronda")) {
                int ronda = json.getInt("ronda");
            } else {
                ronda = valorPorDefecto;
            }
        } catch (Exception e) {
            ronda = valorPorDefecto;
        }
        return ronda;
    }
}