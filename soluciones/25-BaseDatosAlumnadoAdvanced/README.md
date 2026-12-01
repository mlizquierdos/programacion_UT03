# 25. Base de datos alumnado advanced

## Enunciado

Versión mejorada de la base de datos de alumnado (ejemplo 24) incorporando la librería **Jansi** para una interfaz de consola con colores. Toda la salida de texto se realiza con `markupLine("[estilo]...[/]")` de nuestra clase de ayuda `ui.Consola`, las confirmaciones usan `Consola.confirmar`, las entradas emplean `Consola.pedirTexto` y los listados se presentan en una tabla con bordes redondeados. Se mantiene la misma lógica CRUD y validación de DNI del ejemplo anterior; la redimensión y las copias del vector se resuelven ahora con los **métodos de la librería estándar** (`Arrays.copyOf`, `System.arraycopy` y `clone()`).

## Conceptos clave

- Todo lo del ejemplo 24 (CRUD, records con huecos `null`, Regex, Bubble Sort, SLF4J + Logback, redimensión devolviendo el array nuevo)
- **Jansi** (dependencia Maven): `AnsiConsole.systemInstall()` y `ansi().render("@|bold,green texto|@")`
- Clase `ui.Consola`: traduce etiquetas `[bold green]...[/]` a la sintaxis de Jansi y ofrece `markupLine`, `pedirTexto`, `confirmar`, `limpiarPantalla`
- Tabla dibujada con caracteres de caja (`╭ ─ ┬ ╮ │ ├ ┼ ┤ ╰ ┴ ╯`) y columnas centradas con un método `centrar`
- Separación de responsabilidades: misma lógica, diferente presentación
- **Gestión del vector con métodos de la librería estándar**: `Arrays.copyOf` (expandir y obtener el vector compacto), `System.arraycopy` (reducir) y `clone()` (copiar sin tocar el original), con el método propio `compactarEnSitu` que deja los datos válidos al principio

## Solución

La lógica CRUD es la misma que en el ejemplo 24; los cambios se centran en dos sitios: la capa de presentación (Jansi) y la gestión del vector, que aquí usa los métodos de la librería estándar en lugar del código a mano:

**Cambios principales:**

- `System.out.println` → `markupLine` con etiquetas de estilo (ej: `[bold green]...[/]`).
- Confirmación → `Consola.confirmar("¿Mensaje?")` que repite la pregunta hasta recibir `s` o `n` y devuelve un `boolean`.
- Lectura de DNI/nombre/nota → `Consola.pedirTexto("DNI (Enter para cancelar):")` + validación con `Pattern`.
- Listado en tabla con bordes redondeados y columnas centradas.
- Mensajes de error → `markupLine("[red]❌ ERROR: ...[/]")`.
- Mensajes de éxito → `markupLine("[green]✅ INFO: ...[/]")`.
- Redimensión y copias → `Arrays.copyOf`, `System.arraycopy` y `clone()`, con `compactarEnSitu` (a mano) para juntar los datos válidos antes de copiar.

**Texto con estilos con la clase `Consola`:**

```java
markupLine("[bold aqua]--- AÑADIR NUEVO ALUMNO ---[/]");
var dni = Consola.pedirTexto("DNI (Enter para cancelar):").toUpperCase();
if (Consola.confirmar("¿Desea cambiar la nota?")) { ... }
```

**Tabla con caracteres de caja:**

```java
markupLine("╭──────┬────────────┬───────────────────────────┬────────╮");
markupLine("│ [underline]" + centrar("ID", 4) + "[/] │ ... │");
markupLine("├──────┼────────────┼───────────────────────────┼────────┤");
for (var alumno : alumnos)
    markupLine("│ [silver]" + centrar(String.valueOf(alumno.id()), 4) + "[/] │ ... │");
markupLine("╰──────┴────────────┴───────────────────────────┴────────╯");
```

> 💡 En Eclipse, para ver los colores activa *Window > Preferences > Run/Debug > Console > Interpret ANSI escape sequences*.

## Diagrama

La lógica es idéntica al ejemplo 24: mismos flujos de crear y eliminar, cambiando solo la interfaz (texto plano → Jansi). Ahí van los dos casos de uso:

## Flujo: crear alumno

Caso de uso **Create** del CRUD: cada campo se valida antes de tocar el vector y en cualquier momento se puede cancelar con Enter (la Consola devuelve un texto vacío y el método devuelve `null`).

