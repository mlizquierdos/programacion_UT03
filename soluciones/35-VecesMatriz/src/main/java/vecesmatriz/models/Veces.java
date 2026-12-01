package vecesmatriz.models;

// Veces: lo que hemos encontrado al buscar un número en una matriz.
// Mismo planteamiento que en el ejemplo 34 (vector), con un matiz: aquí las
// posiciones NO son enteros sueltos, sino records Posicion, porque una celda
// de una matriz se identifica con DOS índices.
//   - conteo: Cuántas veces aparece el número (0 si no aparece)
//   - posiciones: Las celdas EXACTAS donde aparece, sin huecos
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Veces(
        int conteo,
        Posicion[] posiciones
) {
}
