- [2. Arrays unidimensionales](#2-arrays-unidimensionales)
  - [2.1. Definición, creación y valores por defecto](#21-definición-creación-y-valores-por-defecto)
    - [2.1.1. Inmutabilidad del tamaño y creación](#211-inmutabilidad-del-tamaño-y-creación)
    - [2.1.2. Valores por defecto y gestión de la nulidad](#212-valores-por-defecto-y-gestión-de-la-nulidad)
    - [2.1.3. El array que ya usas: `String[] args`](#213-el-array-que-ya-usas-string-args)
  - [2.2. Obtener el tamaño con `length` y recorrido](#22-obtener-el-tamaño-con-length-y-recorrido)
    - [2.2.1. `array.length`](#221-arraylength)
    - [2.2.2. Recorrido con bucle `for`](#222-recorrido-con-bucle-for)
    - [2.2.3. Recorrido con bucle for-each](#223-recorrido-con-bucle-for-each)
    - [2.2.4. Recorrido con filtrado de nulos](#224-recorrido-con-filtrado-de-nulos)
  - [2.3. Paso de arrays a métodos, devolución y clonación](#23-paso-de-arrays-a-métodos-devolución-y-clonación)
    - [2.3.1. Primero el símil: cómo se pasa un valor de tipo primitivo](#231-primero-el-símil-cómo-se-pasa-un-valor-de-tipo-primitivo)
    - [2.3.2. Qué guarda una variable de array: una referencia](#232-qué-guarda-una-variable-de-array-una-referencia)
    - [2.3.3. Qué se pasa al llamar a un método: la referencia, no los datos](#233-qué-se-pasa-al-llamar-a-un-método-la-referencia-no-los-datos)
    - [2.3.4. Aclarando el mal dicho: los arrays no pasan por referencia](#234-aclarando-el-mal-dicho-los-arrays-no-pasan-por-referencia)
    - [2.3.5. Cuando el método debe reemplazar el array: devolverlo](#235-cuando-el-método-debe-reemplazar-el-array-devolverlo)
    - [2.3.6. Con `final`: cuando el método solo lee el array](#236-con-final-cuando-el-método-solo-lee-el-array)
    - [2.3.7. Clonación manual para romper la referencia](#237-clonación-manual-para-romper-la-referencia)
    - [2.3.8. Devolución de arrays](#238-devolución-de-arrays)
  - [2.4. Número variable de argumentos (varargs)](#24-número-variable-de-argumentos-varargs)
  - [2.5. Identidad vs. igualdad (referencia vs. contenido)](#25-identidad-vs-igualdad-referencia-vs-contenido)
  - [2.6. Copias, clonación y la inmutabilidad del tamaño](#26-copias-clonación-y-la-inmutabilidad-del-tamaño)
    - [2.6.1. Copia superficial y copia profunda: copiar y clonar arrays](#261-copia-superficial-y-copia-profunda-copiar-y-clonar-arrays)
    - [2.6.2. El problema del redimensionado: el acordeón](#262-el-problema-del-redimensionado-el-acordeón)
    - [2.6.3. Métodos del sistema: `System.arraycopy`, `clone()` y `Arrays.copyOf`](#263-métodos-del-sistema-systemarraycopy-clone-y-arrayscopyof)
  - [2.7. La trampa del alias](#27-la-trampa-del-alias)
  - [2.8. Arrays de tipos compuestos](#28-arrays-de-tipos-compuestos)



# 2. Arrays unidimensionales

> 💡 **Punto de partida:** Cuando abres tu lista de reproducción de Spotify, ¿te has fijado en que cada canción tiene un número de posición? La canción 0, la 1, la 2... Eso es un array: una lista ordenada donde cada elemento tiene una posición fija. Pero, ¿cómo se crea? ¿Cómo se recorre? ¿Qué pasa si quieres hacer una copia?

En este punto aprenderás a crear, recorrer y manipular arrays unidimensionales en Java: definición, valores por defecto, bucles, paso a métodos y clonación.

**Objetivos de aprendizaje:**

- Declarar y crear arrays unidimensionales en Java
- Conocer los valores por defecto según el tipo de dato
- Recorrer arrays con `for` y for-each
- Entender qué ocurre al pasar un array a un método y cómo clonarlo
- Diferenciar identidad (`==`) de igualdad (contenido, `Arrays.equals`)
- Usar los varargs (`tipo...`) y los parámetros `final`
- Trabajar con `String[] args` y redimensionar arrays

> 📝 **Nota sobre los ejemplos:** Como en la UD02, los fragmentos se suponen **dentro del método `main`** y los métodos que definimos son **`static`** y están **en la misma clase**. Las clases de utilidad como `Arrays` necesitan su `import java.util.Arrays;`.

## 2.1. Definición, creación y valores por defecto

### 2.1.1. Inmutabilidad del tamaño y creación

| Característica | Detalle | Sintaxis Java |
| :--- | :--- | :--- |
| **Tamaño Fijo** | Se define al crear y **no puede cambiarse** | `int[] numeros = new int[10];` |
| **Homogeneidad** | Todos los elementos del mismo tipo | `String[] dias = new String[] {"Lun", "Mar", "Mié"};` |
| **Inicialización directa** | Asignar valores al crear | `int[] pares = {2, 4, 6, 8};` |

```java
// ✅ Creación con tamaño fijo (valores por defecto: 0)
int[] edades = new int[5];

// ✅ Creación con valores iniciales
String[] frutas = {"Manzana", "Pera", "Naranja"};

// ✅ Creación explícita
double[] precios = new double[] {9.99, 19.99, 29.99};
```

> 📝 **Nota:** La forma corta `{...}` solo vale **al declarar** la variable. Si quieres asignar un array nuevo a una variable que ya existe, necesitas la forma explícita: `precios = new double[] {1.5, 2.5};`. Java también admite poner los corchetes detrás del nombre (`int edades[]`), heredado de C, pero la convención es ponerlos junto al tipo: `int[] edades`.

![array](./images/arrays.jpg)

### 2.1.2. Valores por defecto y gestión de la nulidad

Cuando creas un array solo con su tamaño, Java lo rellena automáticamente:

| Tipo de Array | Valor por Defecto | Ejemplo |
| :--- | :--- | :--- |
| **Numérico** (`int[]`, `double[]`) | `0` / `0.0` | `new int[3]` → `{0, 0, 0}` |
| **Booleano** (`boolean[]`) | `false` | `new boolean[2]` → `{false, false}` |
| **Carácter** (`char[]`) | `'\u0000'` (carácter nulo) | `new char[2]` → `{'\u0000', '\u0000'}` |
| **Cadena** (`String[]`) | `null` | `new String[2]` → `{null, null}` |
| **Envoltorio** (`Integer[]`, `Double[]`) | `null` | `new Integer[2]` → `{null, null}` |

> 📝 **Nota:** En Java los tipos primitivos (`int`, `double`...) **nunca** pueden valer `null`. Si necesitas un número que pueda "no tener valor", se usa su **clase envoltorio** (`Integer`, `Double`...), que sí admite `null`. Lo verás en detalle en la UD04 sobre POO.

> ⚠️ **Advertencia:** `String[]` se inicializa a `null`, **no** a `""`. Si intentas llamar a un método de un elemento sin comprobarlo, obtendrás `NullPointerException`.

```java
Integer[] numerosOpcionales = new Integer[3];
numerosOpcionales[0] = 5;

// ❌ Peligro: operar con un null (Java intenta convertirlo a int y falla)
// System.out.println(numerosOpcionales[1] + 1);  // NullPointerException

// ✅ Solución 1: valor por defecto si es null
int valor = Objects.requireNonNullElse(numerosOpcionales[1], 0);   // import java.util.Objects;
System.out.println("Con valor por defecto: " + (valor + 1));

// ✅ Solución 2: Comprobación explícita
if (numerosOpcionales[1] != null)
    System.out.println("Con if: " + (numerosOpcionales[1] + 1));
else
    System.out.println("Valor nulo, no se puede operar");
```

📌 **Ejemplo real:** Netflix usa arrays de perfiles. Si un usuario solo tiene 2 perfiles pero el array tiene 5 posiciones, las 3 restantes son `null`. Cuando intentas acceder a un perfil vacío, la app comprueba el `null` antes de mostrar datos.

### 2.1.3. El array que ya usas: `String[] args`

Antes de declarar tu primer array, ya estás usando uno: **`args` es el parámetro del método `main`** — un `String[]` con los argumentos que pasas por línea de comandos.

```java
public static void main(String[] args) {
    System.out.println("Argumentos recibidos: " + args.length);

    for (int i = 0; i < args.length; i++) {
        System.out.println("  args[" + i + "] = " + args[i]);
    }
}
```

Si ejecutas la app pasándole dos argumentos:

```bash
java Main.java Hola Mundo
```

`args` contiene `{"Hola", "Mundo"}`, su `length` es 2 y lo recorres con `for` o for-each como cualquier otro array de cadenas. Si no pasas ningún argumento, `args.length` es 0: un array **vacío**, no `null`.

> 💡 **En Eclipse:** *Run → Run Configurations... → pestaña Arguments → Program arguments*. Escribe ahí `Hola Mundo` y ejecuta.

📌 **Ejemplo real:** Cuando ejecutas `git commit -m "mensaje"`, Git recibe `commit` y el mensaje como argumentos de línea de comandos: internamente es lo mismo — un array de cadenas que otro programa recorre.

> 💡 **Consejo:** `args` es un array normal, así que puedes pasarlo a tus métodos (`imprimirArgumentos(args)`) y procesarlo con todas las herramientas de este punto.

## 2.2. Obtener el tamaño con `length` y recorrido

### 2.2.1. `array.length`

El atributo `length` devuelve el número total de elementos. Es la forma fiable de conocer el límite del array.

```java
String[] colores = {"Rojo", "Verde", "Azul"};
System.out.println("Longitud: " + colores.length);            // 3
System.out.println("Último índice: " + (colores.length - 1)); // 2
```

> 💡 **Consejo:** El último elemento siempre está en `array.length - 1`. Si accedes a `array[array.length]`, obtienes `ArrayIndexOutOfBoundsException`.

> ⚠️ **Cuidado:** en los arrays es `length` **sin paréntesis** (es un atributo). En los `String` es `length()` **con paréntesis** (es un método). Confundirlos da error de compilación.

### 2.2.2. Recorrido con bucle `for`

El bucle `for` se usa cuando necesitas **modificar** elementos o conocer el **índice** actual.

```mermaid
graph TD
    START(("Inicio")) --> INIT["i = 0"]
    INIT --> COND{"¿i < length?"}
    COND -->|"Sí"| ACCESO["Acceso: array[i]"]
    ACCESO --> PROCESO["Procesar elemento"]
    PROCESO --> INC["i++"]
    INC --> COND
    COND -->|"No"| FIN(("Fin"))
    style START fill:#4CAF50,color:#fff
    style FIN fill:#f44336,color:#fff
    style COND fill:#FF9800,color:#fff
    style ACCESO fill:#2196F3,color:#fff
    style PROCESO fill:#9C27B0,color:#fff
```

```java
int[] calificaciones = new int[5];

// ✅ Recorrer y modificar con for
for (int i = 0; i < calificaciones.length; i++) {
    calificaciones[i] = i * 10;
    System.out.println("Índice " + i + ": " + calificaciones[i]);
}
// Salida: 0, 10, 20, 30, 40
```

📌 **Ejemplo real:** YouTube usa un bucle `for` para cargar los 50 primeros comentarios de un vídeo. Cada comentario se accede por su índice y se muestra en pantalla.

### 2.2.3. Recorrido con bucle for-each

El for-each (`for (tipo x : array)`) se usa cuando solo necesitas **leer** los valores. Es más seguro porque no puedes equivocarte con el índice. Se lee: "**para cada** día **en** diasSemana".

```java
String[] diasSemana = {"L", "M", "X", "J", "V", "S", "D"};

// ✅ Recorrer con for-each (solo lectura)
for (String dia : diasSemana) {
    System.out.println("Día: " + dia);
}
```

| Bucle | Cuándo usarlo | Ventaja |
| :--- | :--- | :--- |
| `for` | Necesitas modificar o conocer el índice | Acceso directo por posición |
| for-each | Solo necesitas leer cada elemento | Más seguro y legible |

> ⚠️ **Advertencia:** Asignar a la variable del for-each **no modifica el array**: `for (int n : numeros) n = 0;` solo cambia una copia local en cada vuelta. Para modificar, usa el `for` con índice.

> 💡 **Truco:** Para mostrar un array entero de un vistazo, `System.out.println(numeros)` **no sirve** (imprime algo como `[I@1b6d3586`, la "dirección" del objeto). Usa `Arrays.toString(numeros)` → `[10, 20, 30]`.

### 2.2.4. Recorrido con filtrado de nulos

Para arrays de objetos (`String[]`, `Integer[]`...), debes comprobar `null` antes de usar cada elemento.

```java
String[] nombres = new String[3];
nombres[0] = "Ana";
nombres[2] = "Luis";

// ✅ Filtrado con for-each + if
for (String nombre : nombres) {
    if (nombre != null)
        System.out.println("Usuario: " + nombre);
    else
        System.out.println("Posición vacía");
}

// ✅ Alternativa más concisa con un valor por defecto
for (String nombre : nombres) {
    System.out.println("Usuario: " + Objects.requireNonNullElse(nombre, "vacío"));
}
```

> 📝 **Nota:** Concatenar un `null` con `+` **no** falla: `"Usuario: " + null` produce el texto `"Usuario: null"`. Lo que falla es **llamar a un método** sobre él (`nombre.length()`), que lanza `NullPointerException`.

Cuando el elemento puede ser `null`, además del `if` clásico hay dos técnicas habituales para recorrer el array sin estrellarte:

**Cortocircuito con `&&`: comprueba antes de usar.** Como `&&` no evalúa la segunda parte si la primera es `false`, puedes comprobar el `null` y usar el valor en la misma condición:

```java
for (String nombre : nombres) {
    // Si nombre es null, nombre.length() NUNCA se llega a ejecutar
    if (nombre != null && nombre.length() > 3)
        System.out.println(nombre + " tiene más de 3 caracteres");
}
```

**`instanceof` con patrón: comprueba y extrae en un paso (Java 16+).** La expresión `x instanceof String n` pregunta «¿`x` es un `String` (y, por tanto, no es `null`)?» y, si lo es, **lo deja guardado en `n`**. Resulta especialmente útil con arrays de `Object`, donde además comprueba el tipo:

```java
Object[] datos = {"Ana", null, 42, "Luis"};

for (Object d : datos) {
    if (d instanceof String n)   // si es un String no nulo, n ya contiene el valor
        System.out.println("Usuario: " + n + " (longitud " + n.length() + ")");
    else
        System.out.println("Posición vacía o que no es texto");
}
```

> 💡 **Consejo:** Usa `x != null && ...` cuando solo quieres **consultar algo puntual**, `instanceof` con patrón cuando necesitas comprobar el **tipo** además del `null`, y `Objects.requireNonNullElse(x, porDefecto)` cuando necesitas **un valor concreto** sí o sí. Con cualquiera de ellas, el array puede estar lleno de huecos `null` y el programa sigue en pie.

## 2.3. Paso de arrays a métodos, devolución y clonación

### 2.3.1. Primero el símil: cómo se pasa un valor de tipo primitivo

Antes de meternos con arrays conviene fijar qué significa "pasar un valor a un método" con un tipo que ya dominas: un `int`. Los tipos primitivos (`int`, `double`, `boolean`, `char`) guardan **el dato dentro de la propia variable**. Al llamar a un método, Java hace una **copia literal** de ese dato: el método trabaja con su propia ficha, y lo que haga en ella no toca la del llamador.

```mermaid
graph TB
    subgraph LLAMADOR["Stack: llamador"]
        A["int a = 5"]
    end
    subgraph FUNCION["Stack: duplicar(int x)"]
        B["int x = 5  (copia de a)"]
    end
    A -->|"se copia el valor 5"| B
    style A fill:#2196F3,color:#fff
    style B fill:#607D8B,color:#fff
```

```java
static void duplicar(int x) {
    x = x * 2;   // multiplica SU copia
}

int a = 5;
duplicar(a);
System.out.println(a);   // 5 — 'a' no se enteró
```

Dentro del método `x` vale 10, pero al salir esa copia desaparece: `a` seguía con 5 todo el rato.

> 💡 **Analogía:** Es como **fotocopiar** un documento y dar la copia a un compañero. Si él escribe sobre la fotocopia, tu original sigue intacto: son dos papeles distintos.

📌 **Ejemplo real:** En un videojuego, cuando pasas la vida de un personaje a un método `calcularDanyo(int vida)`, el método trabaja sobre una copia: aunque devuelva 0, el personaje no muere hasta que **tú** apliques el resultado a la variable original.

### 2.3.2. Qué guarda una variable de array: una referencia

En Java un array es un **objeto**, y ahí cambia todo: la variable **no contiene los elementos**, contiene una **referencia** (algo así como una dirección, `0x0040`) que indica **dónde** están guardados. Los elementos viven juntos en un bloque contiguo del **heap (montón)**; la variable que apunta a ellos vive en el **stack (pila)**.

```mermaid
graph LR
    subgraph STACK["Stack (pila)"]
        V["datos<br/>valor: 0x0040"]
    end
    subgraph HEAP["Heap (montón)"]
        C0["índice 0<br/>10"]
        C1["índice 1<br/>20"]
        C2["índice 2<br/>30"]
    end
    V -->|"apunta"| C0
    C0 --- C1
    C1 --- C2
    style V fill:#2196F3,color:#fff
    style C0 fill:#4CAF50,color:#fff
    style C1 fill:#4CAF50,color:#fff
    style C2 fill:#4CAF50,color:#fff
```

```java
int[] datos = {10, 20, 30};
// datos   → en el STACK:  la referencia 0x0040
// 0x0040  → en el HEAP:   [10] [20] [30]
System.out.println(datos[0]);   // "sigue la referencia" hasta la celda 0 → 10
```

Cuando escribes `datos[0]`, Java hace exactamente eso: **lee la referencia de `datos`**, salta al bloque del heap y accede a la posición 0. Las direcciones de este ejemplo (`0x0040`) son de mentira —la JVM elige las reales y nunca te las enseña— pero el esquema es este.

> 💡 **Analogía:** La variable es **una nota con la dirección de tu casa**; el array es **la casa con los muebles**. Quien tiene la nota sabe dónde están los muebles, pero no se lleva la casa.

📌 **Ejemplo real:** Tu app de música no duplica millones de canciones cada vez que las usa: guarda **una referencia** a la lista en memoria. La nota pesa unos bytes; la lista puede pesar gigas.

### 2.3.3. Qué se pasa al llamar a un método: la referencia, no los datos

Ahora ya puedes entender qué ocurre cuando haces `modificarContenido(datos)`. **No se copian los tres elementos** —sería un coste enorme en arrays grandes—: lo que se copia, **por valor**, es **la referencia**. En el stack del método aparece una variable nueva con **la misma referencia** que la del llamador, y por lo tanto **ambas apuntan al mismo bloque** del heap.

```mermaid
graph TB
    subgraph STACK["Stack"]
        M["main: datos = 0x0040"]
        F["Método: array = 0x0040"]
    end
    subgraph HEAP["Heap (un solo bloque)"]
        C["[10] [20] [30]"]
    end
    M --> C
    F --> C
    style M fill:#2196F3,color:#fff
    style F fill:#FF9800,color:#fff
    style C fill:#4CAF50,color:#fff
```

De ahí la primera consecuencia: **escribir en los elementos sí se propaga** al llamador, porque se escribe en la misma caja.

```java
static void modificarContenido(int[] array) {
    array[0] = 999;   // escribe en la MISMA celda que main
}

int[] arrayOriginal = {10, 20, 30};
modificarContenido(arrayOriginal);
System.out.println(arrayOriginal[0]);   // 999 — ¡también cambió!
```

```mermaid
graph LR
    subgraph ANTES["Antes"]
        M1["datos = 0x0040"]
        C1["[10] [20] [30]"]
        M1 --> C1
    end
    subgraph DESPUES["Después de array[0] = 999"]
        M2["datos = 0x0040  (igual)"]
        C2["[999] [20] [30]"]
        M2 --> C2
    end
    style M1 fill:#2196F3,color:#fff
    style C1 fill:#4CAF50,color:#fff
    style M2 fill:#2196F3,color:#fff
    style C2 fill:#4CAF50,color:#fff
```

📌 **Ejemplo real:** Cuando editas una canción en una playlist de Spotify, la app modifica la lista directamente: no crea una copia de millones de registros porque sería lento e ineficiente. Todos los sitios que apuntan a esa playlist ven el cambio.

### 2.3.4. Aclarando el mal dicho: los arrays no pasan por referencia

Aquí está el embrollo. De forma popular se dice *«en Java los arrays (y los objetos) pasan **por referencia**»*, y es un **mal dicho**. En Java **todo se pasa por valor** (lo viste en la UD02): lo que ocurre es que el **valor que se copia es la referencia**. Es decir, se copia *una referencia* al array… no el array, y tampoco la variable. De esa ambigüedad nacen las dos consecuencias que ya conoces:

- **Cambiar el contenido** (un elemento): **sí se ve** fuera — es la misma caja.
- **Reasignar el array** (`array = new int[3]`): **no se ve** fuera — solo cambia la copia local de la referencia.

```mermaid
graph TB
    subgraph STACK["Stack"]
        M["main: datos = 0x0040"]
        F["Método: array = 0x0090 (solo su copia apunta al nuevo)"]
    end
    subgraph HEAP["Heap"]
        OLD["0x0040 → [10] [20] [30]  (sigue siendo el de main)"]
        NEW["0x0090 → [0] [0] [0]  (nuevo, huérfano)"]
    end
    M --> OLD
    F --> NEW
    style M fill:#2196F3,color:#fff
    style F fill:#FF9800,color:#fff
    style OLD fill:#4CAF50,color:#fff
    style NEW fill:#f44336,color:#fff
```

```java
// ❌ La reasignación NO llega al llamador
static void reasignar(int[] datos) {
    datos = new int[3];   // solo cambia la COPIA local de la referencia
}

int[] serie = {10, 20, 30};
reasignar(serie);
System.out.println(serie[0]);   // 10 — sigue apuntando al array viejo
```

El array nuevo que creó el método **no lo usa nadie**: cuando el método termina, su copia de la referencia desaparece y el **recolector de basura (Garbage Collector, GC)** libera ese bloque. La reasignación "se pierde por el camino".

| Operación dentro del método | ¿Se ve en el llamador? | Motivo |
| :--- | :--- | :--- |
| Escribir un elemento: `v[0] = 9` | ✅ Sí | Ambas referencias apuntan al mismo bloque |
| Reasignar: `v = new int[…]` | ❌ No | Solo cambia la copia local de la referencia |

📌 **Ejemplo real:** Si dentro de un método "cambias de casa" escribiendo una dirección nueva en **tu** papelito, nadie se entera en casa: en el llamador, el papelito original sigue con la dirección vieja. Para que el cambio se vea, el método tiene que **devolver** el papelito nuevo y que el llamador lo guarde (siguiente apartado).

### 2.3.5. Cuando el método debe reemplazar el array: devolverlo

Otros lenguajes (como C#) tienen un modificador `ref` para que un método pueda reescribir la variable del llamador. **Java no lo tiene.** Si necesitas que un método **reemplace por completo** el array —p.ej. redimensionarlo o vaciarlo—, la solución es que el método **devuelva el array nuevo** y que **el llamador lo asigne** a su variable.

```mermaid
graph TB
    subgraph STACK["Stack (tras serie = reemplazar(serie))"]
        V["serie = 0x0090  ← reasignada por el llamador"]
    end
    subgraph HEAP["Heap"]
        NEW["0x0090 → [0] [0] [0]  (visible en main)"]
        OLD["0x0040 → [10] [20] [30]  (huérfano, lo recoge el GC)"]
    end
    V --> NEW
    style V fill:#9C27B0,color:#fff
    style NEW fill:#4CAF50,color:#fff
    style OLD fill:#f44336,color:#fff
```

```java
// ✅ El método devuelve el array nuevo...
static int[] reemplazar(int[] datos) {
    return new int[datos.length];   // un array nuevo del mismo tamaño
}

int[] serie = {10, 20, 30};
serie = reemplazar(serie);          // ...y el llamador lo asigna
System.out.println(serie[0]);       // 0 — ¡ahora apunta al array nuevo de ceros!
```

📌 **Ejemplo real:** Cuando un juego descarta la partida actual y empieza una nueva, la variable que guarda la partida debe apuntar a **otro** array: eso es un **reemplazo**, no una modificación, y por eso el método que crea la partida nueva la **devuelve**.

> 📝 **Nota:** El caso de uso completo —redimensionar un array— está en la 2.6, y Java ya trae un método que lo hace devolviendo el array nuevo: `Arrays.copyOf(array, n)`. El ejemplo `05-PasoReferencia` de la unidad muestra las distintas formas lado a lado con los mismos datos.

### 2.3.6. Con `final`: cuando el método solo lee el array

Si un método solo va a **leer** el array, puedes marcar el parámetro como `final`. Su efecto es concreto:

- **Reasignar el parámetro → error de compilación.** Dentro del método, la instrucción `datos = new int[0];` no compila: *"The final local variable datos cannot be assigned"* (así lo muestra Eclipse).
- **Aviso importante:** `final` protege **la variable**, no **los elementos** del array. Escribir `datos[0] = 999` **compila** —el compilador solo impide reasignar la referencia— y modificaría el array compartido. `final` es una **promesa de solo lectura** que tú debes cumplir: si el método es de lectura, no toques los elementos.

```java
static int sumarElementos(final int[] datos) {
    int suma = 0;
    for (int e : datos)
        suma += e;

    // datos = new int[0];   // ❌ ERROR de compilación: el parámetro es final
    // datos[0] = 999;       // ⚠️ compila, pero rompe la intención: no lo hagas
    return suma;
}

int[] valores = {10, 20, 30};
System.out.println(sumarElementos(valores));   // 60
```

```mermaid
graph TB
    subgraph STACK["Stack"]
        M["main: datos = 0x0040"]
        F["Método (final): array = 0x0040  (variable no reasignable)"]
    end
    subgraph HEAP["Heap"]
        C["[10] [20] [30]"]
    end
    M --> C
    F --> C
    F -.->|"datos = new int[3] → ERROR de compilación"| ERR["reescribir la referencia: prohibido"]
    style M fill:#2196F3,color:#fff
    style F fill:#9C27B0,color:#fff
    style C fill:#4CAF50,color:#fff
    style ERR fill:#f44336,color:#fff
```

📌 **Ejemplo real:** Los métodos de análisis de los ejemplos de la unidad (`generarInforme`, `sumarPosicionesPares`…) reciben el array solo para leerlo; con `final`, la firma deja escrito que **la referencia no se va a cambiar**, y su nombre y su documentación deben dejar claro que tampoco se tocan los datos.

**Resumen de los tres caminos:**

| Forma | ¿El método escribe elementos? | ¿El método reemplaza el array? | Mecanismo |
| :--- | :--- | :--- | :--- |
| Parámetro normal | ✅ Sí, se propaga | ❌ No (aunque compila, se pierde) | Se copia la referencia |
| Devolver el array (`return`) | ✅ Sí, se propaga | ✅ Sí, si el llamador asigna el resultado | El llamador reasigna su variable |
| Parámetro `final` | ⚠️ Compila, pero no debe (solo lectura) | ❌ Error de compilación | Referencia no reasignable |

```mermaid
graph TB
    P{"¿Qué necesita el método?"}
    P -->|"Solo leer el array"| I["final<br/>parámetro no reasignable"]
    P -->|"Cambiar elementos"| N["Parámetro normal<br/>se copia la referencia"]
    P -->|"Reemplazar el array (new)"| R["Devolver el array nuevo<br/>y que el llamador lo asigne"]
    style P fill:#FF9800,color:#fff
    style I fill:#9C27B0,color:#fff
    style N fill:#2196F3,color:#fff
    style R fill:#4CAF50,color:#fff
```

> ⚠️ **Advertencia:** "Pasar por referencia" y lo que hace Java **no son lo mismo**. En Java siempre viaja una **copia de la referencia** (paso por valor); nunca viaja la variable misma. Por eso el dicho popular engaña: el contenido cambia por la copia de la referencia, no por un paso por referencia de verdad.

> 💡 **Consejo: ¿se puede proteger el array de verdad?** Con lo visto en este punto, **no**: `final` congela la **variable** —la referencia—, no la caja de datos, así que un `datos[0] = 999` dentro del método sigue compilando y surtiendo efecto. Si quieres que el método no pueda estropear tus datos, pásale una **copia** (`datos.clone()`, en la 2.6). Protecciones más fuertes (colecciones inmutables como `List.of(...)`) llegan con las colecciones de la UD07. Tu defensa en este punto es otra: **leer el contrato del método**. Su firma, su nombre y su Javadoc te dicen qué promete hacer con tu array; y si el método es tuyo, tu firma es el contrato que ofreces a los demás.

### 2.3.7. Clonación manual para romper la referencia

Para obtener un array **completamente independiente**, debes crear uno nuevo y copiar elemento por elemento (con primitivos, esto ya es una **copia profunda**).

```java
static int[] clonar(int[] origen) {
    int[] clonado = new int[origen.length];
    for (int i = 0; i < origen.length; i++) {
        clonado[i] = origen[i];  // Copia el valor
    }
    return clonado;
}

int[] arrayA = {10, 20};
int[] arrayClon = clonar(arrayA);

arrayClon[0] = 500;
System.out.println(arrayA[0]);    // 10 — A no cambia
System.out.println(arrayClon[0]); // 500 — el clon es independiente
```

### 2.3.8. Devolución de arrays

Un método que devuelve un array retorna la **referencia**. La variable que recibe el retorno apunta al mismo objeto.

```java
static int[] crearArray(int tamanho) {
    return new int[tamanho];  // Retorna la referencia
}

int[] miArray = crearArray(10);
System.out.println(miArray.length);  // 10
```

> 💡 **Consejo:** Documenta con Javadoc (`/** ... */`, `@param`, `@return`) los métodos que trabajen con arrays, indicando si modifican el array que reciben. Facilita la comprensión y la depuración del código.

> 📝 **Nota:** A veces necesitas devolver un array **junto con** otros valores (por ejemplo, el array y su suma). Java no tiene tuplas, pero tiene **records** (que viste en la UD02):
>
> ```java
> record Resultado(int[] datos, int suma) {}
>
> static Resultado procesarArray(int[] arr) {
>     int s = 0;
>     for (int x : arr) s += x;
>     return new Resultado(arr, s);
> }
>
> Resultado r = procesarArray(new int[] {10, 20, 30});
> System.out.println("Suma: " + r.suma());  // 60
> ```

## 2.4. Número variable de argumentos (varargs)

Los **varargs** (`tipo...`) permiten a un método aceptar un número variable de argumentos. Internamente, el compilador los convierte en un **array**.

```java
static int sumarTodos(int... numeros) {
    int suma = 0;
    for (int num : numeros) {
        suma += num;
    }
    return suma;
}

// ✅ Llamada con argumentos variables
System.out.println(sumarTodos(1, 2, 3));          // 6
System.out.println(sumarTodos(10, 20, 30, 40));   // 100

// ✅ También acepta un array ya hecho
int[] misNumeros = {5, 5, 5};
System.out.println(sumarTodos(misNumeros));       // 15
```

> ⚠️ **Regla:** Los varargs deben ser el **último** parámetro del método y solo puede haber uno.

### El modificador `final` (solo lectura)

`final` se analizó a fondo en la **2.3.6** —con sus diagramas de memoria y con el matiz de qué protege y qué no—; aquí solo el resumen de la firma: el método recibe la referencia del array en una variable **no reasignable** —puede leerlo y recorrerlo, pero **no puede reasignarla** (reasignarla es **error de compilación**)—. Así la cabecera del método ya funciona como una promesa legible: *«esta referencia no la cambio»*, y conviene usarla donde eso sea cierto.

La tabla comparativa de los tres caminos (parámetro normal, devolver el array y `final`), el esquema de decisión *"¿qué necesita el método?"* y el ejemplo completo de `sumarElementos(final int[] datos)` están al final de la 2.3.6.

## 2.5. Identidad vs. igualdad (referencia vs. contenido)

| Concepto | Significado | Cómo se comprueba en Java |
| :--- | :--- | :--- |
| **Identidad** | ¿Apuntan a la **misma dirección**? | `==` |
| **Igualdad** | ¿Tienen el **mismo contenido**? | Método manual o `Arrays.equals(a, b)` |

```java
static boolean sonIguales(int[] a, int[] b) {
    if (a.length != b.length) return false;
    for (int i = 0; i < a.length; i++) {
        if (a[i] != b[i]) return false;
    }
    return true;
}

int[] arrayA = {1};
int[] arrayB = {1};
int[] arrayC = arrayA;  // Misma referencia

System.out.println(arrayA == arrayC);              // true (misma dirección)
System.out.println(arrayA == arrayB);              // false (distinta dirección)
System.out.println(sonIguales(arrayA, arrayB));    // true (mismo contenido)
System.out.println(Arrays.equals(arrayA, arrayB)); // true (lo mismo, ya hecho)
```

> ⚠️ **Advertencia:** `arrayA.equals(arrayB)` **tampoco** compara el contenido: en los arrays, `equals` se comporta igual que `==`. Para comparar contenido usa siempre `Arrays.equals(a, b)`.

> 🔧 **Truco mnemotécnico:** `==` comprueba si son la **misma persona** (misma dirección). `sonIguales` / `Arrays.equals` comprueba si son **gemelos** (mismo contenido pero distinta persona).

## 2.6. Copias, clonación y la inmutabilidad del tamaño

Esta sección se lee en tres bloques: primero, **copiar y clonar** arrays distinguiendo la copia superficial de la profunda, todo con métodos escritos a mano; después, **el problema del redimensionado** —el tamaño no cambia— y su solución, el acordeón, también con código tuyo; y al final, los **métodos del sistema** (`System.arraycopy`, `clone()` y `Arrays.copyOf`) que hacen el mismo trabajo por ti.

### 2.6.1. Copia superficial y copia profunda: copiar y clonar arrays

**Copiar** un array significa crear **otro array nuevo** con los mismos elementos y dejar el original intacto; ojo, `int[] b = a` **no copia nada**, solo añade un segundo nombre para el mismo array (el alias, en la 2.7). **Clonar** es lo mismo, pidiéndoselo al propio array. En los dos casos, lo que hay que mirar es **qué se copia de verdad**:

- **Copia superficial** (*shallow*): se copian los **elementos**. En un `int[]` eso es copiar los datos completos; pero en arrays de objetos (de clases o records, lo verás en la 2.8) se copian las **referencias**: el original y la copia seguirían apuntando a los mismos objetos.
- **Copia profunda** (*deep*): se copian los elementos **y** cada objeto al que apuntan, de modo que cada array queda con lo suyo. Aquí, con arrays de `int`, copiar elemento a elemento ya es una copia completa.

**Algoritmo: copiar un array**

1. Crear un array nuevo con el mismo número de posiciones que el original.
2. Recorrer el original de la posición `0` a `length - 1` y asignar cada elemento a la misma posición del array nuevo.
3. Comprobar la independencia: cambiar un elemento de una copia no toca al otro array.

**Tu método de copiar** (el que escribirías tú):

```java
// El destino lo crea quien llama; el método solo lo rellena
static void copiar(int[] origen, int[] destino) {
    for (int i = 0; i < origen.length; i++) {
        destino[i] = origen[i];  // elemento a elemento
    }
}

int[] original = {10, 20, 30};
int[] copia = new int[original.length];   // el destino debe caber
copiar(original, copia);

copia[0] = 99;
System.out.println(original[0]);  // 10 — el original no se entera
System.out.println(copia[0]);     // 99
```

📌 **Ejemplo real:** Al preparar un informe de notas suele copiarse el array original para ordenarlo a su gusto: el listado del profesor sigue en su orden original y los datos no se alteran.

**Algoritmo: clonar un array**

1. Crear (o pedir al array) uno nuevo con el mismo número de posiciones.
2. Recorrer el original y llenar el nuevo con sus elementos.
3. Resultado: un clon independiente; tocar el clon no afecta al original (ni al revés).

**Tu método de clonar** (la misma idea que en la 2.3.7, aquí junto a su alternativa del sistema):

```java
// El método crea el array nuevo y lo devuelve
static int[] clonar(int[] origen) {
    int[] clon = new int[origen.length];
    for (int i = 0; i < origen.length; i++) {
        clon[i] = origen[i];  // elemento a elemento
    }
    return clon;
}

int[] original = {10, 20, 30};
int[] clon = clonar(original);

clon[0] = 99;
System.out.println(original[0]);  // 10 — el clon no toca al original
System.out.println(clon[0]);      // 99
```

📌 **Ejemplo real:** Un videojuego guarda las opciones de un nivel en un array; antes de que el jugador las cambie, clona el array de configuración —si luego quieres volver al ajuste por defecto, restauras el clon sin recalcular nada—.

> 📝 **Nota:** Fíjate en el contrato de los dos métodos: en **copiar**, el destino lo pone quien llama (como hará `System.arraycopy`); en **clonar**, el array nuevo lo crea el método (como harán `clone()` y `Arrays.copyOf`). Esa es la diferencia entre las dos familias de la 2.6.3.


### 2.6.2. El problema del redimensionado: el acordeón

El atributo `length` es de **solo lectura** (es `final`). No puedes cambiar el tamaño de un array existente. Si necesitas más espacio, debes crear uno nuevo y copiar.

**El acordeón.** Piensa en el array como un acordeón de gajos fijos: no se estira ni se encoge, se **sustituye** por otro de mayor o menor tamaño. Si queremos **aumentar** el tamaño, copiamos los datos en un vector nuevo más grande; si queremos **disminuirlo**, los copiamos en un vector nuevo más pequeño. En los dos casos el proceso es el mismo: **crear → copiar → reasignar**; el vector viejo se queda sin referencias y lo recoge el recolector de basura. ¿Por qué molestarnos? Porque un array está reservado entero aunque no lo uses todo: si crece cuando se llena y encoge cuando sobra, la memoria que ocupas se acerca a la que de verdad necesitas. Si el array tiene huecos (`null`), antes de copiar se compacta para que los datos válidos queden al principio (el recorrido con filtrado de la 2.2.4).

📌 **Ejemplo real:** El historial de Netflix no sabe si tendrás 10 o 10.000 títulos: cuando el espacio se llena lo amplían por bloques y cuando se vacía lo reducen, sin reajustarlo en cada título. Ese crecer y encoger por bloques es el patrón del acordeón (y es justo lo que hace por dentro `ArrayList`, que verás en la UD07).

Ampliar, en un esquema:

```mermaid
graph TD
    A["Array viejo (3 elementos)"] --> B["Crear array nuevo (5 elementos)"]
    B --> C["Copiar 3 elementos"]
    C --> D["Array nuevo: 3 datos + 2 huecos"]
    style A fill:#f44336,color:#fff
    style B fill:#4CAF50,color:#fff
    style C fill:#2196F3,color:#fff
    style D fill:#4CAF50,color:#fff
```

**Algoritmo: ampliar un vector**

1. Calcular el nuevo tamaño (por ejemplo, `tamañoActual + 10`).
2. Crear un array nuevo con ese tamaño: las posiciones nuevas nacen con su valor por defecto.
3. Copiar uno a uno los elementos del array viejo al nuevo (de la posición `0` a `viejo.length - 1`).
4. Reasignar la variable que apuntaba al viejo para que apunte al nuevo —si el trabajo lo hace un método, el método **devuelve** el array nuevo y el llamador lo asigna—.
5. Dejar el array viejo sin referencias: el recolector de basura se ocupará de liberar su memoria.

**Algoritmo: reducir un vector**

1. Calcular el nuevo tamaño (por ejemplo, `tamañoActual - 10`), sin bajar de un mínimo razonable.
2. Crear un array nuevo con ese tamaño.
3. Copiar solo los primeros `min(viejo.length, nuevo.length)` elementos: **lo que no quepa se descarta**, el array no recuerda lo que se queda fuera. Si el array tiene huecos (`null`), el primer paso es compactarlo (2.2.4) para que los datos válidos queden al principio.
4. Reasignar la variable (igual que al ampliar: el método devuelve el array nuevo).
5. El array viejo queda sin referencias y el recolector de basura lo recoge.

Si quieres que esa operación viva en su propio método, el método **no puede reasignar la variable del llamador** (las reglas de la 2.3.4): por eso **devuelve el array nuevo** y es el llamador quien hace la reasignación.

```java
// Método que redimensiona: crea, copia y DEVUELVE el array nuevo
static int[] redimensionar(int[] datos, int nuevoTamano) {
    int[] nuevo = new int[nuevoTamano];

    // Copia solo los que quepan: vale tanto para ampliar como para reducir
    int n = Math.min(datos.length, nuevo.length);
    for (int i = 0; i < n; i++) {
        nuevo[i] = datos[i];  // copia los elementos existentes
    }

    return nuevo;   // devuelve la referencia al array nuevo
}

int[] arrayAntiguo = {10, 20, 30};
arrayAntiguo = redimensionar(arrayAntiguo, 5);   // EL TRUCO: la reasignación la hace el llamador

// arrayAntiguo = {10, 20, 30, 0, 0}
System.out.println(Arrays.toString(arrayAntiguo));     // [10, 20, 30, 0, 0]
System.out.println("Longitud: " + arrayAntiguo.length); // 5

// También sirve para REDUCIR: solo se copian los que quepan
arrayAntiguo = redimensionar(arrayAntiguo, 2);

// arrayAntiguo = {10, 20} — lo que no cupo se descartó
System.out.println(Arrays.toString(arrayAntiguo));     // [10, 20]
System.out.println("Longitud: " + arrayAntiguo.length); // 2
```

**¿Y si se me olvida asignar el resultado?** Es el error típico: `redimensionar(arrayAntiguo, 5);` compila y se ejecuta, pero el array nuevo se pierde y `arrayAntiguo` sigue igual. El resultado de un método que devuelve el array **siempre** hay que guardarlo.

| Estilo | Quién reasigna | Qué hay que escribir | Lectura |
| :--- | :--- | :--- | :--- |
| `a = redimensionar(a, 5)` | El llamador, **desde fuera** | Asignar el resultado | "dámelo hecho" |
| `redimensionar(a, 5)` (sin asignar) | Nadie | — | ❌ el array nuevo se pierde |

> 📝 **Nota:** En C# existe un segundo estilo: un procedimiento que reasigna "desde dentro" gracias al modificador `ref`. En Java no es posible, así que el único estilo es el de devolver el array; esto hace que el código sea más fácil de seguir, porque **toda reasignación se ve en el llamador**.

### 2.6.3. Métodos del sistema: `System.arraycopy`, `clone()` y `Arrays.copyOf`

La **biblioteca estándar de Java** (la *Java Class Library*: la enorme colección de clases que trae el JDK de serie — `String`, `Math`, `Arrays`, `System`...) trae estos métodos hechos para ti. Hacen el mismo trabajo que los algoritmos y los métodos de las 2.6.1 y 2.6.2, pero escritos, probados y optimizados por los creadores de Java; conviene conocerlos porque los verás en cualquier proyecto.

**`System.arraycopy(origen, posOrigen, destino, posDestino, cantidad)`** — copia elementos a un array destino que ya existe. Pide las posiciones de inicio de origen y destino, así que también sirve para copiar un trozo:

```java
int[] original = {10, 20, 30};
int[] copia = new int[original.length];

System.arraycopy(original, 0, copia, 0, original.length);  // origen, desde, destino, desde, cantidad

copia[0] = 99;
System.out.println(original[0]);  // 10 — siguen siendo independientes
System.out.println(copia[0]);     // 99
```

**`original.clone()`** — el array se clona a sí mismo. En Java devuelve ya un array del mismo tipo, **sin necesidad de conversión**:

```java
int[] original = {10, 20, 30};
int[] clon = original.clone();

clon[0] = 99;
System.out.println(original[0]);  // 10 — el clon no toca al original
System.out.println(clon[0]);      // 99
```

**`Arrays.copyOf(datos, nuevoTamaño)`** — hace el acordeón entero: crea el array nuevo, copia lo que quepa y **lo devuelve**, igual que tu método `redimensionar` de la 2.6.2. Hay que asignar el resultado:

```java
int[] datos = {10, 20, 30};

datos = Arrays.copyOf(datos, 5);  // crece:  [10, 20, 30, 0, 0]
datos = Arrays.copyOf(datos, 2);  // reduce: [10, 20]

System.out.println(Arrays.toString(datos));  // [10, 20]
System.out.println(datos.length);            // 2
```

> 💡 **Truco:** `Arrays.copyOfRange(datos, desde, hasta)` copia solo un trozo (`hasta` no incluido): `Arrays.copyOfRange(new int[] {1, 2, 3, 4}, 1, 3)` → `[2, 3]`.

**Resumen de los métodos del sistema:**

| Método | Quién crea el array destino | Efecto | Ejemplo |
| :--- | :--- | :--- | :--- |
| `System.arraycopy(a, 0, b, 0, n)` | tú (`b` ya existe) | `void`: rellena `b` | `System.arraycopy(original, 0, copia, 0, original.length)` |
| `a.clone()` | el propio array | devuelve un array del mismo tipo | `int[] clon = original.clone()` |
| `Arrays.copyOf(a, n)` | el método | devuelve el array redimensionado (hay que asignarlo) | `datos = Arrays.copyOf(datos, 5)` |

> 📝 **Nota:** Los tres hacen una **copia superficial**. Con arrays de primitivos es una copia completa; con arrays de objetos se copian las referencias (2.6.1 y 2.8).

## 2.7. La trampa del alias

Un error muy común es pensar que al hacer `int[] b = a` has creado una copia. En realidad, has creado un **alias** — dos nombres para el mismo array.

```mermaid
graph TD
    subgraph STACK ["Stack"]
        VA["Variable A"] --> PTR["Ref: 0x123"]
        VB["Variable B"] --> PTR
    end
    subgraph HEAP ["Heap"]
        PTR --> DATOS["BLOQUE ÚNICO DE DATOS"]
    end
    style PTR fill:#607D8B,color:#fff
    style DATOS fill:#f44336,color:#fff
```

**Consecuencia:** Si cambias `b[0]`, el valor de `a[0]` también cambia. No son dos arrays, son dos nombres para la misma "cajonera".

```java
// ❌ ERROR COMÚN: Aliasing
int[] a = {1, 2, 3};
int[] b = a;  // b es un ALIAS de a, NO una copia

b[0] = 999;
System.out.println(a[0]);  // 999 — ¡También cambió!

// ✅ CORRECTO: Clonación
int[] c = new int[a.length];
for (int i = 0; i < a.length; i++)
    c[i] = a[i];

c[0] = 888;
System.out.println(a[0]);  // 999 — a NO cambia
System.out.println(c[0]);  // 888 — c es independiente
```

> 💡 **Analogía:** Imagina que `a` es la dirección de tu piso. Cuando escribes `b = a`, no estás comprando un piso nuevo, estás dando otra llave al **mismo piso**. Si `b` entra y mueve los muebles, `a` también ve los cambios.

📌 **Ejemplo real:** En un juego como Fortnite, si dos variables apuntan al mismo array de inventario y un jugador usa un objeto, el otro jugador también lo ve. Para evitarlo, el juego crea una **copia profunda** del inventario antes de modificarlo.

### El problema de `==` con arrays

Los arrays son **objetos** (tipos por referencia). Esto significa que `==` no compara el contenido, sino si ambas variables apuntan al **mismo objeto en memoria**.

```java
// ❌ == NO compara arrays por contenido
int[] a = {1, 2, 3};
int[] b = {1, 2, 3};
System.out.println(a == b);       // ¡false! Son arrays diferentes
System.out.println(a.equals(b));  // ¡false también! En arrays, equals es como ==

// ✅ Para comparar contenido, usa Arrays.equals()
System.out.println(Arrays.equals(a, b));  // true

// ✅ O un bucle manual
boolean iguales = a.length == b.length;
for (int i = 0; i < a.length && iguales; i++)
    if (a[i] != b[i]) iguales = false;
```

> ⚠️ **Advertencia:** Este es uno de los errores más comunes. Si comparas dos arrays con `==` (o con `equals`), siempre dará `false` aunque tengan los mismos valores, porque son objetos distintos en memoria.

### El problema de `null` con arrays

Las variables de array pueden valer `null`. Si intentas acceder a `length` o a un índice de un array `null`, obtienes `NullPointerException`.

```java
int[] numeros = null;

// ❌ Esto falla
System.out.println(numeros.length);  // NullPointerException

// ✅ Comprobar antes de usar
if (numeros != null)
    System.out.println(numeros.length);

// ✅ Con operador ternario
int total = (numeros != null) ? numeros.length : 0;
```

## 2.8. Arrays de tipos compuestos

Los arrays no solo almacenan `int`, `String` o `boolean`. También puedes guardar **records**, **enums** y objetos de tus propias **clases** en un array.

#### Arrays de records

Un array de records guarda registros completos con muy poco código. Declara el record, crea el array y recórrelo:

```java
record Nota(String nombre, int nota) {}

// Array de records
Nota[] alumnos = {
    new Nota("Ana", 8),
    new Nota("Luis", 7),
    new Nota("María", 9)
};

// Recorrer
for (int i = 0; i < alumnos.length; i++)
    System.out.println(alumnos[i].nombre() + ": " + alumnos[i].nota());
```

#### Arrays de enums

Un array de enums es la forma natural de guardar una colección de días, colores o estados. Fíjate en el recorrido y en la búsqueda secuencial:

```java
enum DiaSemana { LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO, DOMINGO }

// Array de enums
DiaSemana[] semana = {
    DiaSemana.LUNES,
    DiaSemana.MIERCOLES,
    DiaSemana.VIERNES
};

// Recorrer
for (DiaSemana dia : semana)
    System.out.println("Día: " + dia);

// Buscar un valor (con enums, == es correcto)
for (int i = 0; i < semana.length; i++) {
    if (semana[i] == DiaSemana.VIERNES)
        System.out.println("Viernes está en la posición " + i);
}
```

> 💡 **Truco:** Todo enum trae de serie el método `values()`, que devuelve un array con todos sus valores: `for (DiaSemana d : DiaSemana.values())` recorre la semana entera.

#### Arrays de registros con varios campos

Con los records, el array se convierte en una tabla de verdad: cada posición es un registro con todos sus campos:

```java
record Alumno(int id, String nombre, double nota) {}

// Array de records
Alumno[] clase = new Alumno[3];   // las 3 posiciones empiezan valiendo null
clase[0] = new Alumno(1, "Ana", 8.5);
clase[1] = new Alumno(2, "Luis", 7.0);
clase[2] = new Alumno(3, "María", 9.2);

// Recorrer
for (int i = 0; i < clase.length; i++)
    System.out.println(clase[i].nombre() + " (ID " + clase[i].id() + "): " + clase[i].nota());

// Con inicialización directa
Alumno[] clase2 = {
    new Alumno(1, "Ana", 8.5),
    new Alumno(2, "Luis", 7.0)
};

// Los records son inmutables: para "cambiar" la nota, se sustituye el registro entero
clase[1] = new Alumno(clase[1].id(), clase[1].nombre(), 7.5);
```

> 💡 **Nota:** Un array de records guarda **referencias** a los records, no copias. Al copiar el array (2.6) se copian esas referencias, pero como los records son **inmutables** nadie puede cambiar un registro compartido: para modificar uno hay que sustituirlo entero, como en la última línea. Si necesitas campos modificables usarás clases normales, que verás en la UD04.

> 📌 **Ejemplo real:** Un videojuego almacena un array de registros `Personaje` con campos como `nombre`, `nivel`, `vida`. Cada personaje es un elemento independiente del array.

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **`new tipo[n]`** | Crea un array con n elementos (valores por defecto) |
| **`{val1, val2}`** | Inicialización directa con valores (solo al declarar) |
| **`length`** | Número total de elementos (atributo, solo lectura) |
| **`for`** | Recorre modificando o accediendo por índice |
| **for-each** | Recorre solo leyendo, sin índice |
| **Paso a un método** | Se copia la referencia: modificar elementos afecta al original |
| **Clonación manual** | Crear nuevo array + copiar valores |
| **Varargs (`tipo...`)** | Número variable de argumentos (se convierte en array) |
| **Parámetro `final`** | La referencia no se puede reasignar (los elementos sí se pueden tocar) |
| **`String[] args`** | El array de argumentos que recibe `main` |
| **Redimensionar arrays** | El método devuelve el array nuevo y el llamador lo asigna (`Arrays.copyOf`) |
| **`==`** | Compara identidad (misma dirección), no contenido |
| **`Arrays.equals` / `Arrays.toString`** | Comparar contenido / mostrar el array |
| **Alias** | `b = a` crea dos nombres para el mismo array |
| **Records** | `Alumno[]` — arrays de registros inmutables |
| **Enums** | `DiaSemana[]` — arrays de enumeraciones |

## ¿Qué viene después?

En el siguiente punto veremos cómo funcionan los arrays multidimensionales (matrices): su creación, recorrido y las diferencias clave con los unidimensionales.

## Buenas prácticas

- [ ] Usar `for` cuando necesites modificar o conocer el índice
- [ ] Usar for-each cuando solo necesites leer los valores
- [ ] Comprobar `null` antes de acceder a `length` o a un índice
- [ ] No confundir identidad (`==`) con igualdad (contenido): comparar arrays con `Arrays.equals`
- [ ] Mostrar arrays con `Arrays.toString`, nunca imprimiendo la variable directamente
- [ ] Cuando un método deba REEMPLAZAR el array completo, devolverlo y asignar el resultado en el llamador
- [ ] Marcar como `final` los parámetros que no deban reasignarse
- [ ] Clonar cada fila manualmente en matrices (arrays de arrays)
