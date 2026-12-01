package recorridosmatriz.models;

import java.util.List;
import java.util.function.Function;

// Recorrido: una entrada del catálogo de recorridos.
//   - nombre: texto que se muestra por pantalla
//   - cubreTodo: si el recorrido debe visitar TODAS las celdas
//   - obtener: el método que produce el camino. Function<int[][], List<Posicion>>
//     es "un método que recibe una matriz y devuelve una lista de posiciones";
//     se rellena con una referencia a método, por ejemplo Main::espiralHorario
public record Recorrido(String nombre, boolean cubreTodo, Function<int[][], List<Posicion>> obtener) {
}
