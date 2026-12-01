package moscamatriz.models;

// Define una posición (Fila y Columna) dentro de la matriz.
// En Java usamos un 'record' para tipos pequeños que solo contienen datos.
// Los campos se definen como 'public' para acceso directo (programación estructurada modular).
//   - fila: Índice de la fila (0-indexado)
//   - columna: Índice de la columna (0-indexado)
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Posicion(
        int fila,
        int columna
) {
}
