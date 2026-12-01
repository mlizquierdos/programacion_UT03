# 11. Analizador de matriz de sensores

## Enunciado

Desarrolla un analizador de una **matriz rectangular de sensores** de `5x8` (5 filas × 8 columnas) con lecturas enteras aleatorias entre 10 y 99. Cada operación debe vivir en su **propio método** (SRP). El programa ofrece un menú:

1. **Mostrar matriz**: tabla formateada con etiquetas de fila (`F0…`) y columna (`C0…`).
2. **Buscar máximo**: devuelve valor y coordenadas (fila y columna).
3. **Buscar mínimo**: devuelve valor y coordenadas (fila y columna).
4. **Media global**: media aritmética de todas las celdas.
5. **Suma por filas**: vector horizontal con la suma de cada fila.
6. **Suma por columnas**: lista vertical con la suma de cada columna.
7. **Suma posiciones pares/impares**: suma por tipo de casilla del tablero de ajedrez (`i+j` par o impar).
8. **Rotar 90° a la derecha**: genera una **matriz nueva** (las dimensiones se intercambian: 5x8 → 8x5) y la reasigna.
9. **Buscar un elemento**: búsqueda con coordenadas (fila, columna) o `(-1, -1)` si no está.
10. **Informe completo**: llama a todos los métodos de análisis.

## Conceptos Clave

- `int[][]`: matriz (array de arrays) con **dos dimensiones** (3.1)
- `.length` para filas y `[0].length` para columnas
- **Recorrido anidado** (`for` dentro de `for`): filas por fuera, columnas por dentro
- Sumas por fila y por columna con **dos bucles separados** (uno fija la fila, otro la columna)
- **Posiciones pares/impares** del tablero de ajedrez con `(i + j) % 2`
- **Rotación 90°**: la fila `i` pasa a ser la columna `(filas-1-i)`; el resultado tiene las dimensiones **intercambiadas**
- **Records** `Extremo(int valor, int fila, int columna)` y `Posicion(int fila, int columna)` para devolver varias salidas de una vez (Java no tiene tuplas)
- Búsqueda que devuelve **coordenadas** en vez de un índice lineal

## Solución

1. **Generación**: `generarMatriz()` rellena `int[filas, columnas]` con un doble `for` y un único `Random`.

2. **Mostrar**: `mostrarMatriz()` imprime la cabecera de columnas y una línea por fila con su etiqueta, usando formato alineado.

3. **Máximo y mínimo**: `buscarMaximo()` / `buscarMinimo()` recorren toda la matriz con guarda y devuelven una **record** con el valor y sus coordenadas.

4. **Sumas**: `sumarFila()` y `sumarColumna()` reciben el índice a fijar; `mostrarSumasPorFila()` y `mostrarSumasPorColumna()` las orquestan para todas las filas/columnas.

5. **Paridades**: `sumarPosicionesPares()` / `sumarPosicionesImpares()` filtran con `(i + j) % 2` (casillas blancas/negras del tablero).

6. **Rotación**: `rotarMatrizDerecha()` crea `new int[columnas, filas]` y coloca `resultado[j, filas-1-i] = datos[i, j]`; en el `switch` se **reasigna** (`matriz = rotarMatrizDerecha(matriz)`).

7. **Búsqueda**: `buscarElemento()` recorre las celdas y devuelve `(i, j)` al encontrar o `(-1, -1)` si no está.

8. **Informe**: `generarInforme()` orquesta todo: dimensiones, máximo/mínimo con coordenadas, media, paridades y sumas por filas/columnas.

## Diagrama

```mermaid
flowchart TD
    A[Inicio] --> B[Generar matriz 5x8]
    B --> C[Mostrar matriz]
    C --> D{Menú}
    D -->|1| E[mostrarMatriz]
    D -->|2| F[buscarMaximo]
    D -->|3| G[buscarMinimo]
    D -->|4| H[calcularMedia]
    D -->|5| I[mostrarSumasPorFila]
    D -->|6| J[mostrarSumasPorColumna]
    D -->|7| K[Sumas pares/impares]
    D -->|8| L[rotarMatrizDerecha]
    D -->|9| M[buscarElemento]
    D -->|10| N[generarInforme]
    D -->|0| O[Fin]
    E --> D
    F --> D
    G --> D
    H --> D
    I --> D
    J --> D
    K --> D
    L --> D
    M --> D
    N --> D
    style A fill:#4CAF50,color:#fff
    style D fill:#FF9800,color:#fff
    style L fill:#2196F3,color:#fff
    style N fill:#9C27B0,color:#fff
    style O fill:#f44336,color:#fff
```

```mermaid
flowchart LR
    subgraph Recorrido
        R1["for i en filas"] --> R2["for j en columnas"]
        R2 --> R3["datos[i, j]"]
    end
    subgraph Rotacion
        T1["original 5x8"] --> T2["resultado 8x5"]
        T2 --> T3["fila i → columna filas-1-i"]
    end
    style R1 fill:#607D8B,color:#fff
    style R2 fill:#607D8B,color:#fff
    style R3 fill:#9C27B0,color:#fff
    style T1 fill:#607D8B,color:#fff
    style T2 fill:#4CAF50,color:#fff
    style T3 fill:#2196F3,color:#fff
```
