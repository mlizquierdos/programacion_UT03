package compresordescompresor;

public class Main {


    public static void main(String[] args) {
        System.out.println("## Ejercicio: Compresión y Descompresión de Arrays ##");
        System.out.println("----------------------------------------------------");

        // --- CASOS DE PRUEBA ---

        // Sin elementos repetidos
        int[] arr1 = {0, 1, 2, 3, 4, 5};
        ejecutarPrueba(1, arr1);

        // Elementos repetidos
        int[] arr2 = {7, 7, 7, 8, 8};
        ejecutarPrueba(2, arr2);

        // Array con un solo elemento
        int[] arr3 = {10};
        ejecutarPrueba(3, arr3);

        // Array con todos los elementos iguales
        int[] arr4 = {5, 5, 5};
        ejecutarPrueba(4, arr4);

        // Array con múltiples secuencias de repetición
        int[] arr5 = {1, 1, 2, 3, 3, 3, 4, 4, 1, 1};
        ejecutarPrueba(5, arr5);
    }


    // --- MÉTODOS AUXILIARES LOCALES ---

    static void ejecutarPrueba(int num, int[] original) {
        System.out.println("\n--- PRUEBA " + num + " ---");
        System.out.print("Entrada: ");
        printArray(original);

        // 1. Compresión
        var comprimido = comprimir(original);
        System.out.print("Comprimido: ");
        printArray(comprimido);

        // 2. Descompresión
        var descomprimido = descomprimir(comprimido);
        System.out.print("Descomprimido: ");
        printArray(descomprimido);
    }

    static void printArray(int[] array) {
        System.out.println("[" + unir(array, ", ") + "]");
    }

    // --------------------------------------------------------------------------------
    // --- MÉTODOS DE COMPRESIÓN/DESCOMPRESIÓN ---
    // --------------------------------------------------------------------------------

    static int[] comprimir(int[] array) {
        if (array.length == 0) 
            return new int[0];

        // Paso 1: Determinar el tamaño exacto del array comprimido
        var arraySize = array.length;
        var compressedSize = 0;
        var i = 0;

        while (i < arraySize) {
            compressedSize += 2; // Siempre añadimos (cuenta, valor)
            var currentValue = array[i];
            var j = i;

            // Contar cuántas veces se repite el valor consecutivamente
            while (j < arraySize && array[j] == currentValue) j++;
            // i avanza a la posición del siguiente grupo
            i = j;
        }

        // Paso 2: Crear y llenar el array comprimido
        var compressedArray = new int[compressedSize];
        var compressedIndex = 0;
        i = 0; // Reiniciamos el índice de la entrada

        while (i < arraySize) {
            var currentValue = array[i];
            var count = 0;
            var j = i;

            // Contar y avanzar j
            while (j < arraySize && array[j] == currentValue) {
                count++;
                j++;
            }

            // Llenar el array comprimido con (cuenta, valor)
            compressedArray[compressedIndex] = count;
            compressedArray[compressedIndex + 1] = currentValue;

            compressedIndex += 2; // Avanzamos el índice de salida
            i = j; // i avanza a la posición del siguiente grupo
        }

        return compressedArray;
    }

    static int[] descomprimir(int[] compressedArray) {
        if (compressedArray.length == 0)
            return new int[0];

        // Paso 1: Determinar el tamaño exacto del array descomprimido
        var originalSize = 0;

        // El array comprimido debe tener una longitud par
        for (var i = 0; i < compressedArray.length; i += 2) {
            // El primer elemento del par es la cuenta
            var count = compressedArray[i];
            originalSize += count;
        }

        // Paso 2: Crear y llenar el array descomprimido
        var originalArray = new int[originalSize];
        var originalIndex = 0;

        // Recorremos el array comprimido en pares de (cuenta, valor)
        for (var i = 0; i < compressedArray.length; i += 2) {
            var count = compressedArray[i];
            var value = compressedArray[i + 1];

            // Repetimos el valor 'value' 'count' veces
            for (var j = 0; j < count; j++) {
                originalArray[originalIndex] = value;
                originalIndex++;
            }
        }

        return originalArray;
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
