package informenotas;

import java.util.Random;

// ============================================================
// 33. Informe de notas de la clase (integrador)
//
// Ejercicio INTEGRADOR de arrays 1D que cierra la UD: estadística
// (máximo, mínimo, media, aprobados), ordenación POR BURBUJA y
// BÚSQUEDA BINARIA sobre el array ordenado, más un histograma de
// frecuencias. Todo en métodos SRP.
//
// Conceptos UD03 que repasa:
//   - double[] y recorridos — 2.2
//   - Ordenación por burbuja (intercambio de vecinos) — 2.8
//   - Búsqueda binaria: descarta la mitad, pero EXIGE orden previo — 2.8
//   - El array se pasa por referencia implícita (tipo de referencia) — 2.3
// ============================================================

public class Main {

    static final int NUM_ALUMNOS = 30;   // tamaño del array (una nota por alumno)
    static final double NOTA_MIN = 0.0;  // nota mínima posible
    static final double NOTA_MAX = 10.0; // nota máxima posible
    static final double NOTA_APROBADO = 5.0;
    static final double TOLERANCIA = 0.05; // margen para comparar doubles en la binaria

    private static final Random rnd = new Random();

    public static void main(String[] args) {
        System.out.println("🎓 Informe de notas de la clase");
        System.out.println("Generando " + NUM_ALUMNOS + " notas aleatorias entre " + NOTA_MIN + " y " + NOTA_MAX + "...");

        // Un solo Random para todo el programa

        // Generar el array de notas (tipo double[] para decimales)
        var notas = generarNotas(NUM_ALUMNOS, NOTA_MIN, NOTA_MAX);
        mostrarNotas(notas);

        // 1) Estadística básica (antes de tocar el orden)
        System.out.println("\n--- 📊 Estadística ---");
        System.out.println(String.format("Máximo      : %.1f", calcularMaximo(notas)));
        System.out.println(String.format("Mínimo      : %.1f", calcularMinimo(notas)));
        System.out.println(String.format("Media       : %.2f", calcularMedia(notas)));
        System.out.println("Aprobados   : " + contarAprobados(notas) + " de " + notas.length);

        // 2) Histograma de frecuencias por tramos
        mostrarHistograma(notas);

        // 3) Ordenar y buscar: aquí se ve PARA QUÉ sirve ordenar
        System.out.println("\n--- 🔎 Búsqueda binaria (requiere orden previo) ---");
        System.out.println("Ordenando el array con burbuja...");
        ordenarPorBurbuja(notas);
        mostrarNotas(notas);

        // Buscamos una nota generada de forma aleatoria para demostrar la binaria
        var objetivo = notas[rnd.nextInt(0, notas.length)];
        var indice = buscarBinaria(notas, objetivo);

        if (indice == -1)
            System.out.println(String.format("   La nota %.1f no se encontró (raro, era una del array).", objetivo));
        else
            System.out.println(String.format("   ✅ Nota %.1f encontrada en la posición %s (alumno %s).", objetivo, indice, indice + 1));

        System.out.println("\n👋 ¡Informe generado!");
    }

    // Genera un array de notas con UN decimal aleatorio en [min..max].

    static double[] generarNotas(int cantidad, double min, double max) {
        var resultado = new double[cantidad];

        // Truco: se genera un ENTERO de 0 a 100 y se divide entre 10 → un decimal exacto
        // Así se evitan sorpresas de precisión al comparar doubles
        for (var i = 0; i < resultado.length; i++) {
            var entero = rnd.nextInt((int)min * 10, (int)max * 10 + 1); // 0 a 100
            resultado[i] = entero / 10.0;
        }

        return resultado;
    }

    // Muestra todas las notas del array con su número de alumno.
    static void mostrarNotas(double[] notas) {
        System.out.println("📋 Notas:");
        System.out.print("   ");

        for (var i = 0; i < notas.length; i++) {
            System.out.print(String.format("A%s:%4.1f  ", i + 1, notas[i]));
            // Salto de línea cada 10 notas para que no se corte la fila
            if ((i + 1) % 10 == 0)
                System.out.print("\n   ");
        }

        System.out.println();
    }

    // Devuelve la nota más alta (acumulador con guarda).
    static double calcularMaximo(double[] calificaciones) {
        var maximo = calificaciones[0];

        for (var i = 1; i < calificaciones.length; i++)
            if (calificaciones[i] > maximo)
                maximo = calificaciones[i];

        return maximo;
    }

