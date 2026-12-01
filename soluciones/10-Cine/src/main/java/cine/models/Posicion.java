package cine.models;

// Posicion.cs
// ----------------------------------------------------------------------------------
// Record: Posicion
// Propósito: Representa la posición de una butaca mediante índices.
// Nota didáctica: Se utiliza un 'record', la forma más compacta en Java de
// declarar un tipo que solo agrupa datos. 🚀
// ----------------------------------------------------------------------------------
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Posicion(
        int fila,
        int columna
) {
}
