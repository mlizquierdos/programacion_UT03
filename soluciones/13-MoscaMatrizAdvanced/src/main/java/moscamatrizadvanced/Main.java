package moscamatrizadvanced;

import static moscamatrizadvanced.ui.Consola.markup;
import static moscamatrizadvanced.ui.Consola.markupLine;

import java.util.Random;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import moscamatrizadvanced.enums.Celda;
import moscamatrizadvanced.enums.Golpeo;
import moscamatrizadvanced.models.Configuracion;
import moscamatrizadvanced.models.Posicion;
import moscamatrizadvanced.ui.Consola;

// ============================================================================
// Cazar la mosca (versión avanzada)
//
// Igual que 12-MoscaMatriz, pero usando dos librerías instaladas con Maven:
//   - Jansi (a través de nuestra clase ui.Consola) para los colores y estilos
//     con etiquetas "[bold green]texto[/]".
//   - SLF4J + Logback para el registro (log) de lo que hace el programa, en la
//     consola y en un fichero diario (ver src/main/resources/logback.xml).
//
// Argumentos opcionales: vidas:X tam:Y   (ej. vidas:3 tam:5)
// ============================================================================
public class Main {

    // ----------------------------------------------------
    // CONSTANTES GLOBALES
    // ----------------------------------------------------
    static final int TAM_DEFAULT = 8;
    static final int NUM_INTENTOS_DEFAULT = 5;

    private static final Random random = new Random();

    // ----------------------------------------------------
    // LOGGER (SLF4J + Logback)
    // La configuración (niveles y destinos) está en logback.xml
    // ----------------------------------------------------
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        Consola.iniciar();
        log.info("🎮 Iniciando el juego Cazar la Mosca...");
        Consola.limpiarPantalla();

        // ----------------------------------------------------
        // BLOQUE PRINCIPAL
        // ----------------------------------------------------
        var configuracion = validarArgumentosEntrada(args);

        Consola.regla("[bold yellow]🎮 INICIANDO JUEGO CAZAR LA MOSCA 🪰[/]");
        System.out.println();
        markupLine("[green]Tamaño del tablero:[/] " + configuracion.tamanho() + "x" + configuracion.tamanho());
        markupLine("[green]Intentos disponibles:[/] " + configuracion.vidas() + "\n");

        var matriz = new Celda[configuracion.tamanho()][configuracion.tamanho()];
        var result = jugarCazarMosca(matriz, configuracion.vidas());

        if (result)
            markupLine("[bold green]✅ ¡HAS GANADO! Has cazado la mosca.[/]");
        else
            markupLine("[bold red]❌ ¡HAS PERDIDO! La mosca se burló de ti.[/]");

        Consola.reglaIzquierda("[yellow]Posición Final de la Mosca[/]");
        imprimirMatriz(matriz);

