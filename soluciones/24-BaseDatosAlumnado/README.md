# 24. Base de datos alumnado

## Enunciado

Desarrolla una aplicación CRUD de gestión de base de datos de alumnos utilizando un array `Alumno[]` cuyas posiciones libres valen `null`. El programa debe permitir listar alumnos (ordenados por DNI o por nota), buscar por ID o DNI, añadir, actualizar y eliminar alumnos con validación completa de DNI (letra de control módulo 23). El array debe auto-redimensionarse: expandirse al 80% de ocupación y reducirse al 50%. Implementar ordenación con Bubble Sort y estadísticas (tasa de aprobado, nota media). Usar SLF4J + Logback para el registro (logging).

## Conceptos clave

- Array de records `Alumno[]` con huecos (`null`): un record es un tipo referencia y puede valer `null`
- Redimensión dinámica del array devolviendo el array nuevo (expansión al 80 %, reducción al 50 %)
- CRUD completo: Create, Read, Update, Delete
- Validación de DNI español: formato Regex `^\d{8}[A-Z]$` + letra de control con `letrasDni.charAt(numero % 23)`
- `Pattern`/`Matcher` para validación de entrada de usuario
- Bubble Sort con intercambio clásico mediante variable temporal
- `String.format(Locale.of("es", "ES"), "%.2f", nota)` para formato de números decimales
- SLF4J + Logback para logging (`log.info`, `log.warn`, `log.debug`)
- Sobrecarga de métodos (`listarAlumnos` con y sin tipo de ordenación, en lugar de parámetros por defecto)
- Pattern matching: `instanceof Alumno alumno`, comprobación `!= null`
- Métodos que devuelven `null` para indicar "cancelado" (Java no tiene parámetros `out`)

## Solución

**Estructura de datos:**

- Array `Alumno[]` con tamaño inicial 10. Cada posición puede contener un `Alumno` (record con `id`, `dni`, `nombreCompleto`, `nota`) o `null`.
- Contador `numAlumnos` para saber cuántos hay activos (se recalcula con `contarAlumnos` tras añadir o eliminar).

**Operaciones del menú:**

1. **Listar todos:** Extraer datos no nulos a un vector compacto, ordenar con Bubble Sort por DNI, imprimir en tabla.
2. **Buscar por ID/DNI:** Leer entrada validada, buscar índice con bucle lineal, mostrar resultado con pattern matching `instanceof Alumno alumno`.
3. **Añadir:** Validar DNI (formato + letra + que no exista), validar nombre con Regex, validar nota (0-10). Redimensionar si necesario. Insertar en primer hueco libre (`null`).
4. **Actualizar:** Buscar alumno existente, mostrar datos actuales, pedir nuevos datos con confirmación, aplicar cambios.
5. **Eliminar:** Buscar alumno, mostrar datos, pedir confirmación, marcar posición como `null`, reducir array si necesario.
6. **Listar por notas:** Igual que listar pero ordenando por nota descendente.
7. **Estadísticas:** Recorrer array, contar aprobados (≥5.00) y suspensos, calcular nota media.

**Redimensión:**

- Expansión: Si `numAlumnos * 100 / length ≥ 80`, crear nuevo array de `length + 10` y copiar datos no nulos.
- Reducción: Si `numAlumnos * 100 / length < 50` y `length > 10`, crear nuevo array de `length - 10` (mínimo 10).

## Diagrama

Mapa general del programa: el detalle de las opciones **4 (crear)** y **6 (eliminar)** está en los dos diagramas de flujo de los apartados siguientes.

```mermaid
graph LR
    A[Menú principal] --> B{Opción}
    B -->|1| C[Listar por DNI]
    B -->|2| D[Buscar por ID]
    B -->|3| E[Buscar por DNI]
    B -->|4| F[Añadir alumno]
    B -->|5| G[Actualizar alumno]
    B -->|6| H[Eliminar alumno]
    B -->|7| I[Listar por notas]
    B -->|8| J[Estadísticas]
    B -->|0| K[Salir]
    style A fill:#2196F3,color:#fff
    style B fill:#607D8B,color:#fff
    style C fill:#4CAF50,color:#fff
    style D fill:#4CAF50,color:#fff
    style E fill:#4CAF50,color:#fff
    style F fill:#FF9800,color:#fff
    style G fill:#FF9800,color:#fff
    style H fill:#FF9800,color:#fff
    style I fill:#4CAF50,color:#fff
    style J fill:#4CAF50,color:#fff
    style K fill:#f44336,color:#fff
```

## Flujo: crear alumno

Caso de uso **Create** del CRUD: cada campo se valida antes de tocar el vector y en cualquier momento se puede cancelar con Enter.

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
    G -->|Sí| H["Vector nuevo +10<br/>copiarVector: solo no nulos<br/>return nuevo ← el llamador reasigna"]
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

Caso de **Delete**: borra lógicamente (deja un `null` en la posición) y después decide si el acordeón encoge.

