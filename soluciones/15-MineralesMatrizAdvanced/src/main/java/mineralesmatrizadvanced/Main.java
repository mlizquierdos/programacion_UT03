package mineralesmatrizadvanced;

import static mineralesmatrizadvanced.ui.Consola.markup;
import static mineralesmatrizadvanced.ui.Consola.markupLine;

import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mineralesmatrizadvanced.models.Direccion;
import mineralesmatrizadvanced.models.EstadoRobot;
import mineralesmatrizadvanced.models.Posicion;
import mineralesmatrizadvanced.ui.Consola;

// ============================================================================
// Detector de minerales 2D (versión avanzada)
//
// Igual que 14-MineralesMatriz, pero usando dos librerías instaladas con Maven:
//   - Jansi (a través de nuestra clase ui.Consola) para los colores y estilos.
//   - SLF4J + Logback para el registro (log): en un fichero diario se guarda
//     todo desde DEBUG y en la consola solo los avisos (WARN) y errores.
//     Ver src/main/resources/logback.xml
// ============================================================================
public class Main {

    // ----------------------------------------------------
    // CONSTANTES GLOBALES
    // ----------------------------------------------------
    static final int SIZE = 10;
    static final int MAX_VALUE = 20;
    static final int PROB_MINERAL = 50;
    static final int MAX_TIME = 30;
    static final int PROB_TAKE_MINERAL = 50;
    static final int PAUSE_TIME = 1000;
    static final int NUM_MINERALS_TAKEN = 2;
    static final int PROB_DECISION = 30;

    private static final Random random = new Random();

    // ----------------------------------------------------
    // CONFIGURACIÓN DE LOG (en logback.xml)
    // ----------------------------------------------------
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Consola.iniciar();

        // ----------------------------------------------------
        // BLOQUE PRINCIPAL (MAIN)
        // ----------------------------------------------------
        Consola.limpiarPantalla();
        markupLine("[bold yellow]🤖 Detector de Minerales 2D 🤖[/]");

        // Creamos la matriz de minerales
        var mapMinerales = crearMapa(SIZE, MAX_VALUE, PROB_MINERAL);
        markupLine("[bold yellow]--- Mapa Inicial de Minerales (Valores) ---[/]");
        printMapMinerales(mapMinerales);

        // Estado inicial del robot: sin mineral, posición y dirección aleatorias
        var estado = new EstadoRobot(0, getInitialPosition(), getRandomDirection());

        // Bucle de exploración con barra de progreso
        for (var t = 1; t <= MAX_TIME && hayMineral(mapMinerales); t++) {
            estado = accionJuego(t, estado, mapMinerales);
            dibujarBarraProgreso("Explorando minerales...", t, MAX_TIME);

            pausa(PAUSE_TIME);
        }

        // ----------------------------------------------------
        // RESULTADO FINAL
        // ----------------------------------------------------
        Consola.limpiarPantalla();
        markupLine("[bold yellow]--------------------------------------[/]");
        markupLine("[bold yellow]FIN DE LA EXPLORACION 🤖[/]");
        markupLine("[bold yellow]--------------------------------------[/]");
        markupLine("[bold cyan]Tiempo Final:[/] [green]" + MAX_TIME + "[/]");
        markupLine("[bold cyan]Cantidad de Mineral Total:[/] [green]" + estado.cantidadMineral() + " 💎[/]");
        markupLine("[bold cyan]" + getPosicionActual(estado.posicion()) + " 🤖[/]");
        markupLine("[bold yellow]--- Mapa Final de Minerales (Valores) ---[/]");
        printMapMinerales(mapMinerales);

