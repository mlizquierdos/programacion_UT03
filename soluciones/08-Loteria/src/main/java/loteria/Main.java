package loteria;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Main {

    static final int MAXIMO_CARTON = 6;

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        var numerosGanadores = generarCartonLoteria();
        System.out.println("🎉 Números ganadores de la lotería:");
        System.out.println(Arrays.toString(numerosGanadores));

        // Pausa para ver el resultado
        System.out.println("👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    static int[] generarCartonLoteria() {
        var rand = new Random();
        var cartonLoteria = new int[MAXIMO_CARTON];

        // Generar números únicos entre 1 y 49
        // Recorremos el array y vamos generando números aleatorios
        for (var i = 0; i < cartonLoteria.length; i++) {
            int numero;
            // Mientras el número generado ya esté en el array, generamos un nuevo número
            do {
                numero = rand.nextInt(1, 50);
            } while (contiene(cartonLoteria, numero));

            cartonLoteria[i] = numero;
        }

        return cartonLoteria;
    }

    // Búsqueda lineal: ¿está el valor en el array?
    static boolean contiene(int[] datos, int valor) {
        for (int dato : datos)
            if (dato == valor)
                return true;
        return false;
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