```mermaid
flowchart TD
    A["Opción 4: Añadir alumno"] --> B["Pedir DNI nuevo<br/>Enter = cancelar"]
    B -->|Cancelado| X["Operación cancelada<br/>vuelve al menú"]
    B --> C{"¿Formato y letra<br/>de control OK?"}
    C -->|No| B
    C -->|Sí| D{"¿Ese DNI<br/>ya existe?"}
    D -->|Sí| B
    D -->|No| E["Pedir nombre<br/>Regex: 3+ letras"]
    E -->|Cancelado| X
    E --> F["Pedir nota (0-10)<br/>Enter = cancelar"]
    F -->|Cancelado| X
    F --> G{"¿Uso ≥ 80%?<br/>acordeón"}
    G -->|Sí| H["Compactar en sitio<br/>Arrays.copyOf(alumnos, +10)<br/>return nuevo ← el llamador reasigna"]
    G -->|No| I["Insertar en el primer null<br/>numAlumnos++"]
    H --> I
    I --> J["✅ Alumno añadido<br/>vuelve al menú"]
    style A fill:#2196F3,color:#fff
    style B fill:#607D8B,color:#fff
    style C fill:#FF9800,color:#fff
    style D fill:#FF9800,color:#fff
    style E fill:#607D8B,color:#fff
    style F fill:#607D8B,color:#fff
    style G fill:#FF9800,color:#fff
    style H fill:#9C27B0,color:#fff
    style I fill:#4CAF50,color:#fff
    style J fill:#4CAF50,color:#fff
    style X fill:#f44336,color:#fff
```

## Flujo: eliminar alumno

Caso de **Delete**: borra lógicamente (deja un `null` en la posición) y después decide si el acordeón encoge. La confirmación es un `Consola.confirmar` (s/n).

```mermaid
flowchart TD
    A["Opción 6: Eliminar alumno"] --> B["Pedir DNI<br/>Enter = cancelar"]
    B -->|Cancelado| X["Operación cancelada<br/>vuelve al menú"]
    B --> C{"¿Formato y letra<br/>de control OK?"}
    C -->|No| B
    C -->|Sí| D{"¿Existe el<br/>alumno?"}
    D -->|No| B
    D -->|Sí| E["Mostrar sus datos"]
    E --> F{"¿Confirmas?<br/>Consola.confirmar"}
    F -->|No| X
    F -->|Sí| G["alumnos[indice] = null<br/>numAlumnos--"]
    G --> H{"¿Uso < 50%<br/>y capacidad > 10?"}
    H -->|Sí| I["Compactar en sitio<br/>System.arraycopy al nuevo tamaño<br/>return nuevo ← el llamador reasigna"]
    H -->|No| J["✅ Eliminado<br/>vuelve al menú"]
    I --> J
    style A fill:#2196F3,color:#fff
    style B fill:#607D8B,color:#fff
    style C fill:#FF9800,color:#fff
    style D fill:#FF9800,color:#fff
    style E fill:#607D8B,color:#fff
    style F fill:#FF9800,color:#fff
    style G fill:#f44336,color:#fff
    style H fill:#FF9800,color:#fff
    style I fill:#9C27B0,color:#fff
    style J fill:#4CAF50,color:#fff
    style X fill:#f44336,color:#fff
```

## El vector es un acordeón: tamaño fijo, nulls y memoria real

### ¿Qué es el acordeón?

El array es **estático**: `new Alumno[10]` reserva diez posiciones en el momento del `new` y esa capacidad **no cambia sola** — un array no se puede estirar ni encoger: es como una caja de zapatos, o le cabe lo que le cabe o te haces otra.

El "acordeón" es lo que hacemos **nosotros** para simular esa elasticidad: cuando el vector se queda corto o le sobra sitio, **no lo modificamos: lo sustituimos por otro** de `length + 10` o `length - 10` y trasladamos dentro solo lo que hay de verdad —los **no nulos**—. Por eso el programa "respira": crece y encoge en bloques de 10, como un acordeón con sus gajos fijos.

Mientras tanto, el estado del vector se mide con dos números y su diferencia:

- `alumnos.length` es la **capacidad**: las posiciones reservadas (siempre ≥ 10).
- `numAlumnos` son los **alumnos reales**: los que de verdad tienen datos.
- La diferencia son los **huecos `null`**: posiciones reservadas sin alumno dentro. Un `null` no guarda datos, pero sí ocupa su hueco del vector.

### ¿Por qué debemos hacerlo?

No es un capricho: sin el acordeón, el programa se rompe o gasta de más.