    // Devuelve la nota más baja (acumulador con guarda).
    static double calcularMinimo(double[] calificaciones) {
        var minimo = calificaciones[0];

        for (var i = 1; i < calificaciones.length; i++)
            if (calificaciones[i] < minimo)
                minimo = calificaciones[i];

        return minimo;
    }

    // Calcula la media aritmética de la class.
    static double calcularMedia(double[] calificaciones) {
        var suma = 0.0;

        for (var calificacion : calificaciones)
            suma += calificacion;

        return suma / calificaciones.length;
    }

    // Cuenta cuántos alumnos han aprobado (nota >= 5).
    static int contarAprobados(double[] calificaciones) {
        var aprobados = 0;

        for (var i = 0; i < calificaciones.length; i++)
            if (calificaciones[i] >= NOTA_APROBADO)
                aprobados++;

        return aprobados;
    }

    // Ordena el array POR BURBUJA de menor a mayor (modifica el original).
    // Cada pasada "burbujea" el mayor hacia el final comparando vecinos.
    static void ordenarPorBurbuja(double[] calificaciones) {
        var n = calificaciones.length;

        // n-1 pasadas bastan; en la k-ésima, las k últimas posiciones ya están
        for (var pasada = 0; pasada < n - 1; pasada++) {
            var intercambiado = false; // optimización: si no hay cambios, ya está ordenado

            // En cada pasada se compara cada par de vecinos
            for (var i = 0; i < n - 1 - pasada; i++) {
                if (calificaciones[i] > calificaciones[i + 1]) {
                    // Intercambio con records
                    intercambiar(calificaciones, i, i + 1);
                    intercambiado = true;
                }
            }

            // Si una pasada entera no intercambió nada, el array ya está ordenado
            if (!intercambiado)
                break;
        }
    }

    // Búsqueda BINARIA sobre un array YA ORDENADO: descarta la mitad en cada paso.
    // Devuelve el índice del objetivo o -1 si no está. Usa tolerancia por ser double.
    static int buscarBinaria(double[] notasOrdenadas, double notaObjetivo) {
        var izquierda = 0;
        var derecha = notasOrdenadas.length - 1;

        while (izquierda <= derecha) {
            var medio = (izquierda + derecha) / 2; // posición central del rango vivo

            if (Math.abs(notasOrdenadas[medio] - notaObjetivo) <= TOLERANCIA)
                return medio; // ¡encontrado!
            if (notasOrdenadas[medio] < notaObjetivo)
                izquierda = medio + 1; // el objetivo está en la mitad derecha
            else
                derecha = medio - 1;   // el objetivo está en la mitad izquierda
        }

        return -1; // el rango se agotó: no está
    }

    // Muestra un histograma de frecuencias con 4 tramos de notas.
    static void mostrarHistograma(double[] notas) {
        // Contadores por tramo: suspensos, notable bajo, notable alto, sobresaliente
        var tramo1 = 0; // 0.0 - 4.9
        var tramo2 = 0; // 5.0 - 6.9
        var tramo3 = 0; // 7.0 - 8.9
        var tramo4 = 0; // 9.0 - 10.0

        for (var i = 0; i < notas.length; i++) {
            if (notas[i] < 5.0)
                tramo1++;
            else if (notas[i] < 7.0)
                tramo2++;
            else if (notas[i] < 9.0)
                tramo3++;
            else
                tramo4++;
        }

        System.out.println("\n--- 📊 Histograma (cada █ es un alumno) ---");
        imprimirBarra("0.0 - 4.9 (suspensos)  ", tramo1);
        imprimirBarra("5.0 - 6.9 (aprobados)  ", tramo2);
        imprimirBarra("7.0 - 8.9 (notable)    ", tramo3);
        imprimirBarra("9.0 - 10.0 (sobresal.) ", tramo4);
    }

    // Dibuja una barra de texto con "x" bloques (una por alumno del tramo).
    static void imprimirBarra(String etiqueta, int cantidad) {
        System.out.print("   " + etiqueta + " ");

        for (var i = 0; i < cantidad; i++)
            System.out.print("█");

        System.out.println(" (" + cantidad + ")");
    }

    // Intercambia dos posiciones de un array (en Java no hay intercambio con records)
    static void intercambiar(double[] datos, int a, int b) {
        double temp = datos[a];
        datos[a] = datos[b];
        datos[b] = temp;
    }
}
