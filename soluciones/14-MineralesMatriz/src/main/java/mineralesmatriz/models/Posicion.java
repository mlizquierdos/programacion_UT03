package mineralesmatriz.models;

// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Posicion(
        int fila,
        int columna
) {
}
