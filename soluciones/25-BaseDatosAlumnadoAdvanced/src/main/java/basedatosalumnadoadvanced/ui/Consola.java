package basedatosalumnadoadvanced.ui;

import static org.fusesource.jansi.Ansi.ansi;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.fusesource.jansi.AnsiConsole;

// ============================================================================
// Consola: pequeña capa de ayuda sobre la librería Jansi.
//
// Permite escribir texto con estilos usando etiquetas entre corchetes, por
// ejemplo "[bold green]¡Correcto![/]". Internamente se traducen a la sintaxis
// de Jansi "@|bold,green ¡Correcto!|@", que genera los códigos de color ANSI.
//
// Estilos admitidos: bold, faint, italic, underline y los colores black, red,
// green, yellow, blue, magenta, cyan, white (y "grey"/"silver", que se
// muestran atenuados). Para escribir un corchete literal se usa "[[" o "]]".
//
// Nota: en la consola de Eclipse hay que activar
// Window > Preferences > Run/Debug > Console > "Interpret ANSI escape sequences".
// ============================================================================
public final class Consola {

    private static final Scanner sc = new Scanner(System.in);
    private static final Pattern ETIQUETA = Pattern.compile("\\[([a-z ]+)\\](.*?)\\[/\\]", Pattern.DOTALL);
    private static final int ANCHO = 60;

    private Consola() {
    }

    // Activa los colores ANSI (necesario en Windows). Llamar al empezar el programa.
    public static void iniciar() {
        AnsiConsole.systemInstall();
    }

    // Deja la consola como estaba. Llamar al terminar el programa.
    public static void terminar() {
        AnsiConsole.systemUninstall();
    }

    // Convierte "[bold red]texto[/]" en texto con códigos ANSI
    public static String estilo(String marcado) {
        String texto = marcado.replace("[[", "\u0001").replace("]]", "\u0002");
        Matcher m = ETIQUETA.matcher(texto);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String estilos = traducirEstilos(m.group(1).trim());
            String contenido = m.group(2);
            String reemplazo = estilos.isEmpty()
                    ? contenido
                    : ansi().render("@|" + estilos + " " + escapar(contenido) + "|@").toString();
            m.appendReplacement(sb, Matcher.quoteReplacement(reemplazo));
        }
        m.appendTail(sb);
        return sb.toString().replace("\u0001", "[").replace("\u0002", "]");
    }

    // Escribe texto con estilos y salta de línea
    public static void markupLine(String marcado) {
        System.out.println(estilo(marcado));
    }

    // Escribe texto con estilos sin saltar de línea
    public static void markup(String marcado) {
        System.out.print(estilo(marcado));
    }

    // Dibuja una línea horizontal con un título centrado: ──── Título ────
    public static void regla(String tituloMarcado) {
        String visible = quitarEtiquetas(tituloMarcado);
        int lados = Math.max(2, (ANCHO - visible.length() - 2) / 2);
        String linea = "─".repeat(lados);
        markupLine("[faint]" + linea + "[/] " + tituloMarcado + " [faint]" + linea + "[/]");
    }

    // Dibuja una línea horizontal con el título a la izquierda: ── Título ──────
    public static void reglaIzquierda(String tituloMarcado) {
        String visible = quitarEtiquetas(tituloMarcado);
        int resto = Math.max(2, ANCHO - visible.length() - 4);
        markupLine("[faint]──[/] " + tituloMarcado + " [faint]" + "─".repeat(resto) + "[/]");
    }

    // Muestra un mensaje y devuelve la línea que escribe el usuario (sin espacios)
    public static String pedirTexto(String mensajeMarcado) {
        markup(mensajeMarcado + " ");
        return sc.hasNextLine() ? sc.nextLine().trim() : "";
    }

    // Limpia la pantalla con códigos ANSI (en la consola de Eclipse puede no tener efecto)
    public static void limpiarPantalla() {
        System.out.print(ansi().eraseScreen().cursor(1, 1));
        System.out.flush();
    }

    // Pregunta de sí/no: devuelve true si el usuario responde s/S (se repite si no es s ni n)
    public static boolean confirmar(String mensajeMarcado) {
        while (true) {
            var respuesta = pedirTexto(mensajeMarcado + " [faint][[s/n]][/]").toLowerCase();
            if (respuesta.equals("s")) return true;
            if (respuesta.equals("n")) return false;
            if (!sc.hasNextLine() && respuesta.isEmpty()) return false; // sin entrada disponible
            markupLine("[red]Responde s o n.[/]");
        }
    }

    // Espera a que el usuario pulse Intro
    public static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }

    // Longitud del texto tal y como se ve (sin etiquetas de estilo)
    public static String quitarEtiquetas(String marcado) {
        return marcado.replaceAll("\\[[a-z ]+\\]", "").replace("[/]", "");
    }

    private static String traducirEstilos(String estilos) {
        StringBuilder sb = new StringBuilder();
        for (String e : estilos.split("\\s+")) {
            String j = switch (e) {
                case "grey", "gray", "silver" -> "faint";
                case "aqua" -> "cyan";
                case "purple" -> "magenta";
                default -> e;
            };
            if (sb.length() > 0) sb.append(',');
            sb.append(j);
        }
        return sb.toString();
    }

    // En la sintaxis de Jansi la barra vertical tiene significado especial
    private static String escapar(String texto) {
        return texto.replace("|@", "| @");
    }
}