        markupLine("[bold yellow]👋 Pulsa Intro para salir...[/]");
        Consola.esperarIntro();
        Consola.terminar();
    }

    // ----------------------------------------------------
    // MÉTODOS DEL JUEGO
    // ----------------------------------------------------

    // Realiza un paso del juego y devuelve el nuevo estado del robot
    static EstadoRobot accionJuego(int t, EstadoRobot estado, int[][] mapMinerales) {
        var cantidadMineral = estado.cantidadMineral();
        var posicionActual = estado.posicion();
        var direccionBusqueda = estado.direccion();

        Consola.limpiarPantalla();
        markupLine("[bold yellow]--- Paso " + t + " / " + MAX_TIME + " ---[/]");
        markupLine("[bold cyan]Mineral Recolectado:[/] [green]" + cantidadMineral + " 💎[/]");
        markupLine("[bold cyan]" + getPosicionActual(posicionActual) + " 🤖[/]");
        markupLine("[bold cyan]" + getDireccionBusqueda(direccionBusqueda) + "[/]");

        // Imprime el mapa con el robot y los minerales
        printTablero(mapMinerales, posicionActual);

        // Buscar mineral en la posición actual
        cantidadMineral += buscarMineral(mapMinerales, posicionActual);

        // Decisión de cambio de dirección
        if (t % 2 == 0)
            direccionBusqueda = getAndThinkNewDirection(direccionBusqueda);

        // Evitar salir del mapa
        while (isEndMap(posicionActual, direccionBusqueda)) {
            markupLine("[red]⚠️ Límite alcanzado. Generando nueva dirección...[/]");
            log.warn("Límite alcanzado en la posición f:{} c:{}, recalculando dirección",
                    posicionActual.fila() + 1, posicionActual.columna() + 1);
            direccionBusqueda = getRandomDirection();
        }

        // Movimiento
        posicionActual = getNewPosicion(posicionActual, direccionBusqueda);

        return new EstadoRobot(cantidadMineral, posicionActual, direccionBusqueda);
    }

    static Posicion getInitialPosition() {
        var pos = new Posicion(random.nextInt(0, SIZE), random.nextInt(0, SIZE));
        log.debug("Posición inicial generada: f:{} c:{}", pos.fila() + 1, pos.columna() + 1);
        return pos;
    }

    static Direccion getRandomDirection() {
        Direccion nueva;
        do {
            nueva = new Direccion(random.nextInt(-1, 2), random.nextInt(-1, 2));
        } while (nueva.fila() == 0 && nueva.columna() == 0);

        log.debug("Dirección aleatoria generada: fila {}, columna {}", nueva.fila(), nueva.columna());
        return nueva;
    }

    static Posicion getNewPosicion(Posicion actual, Direccion direccion) {
        var nueva = new Posicion(actual.fila() + direccion.fila(), actual.columna() + direccion.columna());
        log.debug("Nueva posición calculada: f:{} c:{}", nueva.fila() + 1, nueva.columna() + 1);
        return nueva;
    }

    static Direccion getAndThinkNewDirection(Direccion direccion) {
        if (random.nextInt(0, 100) < PROB_DECISION) {
            markupLine("[bold magenta]💭 He decidido cambiar de Dirección...[/]");
            var nueva = getRandomDirection();
            // Los records se comparan por valor con equals()
            if (nueva.equals(direccion)) {
                markupLine("[yellow]...No cambio de dirección[/]");
                log.info("Decidí cambiar de dirección, pero se mantiene la misma");
                return direccion;
            }

            markupLine("[bold green]↗️ Cambio de dirección[/]");
            log.info("Dirección cambiada: fila {}, columna {}", nueva.fila(), nueva.columna());
            return nueva;
        }

        return direccion;
    }

    static int buscarMineral(int[][] mapa, Posicion pos) {
        if (mapa[pos.fila()][pos.columna()] > 0) {
            markupLine("[bold yellow]⛏️ Mineral encontrado en f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1) + "[/]");
            if (random.nextInt(0, 100) < PROB_TAKE_MINERAL) {
                var tomar = NUM_MINERALS_TAKEN;
                if (mapa[pos.fila()][pos.columna()] < NUM_MINERALS_TAKEN) tomar = mapa[pos.fila()][pos.columna()];
                markupLine("[bold green]✅ Mineral tomado (-" + tomar + ")[/]");
                log.info("Mineral tomado: {} en f:{} c:{}", tomar, pos.fila() + 1, pos.columna() + 1);
                mapa[pos.fila()][pos.columna()] -= tomar;
                return tomar;
            }

            markupLine("[red]❌ Mineral no tomado (falló probabilidad)[/]");
            return 0;
        }

        markupLine("[grey]⚠️ No hay mineral en f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1) + "[/]");
        return 0;
    }

    static int[][] crearMapa(int size, int maxValue, int probMineral) {
        var mapa = new int[size][size];
        for (var i = 0; i < size; i++)
            for (var j = 0; j < size; j++)
                mapa[i][j] = random.nextInt(0, 100) < probMineral ? random.nextInt(0, maxValue) : 0;
        log.debug("Mapa creado con tamaño {}x{}", size, size);
        return mapa;
    }

    static boolean isEndMap(Posicion pos, Direccion dir) {
        var nueva = new Posicion(pos.fila() + dir.fila(), pos.columna() + dir.columna());
        return nueva.fila() < 0 || nueva.fila() >= SIZE || nueva.columna() < 0 || nueva.columna() >= SIZE;
    }

    static boolean hayMineral(int[][] mapa) {
        for (var i = 0; i < SIZE; i++)
            for (var j = 0; j < SIZE; j++)
                if (mapa[i][j] > 0)
                    return true;
        return false;
    }

    static String getPosicionActual(Posicion pos) {
        return "Posición Actual: f:" + (pos.fila() + 1) + ", c:" + (pos.columna() + 1);
    }

    static String getDireccionBusqueda(Direccion dir) {
        // Java no tiene switch sobre tuplas: combinamos fila y columna en un texto
        return switch (dir.fila() + "," + dir.columna()) {
            case "-1,-1" -> "Dirección de búsqueda: ↖️ NW";
            case "-1,0" -> "Dirección de búsqueda: ⬆️ N";
            case "-1,1" -> "Dirección de búsqueda: ↗️ NE";
            case "0,-1" -> "Dirección de búsqueda: ⬅️ W";
            case "0,1" -> "Dirección de búsqueda: ➡️ E";
            case "1,-1" -> "Dirección de búsqueda: ↙️ SW";
            case "1,0" -> "Dirección de búsqueda: ⬇️ S";
            case "1,1" -> "Dirección de búsqueda: ↘️ SE";
            default -> "Dirección de búsqueda: -";
        };
    }

    // Barra de progreso: descripción, barra coloreada y porcentaje
    static void dibujarBarraProgreso(String descripcion, int actual, int maximo) {
        var largo = 40;
        var porcentaje = (int) (actual * 100.0 / maximo);
        var llenado = largo * actual / maximo;
        var barra = "━".repeat(llenado) + "─".repeat(largo - llenado);

        System.out.println();
        markup(descripcion + " [green]" + barra + "[/] ");
        System.out.println(porcentaje + "%  (" + actual + "/" + maximo + " s)");
    }

    // ----------------------------------------------------
    // TABLAS ORIGINALES
    // ----------------------------------------------------
    static void printTablero(int[][] mapa, Posicion pos) {
        System.out.println();
        System.out.println("--- Tablero (" + SIZE + "x" + SIZE + ") ---");
        for (var i = 0; i < SIZE; i++) {
            for (var j = 0; j < SIZE; j++)
                if (i == pos.fila() && j == pos.columna()) System.out.print("🤖");
                else if (mapa[i][j] > 0) System.out.print("⛏️");
                else System.out.print(" . ");
            System.out.println();
        }
    }

    static void printMapMinerales(int[][] mapa) {
        for (var i = 0; i < SIZE; i++) {
            for (var j = 0; j < SIZE; j++) {
                if (mapa[i][j] > 0)
                    System.out.print(String.format("[%2d]", mapa[i][j]));
                else
                    System.out.print("[  ]");
                System.out.print(" ");
            }

            System.out.println();
        }
    }

    // Detiene el programa los milisegundos indicados
    static void pausa(int milisegundos) {
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
