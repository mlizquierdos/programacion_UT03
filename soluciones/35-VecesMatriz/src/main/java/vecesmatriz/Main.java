package vecesmatriz;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

import vecesmatriz.models.Posicion;
import vecesmatriz.models.Veces;

// ============================================================================
// Contar y ubicar un número en una matriz (record Veces + record Posicion)
//
// ENUNCIADO: dado una matriz de enteros y un número, decir CUÁNTAS VECES
// aparece y EN QUÉ CELDAS aparece. Las celdas se identifican con DOS
// índices (fila y columna), así que la posición se guarda en un record
// Posicion y el resultado viaja entero dentro de un record Veces.
//
// Conceptos UD03/UD01 que ilustra:
//   - int[,] y GetLength(0) / GetLength(1) — tema 3
//   - Recorrido por FILAS con dos bucles anidados — tema 3
//   - record de datos (Posicion) dentro de otro record (Veces) — 3.3
//   - DOS PASADAS sobre la misma matriz: contar y luego rellenar
//   - Reserva de array con el TAMAÑO EXACTO (new Posicion[conteo])
//   - Early Return cuando no hay nada que buscar — punto 4
//   - El orden del recorrido decide el orden de las posiciones devueltas
//
// Ejecutar: Run As > Java Application en Eclipse, o mvn compile exec:java
// ============================================================================
public class Main {

    static final int FILAS_MATRIZ = 5; // nº de filas de la matriz de prueba
    static final int COLUMNAS_MATRIZ = 7; // nº de columnas (matriz NO cuadrada a propósito)
    static final int VALOR_MIN = 1; // valor mínimo simulado
    static final int VALOR_MAX = 9; // valor máximo simulado (pocos => se repiten)

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        // ------------------------------------------------------------
        // CONSTANTES (nada de números sueltos por el código)
        // ------------------------------------------------------------

        // ------------------------------------------------------------
        // PROGRAMA PRINCIPAL
        // ------------------------------------------------------------
        System.out.println("📊 Analizador de repetidos en una matriz");

        // Matriz NO cuadrada (5x7): así se ven los errores de límite que un
        // cuadrado taparía, porque GetLength(0) y GetLength(1) dan números distintos
        var datos = generarMatriz(FILAS_MATRIZ, COLUMNAS_MATRIZ, VALOR_MIN, VALOR_MAX, rnd);

        mostrarMatriz("Matriz de lecturas", datos);

        System.out.println();
        var objetivo = leerEntero("🔎 ¿Qué número buscamos?: ");

        // Una sola llamada devuelve TODO lo que sabemos sobre el objetivo
        var resultado = contarYUbicar(datos, objetivo);

        mostrarResultado(objetivo, resultado, datos);

