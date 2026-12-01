# 21. Nulos

## Enunciado

Demuestra las diferentes técnicas de manejo de valores `null` en Java. Se crea un array `Estudiante[]` (de un record, que es un tipo referencia y por tanto cada posición puede ser `null`) y se recorre mostrando distintas formas de comprobar y acceder a los datos de cada elemento. El programa ilustra las 6 formas principales de trabajar con nulos en Java de forma práctica y comparativa.

## Conceptos Clave

- **Primitivos vs referencias**: `int`, `double`, `boolean`, `char`... nunca pueden ser `null`; los tipos referencia (`String`, arrays, records, `Integer`, `Double`...) sí.
- **Array `Estudiante[]`**: al crearlo, todas sus posiciones valen `null` hasta que se rellenan.
- **`NullPointerException`**: lo que ocurre si accedemos a un miembro de una referencia `null`.
- **`!= null`**: Comprobación clásica explícita de nulidad.
- **`Objects.nonNull(x)`**: lo mismo que `x != null`, pero como método.
- **`Objects.requireNonNullElse(x, porDefecto)`**: devuelve `x` o, si es `null`, el valor por defecto.
- **`instanceof`**: `x instanceof Estudiante` devuelve `false` si `x` es `null`; con patrón (`x instanceof Estudiante est`) además lo asigna a una variable.
- **`Optional<T>`**: contenedor que puede tener un valor o estar vacío (`ofNullable`, `map`, `orElse`).
- **Java no tiene operador `?.`**: el acceso seguro se hace con el operador ternario, con `&&` (evaluación perezosa) o con `Optional`.

## Solución

1. Definir un record `Estudiante(int id, String nombre, double calificacion, String curso)`; el curso puede ser `null`.
2. Crear un array `Estudiante[]` donde algunos elementos son `null` y otros son objetos `Estudiante`.
3. Recorrer el array y para cada elemento, mostrar las 6 técnicas de comprobación:
   - **`!= null`**: `if (est != null) { ... }`
   - **Ternario**: `est.curso() != null ? est.curso() : "Sin curso"`
   - **`Objects`**: `if (Objects.nonNull(est)) { ... }` y `Objects.requireNonNullElse(est.curso(), "Sin curso")`
   - **`instanceof`**: `if (est instanceof Estudiante) { ... }`
   - **Patrón `instanceof`**: `if (est instanceof Estudiante e) { ... }`
   - **`Optional`**: `Optional.ofNullable(est).map(Estudiante::curso).orElse("Sin curso")`
4. Mostrar resultados de cada técnica para comparar comportamiento y sintaxis.

### Tabla comparativa de técnicas

| Técnica | Sintaxis | Seguridad | Legibilidad |
|---------|----------|-----------|-------------|
| `!= null` | `if (est != null)` | ✅ Segura | ✅ Alta |
| Ternario | `x != null ? x : "?"` | ✅ Segura | ✅ Alta |
| `Objects` | `Objects.requireNonNullElse(x, "?")` | ✅ Segura | ✅ Alta |
| Acceso directo | `est.nombre()` | ⚠️ `NullPointerException` si es null | ✅ Alta |
| `instanceof Estudiante e` | `if (est instanceof Estudiante e)` | ✅ Segura | ✅ Alta |
| `Optional` | `Optional.ofNullable(est).map(...).orElse("?")` | ✅ Segura | ⚠️ Media |
