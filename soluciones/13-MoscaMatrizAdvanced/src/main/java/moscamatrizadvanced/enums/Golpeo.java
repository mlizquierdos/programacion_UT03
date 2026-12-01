package moscamatrizadvanced.enums;

// Define los posibles resultados tras un intento de golpeo.
// Se ha renombrado a 'Golpeo' para mayor concisión.
public enum Golpeo {
    ACERTADO, // Resultado si la posición del golpeo coincide con la de la mosca.
    FALLADO, // Resultado si el golpeo no fue acertado ni adyacente.
    CASI; // Resultado si el golpeo fue en una casilla adyacente a la mosca.
}
