package vecesmatriz.models;

// Posicion: una celda concreta de la matriz, identificada por su fila y su
// columna. En un vector basta un entero para decir "dónde", porque es
// unidimensional; en una matriz hacen falta SIEMPRE dos índices, y meterlos
// en un record evita arrastrar dos arrays paralelos (filas[] y columnas[])
// que se pueden desincronizar.
//   - fila: Índice de la fila (0-indexado)
//   - columna: Índice de la columna (0-indexado)
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Posicion(
        int fila,
        int columna
) {
    // El toString() nos deja imprimir una posición sin escribir a mano
    // "(" + p.fila() + "," + p.columna() + ")" por todas partes.
    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
