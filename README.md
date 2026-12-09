# Conecta 4

Juego de Conecta 4 desarrollado en Java para la materia Estructuras de Datos (SIS-211).

El juego permite partidas entre dos personas o contra la computadora. El tablero tiene 6 filas y 7 columnas. En cada turno se elige una columna y la ficha ocupa el espacio libre más bajo. Gana quien consiga alinear cuatro fichas en horizontal, vertical o diagonal.

## Requisitos

- JDK 17 o superior.
- Visual Studio Code con Extension Pack for Java, si se va a trabajar desde VS Code.
- No se necesitan librerías externas. La interfaz utiliza Swing, que viene incluido en Java.

## Abrir y ejecutar en Visual Studio Code

1. Abrir en VS Code la carpeta `juego`.
2. En el Explorador, entrar a `src/conecta4`.
3. Abrir `Main.java`.
4. Pulsar **Run** sobre el método `main`.

También se puede compilar y ejecutar desde PowerShell, estando ubicado en la carpeta `juego`:

```powershell
$archivos = Get-ChildItem -Recurse .\src -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\build | Out-Null
javac -encoding UTF-8 -d .\build $archivos
java -cp .\build conecta4.Main
```

## Cómo jugar

1. Elegir el modo: dos jugadores o contra la computadora.
2. Escribir los nombres y seleccionar **Nueva partida**.
3. Hacer clic en una columna para colocar la ficha.
4. La ficha cae en la posición libre más baja de esa columna.
5. Se puede utilizar **Deshacer** para regresar la última jugada. En el modo contra la computadora se deshace el turno completo.
6. **Ver ranking** muestra los resultados registrados durante la sesión.

La partida termina cuando alguien conecta cuatro fichas o cuando el tablero se llena y no hay ganador.

## Estructuras de datos

| Estructura | Tipo | Clase | Uso en el juego |
|---|---|---|---|
| Matriz bidimensional | No lineal | `model/Board.java` | Representa las 6 filas y 7 columnas del tablero. |
| Pila (`Stack`) | Lineal | `model/Game.java` | Guarda los movimientos para poder deshacer el último. |
| Cola (`Queue`) | Lineal | `model/Game.java` | Mantiene el orden de los turnos de los jugadores. |
| Árbol de búsqueda | No lineal | `ai/SearchNode.java` y `ai/ConnectFourAI.java` | Representa los posibles estados del tablero que analiza la computadora. |
| Lista (`ArrayList`) | Lineal | `ranking/Scoreboard.java` | Guarda las estadísticas de los jugadores para preparar el ranking. |

## Algoritmos utilizados

- **Minimax:** la computadora analiza posibles movimientos y sus respuestas para elegir una jugada. La búsqueda utiliza una profundidad de cuatro niveles.
- **Poda alfa-beta:** se aplica durante Minimax para dejar de revisar ramas que no pueden mejorar la decisión que ya se encontró.
- **Merge Sort:** ordena el ranking. Primero compara los puntos, después la cantidad de victorias y, si siguen empatados, el nombre del jugador.
- **Detección de victoria:** comprueba las alineaciones horizontales, verticales y diagonales de cuatro fichas.

## Complejidad

En la tabla, `R` es el número de filas, `C` el número de columnas, `p` la cantidad de jugadores, `m` la cantidad de movimientos guardados, `b` la cantidad máxima de jugadas posibles en un estado (hasta 7) y `d` la profundidad de Minimax.

| Operación | Tiempo | Espacio |
|---|---:|---:|
| Consultar una casilla del tablero | O(1) | O(1) adicional |
| Revisar si hay ganador | O(R × C) | O(1) |
| Apilar o desapilar un movimiento | O(1) por operación | O(m) para el historial |
| Consultar o cambiar el turno | O(1) | O(1) para los dos jugadores |
| Ordenar el ranking con Merge Sort | O(p log p) | O(p) |
| Búsqueda Minimax, peor caso | O(R × C × b^d) | O(R × C × b^d) por el árbol guardado, más O(d) por las llamadas recursivas |

El tablero siempre tiene 6 filas y 7 columnas. Minimax se limita a cuatro niveles para que la computadora responda en un tiempo razonable. La poda alfa-beta puede reducir los estados que se revisan, aunque el peor caso sigue siendo exponencial respecto a la profundidad.

## Diagrama de arquitectura

El siguiente diagrama muestra cómo se organizan las partes principales del juego.

![Diagrama de arquitectura](docs/arquitectura.png)

## Organización de los archivos

```text
juego/
├── src/
│   └── conecta4/
│       ├── Main.java
│       ├── model/
│       │   ├── Board.java
│       │   ├── Game.java
│       │   └── Move.java
│       ├── controller/
│       │   └── GameController.java
│       ├── ai/
│       │   ├── ConnectFourAI.java
│       │   └── SearchNode.java
│       ├── ranking/
│       │   ├── PlayerScore.java
│       │   └── Scoreboard.java
│       └── ui/
│           └── GameWindow.java
├── pruebas/
│   └── PruebasConecta4.java
├── docs/
│   ├── arquitectura.png
│   ├── diagrama_clases.png
│   └── arbol_minimax.png
├── README.md
└── .gitignore
```

## Ejecutar las pruebas

Las pruebas están en `pruebas/PruebasConecta4.java` y utilizan las aserciones de Java, por lo que no hace falta instalar JUnit.

Desde PowerShell, en la carpeta `juego`, ejecutar:

```powershell
$archivos = Get-ChildItem -Recurse .\src, .\pruebas -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\build | Out-Null
javac -encoding UTF-8 -d .\build $archivos
java -ea -cp .\build pruebas.PruebasConecta4
```

Las pruebas revisan la caída de fichas, columnas llenas, las cuatro direcciones de victoria, los turnos, la opción de deshacer, las jugadas de la computadora y el ordenamiento del ranking.

## Repositorio

El código se puede publicar en GitHub o GitLab. Una vez creado el repositorio, se puede pegar aquí su dirección:

Enlace del repositorio: https://github.com/AleUs26/juego
