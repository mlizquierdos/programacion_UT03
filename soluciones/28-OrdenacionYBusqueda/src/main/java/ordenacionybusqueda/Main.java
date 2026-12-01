package ordenacionybusqueda;

import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

// Constante para el tamaño del vector.
public class Main {

    static final int TAMANO_VECTOR = 1_000;
    static final int RANGO_MAXIMO = 1_000_000_000; // Rango máximo para números aleatorios

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rand = new Random();

    public static void main(String[] args) {
        limpiarPantalla();

        // 1. Inicialización del vector - ¡SIN LINQ!
        System.out.println("Generando un vector inicial de " + TAMANO_VECTOR + " elementos...");
        var vectorInicial = new int[TAMANO_VECTOR];

        // Rellenado del array usando un bucle 'for'
        for (var i = 0; i < TAMANO_VECTOR; i++)
            // rand.nextInt(max) genera un número entre 0 (incluido) y max (excluido)
            vectorInicial[i] = rand.nextInt(RANGO_MAXIMO);

        // Inicialización de herramientas de tiempo
        // En Java medimos con System.nanoTime(): devuelve un instante en nanosegundos.
        // Restando el instante final menos el inicial obtenemos lo que ha tardado.
        long inicio;
        long tiempoMs;
        long tiempoNs;

        // --- SECCIÓN DE ORDENACIÓN (Medición en Milisegundos) ---

        System.out.println("\n--- ALGORITMOS DE ORDENACIÓN (O(n^2) vs O(n log n)) ---");

        // Probamos burbuja (Bubble Sort)
        var vectorBurbuja = vectorInicial.clone(); // Clonamos el vector inicial para no modificarlo
        System.out.println("\n1.- Ordenación Alg. de Burbuja (O(n^2)), por favor espere...");
        inicio = System.nanoTime(); // Instante de inicio
        bubbleSort(vectorBurbuja);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // Tiempo transcurrido en milisegundos
        System.out.println("⏱️ Tiempo Alg. Burbuja: " + tiempoMs + " ms");

        // Probamos selección (Selection Sort)
        var vectorSeleccion = vectorInicial.clone();
        System.out.println("\n2.- Ordenación Alg. de Selección (O(n^2)), por favor espere...");
        inicio = System.nanoTime();
        selectionSort(vectorSeleccion);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Alg. Selección: " + tiempoMs + " ms");

        // Probamos inserción (Insertion Sort)
        var vectorInsercion = vectorInicial.clone();
        System.out.println("\n3.- Ordenación Alg. de Inserción (O(n^2)), por favor espere...");
        inicio = System.nanoTime();
        insertionSort(vectorInsercion);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Inserción: " + tiempoMs + " ms");

        // Probamos Shell Sort
        var vectorShell = vectorInicial.clone();
        System.out.println("\n4- Ordenación Alg. Shell Sort (O(n log n)), por favor espere...");
        inicio = System.nanoTime();
        shellSort(vectorShell);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Alg. Shell Sort: " + tiempoMs + " ms");

        // Probamos quickSort
        var vectorQuick = vectorInicial.clone();
        System.out.println("\n5.- Ordenación Alg. quickSort(O(n log n)), por favor espere...");
        inicio = System.nanoTime();
        quickSort(vectorQuick);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Alg. quickSort: " + tiempoMs + " ms");

        // Probamos Merge Sort
        var vectorMerge = vectorInicial.clone();
        System.out.println("\n6.- Ordenación Alg. Merge Sort (O(n log n)), por favor espere...");
        inicio = System.nanoTime();
        mergeSort(vectorMerge, 0, vectorMerge.length - 1);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Alg. Merge Sort: " + tiempoMs + " ms");

        // Contra el método de ordenación de la librería estándar de Java
        var vectorJava = vectorInicial.clone();
        System.out.println("\n7.- Ordenación Arrays.sort (Java), por favor espere...");
        inicio = System.nanoTime();
        Arrays.sort(vectorJava);
        tiempoMs = (System.nanoTime() - inicio) / 1_000_000; // ns → ms
        System.out.println("⏱️ Tiempo Arrays.sort (Java): " + tiempoMs + " ms");

        // --- SECCIÓN DE BÚSQUEDA (Medición en Nanosegundos) ---

        System.out.println("\n\n--- ALGORITMOS DE BÚSQUEDA (O(n) vs O(log n)) ---");

        // Ordenamos el vector para la Búsqueda Binaria y la comparación nativa
        var vectorOrdenado = vectorInicial.clone();
        Arrays.sort(vectorOrdenado);

        // Elegimos un elemento para buscar que sabemos que existe
        var elementoParaBuscar = vectorInicial[rand.nextInt(TAMANO_VECTOR)];
        System.out.println("Elemento a buscar: " + elementoParaBuscar);

        // Búsqueda Lineal
        System.out.println("\n1.- Búsqueda Lineal, por favor espere...");
        inicio = System.nanoTime();
        linearSearch(vectorInicial, elementoParaBuscar);
        tiempoNs = System.nanoTime() - inicio;
        System.out.println("⏱️ Tiempo Búsqueda Lineal: " + tiempoNs + " ns");

        // Búsqueda Binaria
        System.out.println("\n2.- Búsqueda Binaria, por favor espere...");
        inicio = System.nanoTime();
        binarySearch(vectorOrdenado, elementoParaBuscar);
        tiempoNs = System.nanoTime() - inicio;
        System.out.println("⏱️ Tiempo Búsqueda Binaria: " + tiempoNs + " ns");

        // Búsqueda Binaria Recursiva
        System.out.println("\n3.- Búsqueda Binaria Recursiva, por favor espere...");
        inicio = System.nanoTime();
        binarySearchRecursive(vectorOrdenado, elementoParaBuscar, 0, vectorOrdenado.length - 1);
        tiempoNs = System.nanoTime() - inicio;
        System.out.println("⏱️ Tiempo Búsqueda Binaria Recursiva: " + tiempoNs + " ns");

        // Búsqueda Binaria de la librería de Java
        System.out.println("\n4.- Búsqueda Arrays.binarySearch (Java), por favor espere...");
        inicio = System.nanoTime();
        Arrays.binarySearch(vectorOrdenado, elementoParaBuscar);
        tiempoNs = System.nanoTime() - inicio;
        System.out.println("⏱️ Tiempo Arrays.binarySearch (Java): " + tiempoNs + " ns");

        System.out.println("\n👋 Pulsa Intro para salir...");
        esperarIntro();
        return;
        // --- Implementación de Algoritmos (Clásica y Didáctica) ---

        /**
         * Método de ordenación de burbuja O(n²)
         */
    }

