package cifradocesar;

import java.util.Random;
import java.util.Scanner;

// Constantes globales
// Alfabeto completo usado para el cifrado (incluye espacio, mayúsculas, minúsculas, números y símbolos)
public class Main {

    static final String ALFABETO_CESAR = " abcdefghijklmnñopqrstuvwxyzABCDEFGHIJKLMNÑOPQRSTUVWXYZ1234567890.,;:¿?¡!()[]{}@#$%€&/\\\"'çÇáéíóúÁÉÍÓÚàèìòùÀÈÌÒÙâêîôûÂÊÎÔÛäëïöüÄËÏÖÜãõÃÕ";

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Cifrado Cesar");

        // Variables de entrada
        var mensaje = "¿Hola? Estamos en 1 DAW estamos en clase de Programación. ¡Disfrutando de los algoritmos! :)";
        var desplazamiento =
            new Random().nextInt(1, ALFABETO_CESAR.length()); // Desplazamiento aleatorio entre 1 y la longitud del alfabeto

        System.out.println("Mensaje Original: " + mensaje);

        // Cifrado
        var textoCifrado = cifrarCesar(mensaje, desplazamiento);
        System.out.println("Mensaje Cifrado: " + textoCifrado);

        // Descifrado (Desplazamiento negativo revierte la operación)
        var textoDescifrado = cifrarCesar(textoCifrado, -desplazamiento);
        System.out.println("Mensaje Descifrado: " + textoDescifrado);

        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    // Cifra un men usando el cifrado César con el desp dado

    static String cifrarCesar(String men, int desp) {
        // Usamos StringBuilder para la construcción eficiente de la cadena de salida
        var sb = new StringBuilder();
        var alphabetLength = ALFABETO_CESAR.length();

        // Calcula el desp efectivo módulo de la longitud del alfabeto.
        // Esto asegura que un desp grande (ej. 1000) se reduce al rango [0, length-1].
        // En Java, el operador % es el operador "resto" (remainder), que puede dar negativo.
        var desplazamientoEfectivo = desp % alphabetLength;

        // Iteramos sobre cada carácter del men
        for (var caracter : men.toCharArray()) {
            // Buscamos la posición del carácter en el alfabeto
            // Necesitamos convertir el char a String para el método IndexOf de String
            var posicion = ALFABETO_CESAR.indexOf(caracter);

            if (posicion == -1) {
                // Si el carácter no está en el alfabeto, se añade directamente, pues no hay cifrado posible
                sb.append(caracter);
            }
            else {
                // Calcula la nueva posición
                var nuevaPosicion = posicion + desplazamientoEfectivo;

                // Que hace el código a continuación:
                // - Si la nueva posición es negativa, se ajusta sumando la longitud del alfabeto
                // - Si la nueva posición es positiva, se aplica el módulo para envolver alrededor del alfabeto
                if (nuevaPosicion < 0)
                    // Caso de desp negativo: Si la posición es negativa, 
                    // se enrolla añadiendo la longitud del alfabeto.
                    sb.append(ALFABETO_CESAR.charAt(ALFABETO_CESAR.length() + nuevaPosicion));
                else
                    // Caso de desp positivo: Se aplica el módulo 
                    // para volver al inicio si se pasa del final.
                    sb.append(ALFABETO_CESAR.charAt(nuevaPosicion % ALFABETO_CESAR.length()));
            }
        }

        return sb.toString();
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
