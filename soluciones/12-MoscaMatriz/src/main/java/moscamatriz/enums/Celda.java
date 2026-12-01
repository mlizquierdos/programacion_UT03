package moscamatriz.enums;

// Define el estado posible de una celda dentro de la matriz (tablero).
// Las constantes se escriben en MAYÚSCULAS según la convención de Java.
// Cada constante tiene una posición (ordinal()): VACIO = 0, MOSCA = 1...
public enum Celda {
    VACIO, // La celda está vacía (posición 0)
    MOSCA, // La celda contiene la mosca (posición 1)
    MUERTA; // La celda contiene un cadaver de una mosca cansina.
}