    static void bubbleSort(int[] vector) {
        for (var i = 0; i < vector.length - 1; i++) {
            for (var j = 0; j < vector.length - 1 - i; j++)
                if (vector[j] > vector[j + 1]) {
                    // Swap Clásico
                    var aux = vector[j];
                    vector[j] = vector[j + 1];
                    vector[j + 1] = aux;
                }
        }
    }

    /**
     * Método de ordenación por selección O(n²)
     */
    static void selectionSort(int[] array) {
        for (var i = 0; i < array.length - 1; i++) {
            var minIndex = i;
            for (var j = i + 1; j < array.length; j++)
                if (array[j] < array[minIndex])
                    minIndex = j;

            // Intercambio Clásico
            var aux = array[i];
            array[i] = array[minIndex];
            array[minIndex] = aux;
        }
    }

    /**
     * Método de ordenación por inserción O(n²)
     */
    static void insertionSort(int[] array) {
        for (var i = 1; i < array.length; i++) {
            var temp = array[i];
            var j = i - 1;
            while (j >= 0 && array[j] > temp) {
                array[j + 1] = array[j];
                j--;
            }

            array[j + 1] = temp;
        }
    }

    /**
     * Método de ordenación Shell Sort
     */
    static void shellSort(int[] array) {
        var h = 1;
        while (h < array.length / 3) h = 3 * h + 1;
        while (h >= 1) {
            for (var i = h; i < array.length; i++) {
                var temp = array[i];
                var j = i;
                while (j >= h && array[j - h] > temp) {
                    array[j] = array[j - h];
                    j -= h;
                }

                array[j] = temp;
            }

            h /= 3;
        }
    }

