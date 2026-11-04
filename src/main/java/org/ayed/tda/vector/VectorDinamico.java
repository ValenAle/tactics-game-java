package org.ayed.tda.vector;

/**
 * Implementación de un Vector Dinámico.
 * <p>
 * Esta estructura de datos crece automáticamente cuando se llena y libera memoria
 * cuando se vacía significativamente. Permite acceso aleatorio, inserción y
 * eliminación de elementos.
 * <p>
 * Los métodos que modifican la estructura del vector (como {@link #agregar(Object, int)} y
 * {@link #eliminar(int)}) desplazan los elementos según sea necesario.
 *
 * @param <T> Tipo de dato a almacenar en el vector.
 */
public class VectorDinamico<T> {
    // La capacidad inicial NO se puede cambiar.
    private static final int CAPACIDAD_INICIAL = 0;
    private T[] datos;
    private int cantidadElementos;

    /**
     * Constructor de Vector.
     * Inicializa un vector con capacidad inicial 0.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico() {
        this.datos = (T[]) new Object[CAPACIDAD_INICIAL];
        this.cantidadElementos = 0;
    }

    /**
     * Constructor de copia de Vector.
     *
     * @param otro Vector a copiar.
     * @throws IllegalArgumentException si el vector a copiar es nulo.
     */
    @SuppressWarnings("unchecked")
    public VectorDinamico(VectorDinamico<T> otro) {
        if (otro == null) {
            throw new IllegalArgumentException("El vector a copiar no puede ser nulo.");
        }
        this.datos = (T[]) new Object[otro.capacidad()];
        this.cantidadElementos = otro.cantidadElementos;
        for (int i = 0; i < otro.cantidadElementos; i++) {
            this.datos[i] = otro.datos[i];
        }
    }

   /**
    * Redimensiona la capacidad del vector
    * @param nuevaCapacidad capacidad a redimensionar
    */
    @SuppressWarnings("unchecked")
    private void redimensionar(int nuevaCapacidad) {
        T[] nuevoVector = (T[]) new Object[nuevaCapacidad];
        for (int i = 0; i < cantidadElementos; i++) {
            nuevoVector[i] = this.datos[i];
        }
        this.datos = nuevoVector;
    }

    /**
     * Agrega un dato al final del vector.
     * <p>
     * Si el vector está lleno, aumenta su capacidad.
     *
     * @param dato Dato a agregar.
     */
    public void agregar(T dato) {
        if (cantidadElementos < capacidad()){
            this.datos[this.cantidadElementos] = dato;
            this.cantidadElementos++;
        }else {
            int nuevaCapacidad;
            if (capacidad() == 0){
                nuevaCapacidad = 1;
            } else {
                nuevaCapacidad = capacidad() * 2;
            }
            redimensionar(nuevaCapacidad);
            this.agregar(dato);
        }
    }

    /**
     * Agrega un dato al vector en el índice indicado, desplazando los elementos posteriores.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = new Vector<>();
     * v.agregar(1); v.agregar(3); // [1, 3]
     * v.agregar(2, 1);            // [1, 2, 3]
     * }
     * </pre>
     *
     * @param dato   Dato a agregar.
     * @param indice Índice en el que se inserta el dato.
     *               Debe estar entre 0 y el tamaño lógico del vector (inclusive).
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor que el tamaño lógico.
     */
    public void agregar(T dato, int indice) {
        if (indice < 0 || indice > tamanio()){
            throw new IndiceFueraDeRangoException("El indice no es valido");
        }
        if (cantidadElementos < capacidad()){
            for (int i = cantidadElementos; i > indice; i--){
                datos[i] = datos[i-1];
            }
            datos[indice] = dato;
            cantidadElementos++;
        } else {
            int nuevaCapacidad;
            if (capacidad() == 0){
                nuevaCapacidad = 1;
            } else {
                nuevaCapacidad = capacidad() * 2;
            }
            redimensionar(nuevaCapacidad);
            this.agregar(dato, indice);
        }
    }

    /**
     * Elimina el último dato del vector.
     * <p>
     * Reduce la capacidad del vector si es necesario, dependiendo de la estrategia.
     *
     * @return el dato eliminado.
     * @throws VectorVacioException si el vector está vacío.
     */
    public T eliminar() {
        if (vacio()) {
            throw new VectorVacioException("El vector esta vacio");
        }
        T datoEliminado = this.datos[this.cantidadElementos - 1];
        this.datos[this.cantidadElementos - 1] = null;
        this.cantidadElementos--;
        if (tamanio() > 0 && tamanio() < capacidad() / 2){
            this.redimensionar(capacidad() / 2);
        }
        return datoEliminado;
    }

    /**
     * Elimina el dato del vector en el índice indicado, desplazando los elementos posteriores.
     * <p>
     * Ejemplo:
     * <pre>
     * {@code
     * Vector<Integer> v = ...; // [1, 2, 3]
     * v.eliminar(1);           // [1, 3]
     * }
     * </pre>
     *
     * @param indice Índice del dato a eliminar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato eliminado.
     * @throws VectorVacioException        si el vector está vacío.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T eliminar(int indice) {
        if (vacio()) {
            throw new VectorVacioException("El vector esta vacio");
        }
        if (indice < 0 || indice >= tamanio()) {
            throw new IndiceFueraDeRangoException("El indice no es valido");
        }
        T datoEliminado = this.datos[indice];
        for (int i = indice; i < cantidadElementos - 1; i++){
            this.datos[i] = this.datos[i+1];
        }
        this.datos[this.cantidadElementos - 1] = null;
        this.cantidadElementos--;
        if (tamanio() > 0 && tamanio() < capacidad() / 2){
            this.redimensionar(capacidad() / 2);
        }
        return datoEliminado;
    }

    /**
     * Obtiene el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a obtener.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @return el dato en el índice indicado.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio()) {
            throw new IndiceFueraDeRangoException("El indice no es valido");
        }
        return this.datos[indice];
    }

    /**
     * Modifica el dato del vector en el índice indicado.
     *
     * @param indice Índice del dato a modificar.
     *               Debe estar entre 0 y tamaño lógico - 1.
     * @param dato   Nuevo dato.
     * @throws IndiceFueraDeRangoException si el índice es menor a 0 o mayor o igual al tamaño lógico.
     */
    public void cambiar(int indice, T dato) {
        if (indice < 0 || indice >= tamanio()) {
            throw new IndiceFueraDeRangoException("El indice no es valido");
        }
        this.datos[indice] = dato;
    }

    /**
     * Obtiene el tamaño lógico del vector (cantidad de elementos almacenados).
     *
     * @return el tamaño del vector.
     */
    public int tamanio() {
        return this.cantidadElementos;
    }

    /**
     * Obtiene el tamaño físico actual del vector (capacidad).
     * <p>
     * NOTA: Este método es únicamente para probar el comportamiento dinámico.
     *
     * @return la capacidad actual del vector.
     */
    public int capacidad() {
        return datos.length;
    }

    /**
     * Evalúa si el vector está vacío.
     *
     * @return true si el vector está vacío.
     */
    public boolean vacio() {
        return this.cantidadElementos == 0;
    }
}
