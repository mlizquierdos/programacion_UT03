package moscavector;

import java.util.Random;
import java.util.Scanner;

import moscavector.enums.TipoGolpeo;
import java.util.regex.Pattern;

public class Main {

    static final int TAM_DEFAULT = 8;
    static final int NUM_INTENTOS_DEFAULT = 5;
    static final int VACIO = 0;
    static final int MOSCA = 1;

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("🪰 Iniciando el juego de la mosca...");
        System.out.println("Tamaño del vector: " + TAM_DEFAULT);
        System.out.println("Número de intentos: " + NUM_INTENTOS_DEFAULT);

        // Crear el vector (int[] se inicializa automáticamente con 0, que es VACIO)
        var vector = new int[TAM_DEFAULT];
        sortearPosicionMosca(vector);

        // Jugar
        var resultado = jugarCazarMosca(vector, NUM_INTENTOS_DEFAULT);

        // Mostrar resultado final
        if (resultado)
            System.out.println("\n✅ ¡Has ganado! Cazaste la mosca en menos de " + NUM_INTENTOS_DEFAULT + " intentos.");
        else
            System.out.println("\n❌ Has perdido. No cazaste la mosca en " + NUM_INTENTOS_DEFAULT + " intentos.");

        // Mostrar vector final (se incluye para depuración o para mostrar dónde estaba la mosca)
        imprimirVector(vector);

        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    // Juego de cazar la mosca

    static boolean jugarCazarMosca(int[] vector, int numIntentos) {
        var intentos = 0;
        var moscaMuerta = false;

        do {
            intentos = intentos + 1;
            System.out.println("--- Intento " + intentos + " de " + numIntentos + " ---");

            // Pedir posición y convertir a índice base 0
            var posicion = pedirPosicionValida(vector.length);
            var resultadoGolpeo = analizarGolpeo(vector, posicion);

            switch (resultadoGolpeo) {
                case ACERTADO:
                    System.out.println("☠️ ¡TE LA HAS CARGADO! Has acertado en el intento " + intentos);
                    moscaMuerta = true;
                    break;

                case CASI:
                    System.out.println("🫤 ¡CASI! Has estado cerca en el intento " + intentos);
                    System.out.println("🪰 La mosca revolotea y cambia de posición...");
                    sortearPosicionMosca(vector); // La mosca se mueve
                    break;

                case FALLADO:
                    System.out.println("💨 Has fallado en el intento " + intentos);
                    break;

                default:
                    System.out.println("Error en el método analizarGolpeo");
                    break;
            }
        } while (!moscaMuerta && intentos < numIntentos);

        return moscaMuerta;
    }

    // Analiza el golpeo en la posición dada y devuelve el tipo de golpeo.
    static TipoGolpeo analizarGolpeo(int[] vector, int posicion) {
        // 1. Acertado
        if (vector[posicion] == MOSCA)
            return TipoGolpeo.ACERTADO;

        // 2. Casi (adyacente)
        // Posición anterior (si existe)
        if (posicion > 0 && vector[posicion - 1] == MOSCA)
            return TipoGolpeo.CASI;
        // Posición posterior (si existe)
        if (posicion < vector.length - 1 && vector[posicion + 1] == MOSCA)
            return TipoGolpeo.CASI;

        // 3. Fallado
        return TipoGolpeo.FALLADO;
    }

    // Pide al usuario una posición válida dentro del rango del vector.
    static int pedirPosicionValida(int size) {
        var inputValido = false;
        var posicion = -1;

        var regex = Pattern.compile("^[1-" + size + "]$");

        do {
            System.out.print("Introduce una posición para golpear (1.." + size + "): ");
            var userInput = sc.nextLine().trim(); // Remover espacios en blanco

            // Intentamos parsear la entrada y validar que esté dentro del rango [1, size]
            if (regex.matcher(userInput).find()) {
                posicion = Integer.parseInt(userInput); // Es válido el casting
                inputValido = true;
            }
            else {
                System.out.println("❌ Entrada no válida. Debes introducir un número entero entre 1 y " + size + ".");
            }
        } while (!inputValido);

        return posicion - 1; // Convertir a índice 0-based
    }

    // Imprime el estado actual del vector en consola.
    static void imprimirVector(int[] vector) {
        System.out.println("--- Estado del Tablero ---");
        // Imprimir los índices (para referencia del usuario)
        for (var i = 0; i < vector.length; i++)
            System.out.print("(" + (i + 1) + ")");

        System.out.println();

        // Imprimir el contenido
        for (var i = 0; i < vector.length; i++)
            if (vector[i] == MOSCA)
                System.out.print("[🪰]");
            else
                System.out.print("[ ]");

        System.out.println(); // Salto de línea
        System.out.println("--------------------------");
    }

    // Sortea una nueva posición para la mosca dentro del vector.
    static void sortearPosicionMosca(int[] vector) {
        // 1. Inicializar con VACIO (0)
        var random = new Random();
        for (var i = 0; i < vector.length; i++)
            vector[i] = VACIO;

        // 2. Elegir posición aleatoria
        // nextInt(min, max) donde max es exclusivo (0 hasta length-1)
        var posicionMosca = random.nextInt(0, vector.length);
        vector[posicionMosca] = MOSCA;
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
