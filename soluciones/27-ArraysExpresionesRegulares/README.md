# 27. Arrays Multidimensionales, Expresiones Regulares y Enums

## Enunciado
Crea un tutorial interactivo que cubra tres temas fundamentales de Java:

1. **Arrays multidimensionales**: Crea una matriz "rectangular" `new int[3][4]` y una escalonada `new int[3][]`, muéstralas por consola y muestra sus propiedades (`length` de la matriz y `length` de cada fila).

2. **Expresiones regulares con grupos**: Valida un DNI español usando regex sin grupos y luego con grupos de captura (posicionales y nombrados), extracción del número y la letra.

3. **Enums**: Crea un enum `DiasSemana` con valores personalizados (Viernes = 12), practica la conversión entre `int` y enum, usa `name()`, `valueOf()`, y crea arrays de enums con valores aleatorios.

## Conceptos Clave
- `int[][]` — en Java toda matriz es un array de arrays; puede ser "rectangular" (`new int[3][4]`) o escalonada (`new int[3][]`)
- `matriz.length` (filas) y `matriz[i].length` (columnas de la fila `i`)
- `Pattern.compile()` + `matcher()` + `find()` con grupos de captura posicionales `(...)` y con nombre `(?<nombre>...)`
- `match.group(1)` / `match.group("nombre")` — extracción de grupos
- `enum` con un atributo para guardar un valor personalizado
- `ordinal()` — posición de la constante (empieza en 0)
- `Enum.values()[i]` — conversión int (posición) → enum
- `DiasSemana.valueOf("LUNES")` — conversión String → enum
- `DiasSemana.LUNES.name()` — nombre de la constante como String

## Solución

### Arrays
1. **Rectangular**: Se crea `new int[3][4]`, se rellena con `i+j`, se accede con `array[i][j]`. Se muestra `array.length` (filas) y `array[0].length` (columnas). En Java no existe una propiedad con el número de dimensiones: lo indica el propio tipo (`int[][]`).
2. **Escalonado**: Se crea `new int[3][]`, se inicializa cada fila con `new int[4]` en un bucle. Se accede con `array[i][j]`. Se muestra `array[i].length` por fila.

### Regex
1. **Sin grupos**: Se valida con `"^\\d{8}[A-Z]$"`, luego se extraen número y letra con `substring(0, 8)` y `charAt(8)`.
2. **Con grupos**: Se usa `"^(\\d{8})([A-Z])$"` o con alias `"^(?<numero>\\d{8})(?<letra>[A-Z])$"`. Tras llamar a `find()`, se extraen con `match.group(1)` o `match.group("numero")`.

### Enums
1. Se declara `DiasSemana` con un atributo `valor`: `LUNES(0), MARTES(1), ..., VIERNES(12), SABADO(13), DOMINGO(14)`.
2. Se practica la conversión: `DiasSemana.values()[1]` → `MARTES`. Un enum de Java **no puede** contener un valor que no sea una de sus constantes: con el método `desdeValor(10)` obtenemos `null`, y `values()[10]` lanzaría una excepción.
3. Se usa `DiasSemana.LUNES.name()` → `"LUNES"`.
4. Se usa `DiasSemana.valueOf("Lunes".toUpperCase())` → `DiasSemana.LUNES`.

## Diagrama

```mermaid
graph TD
    subgraph "Matriz rectangular new int[3][4]"
        R["Todas las filas<br/> tienen 4 columnas"]
        R --> R1["Fila 0: [0,1,2,3]"]
        R --> R2["Fila 1: [1,2,3,4]"]
        R --> R3["Fila 2: [2,3,4,5]"]
    end

    subgraph "Array Escalonado new int[3][]"
        J["Cada fila apunta<br/> a un array diferente"]
        J --> J1["Fila 0: new int[4] → [0,1,2,3]"]
        J --> J2["Fila 1: new int[4] → [1,2,3,4]"]
        J --> J3["Fila 2: new int[4] → [2,3,4,5]"]
    end

    style R fill:#2196F3,color:#fff
    style J fill:#FF9800,color:#fff
    style R1 fill:#1565C0,color:#fff
    style R2 fill:#1565C0,color:#fff
    style R3 fill:#1565C0,color:#fff
    style J1 fill:#E65100,color:#fff
    style J2 fill:#E65100,color:#fff
    style J3 fill:#E65100,color:#fff
```
