package matrizanalizador.models;

// Extremo: un valor de la matriz (máximo o mínimo) junto con su posición.
// En Java no hay tuplas para devolver varios valores a la vez: usamos un record.
public record Extremo(int valor, int fila, int columna) {
}
