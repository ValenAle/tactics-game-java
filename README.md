# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- Martel, Valentina - 114674

## Entregables

1. [Video de demostración del programa](https://www.enlaceaca.com/)

## Configuración del proyecto

El proyecto está configurado usando [Maven](https://maven.apache.org/),
y puede ser compilado, empaquetado y probado fácilmente usando los siguientes comandos:

### Compilar

```
mvn compile
```

### Empaquetar

```
mvn package
```

### Pruebas

```
mvn test
```

Corre las pruebas de **todas** las entregas. Es lo mismo que hace la corrección automática,
así que es esperable que fallen las de las entregas que todavía no encaraste.

### Pruebas de una entrega

Cada suite está etiquetada con la entrega a la que pertenece, así que se pueden correr
por separado:

```
mvn test -Dgroups=entrega1
```

Para correr una entrega junto con las anteriores, que es como se corrige cada una:

```
mvn test -Dgroups=entrega1,entrega2
```

### Pruebas de un solo TDA

Mientras estás implementando algo puntual conviene correr solamente su suite:

```
mvn test -Dtest=ListaTest -DfailIfNoSpecifiedTests=false
```

También se pueden encadenar varias separándolas con comas:

```
mvn test -Dtest=PilaTest,ColaTest -DfailIfNoSpecifiedTests=false
```

Estas son las suites de cada entrega:

| Entrega | Suites                                                                                                                                                                                                |
| :------ | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1       | `VectorEstaticoTest`, `VectorDinamicoTest`, `MatrizTest`, `RarezaTest`, `EstadisticasTest`, `ComponenteTest`, `CampeonTest`, `BancoTest`, `TableroTest`, `CatalogoTest`, `TiendaTest`, `EjercitoTest` |
| 2       | `ListaTest`, `PilaTest`, `ColaTest`, `ColaPrioridadTest`, `DiccionarioOrdenadoTest`, `ConjuntoOrdenadoTest`, `CampeonCombateTest`, `CombinadorTest`, `CombateTest`                                    |
| 3       | `DiccionarioTest`, `ConjuntoTest`                                                                                                                                                                     |

## Aclaraciones para el corrector

### Guardado de la partida

El formato elegido para guardar la partida es JSON, usando la librería org.json. Se eligió este formato en lugar de un texto plano armado a mano porque permite representar datos anidados de forma clara, como un campeón junto con la lista de objetos que tiene equipados, sin tener que inventar separadores propios (como ;, , o :) ni parsear el archivo a mano con split. Además, cada dato queda identificado por su nombre dentro del archivo, lo que lo hace más fácil de leer y reduce el riesgo de errores al reconstruir la partida.

### Archivos de configuración

Las estadísticas de los campeones, los componentes y las combinaciones de objetos se cargan desde archivos JSON, para poder balancear el juego sin recompilar. Se usa JSON por la misma razón que en el guardado: un solo formato en todo el proyecto, con campos con nombre que se validan al cargar. Cada archivo se abre una sola vez, y si algo es inválido el programa indica cuál elemento falló.

El formato elegido para guardar la partida es JSON, usando la librería `org.json`.
Se eligió este formato en lugar de un texto plano armado a mano porque permite
representar datos anidados de forma clara, como un campeón junto con la lista de
objetos que tiene equipados, sin tener que inventar separadores propios (como `;`,
`,` o `:`) ni parsear el archivo a mano con `split`. Además, cada dato queda
identificado por su nombre dentro del archivo, lo que lo hace más fácil de leer
y reduce el riesgo de errores al reconstruir la partida.

### Camino mínimo con BFS.

Para mover a los campeones se necesita el camino más corto entre dos celdas del tablero. Se eligió BFS porque todas las aristas pesan lo mismo, y en ese caso explora por capas y el primer camino que llega al destino es el más corto. Su complejidad es O(V + E) en tiempo y O(V) en espacio. Se descartó DFS porque no garantiza el camino mínimo, y Dijkstra y A\* porque, aunque lo garantizan, cuestan O((V + E) log V) por la cola de prioridad y con pesos uniformes no aportan nada. Usa la `Cola` para las celdas pendientes, el `Conjunto` para las visitadas y el `Diccionario` para reconstruir el camino.

---

## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos.
