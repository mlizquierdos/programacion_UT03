package matrizanalizador;

import java.util.Random;
import java.util.Scanner;

import matrizanalizador.models.Extremo;
import matrizanalizador.models.Posicion;

// ============================================================
// 35. Analizador de una matriz de sensores (matriz rectangular)
//
// Ejercicio INTEGRADOR de arrays bidimensionales: una matriz de
// lecturas 2D con análisis por filas y columnas — máximo, mínimo,
// media, suma por fila, suma por columna, suma de posiciones
// pares/impares (tablero de ajedrez), rotación 90° y búsqueda de
// un elemento con sus coordenadas. Cada operación en SU PROPIA
// método (SRP).
//
// Conceptos UD03 que repasa:
//   - int[,]: matriz rectangular y sus dos dimensiones — 3.1
//   - .GetLength(0) y .GetLength(1) para filas y columnas — 3.1
//   - Recorrido anidado (for dentro de for) — 3.2
//   - Sumas por fila y por columna (dos bucles separados) — 3.2
//   - Búsqueda de un elemento devolviendo coordenadas — 3.3
//   - Rotación 90°: la fila pasa a columna (matriz nueva) — 3.x
//   - Records (Extremo, Posicion) para devolver varias salidas (Java no tiene tuplas)
// ============================================================

public class Main {

    static final int FILAS_DEFAULT = 5;
    static final int COLUMNAS_DEFAULT = 8;
    static final int LECTURA_MIN = 10;  // lectura mínima simulada
    static final int LECTURA_MAX = 99;  // lectura máxima simulada

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        System.out.println("🌡️ Analizador de matriz de sensores");
        System.out.println("Generando matriz de " + FILAS_DEFAULT + "x" + COLUMNAS_DEFAULT + " con lecturas entre " + LECTURA_MIN + " y " + LECTURA_MAX + "...");

        // Un solo Random para todo el programa

        // Generar la matriz (int[][] se inicializa sola con ceros)
        var matriz = generarMatriz(FILAS_DEFAULT, COLUMNAS_DEFAULT, LECTURA_MIN, LECTURA_MAX);
        mostrarMatriz(matriz);

        // Bucle principal con menú hasta que el usuario salga
        var salir = false;

        do {
            var opcion = leerOpcionMenu();

            switch (opcion) {
                case 1:
                    mostrarMatriz(matriz);
                    break;

                case 2:
                    var maximo = buscarMaximo(matriz);
                    System.out.println("📈 Máximo: " + maximo.valor() + " (fila " + maximo.fila() + ", columna " + maximo.columna() + ")");
                    break;

                case 3:
                    var minimo = buscarMinimo(matriz);
                    System.out.println("📉 Mínimo: " + minimo.valor() + " (fila " + minimo.fila() + ", columna " + minimo.columna() + ")");
                    break;

                case 4:
                    System.out.println(String.format("📊 Media global: %.2f", calcularMedia(matriz)));
                    break;

                case 5:
                    mostrarSumasPorFila(matriz);
                    break;

                case 6:
                    mostrarSumasPorColumna(matriz);
                    break;

                case 7:
                    mostrarSumasParesImpares(matriz);
                    break;

                case 8:
                    // La rotación 90° de una matriz rectangular CAMBIA sus dimensiones
                    System.out.println("Rotando 90° a la derecha...");
                    matriz = rotarMatrizDerecha(matriz);
                    mostrarMatriz(matriz);
                    break;

                case 9:
                    buscarElementoInteractivo(matriz);
                    break;

                case 10:
                    generarInforme(matriz);
                    break;

                case 0:
                    salir = true;
                    break;

                default:
                    System.out.println("❌ Opción no válida.");
                    break;
            }
        } while (!salir);

