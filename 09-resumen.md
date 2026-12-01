- [9. Resumen y conclusiones UD03](#9-resumen-y-conclusiones-ud03)
  - [9.1. Mapa conceptual de la unidad](#91-mapa-conceptual-de-la-unidad)
  - [9.2. Conceptos clave](#92-conceptos-clave)
    - [Introducción a los arrays](#introducción-a-los-arrays)
    - [Arrays unidimensionales](#arrays-unidimensionales)
    - [Arrays multidimensionales](#arrays-multidimensionales)
    - [Doble búfer](#doble-búfer)
    - [Cadenas de texto](#cadenas-de-texto)
    - [Expresiones regulares](#expresiones-regulares)
    - [Algoritmos de ordenación y búsqueda](#algoritmos-de-ordenación-y-búsqueda)
  - [9.3. Errores comunes a evitar](#93-errores-comunes-a-evitar)
  - [9.4. Checklist de supervivencia](#94-checklist-de-supervivencia)
  - [9.5. Glosario de términos](#95-glosario-de-términos)
  - [9.6. Ejercicios de repaso](#96-ejercicios-de-repaso)
  - [9.7. ¿Qué viene después?](#97-qué-viene-después)
  - [9.8. Mapa de conexiones entre temas](#98-mapa-de-conexiones-entre-temas)



# 9. Resumen y conclusiones UD03

> 💡 **Punto de partida:** Has pasado de manejar variables individuales a manipular colecciones enteras de datos. Has aprendido a almacenar, recorrer, ordenar, buscar y validar información. Estas son las bases sobre las que se construye toda la programación real.

**Objetivos de aprendizaje:**

- Repasar los conceptos fundamentales de la unidad
- Consolidar el vocabulario técnico
- Tener una referencia rápida para el examen

## 9.1. Mapa conceptual de la unidad

```mermaid
graph TD
    UD03["UD03: Almacenamiento<br/>Estático y Cadenas"] --> ARR["Arrays"]
    UD03 --> CAD["Cadenas"]
    UD03 --> ORD["Ordenación y<br/>Búsqueda"]
    ARR --> A1["Introducción"]
    ARR --> A2["Unidimensionales"]
    ARR --> A3["Multidimensionales"]
    ARR --> A4["Doble Búfer"]
    A1 --> A11["Indexación basada en 0"]
    A1 --> A12["Localidad de referencia"]
    A2 --> A21["Creación y valores por defecto"]
    A2 --> A22["Recorrido (for/for-each)"]
    A2 --> A23["Paso a métodos (copia de la referencia)"]
    A2 --> A24["Clonación y alias"]
    A2 --> A25["varargs y final"]
    A3 --> A31["Rectangulares vs escalonadas"]
    A3 --> A32["Recorrido con bucles anidados"]
    A3 --> A33["Clonación profunda"]
    A3 --> A34["Orden de índices (rendimiento)"]
    A4 --> A41["Front y Back Buffer"]
    A4 --> A42["Swap O(1)"]
    CAD --> C1["Inmutabilidad"]
    CAD --> C2["Métodos esenciales"]
    CAD --> C3["StringBuilder"]
    CAD --> C4["String Interning"]
    ORD --> O1["Ordenación"]
    ORD --> O2["Búsqueda"]
    O1 --> O11["Burbuja, Selección, Inserción"]
    O1 --> O12["Shell Sort, QuickSort"]
    O2 --> O21["Lineal O(n)"]
    O2 --> O22["Binaria O(log n)"]
    RE["Expresiones Regulares"] --> RE1["Metacaracteres"]
    RE --> RE2["matches, Pattern/Matcher, replaceAll"]
    RE --> RE3["Validaciones comunes"]
    UD03 --> RE
    style UD03 fill:#2196F3,color:#fff
    style ARR fill:#4CAF50,color:#fff
    style CAD fill:#FF9800,color:#fff
    style ORD fill:#9C27B0,color:#fff
    style RE fill:#f44336,color:#fff
    style A1 fill:#607D8B,color:#fff
    style A2 fill:#607D8B,color:#fff
    style A3 fill:#607D8B,color:#fff
    style A4 fill:#607D8B,color:#fff
    style C1 fill:#607D8B,color:#fff
    style C2 fill:#607D8B,color:#fff
    style C3 fill:#607D8B,color:#fff
    style C4 fill:#607D8B,color:#fff
    style O1 fill:#607D8B,color:#fff
    style O2 fill:#607D8B,color:#fff
    style RE1 fill:#607D8B,color:#fff
    style RE2 fill:#607D8B,color:#fff
    style RE3 fill:#607D8B,color:#fff
```

## 9.2. Conceptos clave

### Introducción a los arrays

- **Array:** Estructura de datos estática, elementos del mismo tipo, tamaño fijo
- **Indexación basada en cero:** Primer elemento en índice 0 (Java, C#, Python)
- **Contigüidad en memoria:** Elementos pegados → acceso $O(1)$
- **Localidad de referencia:** El procesador carga datos cercanos en caché
- **`ArrayIndexOutOfBoundsException`:** Error al acceder a un índice fuera de límites

📌 **Ejemplo real:** Spotify almacena tu lista de reproducción como un array de canciones. Cada canción tiene un índice y todas son del mismo tipo.

### Arrays unidimensionales

- **Creación:** `int[] arr = new int[5];` o `int[] arr = {1, 2, 3};`
- **Valores por defecto:** Numéricos → `0`, `boolean` → `false`, `char` → `'\u0000'`, objetos (`String`...) → `null`
- **`length`:** Número total de elementos (atributo, sin paréntesis, solo lectura)
- **`for`:** Recorre modificando o accediendo por índice
- **for-each:** Recorre solo leyendo, sin índice
- **Paso a métodos:** Se copia la referencia; modificar elementos afecta al original, reasignar no
- **Reemplazar el array:** El método lo devuelve y el llamador lo asigna (`a = Arrays.copyOf(a, n)`)
- **Clonación:** Crear nuevo array + copiar valores (`clone()`, `Arrays.copyOf`)
- **Varargs (`tipo...`):** Número variable de argumentos (se convierte en array)
- **Parámetro `final`:** La referencia no se puede reasignar (los elementos sí se pueden tocar)
- **Identidad vs igualdad:** `==` compara dirección; `Arrays.equals` compara contenido
- **Alias:** `b = a` crea dos nombres para el mismo array

📌 **Ejemplo real:** YouTube usa un bucle `for` para cargar los 50 primeros comentarios de un vídeo.

### Arrays multidimensionales

- **Rectangular:** `new int[filas][columnas]` — todas las filas igual tamaño
- **Escalonada:** `new int[filas][]` — filas de tamaño variable
- **Array de arrays:** En Java toda matriz es un array de referencias a filas
- **`matriz.length` / `matriz[i].length`:** Filas / columnas de la fila `i`
- **Recorrido por filas:** Más rápido — memoria contigua (cache-friendly)
- **Copia profunda:** Clonar exterior + cada fila
- **`clone()`:** Siempre superficial en matrices (comparte las filas)
- **`Arrays.deepToString` / `Arrays.deepEquals`:** Mostrar / comparar matrices

📌 **Ejemplo real:** Un tablero de Battleship es una matriz `char[10][10]` donde cada posición contiene `'A'` (Agua), `'B'` (Barco) o `'D'` (Disparo).

### Doble búfer

- **Front Buffer:** El que se muestra en pantalla
- **Back Buffer:** El que se está preparando
- **Swap:** Intercambio de referencias — $O(1)$
- **Tearing:** Imagen rota por mostrar frames a medio pintar

📌 **Ejemplo real:** Netflix usa Doble Búfer al reproducir vídeo. Mientras ves el frame actual, el siguiente se descarga en el Back Buffer.

### Cadenas de texto

- **Inmutabilidad:** `String` no puede modificarse — cada cambio crea una nueva
- **Acceso por posición:** `cadena.charAt(i)` devuelve el carácter en posición i
- **Métodos esenciales:** `contains`, `replace`, `split`, `join`, `substring`
- **Comparación:** `equals` / `equalsIgnoreCase`, nunca `==`
- **Formato:** `String.format` / `printf` con `%d`, `%s`, `%.2f`...
- **`StringBuilder`:** Búfer mutable para construir texto eficientemente
- **String Interning:** Pool de cadenas — literales iguales comparten memoria

📌 **Ejemplo real:** Spotify usa `split` para separar los artistas de una canción cuando tienen varios nombres.

### Expresiones regulares

- **Regex:** Patrón de búsqueda y validación de texto
- **Metacaracteres:** `\d`, `\w`, `+`, `*`, `^`, `$`, `[]`
- **`texto.matches(patron)`:** Devuelve `true` si el texto completo cumple el patrón
- **`Pattern` / `Matcher`:** `find()` avanza a la siguiente coincidencia y `group(n)` la devuelve
- **`replaceAll()`:** Sustituye texto que cumpla el patrón (`$1`, `$2`... para grupos)
- **Greediness:** `+`/`*` son codiciosos; añade `?` para hacerlos lazy
- **Doble barra:** En Java cada `\` de la regex se escribe `\\` (`"\\d"`)

📌 **Ejemplo real:** Instagram usa regex para validar usernames — solo letras, números, puntos y guiones bajos, entre 3 y 30 caracteres.

### Algoritmos de ordenación y búsqueda

> 📝 **Nota:** Un algoritmo es **estable** si mantiene el orden original de los elementos que tienen el mismo valor. Por ejemplo, si dos películas tienen rating 5 y la primera aparece antes, después de ordenar sigue estando antes.

| Algoritmo | Complejidad | Estable | Cuándo usarlo |
| :--- | :---: | :---: | :--- |
| **Burbuja** | $O(n^2)$ | ✅ | Didáctico, arrays pequeños |
| **Selección** | $O(n^2)$ | ❌ | Intercambio costoso |
| **Inserción** | $O(n^2)$ | ✅ | Arrays pequeños o casi ordenados |
| **Shell Sort** | $O(n^{1.5})$ promedio | ❌ | Compromiso para arrays medianos |
| **QuickSort** | $O(n \log n)$ | ❌ | Más rápido en la práctica |
| **Merge Sort** | $O(n \log n)$ | ✅ | Garantizado y estable (usa array auxiliar) |
| **Búsqueda Lineal** | $O(n)$ | N/A | Arrays no ordenados |
| **Búsqueda Binaria** | $O(\log n)$ | N/A | Arrays ordenados |
| **Búsqueda Binaria Recursiva** | $O(\log n)$ | N/A | Arrays ordenados, código recursivo |

📌 **Ejemplo real:** Netflix usa Búsqueda Binaria sobre títulos ordenados. Con millones de películas, $O(\log n)$ es mucho más rápido que $O(n)$.

## 9.3. Errores comunes a evitar

| Error | Por qué está mal | Cómo evitarlo |
| :--- | :--- | :--- |
| **Acceder a `array[array.length]`** | `ArrayIndexOutOfBoundsException` | Usar `length - 1` para el último |
| **`b = a` y pensar que es copia** | Alias — mismo objeto | Usar clonación manual o `clone()` |
| **Comparar arrays o `String` con `==`** | Compara referencias, no contenido | `Arrays.equals(a, b)` / `s1.equals(s2)` |
| **Imprimir un array con `println(array)`** | Muestra algo como `[I@1b6d3586` | `Arrays.toString(array)` |
| **Llamar a `redimensionar(a, n)` sin asignar** | El array nuevo se pierde | `a = redimensionar(a, n)` |
| **Concatenar con `+` en bucle** | $O(n^2)$ — crear cadenas intermedias | Usar `StringBuilder` |
| **Escribir `"\d"` en una regex** | Error de compilación: escape ilegal | Doblar la barra: `"\\d"` |
| **`split(".")` o `split("\|")`** | El punto y la barra son metacaracteres | `split("\\.")`, `split("\\\|")` |
| **Recorrer matriz por columnas** | Cache misses — lento | Recorrer por filas (índice `i` primero) |
| **Usar for-each para modificar** | No permite modificar elementos | Usar `for` con índice |
| **Olvidar comprobar `null` en arrays de objetos** | `NullPointerException` | `if (x != null)` o `Objects.requireNonNullElse` |
| **Regex sin `^` y `$` (con `find`)** | Permite basura antes/después | Anclar con `^` y `$`, o usar `matches` |
| **Clonar solo el array exterior de una matriz** | Filas compartidas — dependencia parcial | Clonar cada fila |

## 9.4. Checklist de supervivencia

Antes de dar por cerrado el tema, asegúrate de poder responder **SÍ** a estas preguntas:

- [ ] ¿Sé crear un array unidimensional y multidimensional en Java?
- [ ] ¿Conozco los valores por defecto de cada tipo (`int` → 0, `String` → null)?
- [ ] ¿Sé recorrer un array con `for` y for-each?
- [ ] ¿Entiendo qué pasa al pasar un array a un método (copia de la referencia)?
- [ ] ¿Sé hacer una clonación profunda de una matriz?
- [ ] ¿Sé redimensionar un array devolviendo el nuevo (o con `Arrays.copyOf`)?
- [ ] ¿Sé por qué `b = a` crea un alias y no una copia?
- [ ] ¿Comparo arrays con `Arrays.equals` y cadenas con `equals`?
- [ ] ¿Entiendo la inmutabilidad de `String` y por qué usar `StringBuilder`?
- [ ] ¿Sé crear un patrón regex básico y validar con `matches`?
- [ ] ¿Recuerdo por qué recorrer una matriz por filas es más rápido?
- [ ] ¿Sé dibujar el diagrama de Swap del Doble Búfer?
- [ ] ¿Conozco la complejidad Big O de cada algoritmo?

> 🔧 **Truco mnemotécnico:**
> - **`for`** = **F**ijo → sabes cuántas veces
> - **for-each** = Para cada → solo lectura
> - **`return`** = **R**eemplazar → el método devuelve el array nuevo y tú lo asignas
> - **`final`** = **F**irme → la referencia no cambia (los elementos, sí)

## 9.5. Glosario de términos

| Término | Definición |
| :--- | :--- |
| **Array** | Estructura de datos estática con elementos del mismo tipo |
| **Índice** | Posición de un elemento dentro del array (empieza en 0) |
| **`length`** | Atributo que devuelve el número de elementos de un array |
| **Paso por valor de la referencia** | Lo que hace Java con arrays y objetos: se copia la referencia, no el contenido |
| **Clonación profunda** | Copiar el array y todos sus elementos de forma independiente |
| **Alias** | Dos variables que apuntan al mismo objeto en memoria |
| **Matriz rectangular** | Array multidimensional con todas las filas del mismo tamaño |
| **Matriz escalonada** | Array de arrays con filas de tamaño variable |
| **Swap** | Intercambio de referencias — operación $O(1)$ |
| **Doble Búfer** | Dos búferes: uno visible, otro preparándose |
| **Tearing** | Imagen rota por mostrar frames a medio pintar |
| **Inmutabilidad** | No poder modificar un dato una vez creado |
| **`StringBuilder`** | Búfer mutable para construir cadenas eficientemente |
| **Varargs** | Parámetro `tipo...` que acepta un número variable de argumentos |
| **Maven** | Herramienta que gestiona las dependencias de un proyecto Java (`pom.xml`) |
| **Regex** | Patrón de búsqueda y validación de texto |
| **Metacarácter** | Símbolo especial en regex (`\d`, `\w`, `+`, `*`) |
| **Greediness** | Cuantificadores codiciosos que capturan el máximo texto |
| **Big O** | Notación para comparar rendimiento de algoritmos |
| **Burbuja** | Ordenación comparando adyacentes — $O(n^2)$ |
| **Selección** | Ordenación buscando el mínimo — $O(n^2)$ |
| **Inserción** | Ordenación insertando en posición — $O(n^2)$ |
| **Shell Sort** | Inserción con brechas — $O(n^{1.5})$ promedio |
| **QuickSort** | Divide y vencerás con pivote — $O(n \log n)$ |
| **Merge Sort** | Divide y combina con un array auxiliar — $O(n \log n)$ siempre, estable |
| **Búsqueda Lineal** | Recorre todo el array — $O(n)$ |
| **Búsqueda Binaria** | Divide por la mitad — $O(\log n)$, requiere ordenación |
| **Búsqueda Binaria Recursiva** | Divide por la mitad llamándose a sí misma — $O(\log n)$ |
| **Caso base** | Condición que corta una recursión para que no sea infinita |

## 9.6. Ejercicios de repaso

1. **Crea un array** de 10 enteros, rellénalo con los números del 1 al 10 y muéstralo por consola
2. **Invierte un array** sin crear uno nuevo (usa intercambio de posiciones)
3. **Busca el máximo** de un array sin usar `Arrays.sort`
4. **Crea una matriz 3x3** y muestra su diagonal principal
5. **Clona una matriz escalonada** de forma profunda y compruébalo con `Arrays.deepEquals` y `==`
6. **Valida un email** con regex y muestra si es válido
7. **Implementa Búsqueda Binaria** y pruébala con un array ordenado
8. **Ordena un array** con Selection Sort y cuenta los intercambios
9. **Construye un log** con `StringBuilder` en lugar de concatenar con `+`
10. **Extrae las fechas** de un texto usando regex con grupos de captura
11. **Reescribe la Búsqueda Binaria en versión recursiva** y compara cuántos pasos da una y otra sobre el mismo array

## 9.7. ¿Qué viene después?

En la **UD 04: Programación Orientada a Objetos** aprenderás a organizar el código en **clases** y **objetos**, usando **encapsulación**. Los arrays que has aprendido aquí serán la base para almacenar colecciones de objetos.

| Tema de la UD actual | Se usa en la siguiente UD para |
| :--- | :--- |
| Arrays unidimensionales | Almacenar colecciones de objetos (hasta UD07) |
| Arrays multidimensionales | Tableros, imágenes, mapas de juego |
| Clonación profunda | Copiar objetos sin dependencias |
| Paso de referencias a métodos | Métodos que modifican colecciones y objetos |
| Cadenas y Regex | Validación de datos en objetos |
| Ordenación y búsqueda | Encontrar y ordenar objetos en colecciones |

## 9.8. Mapa de conexiones entre temas

```mermaid
graph LR
    UD01["UD01:<br/>Introducción"] --> UD02["UD02:<br/>Estructurada<br/>y Modular"]
    UD02 --> UD03["UD03:<br/>Almacenamiento<br/>Estático"]
    UD03 --> UD04["UD04:<br/>POO"]
    UD04 --> UD05["UD05:<br/>POO<br/>Avanzada"]
    UD05 --> UD06["UD06:<br/>Genérica<br/>y Funcional"]
    UD06 --> UD07["UD07:<br/>Colecciones<br/>Dinámicas"]
    UD07 --> UD08["UD08:<br/>Ficheros"]
    UD08 --> UD09["UD09:<br/>Bases de<br/>Datos"]
    UD09 --> UD10["UD10:<br/>BDOO"]
    UD10 --> UD11["UD11:<br/>Interfaces<br/>Gráficas"]
    style UD01 fill:#4CAF50,color:#fff
    style UD02 fill:#4CAF50,color:#fff
    style UD03 fill:#2196F3,color:#fff
    style UD04 fill:#FF9800,color:#fff
    style UD05 fill:#FF9800,color:#fff
    style UD06 fill:#9C27B0,color:#fff
    style UD07 fill:#9C27B0,color:#fff
    style UD08 fill:#f44336,color:#fff
    style UD09 fill:#f44336,color:#fff
    style UD10 fill:#f44336,color:#fff
    style UD11 fill:#607D8B,color:#fff
```

## Buenas prácticas

- [ ] Repasar los conceptos clave antes de empezar la práctica
- [ ] Seguir el patrón Análisis → Diseño → Codificación
- [ ] Usar el resumen como referencia rápida durante el examen
- [ ] Practicar los ejercicios de repaso hasta dominarlos
- [ ] Revisar el checklist de supervivencia antes de la evaluación
