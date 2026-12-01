package jansibasico;

import static org.fusesource.jansi.Ansi.ansi;
import static org.fusesource.jansi.Ansi.Color.BLUE;
import static org.fusesource.jansi.Ansi.Color.GREEN;
import static org.fusesource.jansi.Ansi.Color.RED;
import static org.fusesource.jansi.Ansi.Color.YELLOW;

import java.util.Scanner;

import org.fusesource.jansi.AnsiConsole;

// ============================================================
// 01. Primeros pasos con Jansi (entrada/salida y tablas)
//
// Ejemplo BÁSICO de presentación en consola con la librería
// Jansi: texto con color (códigos ANSI), una tabla dibujada con
// printf, entrada validada del usuario y una barra de progreso.
// Sirve de toma de contacto con las librerías de Maven antes de
// ver las más complejas.
//
// Conceptos UD03 que repasa:
//   - Instalación de una librería con Maven (pom.xml) — 8
//   - AnsiConsole y ansi() como punto de entrada de Jansi — 8
//   - Colores con fg(...) y reset() — 8
//   - Tabla formateada con printf y anchos fijos — 5
//   - Entrada validada en un bucle — 5
//   - Barra de progreso con StringBuilder y '\r' — 5
//
// Instalación: dependencia org.fusesource.jansi:jansi en el pom.xml
// ============================================================
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws InterruptedException {
        AnsiConsole.systemInstall(); // activa los colores ANSI (necesario en Windows)

        // Título con regla decorativa y texto con color
        System.out.println(ansi().fg(BLUE).bold().a("── 🎯 Gestión de notas con Jansi ──────────────────").reset());
        System.out.println(ansi().fgBrightBlack().a("Ejemplo básico: tablas, colores, entrada y progreso").reset());
        System.out.println();

        // Datos de ejemplo: dos arrays paralelos (nombre y nota)
        String[] nombres = {"Lucía", "Marcos", "Aitana", "Diego", "Sofía"};
        double[] notas = {7.5, 4.0, 9.2, 5.5, 8.8};

        // 1) Tabla: la forma más vistosa de mostrar una colección de datos
        mostrarTablaNotas(nombres, notas);

        // 2) Conteo de aprobados con color
        int aprobados = contarAprobados(notas);
        System.out.println();
        System.out.println(ansi().fg(GREEN).a("Aprobados:").reset().a(" " + aprobados + " de " + notas.length));

        // 3) Entrada validada del usuario: se repite la pregunta hasta que el
        //    alumno exista. Si no hay entrada disponible (tubería, CI), se usa
        //    un alumno de ejemplo para que el programa no se quede bloqueado.
        int idx = pedirAlumno(nombres);
        System.out.println(ansi().a("   Nota de ").fg(YELLOW).a(nombres[idx]).reset()
                .a(": ").bold().a(String.format("%.1f", notas[idx])).reset());

        // 4) Barra de progreso: operación simulada con trabajo por pasos
        simularProcesoAnalisis();

        System.out.println();
        System.out.println(ansi().fg(GREEN).a("✅ ¡Ejemplo completado!").reset());

        AnsiConsole.systemUninstall(); // deja la consola como estaba
    }

    // Muestra los alumnos y sus notas en una tabla con cabeceras y bordes.
    // Jansi solo pone color: los bordes se dibujan con caracteres de caja
    // y las columnas se alinean con los anchos de printf (%-10s, %6s...).
    static void mostrarTablaNotas(String[] nombres, double[] notas) {
        System.out.println(ansi().fg(BLUE).a("             Notas de la clase").reset());
        System.out.println("╭────────────┬────────┬────────────╮");
        System.out.printf("│ %-10s │ %6s │ %-10s │%n", "Alumno", "Nota", "Estado");
        System.out.println("├────────────┼────────┼────────────┤");

        for (int i = 0; i < nombres.length; i++) {
            // Color del estado según la nota (5 = aprobado)
            String estado = notas[i] >= 5.0
                    ? ansi().fg(GREEN).a(String.format("%-10s", "Aprobado")).reset().toString()
                    : ansi().fg(RED).a(String.format("%-10s", "Suspenso")).reset().toString();

            System.out.printf("│ %-10s │ %6.1f │ %s │%n", nombres[i], notas[i], estado);
        }

        System.out.println("╰────────────┴────────┴────────────╯");
    }

    // Cuenta los alumnos con nota mayor o igual que 5 (acumulador).
    static int contarAprobados(double[] notas) {
        int contador = 0;

        for (int i = 0; i < notas.length; i++)
            if (notas[i] >= 5.0)
                contador++;

        return contador;
    }

    // Pide un alumno hasta que exista y devuelve su posición en el array.
    static int pedirAlumno(String[] nombres) {
        while (true) {
            System.out.print(ansi().fg(BLUE).a("¿Qué alumno quieres consultar? ").reset());

            if (!sc.hasNextLine()) { // sin entrada interactiva: alumno de ejemplo
                System.out.println("Aitana " + ansi().fgBrightBlack().a("(modo no interactivo)").reset());
                return buscarAlumno(nombres, "Aitana");
            }

            String alumno = sc.nextLine().trim();
            int idx = buscarAlumno(nombres, alumno);
            if (idx != -1)
                return idx;

            System.out.println(ansi().fg(RED).a("Ese alumno no existe").reset());
        }
    }

    // Búsqueda lineal sin distinguir mayúsculas y minúsculas.
    static int buscarAlumno(String[] nombres, String alumno) {
        for (int i = 0; i < nombres.length; i++)
            if (nombres[i].equalsIgnoreCase(alumno))
                return i;
        return -1;
    }

    // Simula un proceso largo con una barra de progreso.
    // '\r' devuelve el cursor al principio de la línea, así que cada
    // paso del bucle redibuja la barra encima de la anterior.
    static void simularProcesoAnalisis() throws InterruptedException {
        System.out.println();
        System.out.println(ansi().fg(BLUE).a("Procesando notas...").reset());

        final int ancho = 30;
        for (int paso = 0; paso <= 10; paso++) {
            int llenos = paso * ancho / 10;
            StringBuilder barra = new StringBuilder();
            for (int i = 0; i < ancho; i++)
                barra.append(i < llenos ? '█' : '░');

            System.out.print("\r" + ansi().fg(GREEN).a("Analizando ").a(barra).reset()
                    + String.format(" %3d%%", paso * 10));
            Thread.sleep(60); // trabajo simulado
        }
        System.out.println();
    }
}
