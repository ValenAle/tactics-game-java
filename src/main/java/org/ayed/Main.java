package org.ayed;

import org.ayed.tft.Estadistica;
import org.ayed.tft.campeon.Campeon;
import org.ayed.tft.campeon.Estadisticas;
import org.ayed.tft.campeon.Rareza;
import org.ayed.tft.ejercito.Banco;
import org.ayed.tft.ejercito.Ejercito;
import org.ayed.tft.objeto.Componente;
import org.ayed.tft.rng.RNG;
import org.ayed.tft.rng.RNGConSemilla;
import org.ayed.tft.tablero.Tablero;
import org.ayed.tft.tienda.Catalogo;
import org.ayed.tft.tienda.Tienda;
import org.ayed.tft.ejercito.BancoLlenoException;
import org.ayed.tft.ejercito.OroInsuficienteException;
import org.ayed.tft.tienda.OfertaVaciaException;
import org.ayed.tft.PosicionInvalidaException;
import org.ayed.tft.ejercito.LimiteDeUnidadesException;
import org.ayed.tft.tablero.EspacioOcupadoException;
import org.ayed.tft.ejercito.ZonaNoPermitidaException;
import org.ayed.tft.objeto.Objeto;
import org.ayed.tft.campeon.ObjetosLlenosException;
import org.ayed.tft.ejercito.ArchivoNoExistenteException;
import org.ayed.tft.tienda.CampeonNoEncontradoException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Catalogo catalogo = new Catalogo();

        catalogo.agregar(crear("Garen", Rareza.COMUN, 650, 60));
        catalogo.agregar(crear("Darius", Rareza.POCO_COMUN, 700, 70));
        catalogo.agregar(crear("Ahri", Rareza.RARA, 550, 45));
        catalogo.agregar(crear("Jinx", Rareza.EPICA, 500, 75));
        catalogo.agregar(crear("Yasuo", Rareza.LEGENDARIA, 850, 85));

        RNG rng = new RNGConSemilla(48925L);

        Tienda tienda = new Tienda(catalogo, rng);

        Banco banco = new Banco(9);

        Tablero tablero = new Tablero(8, 8);

        Ejercito ejercito = new Ejercito(tienda, banco, tablero);
        ejercito.agregarOro(30);
        ejercito.agregarObjeto(new Componente("Espada B.F.", Estadistica.DANIO, 15));
        ejercito.agregarObjeto(new Componente("Cinturon de Gigante", Estadistica.VIDA, 150));
        ejercito.agregarObjeto(new Componente("Vara Innecesariamente Grande", Estadistica.MANA_MAXIMO, 20));

        Scanner entrada = new Scanner(System.in);

        int rondaActual = 1;
        boolean finDelJuego = false;

        while (!finDelJuego) {
            System.out.println("\n--- RONDA " + rondaActual + " ---");
            System.out.println("Oro actual: " + ejercito.obtenerOro());

            System.out.println("Opciones:\n"
                    + "  -Comprar(comprar)\n"
                    + "  -Vender(vender)\n"
                    + "  -Desplegar(desplegar)\n"
                    + "  -Replegar(replegar)\n"
                    + "  -Equipar(equipar)\n"
                    + "  -Refrescar(refrescar)\n"
                    + "  -Guardar(guardar)\n"
                    + "  -Cargar(cargar)\n"
                    + "  -Salir(salir)\n"
                    + "Ingrese una opcion: ");

            String comando = entrada.nextLine().trim().toLowerCase();

            switch (comando) {
                case "comprar":
                    try {
                        System.out.println("Ofertas actuales:\n");
                        for (int i = 0; i < tienda.obtenerCantidadOfertas(); i++) {
                            Campeon oferta = tienda.obtenerOferta(i);
                            if (oferta != null) {
                                System.out.println(i + ": " + oferta.obtenerNombre());
                            } else {
                                System.out.println(i + ": [Vacía / Ya comprada]");
                            }
                        }
                        System.out.println("Ingrese numero de oferta a comprar: ");
                        int oferta = entrada.nextInt();
                        entrada.nextLine(); 

                        ejercito.comprar(oferta);

                        System.out.println("¡Campeon comprado con exito!");
                    } catch (PosicionInvalidaException e) {
                        System.out.println("Error: Posicion invalida.");
                    } catch (OfertaVaciaException e) {
                        System.out.println("Error: Oferta vacia.");
                    } catch (OroInsuficienteException e) {
                        System.out.println("Error: No tiene suficiente oro para comprar.");
                    } catch (BancoLlenoException e) {
                        System.out.println("Error: El banco esta lleno.");
                    }
                    break;

                case "vender":
                    try{
                        System.out.println("Seleccione una opcion: vender en tablero (tablero) o vender en banco (banco)");
                        String opcion = entrada.nextLine().trim().toLowerCase();
                        if (opcion.equals("tablero")) {
                            System.out.println("\nOpciones de campeones del tablero:\n");
                            for (int i = 0; i < tablero.obtenerFilas(); i++) {
                                for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                                    Campeon campeon = tablero.obtener(i, j);
                                    if (campeon != null) {
                                        System.out.println("(" + i + "," + j + ")" + ": " + campeon.obtenerNombre());
                                    } else {
                                        System.out.println("(" + i + "," + j + ")" + ": [Vacío]");
                                    }
                                }
                            }
                            System.out.println("\nIngrese fila destino (4 a 7): ");
                            int fila = entrada.nextInt();
                            entrada.nextLine();

                            System.out.println("\nIngrese columna destino (0 a 7): ");
                            int columna = entrada.nextInt();
                            entrada.nextLine();

                            ejercito.venderDelTablero(fila, columna);
                            System.out.println("¡Campeon vendido con exito!");
                        } else if (opcion.equals("banco")) {
                            System.out.println("\nOpciones de campeones del banco:\n");
                            for (int i = 0; i < banco.obtenerCapacidad(); i++) {
                                Campeon campeon = banco.obtener(i);
                                if (campeon != null) {
                                    System.out.println(i + ": " + campeon.obtenerNombre());
                                } else {
                                    System.out.println(i + ": [Vacío]");
                                }
                            }
                            System.out.println("\nIngrese indice del banco (0 a 8): ");
                            int indice = entrada.nextInt();
                            entrada.nextLine();

                            ejercito.venderDelBanco(indice);
                            System.out.println("¡Campeon vendido con exito!");
                        } else {
                            System.out.println("Opcion invalida.");
                        }
                    } catch (PosicionInvalidaException e) {
                        System.out.println("Error: Posicion invalida.");
                    } catch (ZonaNoPermitidaException e) {
                        System.out.println("Error: Zona no permitida.");
                    }   
                    break;

                case "desplegar":
                    try {
                        System.out.println("Opciones de despliegue:\n");
                        for (int i = 0; i < banco.obtenerCapacidad(); i++) {
                            Campeon campeon = banco.obtener(i);
                            if (campeon != null) {
                                System.out.println(i + ": " + campeon.obtenerNombre());
                            } else {
                                System.out.println(i + ": [Vacío / Ya desplegado]");
                            }
                        }
                        System.out.println("Ingrese numero de campeon a desplegar: ");
                        int campeon = entrada.nextInt();
                        entrada.nextLine();

                        System.out.println("\nIngrese fila destino (4 a 7): ");
                        int fila = entrada.nextInt();
                        entrada.nextLine();

                        System.out.println("\nIngrese columna destino (0 a 7): ");
                        int columna = entrada.nextInt();
                        entrada.nextLine();

                        ejercito.desplegar(campeon, fila, columna);

                        System.out.println("¡Campeon desplegado con exito!");

                    } catch (PosicionInvalidaException e) {
                        System.out.println("Error: Posicion invalida.");
                    } catch (ZonaNoPermitidaException e) {
                        System.out.println("Error: Esta posicion no esta permitida para desplegar campeones.");
                    } catch (EspacioOcupadoException e) {
                        System.out.println("Error: Ya hay un campeon en esa posicion.");
                    } catch (LimiteDeUnidadesException e) {
                        System.out.println("Error: Ya tiene la cantidad maxima de campeones desplegados.");
                    }
                    break;

                case "replegar":
                    try {
                        System.out.println("Opciones de repliegue:\n");
                        for (int i = 0; i < tablero.obtenerFilas(); i++) {
                            for (int j = 0; j < tablero.obtenerColumnas(); j++) {
                                Campeon campeon = tablero.obtener(i, j);
                                if (campeon != null) {
                                    System.out.println("(" + i + "," + j + ")" + ": " + campeon.obtenerNombre());
                                } else {
                                    System.out.println("(" + i + "," + j + ")" + ": [Vacío]");
                                }
                            }
                        }
                        System.out.println("\nIngrese fila origen (4 a 7): ");
                        int fila = entrada.nextInt();
                        entrada.nextLine();

                        System.out.println("\nIngrese columna origen (0 a 7): ");
                        int columna = entrada.nextInt();
                        entrada.nextLine();

                        ejercito.replegar(fila, columna);

                        System.out.println("¡Campeon replegado con exito!");

                    } catch (PosicionInvalidaException e) {
                        System.out.println("Error: Posicion invalida.");
                    } catch (ZonaNoPermitidaException e) {
                        System.out.println("Error: La posicion no pertenece a la mitad del jugador");
                    } catch (BancoLlenoException e) {
                        System.out.println("Error: El banco esta lleno.");
                    }
                    break;

                case "equipar":
                    try {
                        System.out.println("Objetos disponibles para equipar:\n");
                        int disponibles = 0;
                        for (int i = 0; i < ejercito.obtenerCantidadObjetos(); i++) {
                            Objeto objeto = ejercito.obtenerObjeto(i);
                            if (objeto != null) {
                                System.out.println(i + ": " + objeto.obtenerNombre());
                                disponibles++;
                            }
                        }
                        if (disponibles == 0) {
                            System.out.println("No hay objetos disponibles para equipar.");
                            break;
                        }

                        System.out.println("Ingrese numero de objeto a equipar: ");
                        int indiceObjeto = entrada.nextInt();
                        entrada.nextLine();

                        System.out.print("Ingrese fila del campeon (4 a 7): ");
                        int fila = entrada.nextInt();
                        entrada.nextLine();
                        
                        System.out.print("Ingrese columna del campeon (0 a 7): ");
                        int columna = entrada.nextInt();
                        entrada.nextLine();

                        ejercito.equiparDesdeInventario(indiceObjeto, fila, columna);

                        System.out.println("¡Objeto equipado con exito!");

                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: Entrada invalida.");
                    } catch (ObjetosLlenosException e) {
                        System.out.println("Error: El campeon ya tiene la cantidad maxima de objetos equipados.");
                    }
                    break;

                case "refrescar":
                    try {
                        System.out.println("Refrescando tienda...");
                        ejercito.refrescarTienda();
                        System.out.println("Tienda refrescada con exito!\nOfertas actuales:");
                        for (int i = 0; i < tienda.obtenerCantidadOfertas(); i++) {
                            Campeon of = tienda.obtenerOferta(i);
                            System.out.println("  [" + i + "] " + (of != null ? of.obtenerNombre() : "[Vacia]"));
                        }
                    } catch (OroInsuficienteException e) {
                        System.out.println("Error: No tiene suficiente oro para refrescar.");
                    }
                    break;

                case "guardar":
                    try {
                        System.out.print("Ingrese nombre del archivo: ");
                        String nombreArchivo = entrada.nextLine().trim();
                        ejercito.guardar(nombreArchivo);
                        System.out.println("Juego guardado correctamente.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error al guardar: ruta invalida.");
                    }
                    break;

                case "cargar":
                    try {
                        System.out.print("Ingrese nombre del archivo: ");
                        String nombreArchivo = entrada.nextLine().trim();
                        ejercito = Ejercito.cargar(nombreArchivo, catalogo, rng);
                        System.out.println("Juego cargado correctamente.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error al cargar: ruta invalida.");
                    } catch (ArchivoNoExistenteException e) {
                        System.out.println("Error al cargar: el archivo no existe.");
                    } catch (CampeonNoEncontradoException e) {
                        System.out.println("Error al cargar: el campeon no se encontro en el catalogo.");
                    }
                    break;

                case "salir":
                    System.out.println("Salir del juego");
                    finDelJuego = true;
                    break;

                default:
                    System.out.println("Opcion invalida.");
            }
        }

        System.out.println("\n--- JUEGO TERMINADO ---");
        System.out.println("Oro final: " + ejercito.obtenerOro());
        entrada.close();
    }

    private static Campeon crear(String nombre, Rareza rareza, int vida, int danio) {
        return new Campeon(nombre, rareza, new Estadisticas(vida, danio, 1, 1, 100, 20));
    }
}
