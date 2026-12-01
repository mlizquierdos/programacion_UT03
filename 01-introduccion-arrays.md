- [1. Arrays. Introducción](#1-arrays-introducción)
  - [1.1. Características clave](#11-características-clave)
  - [1.2. El problema de la indexación (índice cero vs. índice uno)](#12-el-problema-de-la-indexación-índice-cero-vs-índice-uno)
    - [1.2.1. Indexación basada en cero](#121-indexación-basada-en-cero)
    - [1.2.2. Indexación basada en uno](#122-indexación-basada-en-uno)
  - [1.3. Arrays en Java](#13-arrays-en-java)
    - [1.3.1. El primer array que ya estás usando: `String[] args`](#131-el-primer-array-que-ya-estás-usando-string-args)
  - [1.4. El secreto de la velocidad: localidad de referencia](#14-el-secreto-de-la-velocidad-localidad-de-referencia)



# 1. Arrays. Introducción

> 💡 **Punto de partida:** ¿Alguna vez has abierto Netflix y has visto que te muestra 50 miniaturas de películas en una fila? ¿O Spotify, que carga tu lista de 200 canciones favoritas? Detrás de todas esas colecciones de datos hay una estructura que las almacena de forma eficiente: el **array**.

En este punto aprenderás qué es un array, por qué es tan rápido, cómo se organiza en memoria y qué lo diferencia de otras estructuras de datos.

**Objetivos de aprendizaje:**

- Definir qué es un array y por qué es fundamental en programación
- Entender la diferencia entre indexación basada en cero y basada en uno
- Comprender la ventaja de rendimiento de los arrays (localidad de referencia)
- Conocer cuándo usar arrays frente a otras estructuras

## 1.1. Características clave

Un **array** es una estructura de datos estática que almacena una colección ordenada de elementos del **mismo tipo**. Es como una cajonera: todos los cajones son del mismo tamaño y están pegados unos a otros.

1. **Homogeneidad (Tipo Fijo):** Todos los elementos deben ser del mismo tipo (`int[]`, `String[]`, `double[]`).
2. **Tamaño Fijo:** El tamaño se establece al crear el array y **no puede cambiarse**. Si necesitas más espacio, debes crear uno nuevo y copiar.
3. **Contigüidad en Memoria:** Los elementos se almacenan en posiciones de memoria **contiguas** (uno al lado del otro).
4. **Acceso por Índice:** Cada elemento se accede mediante su posición (índice), que es un número entero.
5. **Eficiencia:** El acceso es constante — tiempo $O(1)$, sin importar la posición (ver Punto 7).

> 💡 **Analogía:** Un array es como una hilera de casas en una calle. Cada casa tiene un número (índice) y están pegadas unas a otras. Si sabes el número de tu casa, llegas directamente sin preguntar a nadie.

```mermaid
graph LR
    subgraph Memoria ["Memoria Contigua"]
        A["[0] = 10"] --- B["[1] = 20"] --- C["[2] = 30"] --- D["[3] = 40"]
    end
    style A fill:#4CAF50,color:#fff
    style B fill:#4CAF50,color:#fff
    style C fill:#4CAF50,color:#fff
    style D fill:#4CAF50,color:#fff
```

![array](./images/arrays.png)

> 📝 **Nota:** En Java, un array de primitivos (`int[]`, `double[]`, `char[]`...) guarda los **valores** contiguos. Un array de objetos (`String[]`, `Alumno[]`...) guarda contiguas las **referencias** a esos objetos; los objetos en sí viven en otra zona de la memoria (el *heap*).

📌 **Ejemplo real:** Spotify almacena tu lista de reproducción como un array de canciones. Cada canción tiene un índice (posición 0, 1, 2...) y todas son del mismo tipo. Cuando pulsas "siguiente", simplemente accede al siguiente índice.

## 1.2. El problema de la indexación (índice cero vs. índice uno)

Uno de los principales problemas al trabajar con arrays es la **indexación**: ¿cómo se numeran las posiciones? ¿La primera posición es la 0 o la 1?

### 1.2.1. Indexación basada en cero

El primer elemento está en el **índice 0**. Esta convención se basa en el cálculo directo de la dirección de memoria.

**Fundamento:** El índice representa el **desplazamiento** (*offset*) desde la dirección de inicio. El primer elemento no tiene desplazamiento, por lo que su índice es 0.

```mermaid
graph TD
    BASE["Dirección Base: 1000"] -->|"Offset 0"| E0["[0] → Dir 1000"]
    BASE -->|"Offset 1"| E1["[1] → Dir 1004"]
    BASE -->|"Offset 2"| E2["[2] → Dir 1008"]
    CALC["Cálculo: Base + Índice × Tamaño"]
    style BASE fill:#2196F3,color:#fff
    style E0 fill:#4CAF50,color:#fff
    style E1 fill:#4CAF50,color:#fff
    style E2 fill:#4CAF50,color:#fff
    style CALC fill:#607D8B,color:#fff
```

**Fórmula:**

```
Dirección(A[i]) = Dirección Base + (índice × Tamaño del Tipo)
```

Donde:
- `Dirección Base`: dirección del primer elemento (índice 0)
- `índice`: posición del elemento buscado
- `Tamaño del Tipo`: bytes que ocupa el tipo (ej. 4 bytes para `int`)

Este enfoque lo siguen C, C++, C#, JavaScript, Python, Kotlin y **Java**.

### 1.2.2. Indexación basada en uno

En algunos lenguajes (Fortran, MATLAB, Lua, Pascal) el primer elemento está en el **índice 1**.

**Fundamento:** El índice representa la **posición ordinal** — más intuitivo para el ser humano, pero complica el cálculo de memoria.

**Fórmula:**

```
Dirección(A[i]) = Dirección Base + ((índice - 1) × Tamaño del Tipo)
```

> ⚠️ **Advertencia:** Si vienes de lenguajes como Pascal o Visual Basic, cuidado. En Java el primer índice es **siempre 0**. Acceder a `array[array.length]` lanza `ArrayIndexOutOfBoundsException`.

> 💡 **Consejo:** Piensa así: si tienes 5 elementos, van del 0 al 4. Nunca del 1 al 5. El último siempre es `length - 1`.

## 1.3. Arrays en Java

En Java, la indexación es **basada en cero**. Si accedes a un índice negativo o a uno mayor o igual al tamaño, se produce una `ArrayIndexOutOfBoundsException`.

> 📝 **Nota:** En Java el tamaño de un array se consulta con el **atributo** `length`, **sin paréntesis**: `edades.length`. No lo confundas con el **método** `length()` de los `String` (`nombre.length()`), que sí lleva paréntesis.

📌 **Ejemplo real:** YouTube usa arrays internamente para almacenar los comentarios de un vídeo. Cuando hay 1000 comentarios, están en los índices 0 a 999. Si alguien intenta acceder al índice 1000, el sistema lanza una excepción para evitar leer memoria que no le pertenece.

```java
int[] edades = {25, 30, 35, 40, 45};

// ✅ BUENO: Acceso válido
System.out.println(edades[0]);   // 25 (primer elemento)
System.out.println(edades[4]);   // 45 (último → length - 1)

// ❌ MALO: ArrayIndexOutOfBoundsException
System.out.println(edades[5]);   // Error: no existe el índice 5
System.out.println(edades[-1]);  // Error: índice negativo
```

**Uso recomendado de arrays:**

- Se conoce el **tamaño máximo** de antemano
- Se necesita **acceso rápido** por posición
- No se añaden/eliminan elementos frecuentemente

> 📝 **Nota:** En la UD07 veremos las **colecciones dinámicas** (`ArrayList<T>`, `HashMap<K,V>`) que resuelven el problema del tamaño fijo. Pero los arrays siguen siendo más rápidos para acceso por índice.

### El primer array que ya estás usando: `String[] args`

¿Te has fijado en la cabecera del método `main`?

```java
public class Main {

    public static void main(String[] args) {
        System.out.println("Argumentos recibidos: " + args.length);
        for (int i = 0; i < args.length; i++) {
            System.out.println("  args[" + i + "] = " + args[i]);
        }
    }
}
```

`args` es un **`String[]`** — un array unidimensional de cadenas. El sistema operativo te pasa los argumentos de línea de comandos como un array. Por ejemplo, si ejecutas:

```bash
java Main.java "Hola" "Mundo"
```

Entonces `args` contiene `{"Hola", "Mundo"}` y `args.length` es `2`.

> 💡 **En Eclipse:** los argumentos se indican en *Run → Run Configurations... → pestaña Arguments → Program arguments*.

📌 **Ejemplo real:** Cuando ejecutas `git commit -m "mensaje"`, Git recibe los argumentos como un array interno similar a `args`. Cada palabra que escribes después del comando es un elemento del array.

> 💡 **Consejo:** `String[] args` es tu primer contacto real con un array. Aprovéchalo para entender cómo se accede a los elementos por índice y cómo se recorre con `for`.

## 1.4. El secreto de la velocidad: localidad de referencia

¿Por qué usamos arrays si son tan rígidos? Por el **hardware**. Al estar los datos contiguos en memoria, cuando el procesador lee `[0]`, el sistema carga también los siguientes en la **Memoria Caché**. El procesador carga datos en bloques: si accedes a datos cercanos, ya están en caché. Si saltas a posiciones lejanas, ese bloque ya no sirve y hay que volver a cargarlo desde la RAM, que es más lenta.

```java
int[] numeros = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};

// ✅ Acceso SECUENCIAL (rápido — el procesador carga todo el bloque junto)
for (int i = 0; i < numeros.length; i++) {
    System.out.println(numeros[i]);
}

// ❌ Acceso ALEATORIO (más lento — el procesador tiene que cargar bloques diferentes)
System.out.println(numeros[0]);
System.out.println(numeros[9]);
System.out.println(numeros[5]);
```

```mermaid
graph TB
    subgraph CPU ["CPU Cache"]
        CACHE["L1 Cache\n(8-64 KB)\nUltra-rápida"]
    end
    subgraph RAM ["Memoria Principal"]
        MEM["RAM\n(GB)\nRápida"]
    end
    subgraph SSD ["Almacenamiento"]
        DISK["SSD/HDD\n(Lento)"]
    end
    CACHE -->|"Array completo"| MEM
    MEM -->|"Elementos dispersos"| DISK
    style CACHE fill:#4CAF50,color:#fff
    style MEM fill:#FF9800,color:#fff
    style DISK fill:#f44336,color:#fff
```

📌 **Ejemplo real:** Netflix precarga las miniaturas de las siguientes 5-10 películas mientras ves la actual. Como están en un array contiguo, el procesador las carga todas a la vez en caché. Si estuvieran dispersas en memoria, la app iría lenta.

> 💡 **Consejo:** Usa arrays cuando:
> 1. Conozcas el tamaño exacto de antemano
> 2. Necesites acceso rápido por índice
> 3. Iteres secuencialmente (`for` / for-each)
>
> Usa `ArrayList<T>` cuando:
> 1. Necesitas añadir/quitar elementos frecuentemente
> 2. No conoces el tamaño final
> 3. Solo necesitas acceso secuencial

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **Array** | Estructura de datos estática, elementos del mismo tipo, tamaño fijo |
| **Indexación basada en cero** | Primer elemento en índice 0 (Java, C#, Python) |
| **Indexación basada en uno** | Primer elemento en índice 1 (Fortran, MATLAB, Pascal) |
| **Contigüidad** | Elementos pegados en memoria → acceso $O(1)$ |
| **Localidad de referencia** | El procesador carga datos cercanos en caché |
| **`length`** | Atributo (sin paréntesis) con el tamaño del array |
| **`ArrayIndexOutOfBoundsException`** | Error al acceder a un índice fuera de límites |


## ¿Qué viene después?

En el siguiente punto veremos cómo se crean y manipulan los arrays unidimensionales en Java: definición, creación, recorrido y paso como parámetro.

## Buenas prácticas

- [ ] Usar arrays cuando conozcas el tamaño exacto y necesites acceso rápido por índice
- [ ] Usar `ArrayList<T>` cuando necesites añadir/quitar elementos frecuentemente
- [ ] Recordar que los arrays se indexan desde 0, no desde 1
- [ ] Recordar que `length` es un atributo en los arrays (sin paréntesis) y un método en los `String` (`length()`)
- [ ] Comprobar `null` antes de acceder a un array de objetos: sus posiciones empiezan valiendo `null`
