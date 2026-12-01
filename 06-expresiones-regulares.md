- [6. Expresiones regulares (`Regex`)](#6-expresiones-regulares-regex)
  - [6.1. ¿Qué es una expresión regular?](#61-qué-es-una-expresión-regular)
  - [6.2. Metacaracteres esenciales](#62-metacaracteres-esenciales)
  - [6.3. Uso de Regex en Java](#63-uso-de-regex-en-java)
    - [6.3.1. Validación (`matches`)](#631-validación-matches)
    - [6.3.2. Búsqueda (`Pattern` y `Matcher`)](#632-búsqueda-pattern-y-matcher)
    - [6.3.3. Extracción de datos](#633-extracción-de-datos)
    - [6.3.4. Sustitución (`replaceAll`)](#634-sustitución-replaceall)
  - [6.4. Tabla maestra de validaciones comunes](#64-tabla-maestra-de-validaciones-comunes)
  - [6.5. El concepto de codicia (Greediness)](#65-el-concepto-de-codicia-greediness)



# 6. Expresiones regulares (`Regex`)

> 💡 **Punto de partida:** ¿Alguna vez has tenido que validar si un email es correcto, si un teléfono tiene 9 dígitos o si un DNI tiene el formato adecuado? Hacerlo con `if` y `contains()` es tedioso y propenso a errores. Las **expresiones regulares** resuelven esto con un solo patrón.

En este punto aprenderás a crear patrones de búsqueda y validación de texto usando expresiones regulares en Java.

**Objetivos de aprendizaje:**

- Entender qué es una expresión regular y para qué sirve
- Conocer los metacaracteres esenciales
- Usar `matches`, `Pattern`, `Matcher` y `replaceAll` para validar, buscar, extraer y sustituir texto
- Crear patrones comunes (email, teléfono, DNI, fecha)

## 6.1. ¿Qué es una expresión regular?

Una **expresión regular** (regex) es un **patrón de búsqueda** que describe un conjunto de cadenas de texto. Se usa para validar, buscar, extraer y sustituir texto de forma declarativa.

> 💡 **Analogía:** Una regex es como un filtro de búsqueda avanzado. Si buscar "texto" en Google es como usar `contains()`, una regex es como decir "quiero un email que empiece por letras, tenga una @, después un dominio y termine en .com".

```mermaid
graph LR
    TEXTO["Texto de entrada"] --> REGEX["Patrón Regex"]
    REGEX --> COINCIDE["✅ Coincide"]
    REGEX --> NO_COINCIDE["❌ No coincide"]
    style TEXTO fill:#2196F3,color:#fff
    style REGEX fill:#FF9800,color:#fff
    style COINCIDE fill:#4CAF50,color:#fff
    style NO_COINCIDE fill:#f44336,color:#fff
```

📌 **Ejemplo real:** Instagram usa expresiones regulares para validar nombres de usuario. Cuando escribes un nombre de usuario, la app comprueba con una regex que solo contenga letras, números, puntos y guiones bajos, y que tenga entre 3 y 30 caracteres.

## 6.2. Metacaracteres esenciales

| Metacarácter | Significado | Ejemplo |
| :--- | :--- | :--- |
| `.` | Cualquier carácter | `a.c` → "abc", "a1c", "a c" |
| `\d` | Dígito (0-9) | `\d\d` → "42" |
| `\w` | Letra, dígito o `_` | `\w+` → "hola_123" |
| `\s` | Espacio en blanco | `a\sb` → "a b" |
| `+` | Una o más veces | `a+` → "a", "aa", "aaa" |
| `*` | Cero o más veces | `a*` → "", "a", "aa" |
| `?` | Cero o una vez | `colou?r` → "color", "colour" |
| `{n}` | Exactamente n veces | `\d{3}` → "123" |
| `{n,m}` | Entre n y m veces | `\d{2,4}` → "12", "123", "1234" |
| `^` | Inicio de cadena | `^Hola` → "Hola mundo" ✅ |
| `$` | Fin de cadena | `mundo$` → "Hola mundo" ✅ |
| `[abc]` | Cualquier carácter del conjunto | `[aeiou]` → vocal |
| `[^abc]` | Cualquier carácter NO del conjunto | `[^0-9]` → no dígito |
| `(abc)` | Grupo de captura | `(http\|https)` captura "http" o "https" |
| `\|` | Alternancia (OR) | `cat\|dog` → "cat" o "dog" |

> 📝 **Nota:** `\w` en Java solo reconoce letras **sin tildes** (`[a-zA-Z_0-9]`). Si necesitas aceptar `á`, `ñ`, `ü`..., escríbelas en el conjunto (`[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ]`) o usa `\p{L}` (cualquier letra Unicode).

```java
// ✅ Validar que un String tiene exactamente 3 dígitos
String patron = "\\d{3}";
System.out.println("123".matches(patron));   // true
System.out.println("12".matches(patron));    // false
System.out.println("1234".matches(patron));  // false
```

> ⚠️ **Advertencia: la doble barra.** Java no tiene cadenas "literales" como el `@""` de C#: dentro de un `String`, la barra invertida es un carácter de escape. Para que la regex reciba `\d` hay que escribir **`"\\d"`** (la primera barra escapa a la segunda). Si escribes `"\d"`, obtienes un **error de compilación** ("illegal escape character"). Regla práctica: **toda barra de la regex se escribe doble en Java**: `\d` → `"\\d"`, `\.` → `"\\."`, `\s` → `"\\s"`.

## 6.3. Uso de Regex en Java

En Java las expresiones regulares se usan de dos formas: con los **métodos del propio `String`** (`matches`, `replaceAll`, `split`), cómodos para casos sencillos, o con las clases **`Pattern`** y **`Matcher`** del paquete `java.util.regex`, necesarias para buscar varias coincidencias y extraer grupos.

### 6.3.1. Validación (`matches`)

Lo primero de todo: validar. `texto.matches(patron)` responde `true` o `false` a la pregunta "¿este texto **entero** cumple el patrón?", como en el email de este ejemplo:

```java
// ✅ Validar email básico (versión simplificada)
String patronEmail = "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$";
String email = "usuario@ejemplo.com";

boolean esValido = email.matches(patronEmail);
System.out.println("'" + email + "' es válido: " + esValido);  // true
```

> 📝 **Nota:** `matches` exige que coincida el texto **completo**, así que `^` y `$` son opcionales con él (se suelen poner igualmente, para que el patrón se lea igual en cualquier lenguaje). Es equivalente a `Pattern.matches(patron, texto)`.

### 6.3.2. Búsqueda (`Pattern` y `Matcher`)

Cuando quieres **encontrar** trozos de un texto que cumplen el patrón, se compila el patrón con `Pattern.compile` y se crea un `Matcher` sobre el texto. Cada llamada a `find()` avanza a la siguiente coincidencia y devuelve `false` cuando ya no quedan:

```java
import java.util.regex.Matcher;
import java.util.regex.Pattern;

String texto = "Mi número es 612-345-678 y otro es 911-222-333";
Pattern telefono = Pattern.compile("\\d{3}-\\d{3}-\\d{3}");

// ✅ Buscar la primera coincidencia
Matcher primera = telefono.matcher(texto);
if (primera.find())
    System.out.println("Primero: " + primera.group());  // 612-345-678

// ✅ Buscar todas las coincidencias
Matcher todas = telefono.matcher(texto);
while (todas.find())
    System.out.println("Encontrado: " + todas.group());
```

> 💡 **Consejo:** Si vas a usar el mismo patrón muchas veces (por ejemplo, dentro de un bucle), compílalo una sola vez y guárdalo en una constante: `static final Pattern TELEFONO = Pattern.compile(...)`. `matches` y `replaceAll` del `String` lo recompilan en cada llamada.

### 6.3.3. Extracción de datos (grupos de captura)

Los **paréntesis** `()` en una regex definen **grupos de captura**. Cada paréntesis captura una parte del texto y se accede a ella con `group(1)`, `group(2)`, etc. (el grupo 0, o `group()` sin argumentos, es la coincidencia completa).

```java
String log = "ERROR 2024-01-15: Archivo no encontrado";
//                    ─────────
//                    Grupo 1: año, Grupo 2: mes, Grupo 3: día
Matcher coincidencia = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})").matcher(log);

if (coincidencia.find()) {
    System.out.println("Año: " + coincidencia.group(1));   // 2024
    System.out.println("Mes: " + coincidencia.group(2));   // 01
    System.out.println("Día: " + coincidencia.group(3));   // 15
}
```

> ⚠️ **Advertencia:** Llama siempre a `find()` (o a `matches()`) **antes** de `group(...)`. Si no hay coincidencia y pides un grupo, Java lanza `IllegalStateException`.

### 6.3.4. Sustitución (`replaceAll`)

`texto.replaceAll(patron, reemplazo)` sustituye **todas** las coincidencias. En el reemplazo, `$1` se sustituye por el contenido del primer grupo de captura, `$2` por el segundo, etc.

```java
String texto = "La fruta (manzana) y la verdura (lechuga) son sanas.";

// ✅ Eliminar contenido entre paréntesis
String limpio = texto.replaceAll("\\s*\\(.*?\\)", "");
System.out.println(limpio);  // "La fruta y la verdura son sanas."

// ✅ Dar formato a un teléfono: $1 = primer grupo, $2 = segundo, $3 = tercero
String conGuiones = "612345678".replaceAll("(\\d{3})(\\d{3})(\\d{3})", "$1-$2-$3");
System.out.println(conGuiones);  // "612-345-678"
```

> ⚠️ **No confundas:** `replace(a, b)` sustituye texto **literal** (no usa regex); `replaceAll(patron, b)` y `replaceFirst(patron, b)` usan **expresiones regulares**. Si en un `replaceAll` necesitas un `$` literal en el reemplazo, escríbelo como `"\\$"`.

## 6.4. Tabla maestra de validaciones comunes

Los patrones se muestran tal y como se escriben dentro de un `String` de Java (con las barras dobladas):

| Objetivo | Patrón en Java | Explicación |
| :--- | :--- | :--- |
| **Solo dígitos** | `"^\\d+$"` | Una o más cifras |
| **Teléfono (9 dígitos)** | `"^\\d{9}$"` | Exactamente 9 cifras |
| **DNI (8 números + letra)** | `"^\\d{8}[A-Za-z]$"` | 8 dígitos + letra (mayúscula o minúscula) |
| **Email básico** | `"^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,}$"` | local@dominio.tld |
| **Fecha (DD/MM/AAAA)** | `"^\\d{2}/\\d{2}/\\d{4}$"` | 2d / 2d / 4d |
| **URL (HTTP/HTTPS)** | `"^(http\|https)://\\w+\\.\\w+"` | protocolo://dominio |
| **Tarjeta de crédito** | `"^\\d{4} \\d{4} \\d{4} \\d{4}$"` | 4 bloques de 4 dígitos |
| **Código postal (5 cifras)** | `"^\\d{5}$"` | 5 dígitos |

> 📝 **Nota:** En la tabla, `\|` es solo el escape de Markdown para dibujar la barra dentro de la tabla: en Java se escribe `"^(http|https)://\\w+\\.\\w+"`.

📌 **Ejemplo real:** Amazon usa regex para validar direcciones de envío. Cuando escribes un código postal, la app comprueba que tenga exactamente 5 dígitos antes de aceptarlo.

## 6.5. El concepto de codicia (Greediness)

Por defecto, los cuantificadores (`+`, `*`) son **codiciosos**: intentan capturar la mayor cantidad de texto posible.

```java
String html = "<div>Hola</div>";

// ❌ Captura TODO (codicioso)
Matcher codicioso = Pattern.compile("<.*>").matcher(html);
if (codicioso.find())
    System.out.println(codicioso.group());  // "<div>Hola</div>"

// ✅ Captura solo la primera etiqueta (no codicioso / lazy)
Matcher lazy = Pattern.compile("<.*?>").matcher(html);
if (lazy.find())
    System.out.println(lazy.group());       // "<div>"
```

> 💡 **Consejo:** Usa `?` después de `+` o `*` cuando trabajes con HTML o XML. Sin él, la regex captura demasiado texto.

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **Expresión regular** | Patrón de búsqueda y validación de texto |
| **Metacaracteres** | Símbolos especiales (`\d`, `\w`, `+`, `*`, `^`, `$`) |
| **`texto.matches(patron)`** | Devuelve `true` si el texto **completo** cumple el patrón |
| **`Pattern.compile` + `matcher`** | Prepara la búsqueda sobre un texto |
| **`find()` / `group(n)`** | Avanza a la siguiente coincidencia / obtiene la coincidencia o un grupo |
| **`replaceAll()`** | Sustituye todo el texto que cumpla el patrón (`$1`, `$2`... para grupos) |
| **`split(patron)`** | Divide un texto usando una regex como separador |
| **Greediness** | `+`/`*` son codiciosos; añade `?` para hacerlos lazy |
| **Doble barra** | En Java, cada `\` de la regex se escribe `\\` |

## ¿Qué viene después?

En el siguiente punto veremos los algoritmos de ordenación y búsqueda: Burbuja, Selección, Inserción, Shell Sort, QuickSort y búsqueda lineal/binaria, analizando su eficiencia con la notación Big O.

## Buenas prácticas

- [ ] Escribir doble cada barra invertida de la regex (`"\\d"`, `"\\."`)
- [ ] Anclar patrones con `^` y `$` para evitar coincidencias parciales (con `find`)
- [ ] Usar `?` después de `+` o `*` para hacer la regex lazy (no codiciosa)
- [ ] Compilar con `Pattern.compile` una sola vez los patrones que se usan muchas veces
- [ ] Llamar a `find()` antes de `group()`
- [ ] Probar las regex con casos válidos e inválidos
- [ ] No abusar de regex para validaciones simples — usar `contains()`, `startsWith()` cuando sea suficiente