        System.out.println("\n🏁 Fin del análisis.");
    }


    // ------------------------------------------------------------
    // FUNCIONES
    // ------------------------------------------------------------

    // generarMatriz: rellena la matriz con valores aleatorios.

    static int[][] generarMatriz(int filas, int columnas, int minimo, int maximo, Random rnd) {
        var matriz = new int[filas][columnas];

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                matriz[i][j] = rnd.nextInt(minimo, maximo + 1); // Next es exclusivo en el tope
            }
        }

        return matriz;
    }

    // contarYUbicar: el corazón del ejemplo. Devuelve un Veces con el CONTADOR
    // y las POSICIONES (celdas). Idéntica estructura a la del vector, con la
    // diferencia de que el recorrido necesita DOS bucles anidados.
    //
    // Se recorre la matriz DOS VECES:
    //
    //   1ª PASADA — solo CONTAR. Así sabemos cuántos huecos reservar.
    //   2ª PASADA — solo RELLENAR. El array ya tiene el tamaño exacto.
    //
    // ¿Por qué dos pasadas? Porque un array en Java NO crece. Ir añadiendo
    // posiciones "sobre la marcha" obligaría a reasignar el array entero
    // dentro del bucle: O(n²) y memoria tirada. Primero medimos, después
    // cortamos la tela del tamaño justo.
    //
    // Complejidad: O(n·m) en tiempo y O(k) en memoria, con k = nº de aciertos.
    static Veces contarYUbicar(int[][] matriz, int objetivo) {
        int filas = matriz.length;
        int columnas = matriz[0].length;

        // ---- 1ª PASADA: ¿cuántas veces aparece? ----
        // Recorrido por FILAS (el habitual): la fila es el bucle externo.
        int conteo = 0;

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (matriz[i][j] == objetivo) {
                    conteo++;
                }
            }
        }

        // Early Return: si no aparece ni una vez, no hay celdas que rellenar
        if (conteo == 0) {
            return new Veces(0, new Posicion[0]); // cero apariciones y array vacío
        }

        // ---- Reserva con el TAMAÑO EXACTO ----
        // Es el motivo por el que necesitábamos la 1ª pasada. Fíjate en que el
        // array es de Posicion[], no de int[]: una celda necesita DOS índices.
        Posicion[] posiciones = new Posicion[conteo];

        // ---- 2ª PASADA: ¿dónde aparece? ----
        // k (dónde ESCRIBIMOS) no es i/j (dónde LEEMOS). k avanza solo cuando
        // hay acierto; i y j avanzan siempre, porque hay que mirarlo todo.
        int k = 0;

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                if (matriz[i][j] == objetivo) {
                    // Guardamos la CELDA (fila y columna), no el valor
                    posiciones[k] = new Posicion(i, j);
                    k++;
                }
            }
        }

        return new Veces(conteo, posiciones);
    }

    // mostrarMatriz: imprime la matriz como una tabla con números de fila y
    // columna, para poder leer cualquier celda sin contar a mano.
    static void mostrarMatriz(String titulo, int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;

        System.out.println("\n--- " + titulo + " (" + filas + "x" + columnas + ") ---");

        // Cabecera con los índices de columna
        System.out.print("       ");
        for (int j = 0; j < columnas; j++) {
            System.out.print(String.format("c%4s", j));
        }
        System.out.println();

        // Filas con su índice a la izquierda
        for (int i = 0; i < filas; i++) {
            System.out.print("   f" + i + ": ");
            for (int j = 0; j < columnas; j++) {
                System.out.print(String.format("%4s", matriz[i][j]));
            }
            System.out.println();
        }
    }

    // mostrarResultado: pinta el contador y, si lo hay, el detalle celda a celda
    // con el valor real que hay en cada posición.
    static void mostrarResultado(int objetivo, Veces resultado, int[][] matriz) {
        System.out.println();
        System.out.println("--- Resultado para el " + objetivo + " ---");
        System.out.println("Veces que aparece: " + resultado.conteo());

        // Early Return: sin aciertos no hay nada más que contar
        if (resultado.conteo() == 0) {
            System.out.println("   ❌ El número no aparece en la matriz.");
            return;
        }

        // Resumen en una línea, con las celdas separadas por comas
        System.out.println("   Posiciones: " + Arrays.toString(resultado.posiciones()));

        // Y ahora el detalle: qué valor hay realmente en cada celda
        for (int p = 0; p < resultado.posiciones().length; p++) {
            Posicion posicion = resultado.posiciones()[p];
            System.out.println(
                "   #" + (p + 1) + ": fila " + posicion.fila() + ", columna " + posicion.columna() + " "
                + "→ valor " + matriz[posicion.fila()][posicion.columna()]);
        }
    }

    // leerEntero: lee un número entero repitiendo mientras el texto no sea
    // válido (aEntero). Una entrada del usuario no es un error del sistema.
    static int leerEntero(String mensaje) {
        Integer valor;
        boolean valido;

        do {
            System.out.print(mensaje);
            valor = aEntero(sc.nextLine());
            valido = valor != null;

            if (!valido) {
                System.out.println("❌ Eso no es un número entero. Inténtalo otra vez.");
            }

        } while (!valido);

        return valor;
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