        System.out.println("\n👋 Analizador apagado. ¡Hasta luego!");
    }

    // Genera una matriz de "lecturas" con valores aleatorios en [min..max].

    static int[][] generarMatriz(int filas, int columnas, int min, int max) {
        var datos = new int[filas][columnas];

        // nextInt(min, max) es exclusivo en el máximo: se suma 1 para incluirlo
        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                datos[i][j] = rnd.nextInt(min, max + 1);

        return datos;
    }

    // Muestra la matriz formateada con etiquetas de fila (F0..) y columna (C0..).
    static void mostrarMatriz(int[][] datos) {
        var filas = datos.length;    // primera dimensión
        var columnas = datos[0].length; // segunda dimensión

        System.out.println("--- Matriz de lecturas ---");
        System.out.print("      "); // deja sitio para la etiqueta de fila

        // Cabecera de columnas
        for (var j = 0; j < columnas; j++)
            System.out.print(String.format("%4s", "C" + j));
        System.out.println();

        // Una línea por fila, con su etiqueta
        for (var i = 0; i < filas; i++) {
            System.out.print(String.format("%-4s   ", "F" + i));
            for (var j = 0; j < columnas; j++)
                System.out.print(String.format("%4s", datos[i][j]));
            System.out.println();
        }
    }

    // Devuelve el MÁXIMO de la matriz con su posición (fila y columna).
    static Extremo buscarMaximo(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;

        var maximo = datos[0][0]; // suponemos que el mayor está en la esquina
        var filaMax = 0;
        var colMax = 0;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                if (datos[i][j] > maximo) {
                    maximo = datos[i][j];
                    filaMax = i;
                    colMax = j;
                }

        return new Extremo(maximo, filaMax, colMax);
    }

    // Devuelve el MÍNIMO de la matriz con su posición (fila y columna).
    static Extremo buscarMinimo(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;

        var minimo = datos[0][0]; // suponemos que el menor está en la esquina
        var filaMin = 0;
        var colMin = 0;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                if (datos[i][j] < minimo) {
                    minimo = datos[i][j];
                    filaMin = i;
                    colMin = j;
                }

        return new Extremo(minimo, filaMin, colMin);
    }

    // Calcula la MEDIA aritmética de TODOS los elementos de la matriz.
    static double calcularMedia(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;
        var suma = 0;

        // Recorrido anidado: filas por fuera, columnas por dentro
        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                suma += datos[i][j];

        return (double)suma / (filas * columnas); // total de celdas
    }

    // Suma TODOS los elementos de UNA fila concreta.
    static int sumarFila(int[][] datos, int fila) {
        var columnas = datos[0].length;
        var suma = 0;

        for (var j = 0; j < columnas; j++)
            suma += datos[fila][j];

        return suma;
    }

    // Suma TODOS los elementos de UNA columna concreta.
    static int sumarColumna(int[][] datos, int columna) {
        var filas = datos.length;
        var suma = 0;

        for (var i = 0; i < filas; i++)
            suma += datos[i][columna];

        return suma;
    }

    // Calcula la suma de cada fila y la muestra como un vector horizontal.
    static void mostrarSumasPorFila(int[][] datos) {
        var filas = datos.length;

        System.out.println("➖ Suma de cada fila:");
        System.out.print("   ");

        for (var i = 0; i < filas; i++)
            System.out.print(String.format("F%s:%-5s", i, sumarFila(datos, i)));
        System.out.println();
    }

    // Calcula la suma de cada columna y la muestra como una lista vertical.
    static void mostrarSumasPorColumna(int[][] datos) {
        var columnas = datos[0].length;

        System.out.println("➖ Suma de cada columna:");

        for (var j = 0; j < columnas; j++)
            System.out.println("   Columna C" + j + ": " + sumarColumna(datos, j));
    }

    // Suma las celdas en posiciones PARES del tablero de ajedrez: la
    // posición (fila, columna) es "par" cuando fila + columna es par.
    static int sumarPosicionesPares(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;
        var suma = 0;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                if ((i + j) % 2 == 0) // casilla blanca del tablero
                    suma += datos[i][j];

        return suma;
    }

    // Suma las celdas en posiciones IMPARES del tablero de ajedrez.
    static int sumarPosicionesImpares(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;
        var suma = 0;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                if ((i + j) % 2 == 1) // casilla negra del tablero
                    suma += datos[i][j];

        return suma;
    }

    // Muestra ambas sumas (pares e impares) y su total de control.
    static void mostrarSumasParesImpares(int[][] datos) {
        var pares = sumarPosicionesPares(datos);
        var impares = sumarPosicionesImpares(datos);

        System.out.println("♟️  Suma por tipo de casilla (tablero de ajedrez):");
        System.out.println("   Posiciones PARES  (i+j par)  : " + pares);
        System.out.println("   Posiciones IMPARES (i+j impar): " + impares);
        System.out.println("   Control (debe ser la media·n): " + (pares + impares));
    }

    // Rota la matriz 90° a la derecha (horaria) y devuelve una MATRIZ NUEVA.
    // La fila i de la original pasa a ser la columna (filas-1-i) del resultado.
    // Ojo: una matriz rectangular rota CAMBIA de dimensiones (5x8 → 8x5).
    static int[][] rotarMatrizDerecha(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;

        // El resultado tiene las dimensiones intercambiadas
        var resultado = new int[columnas][filas];

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                resultado[j][filas - 1 - i] = datos[i][j]; // la fila pasa a columna

        return resultado; // el llamador decide si reasignar (aquí, sí)
    }

    // Búsqueda de un elemento en la matriz: devuelve la posición (fila,
    // columna) donde está, o (-1, -1) si no existe en ninguna celda.
    static Posicion buscarElemento(int[][] datos, int objetivo) {
        var filas = datos.length;
        var columnas = datos[0].length;

        for (var i = 0; i < filas; i++)
            for (var j = 0; j < columnas; j++)
                if (datos[i][j] == objetivo)
                    return new Posicion(i, j); // ¡encontrado!

        return new Posicion(-1, -1); // recorrimos todas las celdas y no estaba
    }

    // Pide un valor a buscar y muestra su posición (o avisa si no está).
    static void buscarElementoInteractivo(int[][] datos) {
        var objetivo = leerEntero("🔍 Valor a buscar: ");
        var posicion = buscarElemento(datos, objetivo);

        if (posicion.fila() == -1)
            System.out.println("   El valor " + objetivo + " NO está en la matriz.");
        else
            System.out.println("   ¡Encontrado! El valor " + objetivo + " está en la fila " + posicion.fila() + ", columna " + posicion.columna() + ".");
    }

    // Genera el INFORME completo llamando a todos los métodos de análisis.
    static void generarInforme(int[][] datos) {
        var filas = datos.length;
        var columnas = datos[0].length;
        var maximo = buscarMaximo(datos);
        var minimo = buscarMinimo(datos);

        System.out.println("\n========== 📋 INFORME DE LA MATRIZ ==========");
        System.out.println("Dimensiones     : " + filas + " filas x " + columnas + " columnas");
        System.out.println("Total de celdas : " + (filas * columnas));
        System.out.println("Máximo          : " + maximo.valor() + " (fila " + maximo.fila() + ", columna " + maximo.columna() + ")");
        System.out.println("Mínimo          : " + minimo.valor() + " (fila " + minimo.fila() + ", columna " + minimo.columna() + ")");
        System.out.println(String.format("Media global    : %.2f", calcularMedia(datos)));
        System.out.println("Suma pares      : " + sumarPosicionesPares(datos));
        System.out.println("Suma impares    : " + sumarPosicionesImpares(datos));

        mostrarSumasPorFila(datos);
        mostrarSumasPorColumna(datos);
        System.out.println("=============================================\n");
    }

    // Lee y valida una opción del menú (entero entre 0 y 10).
    static int leerOpcionMenu() {
        var valido = false;
        var opcion = -1;

        do {
            System.out.println("--- MENÚ ---");
            System.out.println("1. Mostrar matriz");
            System.out.println("2. Buscar máximo");
            System.out.println("3. Buscar mínimo");
            System.out.println("4. Media global");
            System.out.println("5. Suma por filas");
            System.out.println("6. Suma por columnas");
            System.out.println("7. Suma posiciones pares/impares");
            System.out.println("8. Rotar 90° a la derecha");
            System.out.println("9. Buscar un elemento");
            System.out.println("10. Informe completo");
            System.out.println("0. Salir");
            System.out.print("Elige opción: ");

            var entrada = sc.nextLine().trim();

            Integer valor = aEntero(entrada);
            if (valor != null && valor >= 0 && valor <= 10) {
                opcion = valor;
                valido = true;
            } else {
                System.out.println("❌ Entrada no válida. Debes escribir un número del 0 al 10.");
            }
        } while (!valido);

        return opcion;
    }

    // Lee y valida un entero introducido por el usuario (reutilizable).
    static int leerEntero(String mensaje) {
        var valido = false;
        var numero = 0;

        do {
            System.out.print(mensaje);
            var entrada = sc.nextLine().trim();

            Integer valor = aEntero(entrada);
            if (valor != null) {
                numero = valor;
                valido = true;
            } else {
                System.out.println("❌ No es un número entero válido.");
            }
        } while (!valido);

        return numero;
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