        markupLine("[grey]👋 Pulsa Intro para salir...[/]");
        Consola.esperarIntro();
        Consola.terminar();
    }

    // ----------------------------------------------------
    // MÉTODOS AUXILIARES
    // ----------------------------------------------------

    static Configuracion validarArgumentosEntrada(String[] args) {
        // Las llaves {} del mensaje se sustituyen por los parámetros que siguen
        log.debug("Entrando en validarArgumentosEntrada() con args: {}", String.join(" ", args));

        if (args.length != 2) {
            log.warn("Argumentos inválidos, se pedirá configuración manual.");
            return pedirConfiguracion();
        }

        var vidas = args[0].split(":");
        var tam = args[1].split(":");

        Integer vidasParsed = vidas.length == 2 ? aEntero(vidas[1]) : null;
        Integer tamParsed = tam.length == 2 ? aEntero(tam[1]) : null;

        if (vidasParsed == null || tamParsed == null) {
            log.warn("Argumentos inválidos, se pedirá configuración manual.");
            return pedirConfiguracion();
        }

        if (vidasParsed < 1 || vidasParsed > NUM_INTENTOS_DEFAULT || tamParsed < 1 || tamParsed > TAM_DEFAULT) {
            log.warn("Argumentos fuera de rango, se pedirá configuración manual.");
            return pedirConfiguracion();
        }

        return new Configuracion(vidasParsed, tamParsed);
    }

    static Configuracion pedirConfiguracion() {
        log.debug("Entrando en pedirConfiguracion()");
        // Esta expresión significa vidas:X tam:Y donde X e Y son números enteros, y hay un espacio entre ambos
        var regex = Pattern.compile("^vidas:(\\d+)\\s+tam:(\\d+)$", Pattern.CASE_INSENSITIVE);

        // Repetimos la pregunta hasta que el texto cumpla el formato
        var input = Consola.pedirTexto("[yellow]Introduce configuración (ej: vidas:3 tam:5):[/]");
        while (!regex.matcher(input).find()) {
            markupLine("[red]Formato inválido. Debe ser: vidas:X tam:Y[/]");
            input = Consola.pedirTexto("[yellow]Introduce configuración (ej: vidas:3 tam:5):[/]");
        }

        var match = regex.matcher(input);
        match.find();
        var vidas = Integer.parseInt(match.group(1));
        var tam = Integer.parseInt(match.group(2));

        if (vidas < 1 || vidas > NUM_INTENTOS_DEFAULT) {
            markupLine("[red]vidas debe estar entre 1 y " + NUM_INTENTOS_DEFAULT + "[/]");
            return pedirConfiguracion();
        }

        if (tam < 1 || tam > TAM_DEFAULT) {
            markupLine("[red]tam debe estar entre 1 y " + TAM_DEFAULT + "[/]");
            return pedirConfiguracion();
        }

        return new Configuracion(vidas, tam);
    }

    static boolean jugarCazarMosca(Celda[][] mapa, int numIntentos) {
        log.debug("Entrando en jugarCazarMosca() con numIntentos={}", numIntentos);

        sortearPosicionMosca(mapa);
        var moscaMuerta = false;
        var intentos = 0;
        var fallos = 0;

        while (!moscaMuerta && intentos < numIntentos) {
            intentos++;
            markupLine("\n[bold cyan]--- INTENTO " + intentos + " de " + numIntentos + " ---[/]");

            var posicion = pedirPosicionValida(mapa.length);

            var resultado = analizarGolpeo(mapa, posicion);

            switch (resultado) {
                case ACERTADO:
                    markupLine("[bold green]✅ 💀 ¡TE LA HAS CARGADO![/]");
                    mapa[posicion.fila()][posicion.columna()] = Celda.MOSCA_MUERTA;
                    moscaMuerta = true;
                    break;

                case CASI:
                    markupLine("[yellow]💨 ¡CASI! La mosca se mueve y se ríe de ti! 🤣[/]");
                    limpiarMatriz(mapa);
                    sortearPosicionMosca(mapa);
                    break;

                case FALLADO:
                    markupLine("[red]❌ Has fallado, inténtalo otra vez.[/]");
                    fallos++;
                    // Dibujar barra manual
                    dibujarBarraProgreso(fallos, numIntentos);
                    break;
            }
            // Esto es para depurar
            // imprimirMatriz(mapa);
        }

        return moscaMuerta;
    }

    // Barra de progreso simple en la consola
    static void dibujarBarraProgreso(int fallos, int maxFallos) {
        var porcentaje = (int) (fallos / (double) maxFallos * 100);
        var largo = 30; // ancho de barra
        var llenado = (int) (largo * porcentaje / 100.0);

        // Elegimos color según porcentaje
        String color;
        if (porcentaje < 50) color = "green";
        else if (porcentaje < 80) color = "yellow";
        else color = "red";

        var barra = "■".repeat(llenado) + "─".repeat(largo - llenado);

        System.out.println();
        markup("[" + color + "]" + barra + "[/]");
        System.out.println(" " + porcentaje + "% fallos");
    }

    static Golpeo analizarGolpeo(Celda[][] mapa, Posicion posicion) {
        log.debug("Analizando golpeo en posición ({},{})", posicion.fila(), posicion.columna());

        var size = mapa.length;

        if (mapa[posicion.fila()][posicion.columna()] == Celda.MOSCA)
            return Golpeo.ACERTADO;

        for (var i = -1; i <= 1; i++)
            for (var j = -1; j <= 1; j++)
                if (!(i == 0 && j == 0)) {
                    var f = posicion.fila() + i;
                    var c = posicion.columna() + j;

                    if (f >= 0 && f < size && c >= 0 && c < size && mapa[f][c] == Celda.MOSCA)
                        return Golpeo.CASI;
                }

        return Golpeo.FALLADO;
    }

    static Posicion pedirPosicionValida(int size) {
        log.debug("Entrando en pedirPosicionValida(size={})", size);

        var regex = Pattern.compile("^(\\d+):(\\d+)$");

        var mensaje = "[cyan]Introduce posición (fila:columna) entre 1 y " + size + ":[/]";
        var entrada = Consola.pedirTexto(mensaje);
        while (!regex.matcher(entrada).find()) {
            markupLine("[red]Formato inválido. Ejemplo: 2:3[/]");
            entrada = Consola.pedirTexto(mensaje);
        }

        var match = regex.matcher(entrada);
        match.find();
        var fila = Integer.parseInt(match.group(1));
        var col = Integer.parseInt(match.group(2));

        if (fila < 1 || fila > size || col < 1 || col > size) {
            markupLine("[red]Valores fuera de rango (1-" + size + ")[/]");
            return pedirPosicionValida(size);
        }

        return new Posicion(fila - 1, col - 1);
    }

    // Muestra el tablero como una tabla sin bordes: números de fila y columna
    // y un emoji por celda. Las columnas se alinean con String.format.
    static void imprimirMatriz(Celda[][] mapa) {
        log.debug("Mostrando matriz final como tabla");

        var size = mapa.length;

        // Empleamos caracteres de ancho fijo
        var vacio = "💩";
        var mosca = "🪰";
        var muerta = "💀";

        // Números de columnas (la primera columna, vacía, es la esquina)
        System.out.print("    ");
        for (var c = 0; c < size; c++)
            System.out.print(String.format("%3d ", c + 1));
        System.out.println();

        // Filas
        for (var f = 0; f < size; f++) {
            System.out.print(String.format("%3d ", f + 1)); // número de fila

            // Recorremos columnas
            for (var c = 0; c < size; c++) {
                // Asignamos el símbolo correspondiente según el estado de la celda
                // Dependiendo si la mosca está muerta o no, mostramos diferente símbolo
                var simbolo = switch (mapa[f][c]) {
                    case MOSCA -> mosca;
                    case MOSCA_MUERTA -> muerta;
                    default -> vacio;
                };
                System.out.print("  " + simbolo);
            }
            System.out.println();
        }
        System.out.println();
    }

    static void sortearPosicionMosca(Celda[][] mapa) {
        log.debug("Sorteando posición nueva para la mosca...");
        limpiarMatriz(mapa);

        var size = mapa.length;
        var f = random.nextInt(size);
        var c = random.nextInt(size);

        mapa[f][c] = Celda.MOSCA;
        log.debug("Mosca colocada en ({},{})", f, c);
    }

    static void limpiarMatriz(Celda[][] mapa) {
        log.debug("Limpiando matriz...");
        var filas = mapa.length;
        var columnas = mapa[0].length;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                mapa[i][j] = Celda.VACIO;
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
