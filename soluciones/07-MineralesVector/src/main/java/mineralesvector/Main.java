package mineralesvector;

import java.util.Random;
import java.util.Scanner;

// ----------------------------------------------------
// CONSTANTES GLOBALES
// ----------------------------------------------------
public class Main {

    static final int SIZE = 10; // Tamaño del mapa (vector)
    static final int MAX_VALUE = 20; // Maximo de minerales por celda
    static final int PROB_MINERAL = 50; // Probabilidad de que haya mineral en la celda (s/n)
    static final int MAX_TIME = 30; // tiempo máximo o número de pasos
    static final int PROB_TAKE_MINERAL = 50; // Probabilidad de tomar mineral (s/n)
    static final int PAUSE_TIME = 1000; // Pausa entre paso de simulación (1 seg.)
    static final int NUM_MINERALS_TAKEN = 2; // Número de minerales que cojo de una "una vez"
    static final int PROB_DECISION = 50; // Probabilidad de decisión de si cambio o no de dirección

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        // ----------------------------------------------------
        // BLOQUE PRINCIPAL (MAIN)
        // ----------------------------------------------------
        limpiarPantalla();

        System.out.println("Detector de Minerales");

        // Un solo Random global para todo el programa (se captura en los métodos)

        // Creamos el mapa
        var mapMinerales = crearMapa(SIZE, MAX_VALUE, PROB_MINERAL);
        System.out.println("--- Mapa Inicial de Minerales (Valores) ---");
        printMapMinerales(mapMinerales);

        // Variables que necesitamos en nuestro Program
        var time = 1;
        var cantidadMineral = 0;
        var direccionBusqueda = 1;
        var posicionActual = 0;

        // Bucle de simulación
        do {
            System.out.println();
            System.out.println("--- Paso " + time + " / " + MAX_TIME + " ---");
            System.out.println("Mineral Recolectado: " + cantidadMineral);
            System.out.println("Posicion Actual: " + (posicionActual + 1));
            System.out.println("Direccion de Busqueda: " + ((direccionBusqueda == 1 ? "Derecha ➡️" : "Izquierda ⬅️")));

            printTablero(posicionActual);

            // En la celda que estoy decido si cojo mineral, y actulizo si lo cojo.
            cantidadMineral += buscarMineral(mapMinerales, posicionActual);

            // Cada 2 veces decidio si cambio de dirección
            if (time % 2 == 0)
                // ahora sorteo si decido cambiar o no
                direccionBusqueda = direccionBusqueda(PROB_DECISION, direccionBusqueda);

            // Analizamos si hemos llegado al final dada una dirección
            if (isEndMap(mapMinerales, posicionActual, direccionBusqueda)) {
                System.out.println("He llegado al extremo del mapa, cambio de Direccion obligatoriamente");
                direccionBusqueda *= -1;
            }

            // Actualizamos la siguiente posición: la actual más la dirección
            posicionActual += direccionBusqueda;

            // Suspendemos y aumentamos el numero de pasos
            pausa(PAUSE_TIME);
            time++;

            // La simulación dura mientras se cumpla
            // Que haya minerales (true) Y
            // Estemos dentro del tiempo máximo
        } while (hayMineral(mapMinerales) && time <= MAX_TIME);

        // Informe final
        informeFinal(time, cantidadMineral, posicionActual, mapMinerales);

        System.out.println("Pulsa Intro para salir...");
        esperarIntro();
    }

    // Fin de Programa

    // ----------------------------------------------------
    // FUNCIONES AUXILIARES
    // ----------------------------------------------------

    static void printTablero(int posicion) {
        for (var i = 0; i < SIZE; i++)
            if (i == posicion)
                System.out.print("[🤖]");
            else
                System.out.print("[  ]");
        System.out.println();
    }

    // Analiza si ha llegado al final del mapa teniendo el cuenta la dirección
    static boolean isEndMap(int[] mapa, int posicion, int direccion) {
        return (posicion == 0 && direccion == -1) ||
               (posicion == mapa.length - 1 && direccion == 1);
    }

    // Busca Mineral y elige si tomarlo o no, si puede
    static int buscarMineral(int[] mapa, int posicion) {
        if (mapa[posicion] >= NUM_MINERALS_TAKEN) {
            System.out.println("Mineral encontrado en la posicion " + (posicion + 1));

            if (rnd.nextInt(0, 100) < PROB_TAKE_MINERAL) {
                System.out.println("Mineral tomado (-" + NUM_MINERALS_TAKEN + ")");
                mapa[posicion] -= NUM_MINERALS_TAKEN;
                return NUM_MINERALS_TAKEN;
            }

            System.out.println("Mineral no tomado (Probabilidad fallida)");
            return 0;
        }

        System.out.println("No hay mineral suficiente para tomar en la posicion " + (posicion + 1));
        return 0;
    }

    // Crea el mapa según probabilidad y valores por celda
    static int[] crearMapa(int size, int maxValue, int probMineral) {
        var map = new int[size];

        // Captura el rnd global (un solo Random en todo el programa)
        for (var i = 0; i < map.length; i++)
            if (rnd.nextInt(0, 100) < probMineral)
                map[i] = rnd.nextInt(0, maxValue + 1);
            else
                map[i] = 0;

        return map;
    }

    // Imprime el mapa

    // Comprueba si hay mineral
    static boolean hayMineral(int[] map) {
        for (var m : map)
            if (m > 0)
                return true;
        return false;
    }

    // Obtiene la nueva dirección de busqueda, si la hay
    static int direccionBusqueda(int probDecision, int direccionBusquedaOriginal) {
        // Sorteo y no se cumple, no cambiamos
        if (rnd.nextInt(0, 100) >= probDecision)
            return direccionBusquedaOriginal;

        // su cumple el sorteo
        System.out.println("He decidido cambiar de Direccion, me lo pienso...");
        // si no quisiesemos mas soteos, solo multiplico y devulevo
        // return direccionBusquedaOriginal * -1;

        // Sorteo la nueva dirección, 0 o 1
        var nuevaDireccionRandom = rnd.nextInt(0, 2);
        var nuevaDireccionBusqueda = nuevaDireccionRandom == 0 ? -1 : 1;

        // Mensaje de estado
        if (nuevaDireccionBusqueda != direccionBusquedaOriginal) {
            System.out.println("...Cambio de Direccion");
            return nuevaDireccionBusqueda;
        }

        // si he llegado aquí es que no he cambiado ni con el nuevo sorteo
        System.out.println("...No cambio de Direccion");
        return direccionBusquedaOriginal;
    }

    static void printMapMinerales(int[] map) {
        for (var celda : map)
            System.out.print("[" + celda + "]");

        System.out.println();
    }

    // Imprime el informe
    static void informeFinal(int tiempo, int totalMinerales, int posicionFinal, int[] ints) {
        System.out.println();
        System.out.println("--------------------------------------");
        System.out.println("FIN DE LA EXPLORACION");
        System.out.println("--------------------------------------");
        System.out.println("Tiempo Final: " + (tiempo - 1));
        System.out.println("Cantidad de Mineral Total: " + totalMinerales);
        System.out.println("Posicion Final: " + (posicionFinal + 1));
        System.out.println("--- Mapa Final de Minerales (Valores) ---");
        printMapMinerales(ints);
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }

    // Detiene el programa unos milisegundos (Thread.sleep obliga a tratar InterruptedException)
    static void pausa(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Limpia la consola con códigos ANSI (en la consola de Eclipse puede no tener efecto)
    static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
