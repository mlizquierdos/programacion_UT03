# 10. Cine

## Enunciado

Desarrolla una aplicación de gestión de butacas de cine que utiliza una matriz 2D para representar la sala. El programa debe permitir al usuario comprar y devolver entradas por posición (formato "B:3"), visualizar el tablero con emojis, mostrar una barra de progreso de ocupación con colores ANSI, y generar un informe estadístico con entradas vendidas, recaudación y porcentaje de ocupación. Algunas butacas estarán fuera de servicio de forma aleatoria.

## Conceptos Clave

- Matriz 2D de records (`Butaca[][]`)
- Enums: `Estado` (`LIBRE`, `OCUPADA`, `FUERA_SERVICIO`) y `MenuOpcion` (con un atributo `valor` para el número de cada opción)
- Records: `Butaca`, `Posicion`, `Entrada`
- Expresiones regulares (`Pattern`) para validar entrada de usuario (formato "A-E:1-6")
- `switch` como expresión (`case OCUPADA -> "🔴";`) para determinar el emoji de cada butaca
- Tipo `BigDecimal` para manejo de dinero con precisión
- Barra de progreso con secuencias de color ANSI (`\u001b[32m`, `\u001b[33m`, `\u001b[31m`)
- `Locale.of("es", "ES")` con `NumberFormat` y `DateTimeFormatter` para formato de moneda y fechas en español
- Records inmutables: para cambiar el estado de una butaca se crea una copia con `conEstado(...)` y se guarda en la matriz
- Conversión de caracteres a índices con aritmética Unicode (`letra - 'A'`)

## Solución

**Inicialización:**

1. Crear una matriz 5x6 de records `Butaca`, cada una con posición, precio y estado `LIBRE`.
2. Colocar 3 butacas aleatorias como `FUERA_SERVICIO`.

**Bucle principal del menú:**

1. Mostrar barra de progreso de ocupación.
2. Leer opción del menú y validarla con Regex `^[1-5]$`.
3. Según la opción:
   - **Mostrar:** Recorrer la matriz y dibujar emojis (🔴 ocupada, 🚫 fuera de servicio, 💺 libre).
   - **Comprar:** Leer posición con Regex `^([A-E]):([1-6])$`, verificar que esté libre, confirmar compra, generar entrada con fecha y precio.
   - **Devolver:** Leer posición, verificar que esté ocupada, confirmar devolución, liberar butaca y mostrar importe.
   - **Informe:** Contar butacas por estado, calcular recaudación y porcentaje de ocupación.
   - **Salir:** Terminar el bucle.

**Métodos auxiliares:**

- `obtenerIndiceFila`: Convierte letra a índice (`'A' - 'A' = 0`).
- `obtenerLetraFila`: Convierte índice a letra (`'A' + indice`).
- `dibujarBarraProgreso`: Barra visual de 30 caracteres con colores ANSI según porcentaje.

## Diagrama

```mermaid
graph TD
    A[Inicio] --> B[Inicializar sala 5x6]
    B --> C[Colocar butacas fuera de servicio]
    C --> D[Bucle menú]
    D --> E{Opción usuario}
    E -->|1| F[Mostrar sala con emojis]
    E -->|2| G[Comprar entrada]
    E -->|3| H[Devolver entrada]
    E -->|4| I[Generar informe]
    E -->|5| J[Salir]
    G --> G1[Leer posición con Regex]
    G1 --> G2{¿Butaca libre?}
    G2 -->|Sí| G3[Confirmar y generar entrada]
    G2 -->|No| G4[Mostrar error]
    H --> H1[Leer posición con Regex]
    H1 --> H2{¿Butaca ocupada?}
    H2 -->|Sí| H3[Confirmar y devolver]
    H2 -->|No| H4[Mostrar error]
    F --> D
    G3 --> D
    G4 --> D
    H3 --> D
    H4 --> D
    I --> D
    J --> K[Fin]
    style A fill:#2196F3,color:#fff
    style K fill:#f44336,color:#fff
    style E fill:#FF9800,color:#fff
```
