# 13. Mosca en la Matriz - Advanced

## Enunciado

Versión mejorada del juego "¿Dónde está la mosca?" (ejemplo 12) que incorpora funcionalidades profesionales:

- **SLF4J + Logback**: Registro (log) a fichero y consola de cada intento, resultado y evento del juego.
- **Jansi**: Interfaz de usuario con colores, separadores (`regla`) y texto con estilos mediante etiquetas `[bold green]...[/]` (a través de la clase de ayuda `ui.Consola`).
- **Barra de progreso**: Muestra visual de los fallos acumulados, coloreada según el porcentaje.
- **Nuevo estado `MOSCA_MUERTA`**: Extiende el enum `Celda` con un tercer estado para cuando se acierta la posición.

Se mantiene la lógica base del ejemplo 12 (matriz, enums, records, expresiones regulares, adyacencia 3x3) y se le añade toda esta capa de presentación y registro.

## Conceptos Clave

- **Todo lo del ejemplo 12**: Matriz `Celda[][]`, enums (`Celda`, `Golpeo`), records (`Posicion`, `Configuracion`), expresiones regulares, comprobación de adyacencia.
- **Dependencias Maven**: `logback-classic` (que trae SLF4J) y `jansi` declaradas en el `pom.xml`.
- **SLF4J + Logback**: `LoggerFactory.getLogger(Main.class)`, niveles (`debug`, `info`, `warn`, `error`), mensajes con parámetros `{}` y configuración en `src/main/resources/logback.xml` con dos destinos (*appenders*): consola y fichero diario.
- **Jansi**: `AnsiConsole.systemInstall()` y `ansi().render("@|bold,green texto|@")`; la clase `ui.Consola` traduce etiquetas `[estilo]texto[/]` a esa sintaxis y añade `regla()`, `pedirTexto()` y `limpiarPantalla()`.
- **Entrada validada**: se repite la pregunta mientras el texto no cumpla la expresión regular.
- **`switch` como expresión** (`case MOSCA -> ...`) para elegir el símbolo de cada celda.

## Solución

1. **Configurar el log** en `logback.xml`:
   - Nivel mínimo `DEBUG`, un `ConsoleAppender` y un `RollingFileAppender` que crea un fichero `debug-AAAA-MM-DD.log` cada día.
   - Registrar cada evento: intento, resultado, victoria/derrota.

2. **Inicializar juego** (similar al ejemplo 12):
   - Validar los argumentos `vidas:X tam:Y` o pedirlos por teclado, crear la matriz y colocar la mosca.

3. **Interfaz con Jansi**:
   - `Consola.pedirTexto(...)` para leer `fila:columna`, validado con `Pattern`.
   - `Consola.regla(...)` para separar secciones visualmente.
   - Barra de progreso de fallos (`■` y `─`) coloreada en verde, amarillo o rojo.
   - Tablero final dibujado con `String.format` y emojis.

4. **Bucle de juego**:
   - Leer entrada → parsear → comprobar adyacencia → actualizar estado → registrar resultado.
   - `switch` sobre el enum `Golpeo` (`ACERTADO`, `CASI`, `FALLADO`).

5. **Cierre**: `Consola.terminar()` para dejar la consola como estaba.

> 💡 En Eclipse, para ver los colores activa *Window > Preferences > Run/Debug > Console > Interpret ANSI escape sequences*. Los argumentos se indican en *Run Configurations > Arguments*.

```mermaid
graph TD
    A[Inicio] --> B[Logger SLF4J + Logback]
    B --> C[Inicializar matriz y mosca]
    C --> D[Mostrar bienvenida con Jansi]
    D --> E{Quedan intentos?}
    E -->|No| F[Derrota - log]
    E -->|Sí| G[pedirTexto fila:columna]
    G --> H{Posición válida?}
    H -->|No| G
    H -->|Sí| I[switch Golpeo]
    I -->|ACERTADO| J[Victoria - MOSCA_MUERTA - log.info]
    I -->|CASI| K[La mosca se mueve - log.debug]
    I -->|FALLADO| L[Barra de progreso de fallos]
    K --> E
    L --> E
    J --> O[Tablero final]
    F --> O
    style A fill:#2196F3,color:#fff
    style J fill:#4CAF50,color:#fff
    style F fill:#f44336,color:#fff
    style K fill:#FF9800,color:#fff
    style L fill:#607D8B,color:#fff
```