```mermaid
flowchart TD
    A["Opción 6: Eliminar alumno"] --> B["Pedir DNI<br/>Enter = cancelar"]
    B -->|Cancelado| X["Operación cancelada<br/>vuelve al menú"]
    B --> C{"¿Formato y letra<br/>de control OK?"}
    C -->|No| B
    C -->|Sí| D{"¿Existe el<br/>alumno?"}
    D -->|No| B
    D -->|Sí| E["Mostrar sus datos"]
    E --> F{"¿Confirmas?<br/>S = sí, otra respuesta = no"}
    F -->|No| X
    F -->|Sí| G["alumnos[indice] = null<br/>numAlumnos--"]
    G --> H{"¿Uso < 50%<br/>y capacidad > 10?"}
    H -->|Sí| I["Vector nuevo -10<br/>copiarVector: compacta<br/>return nuevo ← el llamador reasigna"]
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
2. **Si no encoge, desperdicias memoria.** Tras eliminar casi todos los alumnos, el vector seguiría reservando sus posiciones con solo unos pocos alumnos dentro: **capacidad reservada no es memoria útil**. Al encoger, `copiarVector` deja el vector **compacto** —solo no nulos, sin huecos—, la capacidad vuelve a acercarse a `numAlumnos` y el vector viejo —con todos sus huecos— lo recoge el **recolector de basura**: esa memoria queda libre para otros objetos.
3. **No podemos adivinar el tamaño final.** Es un programa interactivo: no sabemos si habrá 5 alumnos o 500. Empezar con un vector enorme sería guardar memoria "por si acaso" desde el primer día. El acordeón paga **la memoria justa, en el momento justo**: crece cuando hace falta y devuelve sitio cuando sobra.

### Por qué al 80 % y al 50 %, y en bloques de 10

Cada redimensión **cuesta trabajo**: crear el vector nuevo, copiar uno por uno los no nulos y esperar a que el recolector de basura recoja el anterior. Si el acordeón se moviera en cada alta y cada baja, estarías copiando el vector sin parar (alta, baja, alta, baja…). Por eso las reglas tienen juego:

- Se espera al **80 %** de uso para crecer y a bajar del **50 %** para encoger: entre ambos umbrales hay margen y el vector **no oscila**.
- Los saltos son de **10 posiciones**: pocos movimientos grandes, en vez de un montón de movimientos de un solo hueco.
- El mínimo es **10**: el acordeón nunca se cierra del todo y siempre queda sitio para una alta antes de volver a crecer.

> 💡 **Analogía:** Es como una mochila con gajos: si viene muy llena le añades uno y si vuelve casi vacía se lo quitas. No puedes estirar la mochila que tienes: te haces otra con el tamaño justo y trasladas lo que llevas dentro.

## El truco: devolver el vector nuevo

**Esto es lo importante de este ejercicio.** Redimensionar no es "añadir huecos" al array: es crear **otro array distinto** y conseguir que la variable `alumnosData` —la del `main`, la que usan todos los métodos— apunte al nuevo.

En Java **todos los parámetros se pasan por valor**: un método recibe una **copia de la referencia** al array. Con esa copia puede cambiar el **contenido** del array (`alumnos[i] = ...` sí se ve fuera), pero si hace `alumnos = nuevoVector` solo cambia su copia local. Por eso el método **devuelve** el array que hay que usar a partir de ahora, y el llamador lo **reasigna**:

```java
static Alumno[] redimensionarSiNecesario(Alumno[] alumnos, int total) {
    // ...
    if (porcentajeUso >= PORCENTAJE_EXPANSION) {
        var nuevoVector = new Alumno[nuevoTamano];
        copiarVector(alumnos, nuevoVector);
        return nuevoVector;      // ← el vector nuevo
    }
    return alumnos;              // ← el mismo de antes
}

// En el llamador:
alumnosData = anadirNuevoAlumno(alumnosData, numAlumnos);
numAlumnos = contarAlumnos(alumnosData);
```

- **Si no lo reasignamos:** al volver al menú, el programa seguiría mirando el array **viejo**: los datos copiados al nuevo se perderían de vista y la capacidad no habría cambiado de verdad.
- **Al reasignarlo:** todos los que usan `alumnosData` (menú, añadir, buscar, eliminar) pasan a ver el array nuevo.

> 📝 Lo mismo vale para `reducirSiNecesario`. Y como un método solo puede devolver un valor, el contador de alumnos se recalcula en el `main` con `contarAlumnos` (otra opción sería agrupar array y contador en un record).

## Entradas y salidas saneadas (formularios en terminal)

No hay formulario gráfico: el "formulario" es texto en la terminal y se sanea con las mismas reglas que un formulario web — **un único punto de validación por campo y nada se confía de lo que se teclea**.

**Entradas (los "campos" del formulario):**

- `leerDniValido`: formato (`^\d{8}[A-Z]$`) + letra de control (módulo 23) + existencia/unicidad. Si falla la letra, enseña la correcta; admite cancelar con Enter (o `0`); devuelve `null` si se cancela.
- `leerCadenaValidada`: campo genérico validado con su Regex (nombre, ID), cancelable con Enter (devuelve `null`).
- `leerNotaValida`: rango 0.00–10.00 con coma o punto decimal, cancelable con Enter (devuelve un `Double` o `null`).
- `pedirConfirmacion`: el "botón" del formulario: `S` + Intro confirma, cualquier otra respuesta cancela.

**Salidas (lo que se muestra):**

- `imprimirInfoAlumno` e `imprimirListado`: columnas alineadas con ancho fijo (`%-10s`, `%-25s`), notas con `%.2f` y `Locale.of("es", "ES")` (coma decimal).
- Mensajes para **el usuario** en consola con emojis (`✅`, `❌`) y **log para el programador** con SLF4J + Logback (`log.warn`, `log.debug`): dos canales que no se mezclan.

> 💡 **Consejo:** Si un campo admite varios formatos válidos (la nota con coma o punto), la regla es una sola: valida en la entrada, normaliza justo después y el resto del programa solo ve un formato.
