package pasoreferencia;

import java.util.Arrays;

// ============================================================
// 05. Paso de arrays a métodos, reemplazo, redimensionado y final
//
// Demostración CONCEPTUAL de cómo se pasan los arrays (vectores
// y matrices) a los métodos. Se ve la diferencia entre tocar el
// CONTENIDO (afecta al original) y REASIGNAR el parámetro (se
// pierde), cómo hacer que un método REEMPLACE el array (devolviéndolo),
// cómo redimensionar y el modificador final (solo lectura).
//
// En Java TODO se pasa por valor: con un array, lo que se copia
// es la REFERENCIA (la "dirección"), no los datos.
//
// Conceptos UD03 que repasa:
//   - Array = objeto (tipo de referencia): el contenido se comparte — 2.3
//   - Reasignar el parámetro NO cambia el original — 2.3.4
//   - Devolver el array nuevo y asignarlo en el llamador — 2.3.5
//   - Arrays.copyOf para redimensionar vectores — 2.6
//   - Redimensionar matrices a mano (crear y copiar) — 3.6
//   - final: el parámetro no se puede reasignar — 2.3.6
// ============================================================
public class Main {

    public static void main(String[] args) {
        System.out.println("🔬 Demostración: paso de arrays a métodos\n");

        demostrarContenidoSeComparte();
        demostrarReasignacionSePierde();
        demostrarReemplazoDevolviendo();
        demostrarRedimensionarVector();
        demostrarRedimensionarMatriz();
        demostrarFinalVector();
        demostrarFinalMatriz();

        System.out.println("\n✅ Demostración completada. ¡Hasta luego!");
    }

    // ------------------------------------------------------------
    // 1. CONTENIDO: el array es un objeto, así que el contenido se
    //    COMPARTE. Cambiar un elemento dentro del método cambia
    //    también el original (misma "caja" en memoria).
    // ------------------------------------------------------------
    static void demostrarContenidoSeComparte() {
        System.out.println("=== 1. El contenido se comparte (tipo de referencia) ===");

        int[] vector = {10, 20, 30};
        System.out.println("   Antes    : " + Arrays.toString(vector));

        modificarContenido(vector); // toca los elementos del MISMO array

        System.out.println("   Después  : " + Arrays.toString(vector));
        System.out.println("   → El original CAMBIÓ: el método y main comparten el mismo array.\n");
    }

    // Duplica el valor de cada elemento. Modifica el array original porque
    // recibe una copia de la REFERENCIA a la misma "caja" de memoria.
    static void modificarContenido(int[] datos) {
        for (int i = 0; i < datos.length; i++)
            datos[i] *= 2;
    }

    // ------------------------------------------------------------
    // 2. REASIGNAR el parámetro: si el método solo REASIGNA su
    //    parámetro (apunta a otro array), el original NO cambia.
    //    El parámetro es una COPIA de la referencia.
    // ------------------------------------------------------------
    static void demostrarReasignacionSePierde() {
        System.out.println("=== 2. Reasignar el parámetro: el original NO cambia ===");

        int[] vector = {1, 2, 3};
        System.out.println("   Antes    : " + Arrays.toString(vector));

        reasignar(vector); // dentro apunta a otro array

        System.out.println("   Después  : " + Arrays.toString(vector));
        System.out.println("   → El original NO cambió: solo se movió la copia local de la referencia.\n");
    }

    // Apunta el parámetro a un array NUEVO. Como el parámetro es una copia
    // de la referencia, la variable del llamador sigue apuntando al viejo.
    static void reasignar(int[] datos) {
        datos = new int[] {999, 888, 777}; // se pierde al salir del método
    }

    // ------------------------------------------------------------
    // 3. REEMPLAZAR el array: Java no tiene "ref", así que el método
    //    DEVUELVE el array nuevo y es el llamador quien lo asigna.
    // ------------------------------------------------------------
    static void demostrarReemplazoDevolviendo() {
        System.out.println("=== 3. Reemplazar devolviendo el array: el original SÍ cambia ===");

        int[] vector = {1, 2, 3};
        System.out.println("   Antes    : " + Arrays.toString(vector));

        vector = reemplazar(vector); // la reasignación la hace el llamador

        System.out.println("   Después  : " + Arrays.toString(vector));
        System.out.println("   → El original CAMBIÓ: main ha guardado en su variable el array devuelto.\n");
    }

    // Crea y devuelve un array nuevo. No toca el que recibe: el llamador
    // decide si se queda con el nuevo (variable = reemplazar(variable)).
    static int[] reemplazar(int[] datos) {
        return new int[] {999, 888, 777};
    }

    // ------------------------------------------------------------
    // 4. REDIMENSIONAR un vector: length es de solo lectura, así que
    //    se crea un array nuevo. Arrays.copyOf hace ese trabajo y
    //    DEVUELVE el array nuevo: hay que asignar el resultado.
    // ------------------------------------------------------------
    static void demostrarRedimensionarVector() {
        System.out.println("=== 4. Redimensionar un vector (Arrays.copyOf) ===");

        int[] vector = {10, 20, 30, 40};
        System.out.println("   Original (" + vector.length + "): " + Arrays.toString(vector));

        // Ampliar: crea array de 6, copia los 4 viejos y los nuevos quedan en 0
        vector = Arrays.copyOf(vector, 6);
        vector[4] = 50;
        vector[5] = 60;
        System.out.println("   Ampliado (" + vector.length + "): " + Arrays.toString(vector));

        // Reducir: crea array de 2 y copia solo los 2 primeros; el resto se pierde
        vector = Arrays.copyOf(vector, 2);
        System.out.println("   Reducido (" + vector.length + "): " + Arrays.toString(vector));
        System.out.println("   → copyOf crea un array nuevo, copia lo que cabe y lo devuelve: vector = Arrays.copyOf(...).\n");
    }

