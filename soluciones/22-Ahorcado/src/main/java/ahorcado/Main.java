package ahorcado;

import java.util.Random;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        limpiarPantalla();

        // 🎯 Juego del Ahorcado
        // Todo el código se ejecuta secuencialmente desde aquí.

        System.out.println("🎯 Juego del Ahorcado");

        // --- 1. Inicialización ---
        var palabra = palabraAleatoriaDiccionario();

        // Convertir la palabra a un array de strings (cada uno es una letra)
        var arrayLetras = crearArrayLetras(palabra);
        // Array booleano para rastrear las letras adivinadas, inicializado a false por defecto
        var arrayBooleanLetras = crearArrayBoolean(palabra);

        // Lógica de intentos: Longitud de la palabra + 3 vidas extra
        var intentos = palabra.length() + 3;
        var maxIntentos = intentos;
        var adivinado = false;

        // --- 2. Bucle Principal del Juego ---
        do {
            System.out.println("\nIntentos restantes: " + intentos);
            System.out.println("Palabra secreta:");
            imprimirPalabraSecreta(arrayLetras, arrayBooleanLetras);

            var letra = pedirLetra(); // String de un único carácter en minúscula, p.ej. "a"
            System.out.println("Letra introducida: " + letra);

            // El pseudocódigo original resta un intento *incondicionalmente* por cada turno.    intentos = intentos - 1;
            // Pero la clase ha pedido cambiarlo, porque son muy malos jugando :)
            var almenosUna = comprobarAlmenosUnaLetra(letra, arrayLetras);

            if (!almenosUna)
                intentos--;

            // Comprobar la letra, actualizar el array de booleanos y verificar si la palabra se ha adivinado.
            adivinado = comprobarLetra(letra, arrayLetras, arrayBooleanLetras);

        } while (intentos > 0 && !adivinado);

        // --- 3. Resultado Final ---
        System.out.println("--- Fin del Juego ---");

        if (adivinado) {
            System.out.println("✅ ¡Has adivinado la palabra!");
            // Intentos restantes se restan al final del bucle, así que (maxIntentos - intentos) es el número de turnos jugados.
            System.out.println("Lo has conseguido en " + (maxIntentos - intentos) + " intentos.");
        }
        else {
            System.out.println("❌ Has perdido.");
        }

        System.out.println("La palabra era: " + palabra);

        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    // --- Métodos Auxiliares ---

    // Imprime la palabra secreta mostrando letras adivinadas y guiones bajos para las no adivinadas

    static void imprimirPalabraSecreta(char[] letras, boolean[] booleanLetras) {
        for (var i = 0; i < letras.length; i++)
            if (booleanLetras[i])
                System.out.print(letras[i] + " ");
            else
                System.out.print("_ ");

        System.out.println();
    }

    // Comprueba si la letra está en la palabra, actualiza el array booleano y verifica si la palabra está adivinada
    static boolean comprobarLetra(char letra, char[] letras, boolean[] booleanLetras) {
        // Recorremos en busca de la letra y marcamos las apariciones
        for (var i = 0; i < letras.length; i++)
            if (letras[i] == letra)
                booleanLetras[i] = true;

        // Si todas las posiciones son true, la palabra está completa
        for (var i = 0; i < booleanLetras.length; i++)
            if (!booleanLetras[i])
                return false;

        return true;
    }

    // Pide una letra al usuario con validación
    static char pedirLetra() {
        var isValidLetter = false;
        // Patrón Regex para una única letra (a-z o A-Z)
        var patron = "^[a-zA-Z]$";
        var regex = Pattern.compile(patron);
        var letra = '\0';

        do {
            System.out.print("Introduce una letra (a-z): ");
            // sc.nextLine() devuelve un String o null.
            var entrada = sc.nextLine().trim().toLowerCase();

            // Validar: no nula/vacía y que coincida con el patrón de letra única.
            if (regex.matcher(entrada).find()) {
                letra = entrada.charAt(0);
                isValidLetter = true;
            }
            else {
                System.out.println("⚠️ No has introducido una letra válida. Intenta de nuevo.");
            }
        } while (!isValidLetter);

        return letra;
    }

    // Crea un Array de Char del tamaño de la palabra
    static char[] crearArrayLetras(String palabraSecreta) {
        var letras = new char[palabraSecreta.length()];
        for (var i = 0; i < palabraSecreta.length(); i++)
            letras[i] = palabraSecreta.charAt(i);
        // return palabra.toCharArray();
        return letras;
    }

    // Crea un array de booleanos del mismo tamaño que la palabra, inicializado a false
    static boolean[] crearArrayBoolean(String palabraSecreta) {
        // La inicialización a false es automática en Java para arrays de tipo boolean.
        var arrayBoolean = new boolean[palabraSecreta.length()];
        return arrayBoolean;
    }

    // Devuelve una palabra aleatoria de un diccionario predefinido
    static String palabraAleatoriaDiccionario() {
        String[] listaPalabras =
        {
            "portatil", "arbol", "hormiga", "regleta", "supercomplicado", "programa", "teclado", "computadora",
            "pepinero", "aldeano", "delegado", "otorrinolaringologo", "cacahuete", "anacardo", "murcielago",
            "albondiga", "croqueta", "garbanzo", "suspenso", "octogato", "rider"
        };

        var random = new Random();
        // nextInt(min, max) donde max es exclusivo, coincidiendo con la longitud del array
        var indiceAleatorio = random.nextInt(0, listaPalabras.length);

        return listaPalabras[indiceAleatorio];
    }

    static boolean comprobarAlmenosUnaLetra(char letra, char[] palabraSecreta) {
        for (var l : palabraSecreta) {
            if (l == letra)
                return true;
        }

        return false;
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }

    // Limpia la consola con códigos ANSI (en la consola de Eclipse puede no tener efecto)
    static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
