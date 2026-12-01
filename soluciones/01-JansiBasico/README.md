# 01. Primeros pasos con Jansi

## Enunciado

Crea un programa de **gestión de notas** que muestre los datos de forma vistosa en consola usando la librería **Jansi**. Este es el ejemplo más básico de la unidad para tomar contacto con las librerías de Maven antes de ver las más complejas (SLF4J + Logback).

1. **Tabla**: mostrar alumno, nota y estado (aprobado/suspenso) en una tabla con bordes y cabeceras.
2. **Recuento**: contar los aprobados y mostrarlos con color.
3. **Entrada validada**: preguntar un alumno, validando que exista (el programa repite la pregunta hasta que sea correcta).
4. **Barra de progreso**: simular un proceso, actualizando la barra en vivo.

## Conceptos Clave

- **Dependencia Maven**: `org.fusesource.jansi:jansi` en el `pom.xml`
- **`AnsiConsole.systemInstall()`**: activa los códigos de color (imprescindible en Windows)
- **`ansi().fg(GREEN).a("texto").reset()`**: texto con color; `reset()` vuelve al color normal
- **Tabla con `printf`**: bordes con caracteres de caja (`╭ ─ ┬ │`) y columnas alineadas con anchos (`%-10s`, `%6.1f`)
- **Entrada validada**: bucle que no termina hasta que el dato es correcto
- **`equalsIgnoreCase`**: comparar cadenas sin distinguir mayúsculas y minúsculas
- **Barra de progreso**: `StringBuilder` + el carácter `\r`, que vuelve al principio de la línea
- **Entrada no interactiva**: si `sc.hasNextLine()` es `false` (tubería, CI), se usa un valor de ejemplo

## Solución

1. **Instalación**: se añade la dependencia `jansi` al `pom.xml` (Eclipse la descarga al guardar).

2. **Título**: `ansi().fg(BLUE).bold().a(...)` imprime texto azul en negrita; `fgBrightBlack()` da el gris.

3. **Tabla** (`mostrarTablaNotas`): se dibujan los bordes con caracteres de caja y cada fila con `printf`; el estado se colorea en verde o rojo según la nota.

4. **Recuento** (`contarAprobados`): acumulador clásico con `for`.

5. **Entrada** (`pedirAlumno`): bucle `while (true)` que pregunta, busca el alumno con `buscarAlumno` (búsqueda lineal con `equalsIgnoreCase`) y solo sale con `return` cuando lo encuentra.

6. **Progreso** (`simularProcesoAnalisis`): en cada paso se construye la barra con un `StringBuilder` (`█` para lo hecho, `░` para lo pendiente) y se reescribe la línea con `\r`.

## Diagrama

```mermaid
flowchart TD
    A[Inicio] --> B[Añadir Jansi al pom.xml]
    B --> C[Mostrar título con color]
    C --> D[Mostrar tabla de notas con printf]
    D --> E[Contar aprobados]
    E --> F{¿Hay entrada?}
    F -->|Sí| G[Pedir alumno hasta que exista]
    F -->|No| H[Valor de ejemplo]
    G --> I[Mostrar nota del alumno]
    H --> I
    I --> J[Barra de progreso con \r]
    J --> K[Fin]

    style A fill:#4CAF50,color:#fff
    style F fill:#FF9800,color:#fff
    style D fill:#2196F3,color:#fff
    style J fill:#9C27B0,color:#fff
    style K fill:#f44336,color:#fff
```

```mermaid
flowchart LR
    subgraph Consola["Herramientas de consola"]
        S1["ansi().fg()<br/>texto con color"] ~~~ S2["printf<br/>tabla alineada"] ~~~ S3["while + Scanner<br/>entrada validada"] ~~~ S4["\r + StringBuilder<br/>barra de progreso"]
    end
    style S1 fill:#607D8B,color:#fff
    style S2 fill:#2196F3,color:#fff
    style S3 fill:#FF9800,color:#fff
    style S4 fill:#9C27B0,color:#fff
```

> 💡 **Consejo:** Termina siempre cada trozo de color con `reset()`. Si te lo olvidas, todo lo que se imprima después seguirá saliendo de ese color.

> ⚠️ **Advertencia:** La consola de Eclipse no siempre interpreta los códigos ANSI. Activa *Window → Preferences → Run/Debug → Console → Interpret ANSI escape sequences* o ejecuta el programa desde una terminal (`mvn compile exec:java`).
