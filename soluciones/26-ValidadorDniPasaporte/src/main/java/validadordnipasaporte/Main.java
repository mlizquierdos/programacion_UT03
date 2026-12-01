package validadordnipasaporte;

import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("\nValidador de Pasaporte 🇪🇸");
        var pasaporteInput = sc.nextLine().trim();
        if (isPasaporteValido(pasaporteInput))
            System.out.println("✅  El pasaporte " + pasaporteInput + " es válido.");
        else
            System.out.println("❌  El pasaporte " + pasaporteInput + " no es válido.");

        System.out.println("Validador de DNI 🇪🇸");
        // Pedir al usuario que ingrese un DNI
        var dniInput = sc.nextLine().trim();
        if (isDniValido(dniInput))
            System.out.println("✅  El DNI " + dniInput + " es válido.");
        else
            System.out.println("❌  El DNI " + dniInput + " no es válido.");

        // Otros ejemplos de DNIs para probar
        var ejemplosDni = new String[] { "12345678Z", "87654321X", "00000000T", "99999999R", "12345678A" };
        for (var ejemplo : ejemplosDni)
            if (isDniValido(ejemplo))
                System.out.println("✅  El DNI " + ejemplo + " es válido.");
            else
                System.out.println("❌  El DNI " + ejemplo + " no es válido.");

        // Pausa para ver el resultado
        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    static boolean isDniValido(String dni) {
        // Sin usar grupos, lo usaremos en el pasaporte!!!
        var letrasValidas = "TRWAGMYFPDXBNJZSQVHLCKE";
        var regex = Pattern.compile("^\\d{8}[" + letrasValidas + "]$");

        dni = dni == null ? "" : dni.toUpperCase().trim();

        if (!regex.matcher(dni).find()) return false;

        var numero = Integer.parseInt(dni.substring(0, 8));
        var letra = dni.charAt(8);
        var letraEsperada = letrasValidas.charAt(numero % 23);

        return letra == letraEsperada;
    }

    static boolean isPasaporteValido(String pasaporte) {
        var alfabeto = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        var letrasValidas = "TRWAGMYFPDXBNJZSQVHLCKE";
        var regex = Pattern.compile(
            "^(?<tresletras>[ABCDEFGHIJKLMNOPQRSTUVWXYZ]{3})(?<numero>[0-9]{6})(?<letra>[TRWAGMYFPDXBNJZSQVHLCKE])$");

        pasaporte = pasaporte == null ? "" : pasaporte.toUpperCase().trim();

        var match = regex.matcher(pasaporte);
        if (!match.find()) return false;
        var tresletras = match.group("tresletras");
        var numero = Integer.parseInt(match.group("numero"));
        var letra = match.group("letra").charAt(0);

        System.out.println("Validando pasaporte con tres letras: " + tresletras + ", número: " + numero + ", letra: " + letra);

        var sb = new StringBuilder();
        var numerosConcatenados = "";

        for (var item : tresletras.toCharArray()) {
            var indice = alfabeto.indexOf(item);
            sb.append(indice);
        }

        // Obtener la cadena del StringBuilder
        numerosConcatenados = sb.toString();

        // Se concatenan las letras convertidas a números con los 6 dígitos del Pasaporte
        var numeroFinalString = numerosConcatenados + numero;
        var numeroBase = Long.parseLong(numeroFinalString);

        // Cálculo final
        // System.out.println("Número base: " + numeroBase);
        var resto = (int) (numeroBase % 23);
        // System.out.println("Resto de la división: " + resto);
        var letraCalculada = letrasValidas.charAt(resto);
        // System.out.println("Letra calculada: " + letraCalculada);

        // Comparación final
        return letraCalculada == letra;
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
