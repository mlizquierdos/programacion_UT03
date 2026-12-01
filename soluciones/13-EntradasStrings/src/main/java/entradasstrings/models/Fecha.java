package entradasstrings.models;

// Fecha: agrupa día, mes y año para poder devolver los tres valores a la vez
// desde un método. En Java no hay tuplas, así que usamos un record.
public record Fecha(int dia, int mes, int anio) {
}
