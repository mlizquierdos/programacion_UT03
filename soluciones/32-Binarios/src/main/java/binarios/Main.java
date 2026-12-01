package binarios;

import java.util.Scanner;

// Necesario si queremos usar Regex para isBinary
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Hola Java DAW - Binarios");
        System.out.println("Trabajando con Binarios");

        // Usamos la clase estática para los métodos auxiliares
        // Leemos un número binario y lo transformamos en array de enteros de 1 y 0
        var binary = readBinary();
        printBinary(binary);

        // Pasamos a decimal
        var dec = binaryToDecimal(binary);
        System.out.println("Decimal: " + dec);

        var num1 = new int[] { 1, 1 };
        var num2 = new int[] { 1, 1 };

        // Vamos a sumar
        System.out.print("primero: ");
        printBinary(num1);
        System.out.print("segundo: ");
        printBinary(num2);

        // Suma
        System.out.print("Suma: ");
        var sum = add(num1, num2);
        printBinary(sum);

        // Resta
        var sub = subtract(num2, num1);
        System.out.print("Resta: ");
        printBinary(sub);

        // --- Librería de Datos para trabajar con Binarios ---

        /*
         * Lee un número binario desde la consola
         */
    }

    static int[] readBinary() {
        String line;
        // Leemos un número y solo debe tener 0s y 1s
        do {
            System.out.println("Introduzca el número binario: ");
            line = sc.nextLine(); // Lee de la consola
        } while ((line == null || line.isEmpty()) || !isBinary(line));

        // Ahora los transformamos a array de enteros
        return toIntVector(line);
    }

    /*
     * Transforma una cadena de 1 y 0 en un array de enteros de 1 y 0
     */
    static int[] toIntVector(String line) {
        var res = new int[line.length()];
        for (var i = 0; i < line.length(); i++)
            // Restar '0' convierte el carácter '0'..'9' en su valor numérico (0..9)
            res[i] = line.charAt(i) - '0';
        return res;
    }

    /*
     * Comprueba si una cadena es un número binario, es decir solo tiene 1s y 0s
     */
    static boolean isBinary(String line) {
        // El enfoque más sencillo en Java es usar una expresión regular.
        // matches() exige que el texto COMPLETO cumpla el patrón.
        return line.matches("^[01]+$");
    }

    /*
     * Imprime un array binario
     */
    static void printBinary(int[] numero) {
        for (var i : numero) System.out.print(i);
        System.out.println();
    }

    /*
     * Transforma un array de binarios en un entero
     */
    static int binaryToDecimal(int[] num) {
        var res = 0;
        // Iterar al revés es más fácil con un for tradicional o una copia/reverso
        for (var i = 0; i < num.length; i++) {
            // (num.length - 1 - i) es la posición del bit, siendo 0 el bit menos significativo
            // Math.pow(2, exponente) es el equivalente a 2.0.pow(exponente)
            var bitPosition = num.length - 1 - i;
            res += num[i] * (int)Math.pow(2, bitPosition);
        }

        return res;
    }

    /*
     * Redimensiona un array, añadiendo ceros al inicio (padding)
     */
    static int[] resize(int[] num, int max) {
        var res = new int[max];
        // Colocamos los dígitos existentes de atrás hacia adelante
        var offset = max - num.length;
        for (var i = 0; i < num.length; i++) res[offset + i] = num[i];
        // Los 0s iniciales se quedan por defecto
        return res;
    }

    /*
     * Suma dos arrays binarios
     */
    static int[] add(int[] primero, int[] segundo) {
        // Se crean copias para poder redimensionar sin afectar los arrays originales pasados
        var n1 = primero.clone();
        var n2 = segundo.clone();

        var max = Math.max(n1.length, n2.length);

        // Ajustar tamaños, si es necesario, usando las copias
        if (n1.length < n2.length)
            n1 = resize(n1, max);
        else 
            n2 = resize(n2, max);

        // El resultado es uno más para el acarreo
        var res = new int[max + 1];
        var carry = 0;

        // Iteramos de atrás hacia adelante (de derecha a izquierda)
        for (var i = max - 1; i >= 0; i--) {
            var suma = n1[i] + n2[i] + carry;
            carry = suma > 1 ? 1 : 0;
            res[i + 1] = suma % 2; // El resultado se almacena una posición más adelante
        }

        // Si hay acarreo final, se guarda en la posición 0
        if (carry == 1)
            res[0] = 1;
        return res;
    }

    /*
     * Resta dos arrays binarios (primero - segundo)
     */
    static int[] subtract(int[] primero, int[] segundo) {
        // Se crean copias para poder redimensionar sin afectar los arrays originales pasados
        var n1 = primero.clone();
        var n2 = segundo.clone();

        var max = Math.max(n1.length, n2.length);

        // Ajustar tamaños, si es necesario, usando las copias
        if (n1.length < n2.length) n1 = resize(n1, max);
        else n2 = resize(n2, max);

        // El resultado tiene el tamaño del mayor
        var res = new int[max];
        var borrow = 0; // En la resta binaria es 'borrow' (préstamo) en lugar de 'carry' (acarreo)

        // Iteramos de atrás hacia adelante (de derecha a izquierda)
        for (var i = max - 1; i >= 0; i--) {
            // Resta con préstamo: bit1 - bit2 - préstamo_anterior
            var diff = n1[i] - n2[i] - borrow;

            // Si el resultado es negativo, significa que necesitamos un préstamo
            if (diff < 0) {
                // El préstamo se convierte en 1
                borrow = 1;
                // El resultado es (diff + 2) % 2, que es equivalente a |diff % 2| cuando diff es -1
                res[i] = Math.abs(diff + 2) % 2;
            }
            else {
                // No hay préstamo
                borrow = 0;
                res[i] = diff;
            }
        }

        return res;
    }
}
