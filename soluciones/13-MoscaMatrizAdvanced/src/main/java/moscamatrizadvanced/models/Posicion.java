package moscamatrizadvanced.models;

// Define una posición (fila y columna) dentro de la matriz.
// En Java usamos un 'record' para tipos pequeños que solo contienen datos.
//   - fila: Índice de la fila (0-indexado)
//   - columna: Índice de la columna (0-indexado)
public record Posicion(int fila, int columna) {
}
