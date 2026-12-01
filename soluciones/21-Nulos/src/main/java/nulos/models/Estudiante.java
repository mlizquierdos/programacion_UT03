package nulos.models;

// Estudiante: un record es un tipo REFERENCIA, así que una variable de tipo
// Estudiante puede valer null sin necesidad de ninguna sintaxis especial.
// El curso es opcional: puede ser un String o null.
public record Estudiante(int id, String nombre, double calificacion, String curso) {
}
