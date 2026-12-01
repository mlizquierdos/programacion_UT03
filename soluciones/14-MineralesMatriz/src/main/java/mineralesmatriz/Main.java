package mineralesmatriz;

import java.util.Random;
import java.util.Scanner;

import mineralesmatriz.models.Direccion;
import mineralesmatriz.models.Posicion;

// ----------------------------------------------------
// CONSTANTES GLOBALES
// ----------------------------------------------------
public class Main {

    static final int SIZE = 10; // Tamaño del mapa (SIZE x SIZE)
    static final int MAX_VALUE = 20; // Máximo mineral por casilla
    static final int PROB_MINERAL = 50; // Probabilidad (%) de que haya mineral al inicio
    static final int MAX_TIME = 30; // Máximo de pasos de la simulación
    static final int PROB_TAKE_MINERAL = 50; // Probabilidad (%) de tomar mineral
    static final int PAUSE_TIME = 1000; // Pausa entre pasos (ms)
    static final int NUM_MINERALS_TAKEN = 2; // Cantidad de mineral extraída por intento
    static final int PROB_DECISION = 30; // Probabilidad (%) de cambiar de dirección

    private static final Scanner sc = new Scanner(System.in);
    private static final Random random = new Random(); // Instancia global de Random

    public static void main(String[] args) {
        // ----------------------------------------------------
        // BLOQUE PRINCIPAL (MAIN)
        // ----------------------------------------------------
        limpiarPantalla();

        System.out.println("🤖 Detector de Minerales 2D 🤖");

        // Creamos la matriz de minerales
        var mapMinerales = crearMapa(SIZE, MAX_VALUE, PROB_MINERAL);
        System.out.println("--- Mapa Inicial de Minerales (Valores) ---");
        printMapMinerales(mapMinerales);

        var time = 1;
        var cantidadMineral = 0;

        // Inicializamos posición y dirección
        var direccionBusqueda = getRandomDirection();
        var posicionActual = getInitialPosition();

        do {
            limpiarPantalla(); // Limpia la consola para mostrar solo el paso actual
            System.out.println("--- Paso " + time + " / " + MAX_TIME + " ---");
            System.out.println("Mineral Recolectado: " + cantidadMineral + " 💎");
            System.out.println(getPosicionActual(posicionActual) + " 🤖");
            System.out.println(getDireccionBusqueda(direccionBusqueda));

            // Imprime el mapa con la barra de mineral por casilla
            printTablero(mapMinerales, posicionActual);

            cantidadMineral += buscarMineral(mapMinerales, posicionActual);

            // Decisión de cambio de dirección
            if (time % 2 == 0)
                direccionBusqueda = getAndThinkNewDirection(direccionBusqueda);

            // Evitar salir del mapa
            while (isEndMap(posicionActual, direccionBusqueda)) {
                System.out.println("⚠️ Límite alcanzado. Generando nueva dirección...");
                direccionBusqueda = getRandomDirection();
            }

            // Movimiento
            posicionActual = getNewPosicion(posicionActual, direccionBusqueda);

            // Dibujamos la barra de progreso **después del mapa**
            System.out.println(); // Línea vacía antes de la barra
            dibujarBarraProgreso(time, MAX_TIME);

            pausa(PAUSE_TIME);
            time++;
        } while (hayMineral(mapMinerales) && time <= MAX_TIME);

        // Resultado final
        informeFinal(time, cantidadMineral, posicionActual, mapMinerales);

        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }


    // ----------------------------------------------------
    // FUNCIONES AUXILIARES
    // ----------------------------------------------------

    static Posicion getInitialPosition() {
        return new Posicion(random.nextInt(0, SIZE), random.nextInt(0, SIZE));
    }

    static Direccion getRandomDirection() {
        Direccion nuevaDireccion;
        do {
            // Los records son inmutables: se crea uno nuevo en cada intento
            nuevaDireccion = new Direccion(random.nextInt(-1, 2), random.nextInt(-1, 2)); // -1,0,1
        } while (nuevaDireccion.fila() == 0 && nuevaDireccion.columna() == 0);

        return nuevaDireccion;
    }

    static Posicion getNewPosicion(Posicion actual, Direccion direccion) {
        return new Posicion(actual.fila() + direccion.fila(), actual.columna() + direccion.columna());
    }

    static Direccion getAndThinkNewDirection(Direccion direccion) {
        // Pienso
        if (random.nextInt(0, 100) < PROB_DECISION) {
            System.out.println("💭 He decidido cambiar de Dirección...");
            // consulto una nueva direccion
            var nueva = getRandomDirection();
            // Si es la misma de antes...
            if (nueva.fila() == direccion.fila() && nueva.columna() == direccion.columna()) {
                System.out.println("...No cambio de dirección");
                return direccion;
            }

            System.out.println("↗️ Cambio de dirección");
            return nueva;
        }

        return direccion;
    }

    static String getDireccionBusqueda(Direccion dir) {
        var simbolo = "Dirección de búsqueda: ";
        if (dir.fila() == -1 && dir.columna() == -1) simbolo += "↖️ NW";
        else if (dir.fila() == -1 && dir.columna() == 0) simbolo += "⬆️ N";
        else if (dir.fila() == -1 && dir.columna() == 1) simbolo += "↗️ NE";
        else if (dir.fila() == 0 && dir.columna() == -1) simbolo += "⬅️ W";
        else if (dir.fila() == 0 && dir.columna() == 1) simbolo += "➡️ E";
        else if (dir.fila() == 1 && dir.columna() == -1) simbolo += "↙️ SW";
        else if (dir.fila() == 1 && dir.columna() == 0) simbolo += "⬇️ S";
        else if (dir.fila() == 1 && dir.columna() == 1) simbolo += "↘️ SE";
        return simbolo;
    }

