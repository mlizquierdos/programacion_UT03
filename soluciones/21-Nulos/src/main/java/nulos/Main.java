package nulos;

import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import nulos.models.Estudiante;

/*
Valores nulos en Java
    - En Java los tipos PRIMITIVOS (int, double, boolean, char...) NUNCA pueden ser null.
    - Los tipos REFERENCIA (String, arrays, records, clases, Integer...) SÍ pueden ser null.
    - Integer x es un número que puede ser entero o null (clase envoltorio de int).
    - Estudiante e es un estudiante que puede ser un Estudiante o null.
    - Debemos jugar con el != null, instanceof, Objects, Optional, etc.
    - != null -> Es una comprobación directa de si el valor es distinto de null
    - Si accedemos a un miembro de una referencia null -> NullPointerException
    - Objects.isNull(x) / Objects.nonNull(x) -> Igual que == null / != null, pero como métodos
    - Objects.requireNonNullElse(x, valorPorDefecto) -> Devuelve x o, si es null, el valor por defecto
    - x instanceof T -> Me dice si x es de tipo T (si x es null devuelve false)
    - x instanceof T variable -> Patrón: si x no es null y es de tipo T, lo asigna a la variable
    - Optional<T> -> Contenedor que puede tener un valor o estar vacío; obliga a pensar en el caso "sin valor"
    - Java NO tiene operador de acceso seguro (?.): se usa el operador ternario o Optional
*/
public class Main {

    // Zonas de constantes
    static final int SIZE = 10;

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Estudiante[] listado = new Estudiante[SIZE]; // todas las posiciones empiezan a null
        rellenarEstudiantes(listado);
        for (int i = 0; i < listado.length; i++) {
            // No se puede acceder directamente a los campos si la referencia es null:
            // System.out.println("Estudiante " + (i + 1) + ": " + listado[i].id()); // NullPointerException
            // Comprobar no nulo
            if (listado[i] != null) {
                Estudiante estudiante = listado[i]; // ya sabemos que no es null
                System.out.println("Estudiante " + (i + 1) + ": " + estudiante.id() + " - " + estudiante.nombre() + " - " + estudiante.calificacion());
            } else {
                System.out.println("Estudiante " + (i + 1) + ": No hay datos");
            }

            System.out.println("---");

            if (listado[i] != null) {
                // El curso también puede ser null: usamos el ternario para dar un valor por defecto
                System.out.println("Estudiante " + (i + 1) + ": " + listado[i].id() + " - " + listado[i].nombre() + " - " + listado[i].calificacion() + " - "
                        + (listado[i].curso() != null ? listado[i].curso() : "Sin curso"));
            } else {
                System.out.println("Estudiante " + (i + 1) + ": No hay datos");
            }

            System.out.println("---");

            // Con Objects.nonNull comprobamos si tiene valor, es decir, si es distinto de null
            if (Objects.nonNull(listado[i])) {
                // Objects.requireNonNullElse nos da el valor o uno por defecto si es null
                System.out.println("Estudiante " + (i + 1) + ": " + listado[i].id() + " - " + listado[i].nombre() + " - " + listado[i].calificacion() + " - "
                        + Objects.requireNonNullElse(listado[i].curso(), "Sin curso"));
            } else {
                System.out.println("Estudiante " + (i + 1) + ": No hay datos");
            }

            System.out.println("---");

            // Usando instanceof: si es null devuelve false
            if (listado[i] instanceof Estudiante) {
                System.out.println("Estudiante " + (i + 1) + ": " + listado[i].id() + " - " + listado[i].nombre() + " - " + listado[i].calificacion() + " - "
                        + Objects.requireNonNullElse(listado[i].curso(), "Sin curso"));
            } else {
                System.out.println("Estudiante " + (i + 1) + ": No hay datos");
            }

            System.out.println("---");

            // Usando el patrón de instanceof con asignación directa a una variable
            if (listado[i] instanceof Estudiante est) {
                System.out.println("Estudiante " + (i + 1) + ": " + est.id() + " - " + est.nombre() + " - " + est.calificacion() + " - "
                        + Objects.requireNonNullElse(est.curso(), "Sin curso"));
            } else {
                System.out.println("Estudiante " + (i + 1) + ": No hay datos");
            }

            System.out.println("---");

            // Usando Optional: envolvemos un valor que puede ser null y trabajamos de forma segura
            // map() solo se aplica si hay valor; orElse() da el valor por defecto si está vacío.
            // Investiga qué saldría si quitamos el orElse.
            String curso = Optional.ofNullable(listado[i])
                    .map(Estudiante::curso)
                    .orElse("Sin datos o sin curso");
            System.out.println("Estudiante " + (i + 1) + " (Optional): " + curso);

            System.out.println("---");
        }

        var index = buscarEstudiante(listado, 3);

        if (index != -1) {
            System.out.println("Estudiante encontrado en la posición " + index);
            // Sin el operador ?. de otros lenguajes, comprobamos los nulos a mano
            System.out.println(listado[index] != null ? listado[index].nombre() : null);
            System.out.println(listado[index] != null && listado[index].curso() != null
                    ? listado[index].curso().length() : null);
        } else {
            System.out.println("Estudiante no encontrado");
        }

        // Para no cerrar inmediatamente
        System.out.println("👋 Presiona Intro para salir...");
        esperarIntro();
    }

    static void rellenarEstudiantes(Estudiante[] estudiante) {
        for (var i = 0; i < estudiante.length; i++) {
            if (i % 2 == 0) {
                estudiante[i] = new Estudiante(
                        i + 1,
                        "Estudiante " + (i + 1),
                        5.0 + i,
                        (i % 4 == 0) ? "Programacion" : null);
            } else {
                estudiante[i] = null;
            }
        }
    }

    static int buscarEstudiante(Estudiante[] estudiante, int i) {
        // Busqueda lineal
        for (var index = 0; index < estudiante.length; index++) {
            /*if (estudiante[index] instanceof Estudiante est && est.id() == i) {
                return index;
            }*/
            // El && es perezoso: si es null, no se evalúa la segunda parte y no hay NullPointerException
            if (estudiante[index] != null && estudiante[index].id() == i) {
                return index;
            }
        }

        return -1;
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
