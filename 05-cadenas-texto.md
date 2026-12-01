- [5. Cadenas de texto (`String`) y manejo del texto](#5-cadenas-de-texto-string-y-manejo-del-texto)
  - [5.1. Definición, inmutabilidad y tipo de referencia](#51-definición-inmutabilidad-y-tipo-de-referencia)
    - [5.1.1. Pasar un `String` a un método](#511-pasar-un-string-a-un-método)
  - [5.2. Acceso y recorrido de cadenas](#52-acceso-y-recorrido-de-cadenas)
    - [5.2.1. Método `length()` y acceso con `charAt()`](#521-método-length-y-acceso-con-charat)
    - [5.2.2. Recorrido con bucles](#522-recorrido-con-bucles)
  - [5.3. Métodos y operadores esenciales](#53-métodos-y-operadores-esenciales)
  - [5.4. `StringBuilder`: Construcción eficiente de texto](#54-stringbuilder-construcción-eficiente-de-texto)
    - [5.4.1. El problema del rendimiento (`+` vs. `StringBuilder`)](#541-el-problema-del-rendimiento--vs-stringbuilder)
    - [5.4.2. Uso correcto de `StringBuilder`](#542-uso-correcto-de-stringbuilder)
  - [5.5. Curiosidad: String Interning (Pool de cadenas)](#55-curiosidad-string-interning-pool-de-cadenas)
  - [5.6. Formato de números y fechas](#56-formato-de-números-y-fechas)
    - [5.6.1. Dos decimales y notación numérica](#561-dos-decimales-y-notación-numérica)
    - [5.6.2. Moneda y configuración regional (`Locale`)](#562-moneda-y-configuración-regional-locale)
    - [5.6.3. Fechas con formato](#563-fechas-con-formato)



# 5. Cadenas de texto (`String`) y manejo del texto

> 💡 **Punto de partida:** ¿Alguna vez has copiado y pegado un texto largo en un editor y has notado que tarda? Eso es porque las cadenas de texto en Java son **inmutables**: cada vez que modificas una cadena, se crea una nueva en memoria. Entender esto es clave para escribir código eficiente.

En este punto aprenderás cómo funcionan las cadenas en Java, sus métodos esenciales y por qué `StringBuilder` es tu mejor aliado para construir textos largos; además, a formatear números y fechas para presentarlos como se ve en la vida real (euros, dos decimales, fechas europeas).

**Objetivos de aprendizaje:**

- Entender la inmutabilidad de `String` y sus implicaciones
- Saber qué ocurre al pasar un `String` a un método
- Acceder y recorrer caracteres de una cadena
- Usar métodos esenciales (`split`, `join`, `replace`, `contains`, `substring`)
- Comparar cadenas correctamente con `equals`
- Construir texto eficientemente con `StringBuilder`
- Formatear números y fechas con `%.2f`, `NumberFormat`, `Locale` y `DateTimeFormatter`

## 5.1. Definición, inmutabilidad y tipo de referencia

Una **cadena** (`String`) en Java es una secuencia de caracteres. Es una **clase** (un tipo de referencia, por eso se escribe con mayúscula) y, lo más importante, es **inmutable**: una vez creada, no puede modificarse.

```java
String saludo = "Hola";
saludo[0] = 'M';           // ❌ ERROR de compilación: un String no se indexa con []
saludo.charAt(0) = 'M';    // ❌ ERROR de compilación: charAt solo lee
// Debes crear un nuevo String: saludo = "Mola";
```

> 💡 **Analogía:** Imagina una cadena como una frase escrita con tinta indeleble en un papel. Puedes leerla, pero no puedes borrar una letra y cambiarla. Si quieres cambiar algo, debes escribir una **copia nueva** en otro papel.

```java
String original = "Hola";
String nuevo = original.replace('H', 'M');

System.out.println(original);  // "Hola" — no cambia
System.out.println(nuevo);     // "Mola" — es una nueva cadena
```

> ⚠️ **Error típico:** `original.replace('H', 'M');` sin asignar el resultado **no hace nada útil**: el método devuelve una cadena nueva y, si no la guardas, se pierde. Con cualquier método de `String` que "modifica" (`replace`, `toUpperCase`, `trim`...), guarda siempre lo que devuelve.

📌 **Ejemplo real:** Instagram almacena los textos de las fotos como cadenas inmutables. Cuando editas un texto, la app no modifica el original — crea una nueva versión. Esto garantiza que los comentarios antiguos no se corrompan.

### 5.1.1. Pasar un `String` a un método

Como viste en la 5.1, un `String` es un **tipo de referencia**, así que al llamar a un método pasa lo mismo que con los arrays (2.3): viaja una **copia de la referencia**, no el texto. Las consecuencias son las mismas:

```java
// 1) Parámetro normal: el método reasigna SU copia → main no se entera
static void reasignar(String s) {
    s = "nuevo";
}

// 2) Para "cambiar" el texto del llamador: devolver el nuevo y asignarlo fuera
static String reemplazar(String s) {
    return "nuevo";
}

// 3) Parámetro final: reasignarlo no compila
static void mostrar(final String s) {
    // s = "nuevo";   // ❌ ERROR de compilación: el parámetro es final
    System.out.println(s);
}

String original = "hola";
reasignar(original);
System.out.println(original);   // "hola" — la reasignación se perdió
original = reemplazar(original);
System.out.println(original);   // "nuevo" — ¡ahora sí cambió!
```

> 📝 **Nota:** Aquí desaparece un matiz que sí había en los arrays: **no existe el caso "escribir en el contenido"**, porque los `String` son **inmutables** (5.1). Ningún método puede estropear el texto que le pasas; por eso un `String` se comporta, a efectos prácticos, como un primitivo.

**Resumen de los tres caminos:**

| Camino | ¿El método reasigna la variable? | ¿Puede cambiar el texto? | Mecanismo |
| :--- | :--- | :--- | :--- |
| Parámetro normal | Sí, pero **se pierde** al salir | No (inmutable) | Se copia la referencia |
| Devolver el nuevo `String` | El **llamador** asigna el resultado | No (inmutable) | `variable = metodo(variable)` |
| Parámetro `final` | ❌ Error de compilación | No (inmutable) | Referencia no reasignable |

```mermaid
graph TB
    P{"¿Qué necesita el método?"}
    P -->|"Solo leer el texto"| I["Parámetro normal o final<br/>el texto no puede cambiar"]
    P -->|"Reasignar su copia (no llega)"| N["Parámetro normal<br/>se copia la referencia"]
    P -->|"Reemplazar el texto"| R["Devolver el String nuevo<br/>y asignarlo en el llamador"]
    style P fill:#FF9800,color:#fff
    style I fill:#9C27B0,color:#fff
    style N fill:#2196F3,color:#fff
    style R fill:#4CAF50,color:#fff
```

> 💡 **Consejo:** Con cadenas, el patrón de Java es siempre el mismo: **los métodos devuelven una cadena nueva** y quien llama decide si la guarda. Lo hace la propia clase `String` (`s = s.trim();`) y conviene que lo hagan también tus métodos. Y recuerda lo de arrays (2.3.6): la firma y el nombre del método son el **contrato** que ofrece; léelo antes de esperar un efecto, y escríbelo tú si el método es tuyo.

## 5.2. Acceso y recorrido de cadenas

### 5.2.1. Método `length()` y acceso con `charAt()`

Las cadenas se parecen a los arrays de caracteres, pero **no se indexan con corchetes**: cada carácter se lee con el método `charAt(i)`.

```java
String nombre = "DAW";

System.out.println(nombre.length());                     // 3
System.out.println(nombre.charAt(0));                    // 'D'
System.out.println(nombre.charAt(nombre.length() - 1));  // 'W'
```

> ⚠️ **Cuidado:** `length()` **con paréntesis** en los `String` (es un método) y `length` **sin paréntesis** en los arrays (es un atributo). Si te pasas de índice, `charAt` lanza `StringIndexOutOfBoundsException`.

### 5.2.2. Recorrido con bucles

Un `String` se puede recorrer carácter a carácter. Aquí tienes las dos formas, con cuándo conviene cada una:

```java
String mensaje = "Hola, DAW!";

// ✅ Recorrer con for (cuando necesitas el índice)
for (int i = 0; i < mensaje.length(); i++) {
    System.out.print(mensaje.charAt(i) + " ");
}

// ✅ Recorrer con for-each sobre su array de caracteres (solo lectura)
for (char c : mensaje.toCharArray()) {
    System.out.print(c + " ");
}
```

> 📝 **Nota:** El for-each no funciona directamente sobre un `String`; hay que pasar por `toCharArray()`, que devuelve una **copia** del texto como `char[]`.

> 💡 **Consejo:** Si necesitas modificar caracteres, convierte la cadena a `char[]` con `toCharArray()`, modifica el array y vuelve a crear la cadena con `new String(array)` (o `String.valueOf(array)`).

```java
String original = "hola";
char[] caracteres = original.toCharArray();
caracteres[0] = Character.toUpperCase(caracteres[0]);
String resultado = new String(caracteres);
System.out.println(resultado);  // "Hola"
```

> 💡 **Truco:** La clase `Character` tiene los métodos para analizar caracteres sueltos: `Character.isDigit(c)`, `Character.isLetter(c)`, `Character.isUpperCase(c)`, `Character.isWhitespace(c)`, `Character.toUpperCase(c)`...

## 5.3. Métodos y operadores esenciales

| Método | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `length()` | Número de caracteres | `"DAW".length()` → `3` |
| `charAt(i)` | Carácter en la posición `i` | `"DAW".charAt(1)` → `'A'` |
| `contains(texto)` | ¿Contiene el texto? | `"Hola".contains("ol")` → `true` |
| `replace(old, new)` | Reemplaza todas las ocurrencias | `"aaba".replace("a", "x")` → `"xxbx"` |
| `substring(desde, hasta)` | Extrae una porción (`hasta` **no** incluido) | `"Hola".substring(1, 3)` → `"ol"` |
| `split(sep)` | Divide en array (`sep` es una **expresión regular**) | `"a,b,c".split(",")` → `{"a", "b", "c"}` |
| `trim()` / `strip()` | Elimina espacios al inicio/final | `" hola ".trim()` → `"hola"` |
| `toUpperCase()` / `toLowerCase()` | Mayúsculas / minúsculas | `"Hola".toUpperCase()` → `"HOLA"` |
| `indexOf(texto)` | Posición de la primera aparición (`-1` si no está) | `"Hola".indexOf("la")` → `2` |
| `isEmpty()` / `isBlank()` | ¿Está vacía? / ¿Vacía o solo espacios? | `"  ".isBlank()` → `true` |
| `equals(otra)` / `equalsIgnoreCase(otra)` | ¿Mismo texto? (sin / con distinción de mayúsculas) | `"hola".equalsIgnoreCase("HOLA")` → `true` |
| `String.join(sep, ...)` | Une cadenas con un separador | `String.join("-", "L", "M", "X")` → `"L-M-X"` |
| `String.format(...)` | Texto con formato | `String.format("Tengo %d años", edad)` |

> ⚠️ **Dos trampas que vienen de otros lenguajes:**
> - `substring(desde, hasta)` recibe la posición **final** (excluida), no la longitud: `"Hola".substring(1, 3)` es `"ol"`.
> - `split` recibe una **expresión regular** (punto 6). Para separar por un punto o una barra vertical hay que escaparlos: `"1.2.3".split("\\.")`, `"a|b".split("\\|")`. Con `split(".")` obtendrías un array **vacío**.

```java
String email = "usuario@ejemplo.com";

// ✅ Validaciones comunes
boolean tieneArroba = email.contains("@");
boolean empiezaConU = email.startsWith("usuario");
boolean terminaConCom = email.endsWith(".com");
int posicionArroba = email.indexOf("@");

System.out.println("Tiene @: " + tieneArroba);
System.out.println("Posición @: " + posicionArroba);
```

### Comparar cadenas: `equals`, nunca `==`

```java
String a = "hola";
String b = new Scanner(System.in).nextLine();   // el usuario escribe "hola"

System.out.println(a == b);       // false: son dos objetos distintos
System.out.println(a.equals(b));  // true: mismo texto
```

> ⚠️ **Advertencia:** `==` compara si dos variables apuntan al **mismo objeto**, no si tienen el mismo texto. Con cadenas leídas de teclado, de un fichero o construidas en tiempo de ejecución, `==` falla. Compara **siempre** con `equals` (o `equalsIgnoreCase`). Si la variable puede ser `null`, pon el literal delante: `"hola".equals(b)` no lanza excepción aunque `b` sea `null`.

📌 **Ejemplo real:** Spotify usa `split` para separar los artistas de una canción cuando tienen varios nombres. Si el campo es `"Artista1, Artista2, Artista3"`, el `split(", ")` crea un array de 3 artistas que se muestran por separado.

## 5.4. `StringBuilder`: Construcción eficiente de texto

### 5.4.1. El problema del rendimiento (`+` vs. `StringBuilder`)

Como `String` es inmutable, cada concatenación con `+` crea una **nueva cadena**. En bucles largos, esto es extremadamente lento.

| Operación | Complejidad | Descripción |
| :--- | :--- | :--- |
| **Concatenación `+` en un bucle** | $O(n^2)$ | Cada paso crea una nueva cadena |
| **`StringBuilder.append()`** | $O(n)$ | Modifica un búfer interno de forma eficiente |

```java
// ❌ LENTO: crear 1000 cadenas intermedias
String resultado = "";
for (int i = 0; i < 1000; i++) {
    resultado += "Línea " + i + "\n";  // Cada += crea una nueva cadena
}
```

### 5.4.2. Uso correcto de `StringBuilder`

La alternativa rápida: `StringBuilder` mantiene un búfer interno y va añadiendo sin crear una cadena nueva en cada vuelta. Está en `java.lang`, así que no necesita `import`:

```java
// ✅ RÁPIDO: modificar un búfer interno
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.append("Línea ").append(i).append('\n');   // append devuelve el propio sb: se pueden encadenar
}
String resultado = sb.toString();
System.out.println("Longitud: " + resultado.length());
```

| Método | Descripción |
| :--- | :--- |
| `new StringBuilder()` | Crea un búfer vacío |
| `append(valor)` | Añade texto (o números, caracteres...) sin crear nuevas cadenas |
| `insert(pos, valor)` / `deleteCharAt(pos)` / `reverse()` | Insertar, borrar un carácter, invertir |
| `setCharAt(pos, c)` | Cambia un carácter: ¡un `StringBuilder` sí es mutable! |
| `toString()` | Convierte el búfer a `String` final |

> 📝 **Nota:** Fuera de los bucles no te preocupes: una línea como `"Hola " + nombre + ", tienes " + edad + " años"` la optimiza el propio compilador. El problema del `+` aparece cuando se repite **dentro de un bucle**.

> 🔧 **Truco mnemotécnico:** Si concatenas con `+` **dentro de un bucle**, cambia a `StringBuilder`. Es como la diferencia entre reescribir toda la carta cada vez que añades una palabra, o escribirla de corrido en un borrador.

📌 **Ejemplo real:** Los servidores de correo (Gmail, Outlook) construyen las cabeceras de miles de correos por segundo con búferes como `StringBuilder`. Usar `+` sería tan lento que el servidor se colapsaría.

## 5.5. Curiosidad: String Interning (Pool de cadenas)

¿Sabías que si creas dos variables con el mismo literal, Java las hace apuntar a la **misma dirección** de memoria?

```java
String a = "Hola";
String b = "Hola";
String c = new String("Hola");

System.out.println(a == b);       // true — misma referencia (el literal se reutiliza)
System.out.println(a == c);       // false — new String crea un objeto nuevo
System.out.println(a.equals(c));  // true — mismo texto
```

Esto funciona porque `String` es inmutable: no hay riesgo de que un cambio en `a` afecte a `b`. Java optimiza ahorrando memoria con el **pool de cadenas** (*string pool*).

> 📝 **Nota:** El *String Interning* es automático para literales. Si creas cadenas con `new String(...)`, las lees de teclado o las construyes en tiempo de ejecución, cada una tendrá su propia dirección de memoria. Por eso `a == b` "funciona" con literales y falla en cuanto la cadena viene de fuera: no te fíes de `==`, usa `equals`.

## 5.6. Formato de números y fechas

Los datos guardados en el programa no son presentables tal cual: `6.5` no es un precio de tienda y `2026-12-25T18:30` no es cómo escribe la fecha una persona. El **formato** convierte cada tipo en su representación legible mediante **especificadores** (`%.2f`, `%,.2f`...) y **formateadores** (`NumberFormat`, `DateTimeFormatter`).

### 5.6.1. Dos decimales y notación numérica

Los especificadores de `printf` / `String.format` más usados para números son `%f` (decimales fijos) y `%,f` (con separador de miles); el número tras el punto indica cuántos decimales se muestran (y redondea).

```java
double precio = 1234.5678;
double nota = 7.6666;
Locale es = Locale.of("es", "ES");   // import java.util.Locale; (Java 19+)

// %.2f: dos decimales fijos (redondea el valor)
System.out.println(String.format(es, "%.2f", precio));   // 1234,57
System.out.printf(es, "%.2f%n", nota);                   // 7,67

// %,.2f: dos decimales + separador de miles
System.out.println(String.format(es, "%,.2f", precio));  // 1.234,57
```

> 📝 **Nota:** El primer argumento, `es`, es la **configuración regional** (`Locale`): decide la coma decimal y el punto de miles. En la siguiente subsección verás por qué conviene pasarla siempre para que el resultado sea idéntico en cualquier equipo.

> 💡 **Consejo:** Usa `%.2f` cuando el número es el dato exacto (una nota, un precio) y `%,.2f` cuando además quieras que se lean bien las cantidades grandes (facturas, estadísticas).

### 5.6.2. Moneda y configuración regional (`Locale`)

La **configuración regional** (`Locale`) decide el símbolo, el separador decimal y el formato de fecha: con `es-ES`, `6.5` se escribe `6,50 €`; con `en-US`, `$6.50`. Por eso, al formatear para un usuario, el `Locale` se pasa **de forma explícita** y no se deja al azar del equipo.

```java
import java.text.NumberFormat;
import java.util.Locale;

Locale es = Locale.of("es", "ES");
NumberFormat moneda = NumberFormat.getCurrencyInstance(es);

double precio = 6.5;
double total = 1250.8;

// Formato de moneda según el Locale que le pases
System.out.println(moneda.format(precio));   // 6,50 €
System.out.println(moneda.format(total));    // 1.250,80 €

// Sin Locale, printf usa la configuración del equipo
System.out.printf("El total es %.2f €%n", total);   // 1250,80 € o 1250.80 €, según el equipo
```

> 💡 **Consejo:** Fija siempre el `Locale`. Si te lo saltas, el resultado depende del ordenador donde se ejecute: en el tuyo puede salir `6,50 €` y en otro `6.50`.

> 📝 **Nota:** `Locale.of("es", "ES")` es la forma moderna (Java 19+). En código anterior verás `new Locale("es", "ES")`, hoy desaprobado (*deprecated*), con el mismo significado. El espacio que `NumberFormat` pone antes del `€` es un espacio "duro" (no separable), invisible en consola.

📌 **Ejemplo real:** La práctica del cine imprime cada entrada con un `NumberFormat` de moneda creado con el `Locale` de la configuración; por eso en la consola sale `6,50 €` y no `6.5`. Si mañana la ejecuta un compañero con el equipo en inglés, seguirá saliendo `6,50 €` porque el `Locale` va en el código.

### 5.6.3. Fechas con formato

Las fechas modernas de Java (paquete `java.time`: `LocalDate`, `LocalDateTime`...) se formatean con un `DateTimeFormatter`, construido a partir de una plantilla de letras: `dd` (día con dos dígitos), `MM` (mes), `yyyy` (año), `HH` (hora en 24 horas) y `mm` (minutos).

```java
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

LocalDateTime fecha = LocalDateTime.of(2026, 12, 25, 18, 30);

System.out.println(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));        // 25/12/2026
System.out.println(fecha.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));  // 25-12-2026 18:30
System.out.println(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));  // 25/12/2026 18:30

// Formato "corto" predefinido según el Locale
System.out.println(fecha.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
        .withLocale(Locale.of("es", "ES"))));                                         // 25/12/26, 18:30
```

> ⚠️ **Advertencia:** Cuidado con el orden y con las mayúsculas: `dd/MM/yyyy` es el formato europeo (día primero) y `MM/dd/yyyy` el americano (mes primero). Y `MM` son **meses** mientras que `mm` son **minutos**: confundirlos es un error muy habitual.

📌 **Ejemplo real:** En la app del cine, la entrada que recibes al comprar imprime la fecha con el patrón `dd/MM/yyyy HH:mm`: `25/12/2026 18:30`. Ese formato de fecha y hora abreviadas es el que usan casi todas las aplicaciones para cabeceras y tickets.

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **Inmutabilidad** | `String` no puede modificarse — cada cambio crea una nueva |
| **Tipo de referencia** | Almacena la referencia, no el valor directamente |
| **Paso a métodos** | La reasignación se pierde; para cambiar el texto, devolver el nuevo y asignarlo |
| **Acceso por posición** | `cadena.charAt(i)` devuelve el carácter en posición i |
| **Métodos esenciales** | `contains`, `replace`, `split`, `join`, `substring` |
| **Comparación** | `equals` / `equalsIgnoreCase`, nunca `==` |
| **`String.format` / `printf`** | Texto con formato: `%d`, `%s`, `%.2f`... |
| **`StringBuilder`** | Búfer mutable para construir texto eficientemente |
| **String Interning** | Pool de cadenas — literales iguales comparten memoria |
| **`%.2f` / `%,.2f`** | Dos decimales fijos / dos decimales con separador de miles |
| **`NumberFormat` y `Locale`** | Moneda con la configuración regional explícita (es-ES: `6,50 €`) |
| **`DateTimeFormatter`** | `ofPattern("dd/MM/yyyy")`, `dd-MM-yyyy HH:mm`... |

## ¿Qué viene después?

En el siguiente punto veremos las Expresiones Regulares (Regex): patrones de búsqueda y validación de texto, una herramienta poderosa para manipular cadenas de forma avanzada.

## Buenas prácticas

- [ ] Recordar que `String` es inmutable — cada cambio crea una nueva cadena que hay que guardar
- [ ] Comparar cadenas siempre con `equals` (o `equalsIgnoreCase`), nunca con `==`
- [ ] Usar `StringBuilder` cuando concatenes dentro de un bucle
- [ ] Usar `String.format` / `printf` para construir textos con muchos datos
- [ ] Escapar los caracteres especiales en `split` (`"\\."`, `"\\|"`), porque recibe una expresión regular
- [ ] Usar `toCharArray()` si necesitas modificar caracteres de una cadena
- [ ] Fijar siempre el `Locale` al formatear números, monedas y fechas
- [ ] Hacer que los métodos que "cambian" un texto devuelvan el `String` nuevo
