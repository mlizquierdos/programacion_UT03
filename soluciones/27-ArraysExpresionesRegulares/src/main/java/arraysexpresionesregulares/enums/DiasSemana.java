package arraysexpresionesregulares.enums;

// Los enums representan un conjunto de constantes bajo un mismo tipo de dato.
// En Java cada constante tiene una posición (ordinal()) que empieza en 0 y va
// incrementándose en 1, igual que el valor por defecto de otros lenguajes.
// Si queremos asignar valores específicos a cada constante, en Java se hace
// añadiendo un ATRIBUTO al enum y un constructor que lo recibe.
// En este ejemplo replicamos "Viernes = 12": a partir de ese valor los
// siguientes continúan (Sábado = 13, Domingo = 14).
public enum DiasSemana {
    LUNES(0),
    MARTES(1),
    MIERCOLES(2),
    JUEVES(3),
    VIERNES(12),
    SABADO(13),
    DOMINGO(14);

    private final int valor;

    DiasSemana(int valor) {
        this.valor = valor;
    }

    // Valor personalizado asociado a la constante
    public int getValor() {
        return valor;
    }

    // Busca la constante cuyo valor personalizado coincide (null si no existe)
    public static DiasSemana desdeValor(int valor) {
        for (DiasSemana d : values()) {
            if (d.valor == valor) {
                return d;
            }
        }
        return null;
    }
}
