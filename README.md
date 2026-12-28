#  Tactics Game (Java)

Juego de estrategia táctica por turnos inspirado en mecánicas *auto-battler*, desarrollado en **Java** y gestionado con **Maven**. El proyecto está enfocado en la implementación desde cero de Tipos de Datos Abstractos (TDAs), algoritmos de búsqueda en grafos, persistencia en JSON y testing unitario.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg?style=for-the-badge)

---

##  Demo

▶️ **[Ver video de demostración del juego](https://drive.google.com/file/d/1QpPe_avYMIapMk0Ibpr3UkKYqKKqcWYK/view?usp=sharing)**

---

##  Decisiones de diseño y algoritmos

### Camino mínimo en el tablero con BFS
Para calcular el movimiento de los campeones entre dos celdas se implementó **Búsqueda en Anchura (BFS)**. Como todas las aristas del tablero tienen peso uniforme, BFS explora por capas y garantiza el camino más corto en **O(V + E)** en tiempo y **O(V)** en espacio.
* **Trade-offs evaluados:** Se descartó DFS porque no garantiza camino mínimo, y Dijkstra / A\* porque introducen un costo de **O((V + E) log V)** por la cola de prioridad sin aportar ventaja con pesos uniformes.
* **Integración con TDAs propios:** Utiliza `Cola` para los nodos pendientes, `Conjunto` para las celdas visitadas y `Diccionario` para reconstruir el camino.

### Persistencia y configuración orientada a datos (JSON)
Tanto el guardado de partidas como la configuración de campeones, componentes y combinaciones de objetos se manejan en formato **JSON** mediante `org.json`.
* Permite serializar estructuras anidadas (como un campeón junto a su lista de ítems equipados) de forma legible y sin depender de delimitadores manuales.
* Desacopla los datos del código fuente, permitiendo balancear estadísticas y reglas sin necesidad de recompilar.

### Manejo de bordes en combate (habilidades y rango)
Cuando un campeón alcanza su maná máximo, solo lanza su habilidad si el objetivo al que acaba de atacar sigue con vida. Si ese ataque derrota al enemigo, el maná se conserva al máximo y la habilidad se dispara en el turno siguiente al adquirir un nuevo objetivo, evitando lanzamientos fuera de rango o sobre objetivos inválidos.

---

## Arquitectura y módulos implementados

* **Estructuras de Datos (TDAs propios):** `VectorEstatico`, `VectorDinamico`, `Matriz`, `Lista`, `Pila`, `Cola`, `ColaPrioridad`, `Diccionario`, `DiccionarioOrdenado`, `Conjunto` y `ConjuntoOrdenado`.
* **Dominio y Combate:** `Tablero`, `Banco`, `Catalogo`, `Tienda`, `Ejercito`, `Campeon`, `CampeonCombate`, `Estadisticas`, `Rareza`, `Componente`, `Combinador` y `Combate`.

---

## Cómo compilar y ejecutar los tests

El proyecto utiliza **Maven** para gestionar dependencias, compilación y pruebas unitarias.

```bash
# Clonar el repositorio
git clone [https://github.com/ValenAle/tactics-game-java.git](https://github.com/ValenAle/tactics-game-java.git)
cd tactics-game-java

# Compilar el proyecto
mvn compile

# Empaquetar
mvn package

# Ejecutar toda la suite de tests unitarios
mvn test
```
### Pruebas

```
mvn test
```

Corre **todas** las pruebas.


### Pruebas de algo puntual

```
mvn test -Dtest=ListaTest -DfailIfNoSpecifiedTests=false
```

También se pueden encadenar varias separándolas con comas:

```
mvn test -Dtest=PilaTest,ColaTest -DfailIfNoSpecifiedTests=false
```

---

## 📄 Licencia y aviso legal

Este proyecto está bajo la **Licencia MIT**.

*Aviso legal: Proyecto educativo y sin fines de lucro. Los nombres de campeones, rasgos, objetos y recursos visuales pertenecen a Riot Games y se utilizan únicamente con fines de aprendizaje sobre estructuras de datos y algoritmos.*

---

## 👩‍💻 Autora

**Valentina Martel** — [GitHub](https://github.com/ValenAle) · [LinkedIn](https://www.linkedin.com/in/valentina-martel-14a070205/)
