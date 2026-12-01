package cine.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Entrada.cs
// ----------------------------------------------------------------------------------
// Record: Entrada
// Propósito: Representa una entrada de cine con su butaca asociada,
// fecha de compra y precio.
// ----------------------------------------------------------------------------------
// En Java se modela como un record: un tipo inmutable que agrupa datos con nombre.
public record Entrada(
        Butaca butaca,
        LocalDateTime fechaCompra,
        BigDecimal precio
) {
}
