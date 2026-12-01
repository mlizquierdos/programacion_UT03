package recorridosmatriz.models;

// Verificacion: resultado de comprobar un camino. Java no tiene tuplas, así
// que agrupamos "si es correcto" y "el motivo del fallo" en un record.
public record Verificacion(boolean ok, String motivo) {
}