    // ----------------------------------------------------
    // FUNCIONES DE MAPA Y JUEGO
    // ----------------------------------------------------
    static void printTablero(int[][] mapa, Posicion pos) {
        System.out.println("--- Tablero (" + SIZE + "x" + SIZE + ") ---");
        for (var i = 0; i < SIZE; i++) {
            for (var j = 0; j < SIZE; j++)
                if (i == pos.fila() && j == pos.columna())
                    System.out.print("🤖"); // Robot
                else if (mapa[i][j] > 0)
                    System.out.print("⛏️"); // Pico, hay mineral
                else
                    System.out.print(" . "); // Vacío

            System.out.println();
        }
    }

    static boolean isEndMap(Posicion pos, Direccion dir) {
        var nueva = new Posicion(pos.fila() + dir.fila(), pos.columna() + dir.columna());
        return nueva.fila() < 0 || nueva.fila() >= SIZE
                              || nueva.columna() < 0 || nueva.columna() >= SIZE;
    }

    static int buscarMineral(int[][] mapa, Posicion pos) {
        // si hay mineral en la celda
        if (mapa[pos.fila()][pos.columna()] > 0) {
            System.out.println("⛏️ Mineral encontrado en f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1));
            // Decido si lo cojo o no, si lo cojo...
            if (random.nextInt(0, 100) < PROB_TAKE_MINERAL) {
                // Fijamos el número a tomar, que siempre es el mínimo
                var tomar = NUM_MINERALS_TAKEN;
                // si hay menos, tomamos lo que haya
                if (mapa[pos.fila()][pos.columna()] < NUM_MINERALS_TAKEN)
                    tomar = mapa[pos.fila()][pos.columna()];

                // Imprimimos los que nos hemos llevado y actualizamos la celda.
                System.out.println("✅ Mineral tomado (-" + tomar + ")");
                mapa[pos.fila()][pos.columna()] -= tomar;
                return tomar;
            }

            // No he cogido
            System.out.println("❌ Mineral no tomado (falló probabilidad)");
            return 0;
        }

        // No hay mineral
        System.out.println("⚠️ No hay mineral en f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1));
        return 0;
    }

    static int[][] crearMapa(int size, int maxValue, int probMineral) {
        var mapa = new int[size][size];
        for (var i = 0; i < size; i++)
            for (var j = 0; j < size; j++)
                mapa[i][j] = random.nextInt(0, 100) < probMineral ? random.nextInt(0, maxValue) : 0;
        return mapa;
    }

    static void printMapMinerales(int[][] mapa) {
        // Determinamos ancho fijo: por ejemplo 4 caracteres por celda "[xx]"

        for (var i = 0; i < SIZE; i++) {
            for (var j = 0; j < SIZE; j++) {
                if (mapa[i][j] > 0)
                    // Alineamos a la derecha el número dentro de los corchetes
                    System.out.print(String.format("[%2s]", mapa[i][j])); // 2 espacios para el número
                else
                    System.out.print("[  ]"); // mismo ancho aunque esté vacío
                System.out.print(" "); // espacio entre columnas
            }

            System.out.println();
        }
    }

    static boolean hayMineral(int[][] mapa) {
        for (var i = 0; i < SIZE; i++)
            for (var j = 0; j < SIZE; j++)
                if (mapa[i][j] > 0)
                    return true;
        return false;
    }

    static void dibujarBarraProgreso(int actual, int maximo) {
        var largo = 30; // ancho de la barra
        var porcentaje = actual / (double)maximo;
        var llenado = (int)(largo * porcentaje);

        // Construimos la barra
        var barra = "■".repeat(llenado) + "─".repeat(largo - llenado);

        // Color simulado con ANSI (opcional)
        String color;
        if (porcentaje < 0.5) color = "\u001b[32m"; // verde
        else if (porcentaje < 0.8) color = "\u001b[33m"; // amarillo
        else color = "\u001b[31m"; // rojo

        var reset = "\u001b[0m";

        // Imprimimos en la misma línea, es el /r
        System.out.print("\r" + color + "[" + barra + "]" + reset + " " + ((int)(porcentaje * 100)) + "%");
    }

    static String getPosicionActual(Posicion pos) {
        return "Posición Actual: f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1);
    }

    static void informeFinal(int time1, int mineralesRecolectados, Posicion posicionFinal, int[][] mapaFinal) {
        limpiarPantalla();
        System.out.println("--------------------------------------");
        System.out.println("FIN DE LA EXPLORACION 🤖");
        System.out.println("--------------------------------------");
        System.out.println("Tiempo Final: " + (time1 - 1));
        System.out.println("Cantidad de Mineral Total: " + mineralesRecolectados + " 💎");
        System.out.println(getPosicionActual(posicionFinal) + " 🤖");
        System.out.println("--- Mapa Final de Minerales (Valores) ---");
        printMapMinerales(mapaFinal);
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