1. **Si no crece, no se puede crear.** Con el vector lleno y sin crecer no hay sitio para un alumno más: la búsqueda del primer hueco libre no encontraría nada y el alta fallaría —el programa incluso tiene preparado el aviso: *«No se pudo encontrar un hueco libre»*—. Como no podemos "añadir posiciones" a un array, la única salida es hacer otro vector más grande.
2. **Si no encoge, desperdicias memoria.** Tras eliminar casi todos los alumnos, el vector seguiría reservando sus posiciones con solo unos pocos alumnos dentro: **capacidad reservada no es memoria útil**. Al encoger, `compactarEnSitu` deja el vector **compacto** —solo no nulos, sin huecos—, la capacidad vuelve a acercarse a `numAlumnos` y el vector viejo —con todos sus huecos— lo recoge el **recolector de basura**: esa memoria queda libre para otros objetos.
3. **No podemos adivinar el tamaño final.** Es un programa interactivo: no sabemos si habrá 5 alumnos o 500. Empezar con un vector enorme sería guardar memoria "por si acaso" desde el primer día. El acordeón paga **la memoria justa, en el momento justo**: crece cuando hace falta y devuelve sitio cuando sobra.

### Por qué al 80 % y al 50 %, y en bloques de 10

Cada redimensión **cuesta trabajo**: compactar, crear el vector nuevo, copiar los datos y esperar a que el recolector de basura recoja el anterior (aquí el trabajo pesado lo hacen `Arrays.copyOf` y `System.arraycopy` por nosotros). Si el acordeón se moviera en cada alta y cada baja, estarías copiando el vector sin parar (alta, baja, alta, baja…). Por eso las reglas tienen juego:

- Se espera al **80 %** de uso para crecer y a bajar del **50 %** para encoger: entre ambos umbrales hay margen y el vector **no oscila**.
- Los saltos son de **10 posiciones**: pocos movimientos grandes, en vez de un montón de movimientos de un solo hueco.
- El mínimo es **10**: el acordeón nunca se cierra del todo y siempre queda sitio para una alta antes de volver a crecer.

> 💡 **Analogía:** Es como una mochila con gajos: si viene muy llena le añades uno y si vuelve casi vacía se lo quitas. No puedes estirar la mochila que tienes: te haces otra con el tamaño justo y trasladas lo que llevas dentro.

## El truco: devolver el vector nuevo

**Esto es lo importante de este ejercicio.** Redimensionar no es "añadir huecos" al array: es crear **otro array distinto** y conseguir que la variable `alumnosData` —la del `main`, la que usan todos los métodos— apunte al nuevo. En esta versión, la expansión la hace `Arrays.copyOf` y la reducción `System.arraycopy`:

```java
static Alumno[] redimensionarSiNecesario(Alumno[] alumnos, int total) {
    // ...
    compactarEnSitu(alumnos);                              // datos al principio
    var nuevoVector = Arrays.copyOf(alumnos, nuevoTamano); // crea y copia
    return nuevoVector;                                    // ← el llamador lo reasigna
}

// En el llamador:
alumnosData = anadirNuevoAlumno(alumnosData, numAlumnos);
```

- **En Java los parámetros se pasan por valor:** el método recibe una **copia** de la referencia; puede cambiar el contenido del array (por eso `compactarEnSitu` funciona sin devolver nada), pero no puede hacer que la variable del llamador apunte a otro array.
- **Por eso se devuelve el array nuevo** y el llamador lo reasigna: así todos los que usan `alumnosData` (menú, añadir, buscar, eliminar) pasan a ver el array nuevo.

> 📝 Lo mismo vale para `reducirSiNecesario`. El contador de alumnos se recalcula en el `main` con `contarAlumnos`.

## Entradas y salidas saneadas (formularios en terminal)

No hay formulario gráfico: el "formulario" es texto en la terminal y se sanea con las mismas reglas que un formulario web — **un único punto de validación por campo y nada se confía de lo que se teclea**. En esta versión, la capa de presentación la pone Jansi:

**Entradas (los "campos" del formulario):**

- `leerDniValido`: comprueba formato (`^\d{8}[A-Z]$`), letra de control (módulo 23) y existencia/unicidad; si falla la letra, el error enseña la correcta. Enter **cancela** (devuelve `null`).
- `leerCadenaValidada`: campo genérico validado con su Regex (nombre, ID), cancelable con Enter.
- `leerNotaValida`: rango 0.00–10.00 con coma o punto decimal, cancelable con Enter.
- `Consola.confirmar`: el "botón" del formulario: devuelve `true` o `false` (equivalente al `pedirConfirmacion` de la versión normal).

**Salidas (lo que se muestra):**

- `markupLine` con etiquetas `[bold green]...[/]`: mensajes de éxito y error con color.
- Listados en una tabla con bordes redondeados: columnas centradas y notas con `%.2f` y `Locale.of("es", "ES")`.
- **Log para el programador** con SLF4J + Logback (`log.warn`, `log.debug`): separado de lo que ve el usuario.

> 💡 **Consejo:** Si un campo admite varios formatos válidos (la nota con coma o punto), la regla es una sola: valida en la entrada, normaliza justo después y el resto del programa solo ve un formato.
