package org.ayed.tda.diccionario;

import org.ayed.tda.comparador.Comparador;
import org.ayed.tda.lista.Cola;
import org.ayed.tda.lista.Lista;
import org.ayed.tda.tupla.Tupla;

/**
 * Diccionario asociativo (clave, valor) que mantiene
 * el orden de los datos en base a su clave y al
 * comparador utilizado. Está implementado con un
 * árbol binario de búsqueda no balanceado.
 *
 * @param <C> El tipo de dato de la clave.
 *            Este tipo debe ser comparable.
 * @param <V> El tipo de dato del valor.
 *            Este tipo no necesita ser comparable obligatoriamente,
 *            pero puede ser útil para el usuario si se decide
 *            implementar métodos para consultar si un valor está
 *            en el diccionario.
 */
public class DiccionarioOrdenado<C, V> {
    private Nodo<C, V> raiz;
    private Comparador<C> comparador;
    private int cantidadDatos;

    /**
     * Constructor.
     *
     * @param comparador Comparador a utilizar.
     *                   No puede ser nulo.
     * @throws ExcepcionDiccionario si el comparador es nulo.
     */
    public DiccionarioOrdenado(Comparador<C> comparador) {
        if (comparador == null) {
            throw new ExcepcionDiccionario("El comparador no puede ser nulo.");
        }
        this.raiz = null;
        this.comparador = comparador;
        this.cantidadDatos = 0;
    }

    /**
     * Constructor de copia de DiccionarioOrdenado.
     * <p>
     * TIP: Implementar un método que clone un subárbol.
     *
     * @param diccionarioOrdenado Diccionario a copiar.
     *                            No puede ser nulo.
     * @throws ExcepcionDiccionario si el diccionario es nulo.
     */
    public DiccionarioOrdenado(DiccionarioOrdenado<C, V> diccionarioOrdenado) {
        if (diccionarioOrdenado == null) {
            throw new ExcepcionDiccionario("El diccionario no puede ser nulo.");
        }

        this.comparador = diccionarioOrdenado.comparador;
        this.cantidadDatos = diccionarioOrdenado.cantidadDatos;
        this.raiz = clonarSubarbol(diccionarioOrdenado.raiz);
    }

    /**
     * Crea una copia de un subárbol.
     * 
     * @param nodo Nodo inicial.
     * @return una copia del subárbol.
     */
    private Nodo<C, V> clonarSubarbol(Nodo<C, V> nodo) {
        if (nodo == null) {
            return null;
        }

        Nodo<C, V> nodoCopia = new Nodo<>(nodo.clave, nodo.valor);

        nodoCopia.hijoIzquierdo = clonarSubarbol(nodo.hijoIzquierdo);
        if (nodoCopia.hijoIzquierdo != null) {
            nodoCopia.hijoIzquierdo.padre = nodoCopia;
        }

        nodoCopia.hijoDerecho = clonarSubarbol(nodo.hijoDerecho);
        if (nodoCopia.hijoDerecho != null) {
            nodoCopia.hijoDerecho.padre = nodoCopia;
        }
        
        return nodoCopia;
    }

    /**
     * Obtiene el sucesor inmediato del nodo.
     *
     * @param nodo Nodo inicial.
     * @return el sucesor inmediato.
     */
    private Nodo<C, V> obtenerSucesorInmediato(Nodo<C, V> nodo) {
        Nodo<C, V> actual = nodo.hijoDerecho;
        while (actual.hijoIzquierdo != null) {
            actual = actual.hijoIzquierdo;
        }
        return actual;
    }

