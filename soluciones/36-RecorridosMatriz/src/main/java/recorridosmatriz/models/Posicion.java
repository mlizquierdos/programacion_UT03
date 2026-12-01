package recorridosmatriz.models;

// Posicion: una celda concreta de la matriz, identificada por su fila y su
// columna. Todos los recorridos devuelven un List<Posicion> para que se
// pueda ver el ORDEN exacto en que se visitan las celdas.
//   - fila: Índice de la fila (0-indexado)
//   - columna: Índice de la columna (0-indexado)
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
// Los records implementan equals() y hashCode() comparando sus campos, por eso
// dos Posicion con la misma fila y columna se consideran IGUALES (clave para el HashSet).
public record Posicion(int fila, int columna) {

    // El toString() nos deja imprimir una posición sin repetir a mano
    // "fila X, columna Y" en cada recorrido.
    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
