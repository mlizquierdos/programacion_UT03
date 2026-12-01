- [3. Arrays multidimensionales](#3-arrays-multidimensionales)
  - [3.1. Conceptos fundamentales](#31-conceptos-fundamentales)
    - [3.1.1. Tipos de matrices](#311-tipos-de-matrices)
    - [3.1.2. Mecanismos de almacenamiento](#312-mecanismos-de-almacenamiento)
      - [Lo que hacen otros lenguajes: un bloque contiguo](#lo-que-hacen-otros-lenguajes-un-bloque-contiguo)
      - [Lo que hace Java: un array de arrays](#lo-que-hace-java-un-array-de-arrays)
      - [Comparación rápida](#comparación-rápida)
  - [3.2. Declaración y creación de matrices](#32-declaración-y-creación-de-matrices)
    - [3.2.1. Matrices rectangulares](#321-matrices-rectangulares)
    - [3.2.2. Matrices escalonadas (Jagged)](#322-matrices-escalonadas-jagged)
  - [3.3. Recorrido con `for` y for-each](#33-recorrido-con-for-y-for-each)
    - [3.3.1. Bucle `for` (acceso por índice)](#331-bucle-for-acceso-por-índice)
    - [3.3.2. Bucle for-each (lectura)](#332-bucle-for-each-lectura)
  - [3.4. Identidad, igualdad y clonación en matrices](#34-identidad-igualdad-y-clonación-en-matrices)
  - [3.5. Paso a métodos y devolución de matrices](#35-paso-a-métodos-y-devolución-de-matrices)
  - [3.6. Copias, clonación profunda y cambio de tamaño](#36-copias-clonación-profunda-y-cambio-de-tamaño)
  - [3.7. Rendimiento: el orden de los índices](#37-rendimiento-el-orden-de-los-índices)
  - [3.8. Matrices de records y enums](#38-matrices-de-records-y-enums)



# 3. Arrays multidimensionales

> 💡 **Punto de partida:** ¿Alguna vez has visto un tablero de ajedrez? Tiene 8 filas y 8 columnas — 64 casillas. Para acceder a una casilla concreta, necesitas dos coordenadas: fila y columna. Eso es exactamente una **matriz**: un array con dos o más dimensiones.

En este punto aprenderás a crear, recorrer y manipular matrices en Java: rectangulares, escalonadas, clonación profunda y el secreto del rendimiento por el orden de los índices.

**Objetivos de aprendizaje:**

- Declarar matrices rectangulares y escalonadas
- Recorrer matrices con bucles anidados (`for` y for-each)
- Entender la diferencia entre copia superficial y copia profunda
- Conocer el impacto del orden de los índices en el rendimiento

## 3.1. Conceptos fundamentales

### 3.1.1. Tipos de matrices

| Tipo | Descripción | Ejemplo |
| :--- | :--- | :--- |
| **Rectangular** | Todas las filas tienen el mismo número de columnas | `new int[3][4]` — 3 filas × 4 columnas |
| **Escalonada (Jagged)** | Cada fila puede tener distinto número de columnas | `new int[3][]` — 3 filas de tamaño variable |

> 📝 **Nota:** En Java las dos se declaran con el mismo tipo, `int[][]`: la diferencia está solo en cómo se crean las filas. Otros lenguajes, como C#, tienen dos tipos distintos (`int[,]` para la rectangular e `int[][]` para la escalonada).

### 3.1.2. Mecanismos de almacenamiento

¿Por qué importa saber cómo se guardan las matrices en memoria? Porque afecta directamente a la **velocidad** de acceso y a la **forma de clonar**. Vamos a ver primero el modelo "de libro", que usan lenguajes como C, C++ o C#, y después lo que hace realmente Java.

#### Lo que hacen otros lenguajes: un bloque contiguo

En C, C++ o C# (`int[3, 4]`), una matriz rectangular se almacena como **un único bloque continuo** en memoria, como si fuera un vector largo. Los elementos se guardan **por filas**: primero la fila 0 completa, luego la fila 1, etc.

> 💡 **Analogía:** Imagina un libro de 3 capítulos con 4 páginas cada uno. El libro se imprime como un bloque de 12 páginas seguidas: páginas 0-3 (capítulo 0), páginas 4-7 (capítulo 1), páginas 8-11 (capítulo 2). No hay saltos ni pausas entre capítulos.

¿Cómo encuentra el procesador cada elemento? Usando una **fórmula** similar a la de los arrays unidimensionales:

```
Dirección(A[i][j]) = Dirección Base + ((i × NumColumnas + j) × Tamaño del Tipo)
```

Donde:
- `Dirección Base`: dirección del primer elemento (posición [0][0])
- `i`: índice de la fila
- `j`: índice de la columna
- `NumColumnas`: número de columnas de la matriz (necesario para calcular el desplazamiento)
- `Tamaño del Tipo`: bytes que ocupa el tipo (ej. 4 bytes para `int`)

📌 **Ejemplo:** Para una matriz de 3×4 enteros (4 bytes por int), si Base = 1000:
- `[0][0]` → 1000 + (0×4 + 0) × 4 = **1000**
- `[0][3]` → 1000 + (0×4 + 3) × 4 = **1012**
- `[1][0]` → 1000 + (1×4 + 0) × 4 = **1016** (fila 1, justo después de la fila 0)
- `[2][3]` → 1000 + (2×4 + 3) × 4 = **1044** (último elemento)

```
Memoria:  [1000][1004][1008][1012][1016][1020][1024][1028][1032][1036][1040][1044]
          ─────────────────────────  ─────────────────────────  ─────────────────────
                 Fila 0                      Fila 1                     Fila 2
```

> 📝 **Nota:** Esto es exactamente igual que en un array unidimensional, pero con un paso extra: multiplicar `i × NumColumnas` para "saltar" filas completas. La fórmula de unidimensionales era `Base + (índice × Tamaño)`, aquí el "índice lineal" es `i × NumColumnas + j`.

#### Lo que hace Java: un array de arrays

Java **no tiene** ese bloque único. Toda matriz de Java (`int[][]`) es **un array que contiene otros arrays**: el array exterior guarda las **referencias** de las filas, y cada fila es un array independiente que se almacena en un sitio diferente de memoria. Dentro de cada fila, eso sí, los elementos son contiguos.

> 💡 **Analogía:** Imagina un edificio de oficinas. La planta 0 tiene 2 despachos, la planta 1 tiene 4, y la planta 2 tiene 1. Cada planta es un "array" independiente, y el edificio es el "array de plantas". Las plantas no están pegadas: cada una está en su sitio. En una matriz rectangular, simplemente todas las plantas tienen el mismo número de despachos.

```
Memoria:
  Array exterior → [ ref_0, ref_1, ref_2 ]
                       ↓       ↓       ↓
  Fila 0    → [ 1 | 2 ]
  Fila 1    → [ 3 | 4 | 5 | 6 ]
  Fila 2    → [ 7 ]
```

¿Cómo se accede? Primero se busca la referencia de la fila, y luego se accede al elemento dentro de esa fila:

```
Dirección(A[i][j]) = Dirección del array fila[i] + (j × Tamaño del Tipo)
```

#### Comparación rápida

| Aspecto | Bloque contiguo (C, C++, C#) | Array de arrays (Java) |
| :--- | :--- | :--- |
| **Memoria** | Un bloque contiguo | Un bloque por fila, dispersos |
| **Fórmula acceso** | `Base + (i × Cols + j) × Tamaño` | `Ref[i] + j × Tamaño` |
| **Velocidad** | Un poco más rápida (un solo salto) | Un poco más lenta (dos saltos) |
| **Flexibilidad** | Todas las filas igual tamaño | Filas de igual o distinto tamaño |
| **Clonación** | Copiar el bloque es una copia completa | `clone()` es **superficial**: comparte las filas |

```mermaid
graph LR
    subgraph RECT ["Bloque único (C, C#)"]
        R["| 1 | 2 | 3 | 4 | 5 | 6 |"]
    end
    subgraph JAGGED ["Array de arrays (Java)"]
        J0["Referencias → [ ref0 | ref1 | ref2 ]"]
        J1["Fila 0 → [ 1 | 2 ]"]
        J2["Fila 1 → [ 3 | 4 | 5 | 6 ]"]
        J3["Fila 2 → [ 7 ]"]
        J0 --> J1
        J0 --> J2
        J0 --> J3
    end
    style R fill:#4CAF50,color:#fff
    style J0 fill:#607D8B,color:#fff
    style J1 fill:#4CAF50,color:#fff
    style J2 fill:#4CAF50,color:#fff
    style J3 fill:#4CAF50,color:#fff
```

## 3.2. Declaración y creación de matrices

### 3.2.1. Matrices rectangulares

La matriz rectangular es la más usada: todas las filas tienen el mismo número de columnas. Este bloque cubre creación, inicialización, acceso y dimensiones:

```java
// ✅ Creación con tamaño fijo (valores por defecto: 0)
int[][] matriz = new int[3][4];  // 3 filas × 4 columnas

// ✅ Inicialización directa
int[][] notas = {
    {5, 6, 7, 8},    // Fila 0
    {9, 10, 8, 7},   // Fila 1
    {6, 7, 9, 10}    // Fila 2
};

// ✅ Acceso por índices: un par de corchetes por dimensión
System.out.println(notas[0][2]);  // 7 (fila 0, columna 2)
notas[1][0] = 10;                 // Modificar valor

// ✅ Dimensiones
System.out.println("Filas: " + notas.length);         // 3
System.out.println("Columnas: " + notas[0].length);   // 4 (las columnas de la fila 0)
```

> 💡 **Consejo:** `matriz.length` es el número de **filas** (el tamaño del array exterior) y `matriz[i].length` el número de **columnas de la fila `i`**. En una rectangular todas las filas miden lo mismo, así que suele usarse `matriz[0].length`.

### 3.2.2. Matrices escalonadas (Jagged)

Cuando cada fila necesita un tamaño distinto, se usa una matriz escalonada: un array de arrays donde cada fila se crea por separado:

```java
// ✅ Matriz escalonada: cada fila tiene distinto tamaño
int[][] escalonada = new int[3][];          // solo el array exterior; las filas valen null
escalonada[0] = new int[] {1, 2};           // Fila 0: 2 columnas
escalonada[1] = new int[] {3, 4, 5};        // Fila 1: 3 columnas
escalonada[2] = new int[] {6, 7, 8, 9};     // Fila 2: 4 columnas

// ✅ Acceso
System.out.println(escalonada[1][2]);  // 5 (fila 1, columna 2)

// ✅ También con inicialización directa
int[][] triangulo = {
    {1},
    {1, 1},
    {1, 2, 1}
};
```

> ⚠️ **Advertencia:** Con `new int[3][]` las filas todavía **no existen**: valen `null`. Si accedes a `escalonada[0][0]` antes de crear la fila 0, obtendrás `NullPointerException`.

> 💡 **Consejo:** Usa matrices rectangulares cuando todas las filas tengan el mismo tamaño (tableros, imágenes). Usa escalonadas cuando las filas tengan tamaños diferentes (listas de usuarios con distintos números de amigos).

![Arrays multidimensionales](./images/matrix.jpg)

📌 **Ejemplo real:** Un tablero de Battleship es una matriz rectangular `char[10][10]` donde cada posición contiene un carácter como `'A'` (Agua), `'B'` (Barco) o `'D'` (Disparo). El juego necesita acceder rápidamente a cualquier casilla por sus coordenadas.

## 3.3. Recorrido con `for` y for-each

### 3.3.1. Bucle `for` (acceso por índice)

```mermaid
graph TD
    START(("Inicio")) --> FI["i = 0"]
    FI --> FC{"¿i < Filas?"}
    FC -->|"Sí"| FJ["j = 0"]
    FJ --> CC{"¿j < Columnas?"}
    CC -->|"Sí"| ACC["Acceso: M[i][j]"]
    ACC --> PJ["j++"]
    PJ --> CC
    CC -->|"No"| PI["i++"]
    PI --> FC
    FC -->|"No"| FIN(("Fin"))
    style START fill:#4CAF50,color:#fff
    style FIN fill:#f44336,color:#fff
    style FC fill:#FF9800,color:#fff
    style CC fill:#FF9800,color:#fff
    style ACC fill:#2196F3,color:#fff
```

```java
int[][] matriz = {{1, 2, 3}, {4, 5, 6}};

// ✅ Recorrer por filas y columnas
for (int i = 0; i < matriz.length; i++) {
    for (int j = 0; j < matriz[i].length; j++) {   // matriz[i].length: sirve también para escalonadas
        System.out.print(matriz[i][j] + " ");
    }
    System.out.println();
}
// Salida:
// 1 2 3
// 4 5 6
```

> 💡 **Consejo:** Usa `matriz[i].length` (las columnas de **esa** fila) en el bucle interno. Así el mismo código funciona con matrices rectangulares y escalonadas.

### 3.3.2. Bucle for-each (lectura)

Como una matriz de Java es un array de filas, el for-each se anida: el exterior recorre las **filas** (cada una es un `int[]`) y el interior los **elementos** de cada fila. Solo sirve para leer:

```java
int[][] matriz = {{1, 2, 3}, {4, 5, 6}};

// ✅ for-each anidado: fila a fila (row-major)
for (int[] fila : matriz) {
    for (int elemento : fila) {
        System.out.print(elemento + " ");
    }
}
// Salida: 1 2 3 4 5 6
```

> ⚠️ **Advertencia:** Con for-each no puedes modificar los elementos ni conocer la posición (índice). Solo sirve para lectura. Si necesitas modificar, usa `for`.

> 💡 **Truco:** Para mostrar una matriz entera de un vistazo, usa `Arrays.deepToString(matriz)` → `[[1, 2, 3], [4, 5, 6]]`. Ojo: `Arrays.toString(matriz)` solo mostraría las referencias de las filas.

## 3.4. Identidad, igualdad y clonación en matrices

Al igual que los arrays unidimensionales, las matrices son **objetos** (tipos por referencia). `matrizB = matrizA` crea un alias, no una copia.

```java
int[][] original = {{1, 2}, {3, 4}};
int[][] copia = original;  // Alias — misma referencia

copia[0][0] = 999;
System.out.println(original[0][0]);  // 999 — ¡También cambió!
```

### El problema de `==` con matrices

El `==` de las matrices no compara contenido, compara referencias: dos matrices idénticas dato a dato siguen siendo distintas para Java:

```java
// ❌ == NO compara matrices por contenido
int[][] a = {{1, 2}, {3, 4}};
int[][] b = {{1, 2}, {3, 4}};
System.out.println(a == b);                    // ¡false! Son matrices diferentes
System.out.println(Arrays.equals(a, b));       // ¡false también! Compara las referencias de las filas

// ✅ Para comparar contenido: Arrays.deepEquals...
System.out.println(Arrays.deepEquals(a, b));   // true

// ✅ ...o un bucle
static boolean sonIguales(int[][] x, int[][] y) {
    if (x.length != y.length) return false;
    for (int i = 0; i < x.length; i++) {
        if (x[i].length != y[i].length) return false;
        for (int j = 0; j < x[i].length; j++)
            if (x[i][j] != y[i][j]) return false;
    }
    return true;
}
```

> ⚠️ **Advertencia:** Con matrices, `Arrays.equals` **no basta**: compara cada fila con `==`, y las filas de dos matrices distintas son objetos distintos. Para matrices usa `Arrays.deepEquals`.

> 🔧 **Truco mnemotécnico:** Piensa en las matrices como un edificio de apartamentos. `matrizB = matrizA` es como darle a alguien la llave del **mismo** apartamento. Si mueve los muebles, tú también lo ves.

## 3.5. Paso a métodos y devolución de matrices

Al pasar una matriz a un método se copia su referencia (como en la 2.3). Cualquier modificación de sus elementos dentro del método afecta al original.

```java
static void modificarMatriz(int[][] matriz) {
    matriz[0][0] = 555;  // Modifica el original
}

int[][] miMatriz = {{1, 2}, {3, 4}};
modificarMatriz(miMatriz);
System.out.println(miMatriz[0][0]);  // 555
```

Para devolver una matriz desde un método, se retorna la referencia:

```java
static int[][] crearMatriz(int filas, int columnas) {
    return new int[filas][columnas];
}

int[][] nueva = crearMatriz(3, 4);
System.out.println(nueva.length + "x" + nueva[0].length);  // 3x4
```

## 3.6. Copias, clonación profunda y cambio de tamaño

### Copia superficial vs. copia profunda

| Tipo de Copia | Mecanismo | Resultado |
| :--- | :--- | :--- |
| **Referencia** | `matrizB = matrizA` | Total dependencia — mismo objeto |
| **Superficial** | Clonar solo el array exterior (`matrizA.clone()`) | Dependencia parcial — filas compartidas |
| **Profunda** | Clonar exterior **Y** cada fila | Total independencia |

> ⚠️ **Advertencia:** En Java, `clone()` sobre una matriz (sea rectangular o escalonada) **solo clona el array exterior**: copia las referencias de las filas, así que las filas se comparten. Lo mismo ocurre con `Arrays.copyOf` y `System.arraycopy`. Debes clonar cada fila.

```java
int[][] original = {{1, 2}, {3, 4}};

// ❌ Copia SUPERFICIAL: las filas son las mismas
int[][] superficial = original.clone();
superficial[0][0] = 999;
System.out.println(original[0][0]);  // 999 — ¡cambió! La fila 0 es compartida
```

```java
// ✅ CLONACIÓN PROFUNDA: un array exterior nuevo y una fila nueva por cada fila
static int[][] clonarMatriz(int[][] origen) {
    int[][] clonada = new int[origen.length][];
    for (int i = 0; i < origen.length; i++) {
        clonada[i] = new int[origen[i].length];
        for (int j = 0; j < origen[i].length; j++) {
            clonada[i][j] = origen[i][j];
        }
        // Atajo equivalente para el bucle interior: clonada[i] = origen[i].clone();
    }
    return clonada;
}
```

```mermaid
graph TB
    subgraph SUP ["clone(): copia superficial"]
        O1["original → [ref0 | ref1]"]
        C1["clon → [ref0 | ref1]"]
        F1["Fila 0 [1 | 2]  (compartida)"]
        O1 --> F1
        C1 --> F1
    end
    subgraph PROF ["clonarMatriz(): copia profunda"]
        O2["original → fila 0 [1 | 2]"]
        C2["clon → fila 0' [1 | 2]  (nueva)"]
    end
    style F1 fill:#f44336,color:#fff
    style O2 fill:#4CAF50,color:#fff
    style C2 fill:#4CAF50,color:#fff
```

### Cambio de tamaño

El tamaño de una matriz es **inmutable**. Para "cambiarlo", debes crear una nueva y copiar.

```java
int[][] original = {{1, 2, 3}, {4, 5, 6}};

// Ampliar de 2x3 a 4x5
int[][] nueva = new int[4][5];
for (int i = 0; i < original.length; i++) {
    for (int j = 0; j < original[i].length; j++) {
        nueva[i][j] = original[i][j];
    }
}
// nueva = {{1,2,3,0,0}, {4,5,6,0,0}, {0,0,0,0,0}, {0,0,0,0,0}}
```

📌 **Ejemplo real:** Cuando escalas una imagen en Photoshop, internamente el programa crea una nueva matriz de píxeles con el tamaño ampliado y copia los valores originales, rellenando los huecos con interpolación.

## 3.7. Rendimiento: el orden de los índices

### Row-major vs Column-major

¿Cómo almacena el ordenador una matriz en la memoria? La memoria es **unidimensional** (una línea de casillas), pero la matriz es **bidimensional** (una tabla). La pregunta es: ¿qué orden se usa para "aplanar" la tabla en la línea?

Java usa **row-major order** (por filas): cada fila completa es un bloque contiguo (en Java, un array independiente), y dentro de él los elementos van seguidos. Es como si leyeras un libro: lees la fila de izquierda a derecha, y cuando terminas, saltas a la siguiente fila.

```
Matriz int[3][4]:                   Memoria:
┌────┬────┬────┬────┐
│  1 │  2 │  3 │  4 │  Fila 0      [ 1 ][ 2 ][ 3 ][ 4 ]
├────┼────┼────┼────┤                                         Fila 0
│  5 │  6 │  7 │  8 │  Fila 1      [ 5 ][ 6 ][ 7 ][ 8 ]
├────┼────┼────┼────┤                                         Fila 1
│  9 │ 10 │ 11 │ 12 │  Fila 2      [ 9 ][10 ][11 ][12 ]
└────┴────┴────┴────┘                                         Fila 2
```

```mermaid
graph TB
    subgraph MATRIZ ["Matriz 3×4 en pantalla"]
        direction LR
        R0["Fila 0: 1  2  3  4"]
        R1["Fila 1: 5  6  7  8"]
        R2["Fila 2: 9 10 11 12"]
    end
    subgraph MEMORIA ["Memoria (row-major: cada fila contigua)"]
        direction LR
        M0["1"] --- M1["2"] --- M2["3"] --- M3["4"]
        M4["5"] --- M5["6"] --- M6["7"] --- M7["8"]
        M8["9"] --- M9["10"] --- M10["11"] --- M11["12"]
    end
    R0 -->|"Fila 0 completa"| M0
    R1 -->|"Fila 1 completa"| M4
    R2 -->|"Fila 2 completa"| M8
    style M0 fill:#FF9800,color:#fff
    style M1 fill:#FF9800,color:#fff
    style M2 fill:#FF9800,color:#fff
    style M3 fill:#FF9800,color:#fff
    style M4 fill:#607D8B,color:#fff
    style M5 fill:#607D8B,color:#fff
    style M6 fill:#607D8B,color:#fff
    style M7 fill:#607D8B,color:#fff
    style M8 fill:#f44336,color:#fff
    style M9 fill:#f44336,color:#fff
    style M10 fill:#f44336,color:#fff
    style M11 fill:#f44336,color:#fff
```

> ⚠️ **Advertencia:** No todos los lenguajes funcionan igual. **Fortran, MATLAB, R y Julia** almacenan por **columnas** (*column-major order*): primero la columna completa, luego la siguiente. Si vienes de esos lenguajes, en Java el orden de recorrido es al revés.

### Ejemplo paso a paso: recorrido por filas vs columnas

Imagina una matriz de notas de 3 alumnos × 4 exámenes:

```java
int[][] notas = {
    {5, 6, 7, 8},    // Alumno 0
    {9, 10, 8, 7},   // Alumno 1
    {6, 7, 9, 10}    // Alumno 2
};
```

**En memoria se almacena así (cada fila, un bloque contiguo):**
```
Fila 0:  [5][6][7][8]        ← Alumno 0
Fila 1:  [9][10][8][7]       ← Alumno 1
Fila 2:  [6][7][9][10]       ← Alumno 2
```

**Recorrido por FILAS (✅ RÁPIDO — cache-friendly):**
```java
// Primer bucle: i = 0 (Alumno 0)
for (int j = 0; j < 4; j++)
    System.out.print(notas[0][j]);  // Lee las 4 celdas de la fila 0 → CONTIGUO ✅

// Segundo bucle: i = 1 (Alumno 1)
for (int j = 0; j < 4; j++)
    System.out.print(notas[1][j]);  // Lee las 4 celdas de la fila 1 → CONTIGUO ✅
```
El procesador carga un **bloque de memoria** cada vez. Al acceder a posiciones contiguas, el bloque se usa **completamente**. Si el bloque tiene 16 bytes, usas 16 bytes útiles.

**Recorrido por COLUMNAS (❌ LENTO — cache misses):**
```java
// Primer bucle: j = 0 (examen 0)
for (int i = 0; i < 3; i++)
    System.out.print(notas[i][0]);  // Lee la celda 0 de la fila 0, de la 1, de la 2 → SALTO ✗
```
Para leer `notas[0][0]`, el procesador carga un bloque de memoria con la fila 0. Pero `notas[1][0]` **está en otra fila**, en otro bloque → tiene que cargar otro bloque. Y `notas[2][0]` → otro bloque más. Cada salto es un **cache miss**: el procesador desperdicia tiempo buscando datos. En Java el salto es todavía mayor, porque además hay que ir al array exterior a buscar la referencia de cada fila.

### ¿Por qué importa la caché?

La **caché** es una memoria pequeña y muy rápida del procesador. Cuando accedes a una posición, el procesador no carga solo ese valor, sino un **bloque contiguo** completo (típicamente 64 bytes). Si los siguientes accesos están en ese mismo bloque, son **hits** (rápidos). Si están en otro bloque, son **misses** (lentos):

```mermaid
graph LR
    subgraph CACHE ["Caché del procesador"]
        B1["Bloque 1: fila 0"]
        B2["Bloque 2: fila 1"]
        B3["Bloque 3: fila 2"]
    end
    subgraph ACCESO_FILAS ["Por filas: hits ✅"]
        direction LR
        F0["notas[0][0]=5 → MISS (carga fila 0)"] --> F1["notas[0][1]=6 → HIT"] --> F2["notas[0][2]=7 → HIT"] --> F3["notas[0][3]=8 → HIT"]
    end
    subgraph ACCESO_COLS ["Por columnas: misses ❌"]
        direction LR
        C0["notas[0][0]=5 → MISS"] --> C1["notas[1][0]=9 → MISS"] --> C2["notas[2][0]=6 → MISS"]
    end
```

| Recorrido | Bloques cargados | Hits | Misses | Velocidad |
| :--- | :--- | :--- | :--- | :--- |
| **Por filas** | 3 bloques (4 posiciones c/u) | 9 | 3 | ✅ Rápido |
| **Por columnas** | hasta 12 cargas (1 posición útil c/u) | pocos | muchos | ❌ Lento |

> 📝 **Nota:** En una matriz tan pequeña, las tres filas caben a la vez en caché y la diferencia no se nota. El efecto aparece con matrices grandes (miles de filas y columnas), donde un recorrido por columnas puede ser varias veces más lento.

### Fórmulas de acceso

Detrás de cada acceso `[i][j]` hay una operación aritmética. Estas son las fórmulas de dirección según el orden de memoria del lenguaje:

```
Row-major (Java, C#, Python, C++):
  Bloque contiguo:  Dirección(A[i][j]) = Base + (i × NumColumnas + j) × Tamaño
  Java:             Dirección(A[i][j]) = Ref(fila i) + j × Tamaño
  Recorrido rápido: for i → for j  (filas externo, columnas interno)

Column-major (Fortran, MATLAB, R, Julia):
  Dirección(A[i][j]) = Base + (j × NumFilas + i) × Tamaño
  Recorrido rápido:  for j → for i  (columnas externo, filas interno)
```

| Orden | Lenguajes | Fórmula | Bucle externo |
| :--- | :--- | :--- | :--- |
| **Row-major** | Java, C#, Python, C++ | `Base + (i × Cols + j) × Size` (Java: `Ref[i] + j × Size`) | `i` (filas) |
| **Column-major** | Fortran, MATLAB, R, Julia | `Base + (j × Rows + i) × Size` | `j` (columnas) |

> 💡 **Consejo:** En Java, **siempre** el bucle externo debe ser `i` (filas) y el interno `j` (columnas). Si cambias de lenguaje, recuerda: Fortran/MATLAB usan el orden contrario.

> 📌 **Ejemplo real:** Netflix procesa millones de calificaciones en una matriz `usuarios × películas`. Si recorre por usuarios (filas), cada bloque de caché contiene las 5-10 calificaciones de ese usuario → rápido. Si recorre por películas (columnas), salta de usuario en usuario → lento. Por eso los motores de recomendación optimizan el orden de recorrido.

## 3.8. Matrices de records y enums

Al igual que los arrays unidimensionales, las matrices pueden almacenar **records** y **enums**.

#### Matriz de enums

Un tablero es la matriz de enums por excelencia: cada casilla guarda un estado del dominio:

```java
enum EstadoCasilla { VACIA, ARBOL, ARDIENTE }

// Tablero de incendio forestal
EstadoCasilla[][] tablero = new EstadoCasilla[4][4];   // ¡ojo! empieza lleno de null

// Inicializar todas las casillas
for (int f = 0; f < tablero.length; f++)
    for (int c = 0; c < tablero[f].length; c++)
        tablero[f][c] = EstadoCasilla.VACIA;

tablero[0][0] = EstadoCasilla.ARBOL;
tablero[1][2] = EstadoCasilla.ARDIENTE;

// Recorrer
for (int f = 0; f < tablero.length; f++) {
    for (int c = 0; c < tablero[f].length; c++)
        System.out.printf("%-10s", tablero[f][c]);   // %-10s: texto alineado a la izquierda en 10 posiciones
    System.out.println();
}
```

> ⚠️ **Advertencia:** Una matriz de enums (o de cualquier objeto) empieza con todas sus casillas a `null`, no con el primer valor del enum. Inicialízala antes de usarla, o comprueba el `null` al recorrerla. Para rellenar una fila entera de golpe tienes `Arrays.fill(tablero[f], EstadoCasilla.VACIA)`.

#### Matriz de records

Y una matriz de records se comporta como una tabla con filas y columnas: cada celda es un registro completo:

```java
record Evaluacion(String nombre, double nota) {}

// Matriz: 3 alumnos × 4 evaluaciones
Evaluacion[][] notas = new Evaluacion[3][4];

// Inicializar
notas[0][0] = new Evaluacion("Ana", 8.5);
notas[0][1] = new Evaluacion("Ana", 7.0);

// Recorrer (las celdas sin rellenar valen null)
for (int f = 0; f < notas.length; f++) {
    for (int c = 0; c < notas[f].length; c++)
        System.out.print((notas[f][c] != null ? notas[f][c].nota() : "-") + " ");
    System.out.println();
}
```

> 💡 **Nota:** Cada celda guarda una **referencia** a un record. Como los records son inmutables, para cambiar una nota se sustituye el registro de esa celda: `notas[0][0] = new Evaluacion("Ana", 9.0);`, y eso no afecta a otras celdas ni a otras matrices.

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **Matriz rectangular** | `new int[filas][columnas]` — todas las filas igual tamaño |
| **Matriz escalonada** | `new int[filas][]` — filas de tamaño variable, creadas una a una |
| **`matriz.length` / `matriz[i].length`** | Número de filas / columnas de la fila `i` |
| **Array de arrays** | En Java toda matriz es un array de referencias a filas |
| **Recorrido por filas** | Más rápido — memoria contigua (cache-friendly) |
| **Copia profunda** | Clonar exterior + cada fila |
| **Cambio de tamaño** | Crear nueva matriz + copiar elementos |
| **`clone()`** | Superficial en cualquier matriz: comparte las filas |
| **`Arrays.deepToString` / `Arrays.deepEquals`** | Mostrar / comparar el contenido de una matriz |
| **Enums** | `EstadoCasilla[][]` — matrices de enumeraciones |
| **Records** | `Evaluacion[][]` — matrices de registros |

## ¿Qué viene después?

En el siguiente punto veremos la técnica del Doble Búfer (Double Buffering), un patrón de diseño que utiliza arrays para evitar el parpadeo en animaciones y juegos.

## Buenas prácticas

- [ ] Usar matrices rectangulares cuando todas las filas tengan el mismo tamaño
- [ ] Usar matrices escalonadas cuando las filas tengan tamaños diferentes
- [ ] Usar `matriz[i].length` en el bucle interno para que el código sirva con cualquier matriz
- [ ] Recorrer siempre por filas (índice `i` externo) para optimizar caché
- [ ] Clonar cada fila: `clone()` en una matriz es siempre una copia superficial
- [ ] Comparar matrices con `Arrays.deepEquals` y mostrarlas con `Arrays.deepToString`
- [ ] Inicializar las matrices de objetos (enums, records) antes de usarlas: empiezan a `null`
