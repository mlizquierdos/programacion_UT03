package mineralesmatrizadvanced.models;

// Estado del robot en cada paso de la exploración.
// En Java no hay paso por referencia (ref) para variables: en lugar de modificar
// tres variables del llamador, el método accionJuego() devuelve el nuevo estado.
public record EstadoRobot(int cantidadMineral, Posicion posicion, Direccion direccion) {
}
