package cine.models;

import java.math.BigDecimal;

import cine.enums.Estado;

// Butaca.java
// ----------------------------------------------------------------------------------
// Record: Butaca
// Propósito: Representa una butaca completa con su estado, posición y precio.
// ----------------------------------------------------------------------------------
// Usamos 'BigDecimal' para el precio. En Java, BigDecimal es el tipo recomendado
// para manejar valores monetarios por su precisión exacta y evitar problemas
// de redondeo inherentes a 'float' o 'double'. 💰
// Un record es INMUTABLE: para cambiar el estado de una butaca creamos una nueva
// con el método conEstado() y la guardamos en la misma posición de la matriz.
public record Butaca(Posicion posicion, BigDecimal precio, Estado estado) {

    // Devuelve una copia de esta butaca con otro estado
    public Butaca conEstado(Estado nuevoEstado) {
        return new Butaca(posicion, precio, nuevoEstado);
    }
}
