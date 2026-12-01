package matricesescalonadas;

import java.util.Random;

// ============================================================
// 12. Matrices rectangulares y escalonadas
//
// En Java toda matriz es un ARRAY DE ARRAYS (int[][]):
//   - Rectangular: todas las filas miden lo mismo (new int[4][5])
//   - Escalonada:  cada fila se crea por separado (new int[4][])
// ============================================================
public class Main {

    private static final Random rdm = new Random();

    public static void main(String[] args) {
        // Matriz Rectangular: 4 filas x 5 columnas
        var matrizRectangular = new int[4][5];

        // Valores aleatorios
        for (var i = 0; i < matrizRectangular.length; i++) {
            for (var j = 0; j < matrizRectangular[0].length; j++) {
                matrizRectangular[i][j] = rdm.nextInt(0, 10); // Valores aleatorios entre 0 y 9
            }
        }

        System.out.println("Matriz Rectangular");
        // Cuidado con length: matriz.length son las FILAS y matriz[0].length las COLUMNAS
        System.out.println("Matriz A " + matrizRectangular.length + "x" + matrizRectangular[0].length);
        System.out.println("Matriz A total de elementos: " + matrizRectangular.length * matrizRectangular[0].length);

        // La imprimimos
        for (var i = 0; i < matrizRectangular.length; i++) {
            for (var j = 0; j < matrizRectangular[0].length; j++) {
                System.out.print(matrizRectangular[i][j] + " ");
            }
            System.out.println();
        }

        // Matriz Escalada -- Array de arrays
        // El primer array es el numero de filas
        var matrizEscalada = new int[4][];

        // Por cada fila, indicamos el numero de columnas
        for (var i = 0; i < matrizEscalada.length; i++) {
            matrizEscalada[i] = new int[i + 1];
        }

        // La inicializamos
        for (int i = 0; i < matrizEscalada.length; i++) {
            for (int j = 0; j < matrizEscalada[i].length; j++) {
                matrizEscalada[i][j] = rdm.nextInt(0, 10);
            }
        }

        System.out.println("Matriz Escalada");

        // La dimensión de cada fila
        for (var i = 0; i < matrizEscalada.length; i++) {
            System.out.println("Fila " + i + " tiene " + matrizEscalada[i].length + " columnas");
        }

        // La imprimimos
        for (var i = 0; i < matrizEscalada.length; i++) {
            for (var j = 0; j < matrizEscalada[i].length; j++) {
                System.out.print(matrizEscalada[i][j] + " ");
            }
            System.out.println();
        }
    }
}