    /**
     * Agrega un mapeo {clave, valor} al diccionario.
     * Si ya existía la clave en el diccionario, reemplaza
     * el valor anterior y lo devuelve.
     *
     * @param clave Clave a agregar.
     * @param valor Valor a agregar.
     * @return el valor anterior. Si no había un valor
     * anterior, devuelve null.
     */
    public V agregar(C clave, V valor) {
        V valorAnterior = null;
        Nodo<C, V> actual;
        boolean insertado = false;
        int comparacion;

        if (vacio()) {
            this.raiz = new Nodo<>(clave, valor);
            this.cantidadDatos++;
        } else {
            actual = this.raiz;

            while (!insertado) {
                comparacion = this.comparador.comparar(clave, actual.clave);

                if (comparacion > 0) {
                    if (actual.hijoDerecho == null) {
                        actual.hijoDerecho = new Nodo<>(clave, valor, actual);
                        this.cantidadDatos++;
                        insertado = true;
                    } else {
                        actual = actual.hijoDerecho;
                    }
                } else if (comparacion < 0) {
                    if (actual.hijoIzquierdo == null) {
                        actual.hijoIzquierdo = new Nodo<>(clave, valor, actual);
                        this.cantidadDatos++;
                        insertado = true;
                    } else {
                        actual = actual.hijoIzquierdo;
                    }
                } else {
                    valorAnterior = actual.valor;
                    actual.valor = valor;
                    insertado = true;
                }
            }
        }
        return valorAnterior;
    }

    /**
     * Elimina un mapeo {clave, valor} del diccionario,
     * si existe. Si no existe, el diccionario queda en
     * el mismo estado.
     * <p>
     * NOTA: Para eliminar nodos interiores, se utiliza
     * el sucesor inmediato.
     *
     * @param clave Clave a eliminar.
     * @return el valor eliminado. Si no se eliminó
     * un valor, devuelve null.
     */
    public V eliminar(C clave) {
        V valorEliminado = null;
        Nodo<C, V> nodoActual;
        boolean eliminado = false;
        int comparacion;
        Nodo<C, V> nodoPadre;
        Nodo<C,V> hijo;
        Nodo<C,V> sucesor;
        Nodo<C,V> hijoSucesor;
        Nodo<C, V> padreSucesor;

        if (clave != null || this.raiz != null) {
            nodoActual = this.raiz;
        
            while (nodoActual != null && !eliminado) {
                comparacion = this.comparador.comparar(clave, nodoActual.clave);

                if (comparacion == 0) {
                    valorEliminado = nodoActual.valor;

                    if (nodoActual.hijoDerecho == null && nodoActual.hijoIzquierdo == null) {
                        nodoPadre = nodoActual.padre;
                    
                        if (nodoPadre == null) {
                            this.raiz = null;
                        } else if (nodoPadre.hijoIzquierdo == nodoActual) {
                            nodoPadre.hijoIzquierdo = null;
                        } else {
                            nodoPadre.hijoDerecho = null;
                        }


                } else if (nodoActual.hijoDerecho == null || nodoActual.hijoIzquierdo == null) {
                    hijo = null;
                    if (nodoActual.hijoIzquierdo != null) {
                        hijo = nodoActual.hijoIzquierdo;
                    } else {
                        hijo = nodoActual.hijoDerecho;
                    }

                    nodoPadre = nodoActual.padre;

                    if (nodoPadre == null) {
                        this.raiz = hijo;
                    } else if (nodoActual == nodoPadre.hijoIzquierdo) {
                        nodoPadre.hijoIzquierdo = hijo;
                    } else {
                        nodoPadre.hijoDerecho = hijo;
                    }

                    hijo.padre = nodoPadre;

                } else {
                    sucesor = obtenerSucesorInmediato(nodoActual);
                    nodoActual.valor = sucesor.valor;
                    nodoActual.clave = sucesor.clave;
                    
                    hijoSucesor = sucesor.hijoDerecho;
                    padreSucesor = sucesor.padre;

                    if (padreSucesor.hijoIzquierdo == sucesor) {
                        padreSucesor.hijoIzquierdo = hijoSucesor;
                    } else {
                        padreSucesor.hijoDerecho = hijoSucesor;
                    }
                    
                    if (hijoSucesor != null) {
                        hijoSucesor.padre = padreSucesor;
                    }
                }

                this.cantidadDatos--;
                eliminado = true;

            } else if (comparacion < 0) {
                nodoActual = nodoActual.hijoIzquierdo;

            } else {
                nodoActual = nodoActual.hijoDerecho;
            }
          }
        }
        return valorEliminado;
    }

