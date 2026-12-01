package argsprimos;

import java.util.Scanner;

// ============================================================
// 03. Argumentos y números primos
//
// Lee los argumentos de línea de comandos (String[] args), comprueba
// si un número es primo con un algoritmo optimizado y busca parejas
// de primos gemelos.
//
// En Eclipse, los argumentos se indican en:
//   Run → Run Configurations... → Arguments → Program arguments
// ============================================================
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Hola 1º DAM! 😀🚀");

        // Por argumentos, que es args
        if (args.length > 0) {
            System.out.println("Has introducido " + args.length + " argumentos:");
            for (String arg : args) {
                System.out.println(arg);
            }
        } else {
            System.out.println("No has introducido argumentos.");
        }

        if (args.length == 1) {
            Integer numeroArg = aEntero(args[0]);
            if (numeroArg != null) {
                if (esPrimo(numeroArg)) {
                    System.out.println("✅  El número pasado por argumento, " + numeroArg + ", es primo.");
                } else {
                    System.out.println("❌  El número pasado por argumento, " + numeroArg + ", no es primo.");
                }
            } else {
                System.out.println("❌  Error: El argumento debe ser un número entero.");
            }
        }

        // Pedir al usuario que introduzca un número entero positivo
        int numero = leerEnteroPositivo("Por favor, introduce un número entero positivo: ");
        if (esPrimo(numero)) {
            System.out.println("✅  El número " + numero + " es primo.");
        } else {
            System.out.println("❌  El número " + numero + " no es primo.");
        }

        int limite = leerEnteroPositivo("Por favor, introduce el límite superior para listar números primos: ");
        imprimirPrimosHasta(limite);

        // Comprobar si dos números son primos gemelos
        int num1 = leerEnteroPositivo("Por favor, introduce el primer número para comprobar primos gemelos: ");
        int num2 = leerEnteroPositivo("Por favor, introduce el segundo número para comprobar primos gemelos: ");
        if (primosGemelos(num1, num2)) {
            System.out.println("✅  Los números " + num1 + " y " + num2 + " son primos gemelos.");
        } else {
            System.out.println("❌  Los números " + num1 + " y " + num2 + " no son primos gemelos.");
        }

        // Ver todas las parejas de primos gemelos hasta un límite
        limite = leerEnteroPositivo("Por favor, introduce el límite superior para listar primos gemelos: ");
        imprimirPrimosGemelosHasta(limite);

        System.out.println("👋 ¡Hasta luego!");
    }

    static boolean esPrimo(int numero) {
        if (numero <= 1) return false;
        // Si es dos, es primo
        if (numero == 2) return true;
        // Si es par, no es primo
        if (numero % 2 == 0) return false;
        // Comprobar divisores impares desde 3 hasta la raíz cuadrada del número
        for (int i = 3; i * i <= numero; i += 2) {
            if (numero % i == 0) return false;
        }
        return true;
    }

    // Convierte un texto en entero. Devuelve null si no es un número válido
    // (Java no trae un método que convierta sin lanzar excepción: lo hacemos con try-catch).
    static Integer aEntero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static int leerEnteroPositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            Integer valor = aEntero(sc.nextLine());
            if (valor != null && valor >= 0) {
                return valor;
            }
            System.out.println("❌  Error: Debes introducir un número entero positivo.");
        }
    }

    static void imprimirPrimosHasta(int limite) {
        System.out.println("Números primos hasta " + limite + ":");
        for (int i = 2; i <= limite; i++) {
            if (esPrimo(i)) {
                System.out.print(i + " ");
            }
        }
        System.out.println();
    }

    static boolean primosGemelos(int num1, int num2) {
        return esPrimo(num1) && esPrimo(num2) && Math.abs(num1 - num2) == 2;
    }

    static void imprimirPrimosGemelosHasta(int limite) {
        System.out.println("Números primos gemelos hasta " + limite + ":");
        for (int i = 2; i <= limite; i++) {
            if (esPrimo(i) && esPrimo(i + 2)) {
                System.out.println("(" + i + ", " + (i + 2) + ")");
            }
        }
    }
}