    /**
     * Método de ordenación quickSort
     */
    static void quickSort(int[] array) {
        quicksortRecursive(array, 0, array.length - 1);
    }

    static void quicksortRecursive(int[] array, int left, int right) {
        if (left < right) {
            var pivotIndex = pivot(array, left, right);
            quicksortRecursive(array, left, pivotIndex - 1);
            quicksortRecursive(array, pivotIndex + 1, right);
        }
    }

    static int pivot(int[] array, int left, int right) {
        var pivot = array[left];
        var i = left;
        var j = right;

        while (i < j) {
            while (i < j && array[i] <= pivot) i++;
            while (array[j] > pivot) j--;

            if (i < j) {
                // Intercambio Clásico
                var aux = array[i];
                array[i] = array[j];
                array[j] = aux;
            }
        }

        // Colocar el pivote en su posición final
        var auxFinal = array[left];
        array[left] = array[j];
        array[j] = auxFinal;
        return j;
    }

    /**
     * Método de ordenación por mezcla (Merge Sort) O(n log n)
     * (En el repositorio original se llamaba sin estar implementado; se añade aquí.)
     */
    static void mergeSort(int[] array, int left, int right) {
        // Caso base: un solo elemento ya está ordenado
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        mergeSort(array, left, middle);
        mergeSort(array, middle + 1, right);
        merge(array, left, middle, right);
    }

    // Mezcla las dos mitades ordenadas [left..middle] y [middle+1..right]
    static void merge(int[] array, int left, int middle, int right) {
        int[] tmp = new int[right - left + 1];
        int i = left, j = middle + 1, k = 0;
        while (i <= middle && j <= right) {
            if (array[i] <= array[j]) tmp[k++] = array[i++];
            else tmp[k++] = array[j++];
        }
        while (i <= middle) tmp[k++] = array[i++];
        while (j <= right) tmp[k++] = array[j++];
        for (int m = 0; m < tmp.length; m++) array[left + m] = tmp[m];
    }

    /**
     * Método de búsqueda lineal o secuencial O(n)
     */
    static int linearSearch(int[] array, int value) {
        for (var i = 0; i < array.length; i++)
            if (array[i] == value)
                return i;

        return -1;
    }

    /**
     * Método de búsqueda binaria iterativo O(log n)
     */
    static int binarySearch(int[] array, int value) {
        var left = 0;
        var right = array.length - 1;

        while (left <= right) {
            // left + (right - left) / 2 es la forma didáctica de prevenir overflows
            var middle = left + (right - left) / 2;

            if (array[middle] == value) return middle;

            if (array[middle] < value)
                left = middle + 1;
            else
                right = middle - 1;
        }

        return -1;
    }

    /**
     * Método de búsqueda binaria recursivo O(log n)
     * Misma idea que el iterativo: cada llamada descarta la mitad,
     * pero en lugar de un bucle el método se llama a sí misma.
     */
    static int binarySearchRecursive(int[] array, int value, int left, int right) {
        // Caso base: no queda sitio, el valor no está
        if (left > right) return -1;

        // left + (right - left) / 2 es la forma didáctica de prevenir overflows
        var middle = left + (right - left) / 2;

        if (array[middle] == value) return middle;

        if (array[middle] < value)
            return binarySearchRecursive(array, value, middle + 1, right);

        return binarySearchRecursive(array, value, left, middle - 1);
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }

    // Limpia la consola con códigos ANSI (en la consola de Eclipse puede no tener efecto)
    static void limpiarPantalla() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
