package vecesvector;

import java.util.Random;
import java.util.Scanner;

import vecesvector.models.Veces;

// ============================================================================
// Contar y ubicar un número en un vector (record Veces)
//
// ENUNCIADO: dado un vector de enteros y un número, decir CUÁNTAS VECES
// aparece y EN QUÉ POSICIONES aparece. Las dos respuestas viajan juntas
// dentro del record Veces: un entero (conteo) y un array de tantas
// posiciones como el conteo (Posiciones).
//
// Conceptos UD03/UD01 que ilustra:
//   - int[] y recorrido completo con for — 2.2
//   - Struct como contenedor de VARIOS resultados a la vez (Veces) — 3.3
//   - DOS PASADAS sobre el mismo vector: primero contar, luego rellenar
//   - Reserva de array con el tamaño EXACTO (new int[conteo]) — 2.3
//   - Índice de ESCRITURA (k) separado del índice de LECTURA (i)
//   - Early Return cuando no hay nada que buscar — punto 4
//   - Paso de un array a métodos (el original nunca se modifica) — 2.3
//
// Ejecutar: Run As > Java Application en Eclipse, o mvn compile exec:java
// ============================================================================
public class Main {

    static final int TAMANO_VECTOR = 20; // lecturas del sensor
    static final int VALOR_MIN = 1;      // lectura mínima simulada
    static final int VALOR_MAX = 9;      // lectura máxima simulada (pocas => se repiten)

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        // ------------------------------------------------------------
        // CONSTANTES (nada de números sueltos por el código)
        // ------------------------------------------------------------

        // ------------------------------------------------------------
        // PROGRAMA PRINCIPAL
        // ------------------------------------------------------------
        System.out.println("📊 Analizador de repetidos en un vector");
        System.out.println("Generando " + TAMANO_VECTOR + " lecturas aleatorias entre " + VALOR_MIN + " y " + VALOR_MAX + "...");

        var lecturas = generarLecturas(TAMANO_VECTOR, VALOR_MIN, VALOR_MAX, rnd);

        mostrarVector("Vector de lecturas", lecturas);

        System.out.println();
        var objetivo = leerEntero("🔎 ¿Qué número buscamos?: ");

        // Una sola llamada devuelve TODO lo que sabemos sobre el objetivo
        var resultado = contarYUbicar(lecturas, objetivo);

        mostrarResultado(objetivo, resultado, lecturas);

        System.out.println("\n🏁 Fin del análisis.");
    }


    // ------------------------------------------------------------
    // FUNCIONES
    // ------------------------------------------------------------

    // generarLecturas: rellena el vector con valores aleatorios.

    static int[] generarLecturas(int tamano, int minimo, int maximo, Random rnd) {
        var datos = new int[tamano];

        for (int i = 0; i < datos.length; i++) {
            datos[i] = rnd.nextInt(minimo, maximo + 1); // el tope de Next es exclusivo
        }

        return datos;
    }

    // contarYUbicar: el corazón del ejemplo. Devuelve un Veces con el CONTADOR
    // y las POSICIONES. Se recorre el vector DOS VECES:
    //
    //   1ª PASADA — solo CONTAR. Así sabemos cuántos huecos reservar.
    //   2ª PASADA — solo RELLENAR. El array ya tiene el tamaño exacto.
    //
    // ¿Por qué dos pasadas y no una? Porque en Java un array NO crece: no
    // podemos ir añadiendo posiciones "sobre la marcha" sin reasignar el array
    // dentro del bucle, lo que sería O(n²) y un gasto inútil de memoria.
    // Primero medimos, después cortamos la tela del tamaño justo.
    //
    // Complejidad: O(n) en tiempo y O(m) en memoria, con m = nº de aciertos.
    static Veces contarYUbicar(int[] datos, int objetivo) {
        // ---- 1ª PASADA: ¿cuántas veces aparece? ----
        int conteo = 0;

        for (int i = 0; i < datos.length; i++) {
            if (datos[i] == objetivo) {
                conteo++;
            }
        }

        // Early Return: si no aparece ni una vez, no hay posiciones que rellenar
        // y devolvemos el resultado vacío sin llegar a la segunda pasada.
        if (conteo == 0) {
            return new Veces(0, new int[0]); // cero apariciones y array vacío
        }

        // ---- Reserva con el TAMAÑO EXACTO ----
        // Este es el motivo por el que necesitábamos la 1ª pasada.
        int[] posiciones = new int[conteo];

        // ---- 2ª PASADA: ¿dónde aparece? ----
        // Ojo: k (dónde ESCRIBIMOS) no es i (dónde LEEMOS). k avanza solo
        // cuando hay acierto; i avanza siempre, porque hay que mirarlo todo.
        int k = 0;

        for (int i = 0; i < datos.length; i++) {
            if (datos[i] == objetivo) {
                posiciones[k] = i; // guardamos el ÍNDICE, no el valor
                k++;
            }
        }

        // Si k no coincide con conteo, sobran huecos o faltan datos:
        // comprobarlo aquí es más barato que depurar un IndexOutOfRange luego.
        return new Veces(conteo, posiciones);
    }

    // mostrarVector: imprime el vector entre corchetes y con sus índices encima
    // para que se vea a simple vista qué posición es la 0, la 1, etc.
    static void mostrarVector(String titulo, int[] datos) {
        System.out.println("\n--- " + titulo + " ---");

        // Fila de índices
        System.out.print("   idx:");
        for (int i = 0; i < datos.length; i++) {
            System.out.print(String.format("%4s", i));
        }
        System.out.println();

        // Fila de valores
        System.out.print("   val:");
        for (int i = 0; i < datos.length; i++) {
            System.out.print(String.format("%4s", datos[i]));
        }
        System.out.println();
    }

    // mostrarResultado: pinta el contador y, si lo hay, el detalle posición a
    // posición mostrando el VALOR que hay en cada índice.
    static void mostrarResultado(int objetivo, Veces resultado, int[] datos) {
        System.out.println();
        System.out.println("--- Resultado para el " + objetivo + " ---");
        System.out.println("Veces que aparece: " + resultado.conteo());

        // Early Return: sin aciertos no hay nada más que contar
        if (resultado.conteo() == 0) {
            System.out.println("   ❌ El número no aparece en el vector.");
            return;
        }

        // Resumen en una línea, con los índices separados por comas
        System.out.println("   Posiciones: " + unir(resultado.posiciones(), ", "));

        // Y ahora el detalle: qué valor hay realmente en cada posición
        for (int p = 0; p < resultado.posiciones().length; p++) {
            int indice = resultado.posiciones()[p];
            System.out.println("   #" + (p + 1) + ": índice " + indice + " → valor " + datos[indice]);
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

    // Une los elementos de un array de enteros con un separador (como String.join para int[])
    static String unir(int[] datos, String separador) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < datos.length; i++) {
            if (i > 0) sb.append(separador);
            sb.append(datos[i]);
        }
        return sb.toString();
    }
}
