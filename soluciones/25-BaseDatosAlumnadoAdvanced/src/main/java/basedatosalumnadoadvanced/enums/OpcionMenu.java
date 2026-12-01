package basedatosalumnadoadvanced.enums;

// Opciones del menú. Las constantes se declaran en el mismo orden que su número
// de opción, así que ordinal() (la posición, empezando en 0) coincide con el número:
// SALIR = 0, LISTAR_TODOS = 1, ..., ESTADISTICAS = 8.
public enum OpcionMenu {
    SALIR,
    LISTAR_TODOS,
    INFO_ID,
    INFO_DNI,
    ANADIR,
    ACTUALIZAR,
    ELIMINAR,
    LISTAR_NOTAS,
    ESTADISTICAS
}
