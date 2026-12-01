package basedatosalumnadoadvanced.models;

// Record principal para almacenar los datos de un alumno.
//   - id: Identificador único del alumno (autoincremental)
//   - dni: Clave primaria
//   - nombreCompleto: Nombre y apellidos
//   - nota: Calificación entre 0.00 y 10.00
// Un record es inmutable: para "modificar" un alumno se crea uno nuevo.
// Además es un tipo referencia: una posición de un Alumno[] puede valer null (hueco libre).
public record Alumno(int id, String dni, String nombreCompleto, double nota) {
}