    /**
     * Obtiene un mapeo {clave, valor} del diccionario,
     * si existe.
     *
     * @param clave Clave a buscar.
     * @return el valor buscado. Si no existe, devuelve
     * null.
     */
    public V obtenerValor(C clave) {
        V valorBuscado = null;
        Nodo<C, V> nodoActual;
        boolean encontrado = false;
        int comparacion;

        if (clave != null) {
            nodoActual = this.raiz;

            while (nodoActual != null && !encontrado) {
                comparacion = this.comparador.comparar(clave, nodoActual.clave);

                if (comparacion == 0) {
                    valorBuscado = nodoActual.valor;
                    encontrado = true;
                } else if (comparacion < 0) {
                    nodoActual = nodoActual.hijoIzquierdo;
                } else {
                    nodoActual = nodoActual.hijoDerecho;
                }
            }
        }
        
        return valorBuscado;
    }

    /**
     * Devuelve el recorrido inorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> inorder() {
        Lista<Tupla<C, V>> resultado = new Lista<>();
        inorderAuxiliar(this.raiz, resultado); 
        return resultado;
    }

    /**
     * Busca los nodos hijos, despues la raiz y por ultimo sus nodos.
     *
     * @param nodo el nodo raíz del subárbol.
     * @param resultado lista donde se guardan los valores.
     */
    private void inorderAuxiliar(Nodo<C, V> nodo, Lista<Tupla<C, V>> resultado) {
        if (nodo == null) {
            return;
        }

        inorderAuxiliar(nodo.hijoIzquierdo, resultado);
        resultado.agregar(new Tupla<>(nodo.clave, nodo.valor));
        inorderAuxiliar(nodo.hijoDerecho, resultado);
    }

    /**
     * Devuelve el recorrido preorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> preorder() {
        Lista<Tupla<C, V>> resultado = new Lista<>();
        preorderAuxiliar(this.raiz, resultado); 
        return resultado;
    }

    /**
     * Busca la raíz del subárbol y luego sus hijos.
     *
     * @param nodo el nodo raíz del subárbol.
     * @param resultado lista donde se guardan los valores.
     */
    private void preorderAuxiliar(Nodo<C, V> nodo, Lista<Tupla<C, V>> resultado) {
        if (nodo == null) {
            return;
        }

        resultado.agregar(new Tupla<>(nodo.clave, nodo.valor));
        preorderAuxiliar(nodo.hijoIzquierdo, resultado);
        preorderAuxiliar(nodo.hijoDerecho, resultado);
    }
    
   /**
     * Devuelve el recorrido postorder del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> postorder() {
        Lista<Tupla<C, V>> resultado = new Lista<>();
        postorderAuxiliar(this.raiz, resultado); 
        return resultado;
    }

    /**
     * Busca los nodos hijos y por último la raíz.
     *
     * @param nodo el nodo raíz del subárbol.
     * @param resultado lista donde se guardan los valores.
     */
    private void postorderAuxiliar(Nodo<C, V> nodo, Lista<Tupla<C, V>> resultado) {
        if (nodo == null) {
            return;
        }

        postorderAuxiliar(nodo.hijoIzquierdo, resultado);
        postorderAuxiliar(nodo.hijoDerecho, resultado);
        resultado.agregar(new Tupla<>(nodo.clave, nodo.valor));
    }

    /**
     * Devuelve el recorrido en ancho del árbol.
     *
     * @return el recorrido.
     */
    public Lista<Tupla<C, V>> ancho() {
        Lista<Tupla<C, V>> resultado = new Lista<>();
        Cola<Nodo<C, V>> cola = new Cola<>();
        Nodo<C, V> nodo;

        if (this.raiz != null) {
            cola.agregar(this.raiz);
        }

        while (!cola.vacio()) {
            nodo = cola.siguiente();
            cola.eliminar();

            resultado.agregar(new Tupla<>(nodo.clave, nodo.valor));

            if (nodo.hijoIzquierdo != null) {
                cola.agregar(nodo.hijoIzquierdo);
            }

            if (nodo.hijoDerecho != null) {
                cola.agregar(nodo.hijoDerecho);
            }
        }
        return resultado;
    }

    /**
     * Obtiene el tamaño del diccionario.
     *
     * @return el tamaño del diccionario.
     */
    public int tamanio() {
        return this.cantidadDatos;
    }

    /**
     * Evalúa si el diccionario está vacío.
     *
     * @return true si el diccionario está vacío.
     */
    public boolean vacio() {
        return this.cantidadDatos == 0;
    }
}
