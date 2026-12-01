package moscamatriz.models;

//   - vidas: Número de vidas del jugador
//   - tamanho: Número de filas en la matriz
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Configuracion(
        int vidas,
        int tamanho
) {
}