    // ------------------------------------------------------------
    // 5. REDIMENSIONAR una matriz: Arrays.copyOf solo copiaría las
    //    referencias de las filas, así que se hace a mano: se crea
    //    la matriz nueva y se copia lo que cabe.
    // ------------------------------------------------------------
    static void demostrarRedimensionarMatriz() {
        System.out.println("=== 5. Redimensionar una matriz (a mano) ===");

        int[][] matriz = {{1, 2, 3}, {4, 5, 6}};
        System.out.println("   Original (" + matriz.length + "x" + matriz[0].length + "):");
        imprimirMatriz(matriz);

        int[][] ampliada = redimensionarMatriz(matriz, 3, 4); // 2x3 → 3x4
        System.out.println("   Ampliada (" + ampliada.length + "x" + ampliada[0].length + "):");
        imprimirMatriz(ampliada);

        System.out.println("   → Se crea la matriz nueva y se copia el solape; el resto queda en 0.\n");
    }

    // Devuelve una matriz NUEVA de filas x columnas copiando el solape con la
    // original. Las posiciones fuera del solape quedan a 0 (valor por defecto).
    static int[][] redimensionarMatriz(int[][] datos, int filas, int columnas) {
        int[][] resultado = new int[filas][columnas];

        // Copiar solo el solape (lo que sobre en filas o columnas no se copia)
        int filasCopiar = Math.min(datos.length, filas);
        int columnasCopiar = Math.min(datos[0].length, columnas);

        for (int i = 0; i < filasCopiar; i++)
            for (int j = 0; j < columnasCopiar; j++)
                resultado[i][j] = datos[i][j];

        return resultado; // el llamador decide si reasignar
    }

    // ------------------------------------------------------------
    // 6. PARÁMETRO final en un vector: el método puede leer los
    //    elementos, pero no puede reasignar el parámetro (error de
    //    compilación). Ojo: final protege la VARIABLE, no el contenido.
    // ------------------------------------------------------------
    static void demostrarFinalVector() {
        System.out.println("=== 6. Parámetro final en un vector (variable no reasignable) ===");

        int[] vector = {5, 15, 25, 35};
        System.out.println("   Vector      : " + Arrays.toString(vector));
        System.out.println("   Suma (final): " + sumarContenido(vector));
        System.out.println("   → final prohíbe REASIGNAR el parámetro: deja claro que el método solo lee.\n");
    }

    // Recibe el vector como final: el parámetro no se puede reasignar.
    // Si lo intentas, el compilador protesta. Los elementos NO quedan
    // protegidos: escribir datos[0] compilaría (por eso hay que cumplir
    // la promesa de lectura).
    static int sumarContenido(final int[] datos) {
        int suma = 0;

        for (int i = 0; i < datos.length; i++)
            suma += datos[i]; // leer SÍ está permitido

        // datos = new int[0];   // ❌ ERROR de compilación: el parámetro es final
        // datos[0] = 100;       // ⚠️ compila y CAMBIA el array: final no protege los elementos

        return suma;
    }

    // ------------------------------------------------------------
    // 7. PARÁMETRO final en una matriz: misma regla, aquí sobre un
    //    array de arrays.
    // ------------------------------------------------------------
    static void demostrarFinalMatriz() {
        System.out.println("=== 7. Parámetro final en una matriz (variable no reasignable) ===");

        int[][] matriz = {{1, 2, 3}, {4, 5, 6}};
        System.out.println("   Matriz:");
        imprimirMatriz(matriz);
        System.out.println("   Suma (final): " + sumarMatriz(matriz));
        System.out.println("   → en matrices la misma regla: el parámetro no se puede reasignar.\n");
    }

    // Suma todos los elementos de la matriz recibida como final.
    static int sumarMatriz(final int[][] datos) {
        int suma = 0;

        for (int i = 0; i < datos.length; i++)
            for (int j = 0; j < datos[i].length; j++)
                suma += datos[i][j];

        return suma;
    }

    // ------------------------------------------------------------
    // Auxiliares de presentación
    // ------------------------------------------------------------

    // Imprime una matriz con etiquetas de fila (F0..) y columna (C0..).
    static void imprimirMatriz(int[][] datos) {
        int filas = datos.length;
        int columnas = datos[0].length;

        System.out.print("        "); // deja sitio para la etiqueta de fila
        for (int j = 0; j < columnas; j++)
            System.out.printf("%5s", "C" + j);
        System.out.println();

        for (int i = 0; i < filas; i++) {
            System.out.print("   F" + i + "   ");
            for (int j = 0; j < columnas; j++)
                System.out.printf("%5d", datos[i][j]);
            System.out.println();
        }
    }
}
