package entradasstrings;

import java.util.Scanner;
import java.util.regex.Pattern;

import entradasstrings.models.Fecha;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        var entero = leerEnteroParse("Introduce un entero: ", 0, 100);
        System.out.println("El entero es " + entero);

        entero = leerEnteroConRegex("Introduce un entero: ", 0, 100);
        System.out.println("El entero es " + entero);

        var isOk = isDniManual("12345678A");
        System.out.println("El DNI es " + isOk);

        var fecha = leerFechaManual("15-06-2026");
        System.out.println("Fecha (manual): " + fecha.dia() + "/" + fecha.mes() + "/" + fecha.anio());

        fecha = leerFechaRegex("15-06-2026");
        System.out.println("Fecha (regex): " + fecha);
    }

    //----
    // Nota: el parámetro se llama "fin" porque "final" es una palabra reservada en Java
    static int leerEnteroParse(String mensaje, int inicial, int fin) {
        Integer resultado;
        boolean esValido;
        do {
            System.out.print(mensaje);
            resultado = aEntero(sc.nextLine().trim());
            esValido = resultado != null;
            if (!esValido || resultado < inicial || resultado > fin)
                System.out.println("Valor no válido. Inténtelo de nuevo.");
        } while (!esValido || resultado < inicial || resultado > fin);

        return resultado;
    }

    static int leerEnteroConRegex(String mensaje, int inicial, int fin) {
        var regex = Pattern.compile("^\\d+$");
        var resultado = 0;
        boolean esValido;
        do {
            System.out.print(mensaje);
            var input = sc.nextLine().trim();
            esValido = regex.matcher(input).find();
            if (esValido) {
                resultado = Integer.parseInt(input);
                if (resultado >= inicial && resultado <= fin) continue;
                System.out.println("Valor no válido. Inténtelo de nuevo.");
                esValido = false;
            } else {
                System.out.println("Valor no válido. Inténtelo de nuevo.");
            }
        } while (!esValido);

        return resultado;
    }

    static boolean isDniManual(String dni) {
        var dniMayusculas = dni.toUpperCase();
        // Tiene longitud 9
        if (dniMayusculas.length() != 9) return false;
        return true;
    }

    static boolean isMatriculaCocheRegex(String matricula) {
        var regex = Pattern.compile("^\\d{4}[A-Z]{3}$");
        return regex.matcher(matricula.toUpperCase()).find();
    }

    // Devuelve tres valores agrupados en un record Fecha
    static Fecha leerFechaManual(String mensaje) {
        // dd-mm-yyyy
        if (mensaje.length() != 10) throw new IllegalArgumentException("Formato de fecha incorrecto");

        // Extraemos las partes
        var partes = mensaje.split("-");

        // analizamos
        if (partes.length != 3) throw new IllegalArgumentException("Formato de fecha incorrecto");

        // dia
        if (partes[0].length() != 2) throw new IllegalArgumentException("Formato de fecha incorrecto");
        Integer dia = aEntero(partes[0]);
        if (dia == null) throw new IllegalArgumentException("Formato de fecha incorrecto");
        if (dia < 1 || dia > 31) throw new IllegalArgumentException("Formato de fecha incorrecto");

        // mes
        if (partes[1].length() != 2) throw new IllegalArgumentException("Formato de fecha incorrecto");
        Integer mes = aEntero(partes[1]);
        if (mes == null) throw new IllegalArgumentException("Formato de fecha incorrecto");
        if (mes < 1 || mes > 12) throw new IllegalArgumentException("Formato de fecha incorrecto");

        // anio
        if (partes[2].length() != 4) throw new IllegalArgumentException("Formato de fecha incorrecto");
        Integer anio = aEntero(partes[2]);
        if (anio == null) throw new IllegalArgumentException("Formato de fecha incorrecto");
        if (anio < 1900 || anio > 2100) throw new IllegalArgumentException("Formato de fecha incorrecto");

        return new Fecha(dia, mes, anio);
    }

    static Fecha leerFechaRegex(String mensaje) {
        // Expresión regular con grupos para luego acceder fácilmente a cada uno
        // por el nombre que le pongamos.
        var regex = Pattern.compile("^(?<dia>\\d{2})-(?<mes>\\d{2})-(?<anio>\\d{4})$");
        var match = regex.matcher(mensaje);
        if (!match.find()) throw new IllegalArgumentException("Formato de fecha incorrecto");

        var dia = Integer.parseInt(match.group("dia"));
        var mes = Integer.parseInt(match.group("mes"));
        var anio = Integer.parseInt(match.group("anio"));

        if (dia < 1 || dia > 31) throw new IllegalArgumentException("Formato de fecha incorrecto");
        if (mes < 1 || mes > 12) throw new IllegalArgumentException("Formato de fecha incorrecto");
        if (anio < 1900 || anio > 2100) throw new IllegalArgumentException("Formato de fecha incorrecto");

        return new Fecha(dia, mes, anio);
    }

    // Convierte un texto en entero. Devuelve null si no es un número válido
    // (Java no trae un método que convierta sin lanzar excepción: lo hacemos con try-catch).
    static Integer aEntero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return null;
        }
    }
}
