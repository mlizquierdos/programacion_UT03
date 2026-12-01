package recorridosmatriz;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import recorridosmatriz.models.Posicion;
import recorridosmatriz.models.Recorrido;
import recorridosmatriz.models.Verificacion;

// ============================================================================
// 18 recorridos de una matriz, cada uno en SU PROPIO método.
//
// ENUNCIADO: recorrer una matriz jugando con los índices de los dos bucles
// anidados, implementando cada variante como un método independiente:
//
//   Grupo A — RASTER (8): bucles rectos. Un recorrido recto se define con
//     tres decisiones: qué eje es el EXTERNO (2), su dirección (2) y la
//     dirección del INTERNO (2) => 2 x 2 x 2 = 8 combinaciones.
//       1. filas asc   columnas asc      5. filas asc   columnas desc
//       2. filas desc  columnas desc     6. filas desc  columnas asc
//       3. col  asc    filas asc         7. col  asc    filas desc
//       4. col  desc   filas desc        8. col  desc   filas asc
//
//   Grupo B — DIAGONALES (4): una sola diagonal completa, saliendo de una
//     esquina y avanzando en diagonal hasta salir de la matriz.
//       9. izq->der ascendente   (i + j constante, subiendo)
//      10. izq->der descendente  (i - j constante, bajando)
//      11. der->izq ascendente   (i - j constante, subiendo)
//      12. der->izq descendente  (i + j constante, bajando)
//
//   Grupo C — SERPENTINA (4): como el raster, pero la dirección del bucle
//     INTERNO ALTERNA en cada vuelta. Es el recorrido de una impresora, de
//     un tractor arando o de un escáner.
//      13. por filas,    empezando a la izquierda
//      14. por filas,    empezando a la derecha
//      15. por columnas, empezando arriba
//      16. por columnas, empezando abajo
//
//   Grupo D — ESPIRAL (2): se entra por el borde y se avanza hacia el
//     centro girando. El recorrido de matriz por excelencia en exámenes
//     y entrevistas.
//      17. horario
//      18. antihorario
//
// Conceptos UD03/UD01 que ilustra:
//   - int[,] y GetLength(0) / GetLength(1) — tema 3
//   - Dos bucles anidados y cómo sus direcciones cambian el resultado — 3
//   - record Posicion como resultado de un recorrido — 3.3
//   - Un método = un recorrido (SRP); el main solo decide el orden
//   - HashSet<Posicion> para detectar celdas repetidas — tema 2
//   - Matriz cuadrada (5x5): el patrón de cada recorrido se lee de un vistazo
//
// Ejecutar: Run As > Java Application en Eclipse, o mvn compile exec:java
// ============================================================================
public class Main {

    static final int FILAS_MATRIZ = 5;   // nº de filas
    static final int COLUMNAS_MATRIZ = 5; // nº de columnas: matriz cuadrada 5x5
    static final int POR_LINEA = 12;     // cuántos números imprimir por línea

    public static void main(String[] args) {
        // ------------------------------------------------------------
        // CONSTANTES (nada de números sueltos por el código)
        // ------------------------------------------------------------

        // ------------------------------------------------------------
        // PROGRAMA PRINCIPAL
        // ------------------------------------------------------------

        // Matriz de prueba con valores SECUENCIALES (1..25) en orden de lectura:
        // así cada recorrido se lee como una permutación legible y cualquier
        // desviación del orden se ve a simple vista.
        var matriz = new int[FILAS_MATRIZ][COLUMNAS_MATRIZ];
        int valor = 1;
        for (int i = 0; i < FILAS_MATRIZ; i++) {
            for (int j = 0; j < COLUMNAS_MATRIZ; j++) {
                matriz[i][j] = valor++;
            }
        }

        System.out.println("🗺️  Recorridos de una matriz");
        mostrarMatriz(matriz);

        // Catálogo de recorridos: nombre, si debe cubrir TODAS las celdas, y la
        // método que produce el camino. Cada entrada apunta a un método propia.
        Recorrido[] recorridos = {
            // ---- Grupo A: raster (8) ----
            new Recorrido("01. Raster: filas ↑, columnas ↑",          true,  Main::rasterFilasAscColumnasAsc),
            new Recorrido("02. Raster: filas ↓, columnas ↓",          true,  Main::rasterFilasDescColumnasDesc),
            new Recorrido("03. Raster: columnas ↑, filas ↑",          true,  Main::rasterColumnasAscFilasAsc),
            new Recorrido("04. Raster: columnas ↓, filas ↓",          true,  Main::rasterColumnasDescFilasDesc),
            new Recorrido("05. Raster: filas ↑, columnas ↓",          true,  Main::rasterFilasAscColumnasDesc),
            new Recorrido("06. Raster: filas ↓, columnas ↑",          true,  Main::rasterFilasDescColumnasAsc),
            new Recorrido("07. Raster: columnas ↑, filas ↓",          true,  Main::rasterColumnasAscFilasDesc),
            new Recorrido("08. Raster: columnas ↓, filas ↑",          true,  Main::rasterColumnasDescFilasAsc),

            // ---- Grupo B: diagonales (4) — solo UNA diagonal ----
            new Recorrido("09. Diagonal izq→der ascendente",          false, Main::diagonalIzqDerAscendente),
            new Recorrido("10. Diagonal izq→der descendente",         false, Main::diagonalIzqDerDescendente),
            new Recorrido("11. Diagonal der→izq ascendente",          false, Main::diagonalDerIzqAscendente),
            new Recorrido("12. Diagonal der→izq descendente",         false, Main::diagonalDerIzqDescendente),

            // ---- Grupo C: serpentina (4) — el interno ALTERNA ----
            new Recorrido("13. Serpentina por filas, inicio izq.",    true,  Main::serpentinaFilasInicioIzquierda),
            new Recorrido("14. Serpentina por filas, inicio der.",    true,  Main::serpentinaFilasInicioDerecha),
            new Recorrido("15. Serpentina por columnas, inicio arr.", true,  Main::serpentinaColumnasInicioArriba),
            new Recorrido("16. Serpentina por columnas, inicio abj.", true,  Main::serpentinaColumnasInicioAbajo),

            // ---- Grupo D: espiral (2) — del borde al centro ----
            new Recorrido("17. Espiral hacia dentro, horario",        true,  Main::espiralHorario),
            new Recorrido("18. Espiral hacia dentro, antihorario",    true,  Main::espiralAntihorario)
        };

        // Ejecutamos los 18 y comprobamos cada uno: sin celdas repetidas, sin
        // celdas fuera de límites y (en los que lo prometen) cobertura completa.
        int fallos = 0;

        for (Recorrido recorrido : recorridos) {
            var camino = recorrido.obtener().apply(matriz); // ejecutamos el método guardado
            var verificacion = verificarCamino(camino, matriz, recorrido.cubreTodo());
            var ok = verificacion.ok();

            if (!ok) {
                fallos++;
            }

            System.out.println();
            System.out.println("── " + recorrido.nombre() + " ──");
            System.out.println("   Celdas: " + camino.size() + "   " + (ok ? "✅ correcto" : "❌ " + verificacion.motivo()));

            // Secuencia de VALORES visitados: como son 1..25 en orden de lectura,
            // el número indica la celda original sin necesidad de escribir (fila,col)
            imprimirCamino(camino, matriz, POR_LINEA);
        }

        System.out.println();
        System.out.println(fallos == 0
            ? "🏁 Los 18 recorridos completados sin errores."
            : "🏁 Terminado con " + fallos + " fallo(s).");
    }


    // ------------------------------------------------------------
    // GRUPO A — RASTER (8)
    // ------------------------------------------------------------
    // Los 8 se parecen en todo salvo en tres decisiones: cuál es el bucle
    // EXTERNO (filas o columnas), hacia dónde va y hacia dónde va el INTERNO.
    // Esa es la lección: con el mismo código, cambiando tres índices, salen ocho
    // comportamientos distintos.

    // 01. Externo = filas ↑, interno = columnas ↑. El recorrido "natural".

    static List<Posicion> rasterFilasAscColumnasAsc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 02. Externo = filas ↓, interno = columnas ↓. Exactamente al revés:
    // se empieza por la última celda de la matriz.
    static List<Posicion> rasterFilasDescColumnasDesc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = filas - 1; i >= 0; i--) {
            for (int j = columnas - 1; j >= 0; j--) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 03. Externo = columnas ↑, interno = filas ↑.
    // OJO: el recorrido es el MISMO CONJUNTO de celdas que el 01, pero en otro
    // orden: aquí se avanza columna a columna (por columnas), no fila a fila.
    static List<Posicion> rasterColumnasAscFilasAsc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = 0; j < columnas; j++) {
            for (int i = 0; i < filas; i++) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 04. Externo = columnas ↓, interno = filas ↓.
    static List<Posicion> rasterColumnasDescFilasDesc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = columnas - 1; j >= 0; j--) {
            for (int i = filas - 1; i >= 0; i--) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 05. Externo = filas ↑, interno = columnas ↓.
    // Cada fila se lee de derecha a izquierda (empieza por la última columna).
    static List<Posicion> rasterFilasAscColumnasDesc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = 0; i < filas; i++) {
            for (int j = columnas - 1; j >= 0; j--) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 06. Externo = filas ↓, interno = columnas ↑. El "al contrario" del 05.
    static List<Posicion> rasterFilasDescColumnasAsc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = filas - 1; i >= 0; i--) {
            for (int j = 0; j < columnas; j++) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 07. Externo = columnas ↑, interno = filas ↓.
    static List<Posicion> rasterColumnasAscFilasDesc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = 0; j < columnas; j++) {
            for (int i = filas - 1; i >= 0; i--) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // 08. Externo = columnas ↓, interno = filas ↑. El "al contrario" del 07.
    static List<Posicion> rasterColumnasDescFilasAsc(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = columnas - 1; j >= 0; j--) {
            for (int i = 0; i < filas; i++) {
                camino.add(new Posicion(i, j));
            }
        }

        return camino;
    }

    // ------------------------------------------------------------
    // GRUPO B — DIAGONALES (4)
    // ------------------------------------------------------------
    // Aquí ya no hay dos bucles anidados: hay UN bucle while que avanza en las
    // dos direcciones a la vez (una fila para arriba/abajo y una columna para
    // el lado contrario). Se sale de la matriz cuando uno de los dos índices
    // se queda fuera, y ahí termina el bucle.

    // 09. Izq→der ascendente: se sale por la esquina INFERIOR IZQUIERDA y se
    // sube hacia la derecha. i + j queda constante (diagonal secundaria /).
    static List<Posicion> diagonalIzqDerAscendente(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int i = filas - 1; // fila inicial: abajo del todo
        int j = 0;         // columna inicial: a la izquierda del todo

        while (i >= 0 && j < columnas) {
            camino.add(new Posicion(i, j));
            i--; // subir
            j++; // avanzar a la derecha
        }

        return camino;
    }

    // 10. Izq→der descendente: se sale por la esquina SUPERIOR IZQUIERDA y se
    // baja hacia la derecha. i - j queda constante (diagonal principal \).
    static List<Posicion> diagonalIzqDerDescendente(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < filas && j < columnas) {
            camino.add(new Posicion(i, j));
            i++; // bajar
            j++; // avanzar a la derecha
        }

        return camino;
    }

    // 11. Der→izq ascendente: se sale por la esquina INFERIOR DERECHA y se
    // sube hacia la izquierda. i - j queda constante (diagonal principal \).
    static List<Posicion> diagonalDerIzqAscendente(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int i = filas - 1;
        int j = columnas - 1;

        while (i >= 0 && j >= 0) {
            camino.add(new Posicion(i, j));
            i--; // subir
            j--; // avanzar a la izquierda
        }

        return camino;
    }

    // 12. Der→izq descendente: se sale por la esquina SUPERIOR DERECHA y se
    // baja hacia la izquierda. i + j queda constante (diagonal secundaria /).
    static List<Posicion> diagonalDerIzqDescendente(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int i = 0;
        int j = columnas - 1;

        while (i < filas && j >= 0) {
            camino.add(new Posicion(i, j));
            i++; // bajar
            j--; // avanzar a la izquierda
        }

        return camino;
    }

    // ------------------------------------------------------------
    // GRUPO C — SERPENTINA (4)
    // ------------------------------------------------------------
    // Mismo esqueleto que el raster, con UNA sola diferencia: dentro del bucle
    // externo, el bucle interno cambia de dirección cuando el índice externo es
    // impar. Esa alternancia es lo que produce el zigzag.

    // 13. Por filas, empezando a la izquierda: fila 0 izq→der, fila 1 der→izq...
    static List<Posicion> serpentinaFilasInicioIzquierda(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = 0; i < filas; i++) {
            if (i % 2 == 0) {
                // Filas pares (0, 2, 4...): de izquierda a derecha
                for (int j = 0; j < columnas; j++) {
                    camino.add(new Posicion(i, j));
                }
            } else {
                // Filas impares (1, 3, 5...): de derecha a izquierda
                for (int j = columnas - 1; j >= 0; j--) {
                    camino.add(new Posicion(i, j));
                }
            }
        }

        return camino;
    }

    // 14. Por filas, empezando a la derecha: el mismo recorrido con la
    // paridad INVERTIDA (ahora son las pares las que van der→izq).
    static List<Posicion> serpentinaFilasInicioDerecha(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int i = 0; i < filas; i++) {
            if (i % 2 == 0) {
                for (int j = columnas - 1; j >= 0; j--) {
                    camino.add(new Posicion(i, j));
                }
            } else {
                for (int j = 0; j < columnas; j++) {
                    camino.add(new Posicion(i, j));
                }
            }
        }

        return camino;
    }

    // 15. Por columnas, empezando arriba: columna 0 arriba→abajo,
    // columna 1 abajo→arriba... El zigzag girado 90 grados.
    static List<Posicion> serpentinaColumnasInicioArriba(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = 0; j < columnas; j++) {
            if (j % 2 == 0) {
                // Columnas pares: de arriba hacia abajo
                for (int i = 0; i < filas; i++) {
                    camino.add(new Posicion(i, j));
                }
            } else {
                // Columnas impares: de abajo hacia arriba
                for (int i = filas - 1; i >= 0; i--) {
                    camino.add(new Posicion(i, j));
                }
            }
        }

        return camino;
    }

    // 16. Por columnas, empezando abajo: paridad invertida respecto a la 15.
    static List<Posicion> serpentinaColumnasInicioAbajo(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        for (int j = 0; j < columnas; j++) {
            if (j % 2 == 0) {
                for (int i = filas - 1; i >= 0; i--) {
                    camino.add(new Posicion(i, j));
                }
            } else {
                for (int i = 0; i < filas; i++) {
                    camino.add(new Posicion(i, j));
                }
            }
        }

        return camino;
    }

    // ------------------------------------------------------------
    // GRUPO D — ESPIRAL (2)
    // ------------------------------------------------------------
    // Se mantiene un "marco" vivo con cuatro límites: arriba, abajo, izquierda
    // y derecha. En cada vuelta se consume un borde entero y se estrecha el
    // marco. Los dos ifs con guardia (arriba<=abajo y izquierda<=derecha) son
    // lo que evita repetir celdas cuando ya queda una sola fila o una sola
    // columna: sin ellos se recorre el borde dos veces.

    // 17. Horario: fila superior izq→der, columna derecha arriba→abajo,
    // fila inferior der→izq, columna izquierda abajo→arriba, y se repite.
    static List<Posicion> espiralHorario(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int arriba = 0;
        int abajo = filas - 1;
        int izquierda = 0;
        int derecha = columnas - 1;

        while (arriba <= abajo && izquierda <= derecha) {
            // Borde superior: de izquierda a derecha
            for (int j = izquierda; j <= derecha; j++) {
                camino.add(new Posicion(arriba, j));
            }
            arriba++; // ese borde ya está consumido

            // Borde derecho: de arriba hacia abajo
            for (int i = arriba; i <= abajo; i++) {
                camino.add(new Posicion(i, derecha));
            }
            derecha--;

            // Guardia: si ya no queda fila inferior, no hay nada que recorrer
            if (arriba <= abajo) {
                for (int j = derecha; j >= izquierda; j--) {
                    camino.add(new Posicion(abajo, j));
                }
                abajo--;
            }

            // Guardia: si ya no queda columna izquierda, no hay nada que recorrer
            if (izquierda <= derecha) {
                for (int i = abajo; i >= arriba; i--) {
                    camino.add(new Posicion(i, izquierda));
                }
                izquierda++;
            }
        }

        return camino;
    }

    // 18. Antihorario: se gira en sentido contrario. Mismo marco, pero se
    // consume primero la columna izquierda en vez de la fila superior.
    static List<Posicion> espiralAntihorario(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;
        List<Posicion> camino = new ArrayList<>();

        int arriba = 0;
        int abajo = filas - 1;
        int izquierda = 0;
        int derecha = columnas - 1;

        while (arriba <= abajo && izquierda <= derecha) {
            // Borde izquierdo: de arriba hacia abajo
            for (int i = arriba; i <= abajo; i++) {
                camino.add(new Posicion(i, izquierda));
            }
            izquierda++;

            // Borde inferior: de izquierda a derecha
            for (int j = izquierda; j <= derecha; j++) {
                camino.add(new Posicion(abajo, j));
            }
            abajo--;

            // Guardia: si ya no queda columna derecha, no hay nada que recorrer
            if (izquierda <= derecha) {
                for (int i = abajo; i >= arriba; i--) {
                    camino.add(new Posicion(i, derecha));
                }
                derecha--;
            }

            // Guardia: si ya no queda fila superior, no hay nada que recorrer
            if (arriba <= abajo) {
                for (int j = derecha; j >= izquierda; j--) {
                    camino.add(new Posicion(arriba, j));
                }
                arriba++;
            }
        }

        return camino;
    }

    // ------------------------------------------------------------
    // FUNCIONES AUXILIARES
    // ------------------------------------------------------------

    // verificarCamino: la comprobación automática de los 18 recorridos.
    // Devuelve si el camino es válido y, si no lo es, el primer motivo.
    // Un recorrido es válido cuando:
    //   - ninguna celda se sale de los límites de la matriz
    //   - ninguna celda se visita dos veces
    //   - si cubreTodo, se visitan las filas x columnas celdas
    static Verificacion verificarCamino(List<Posicion> camino, int[][] matriz, boolean debeCubrirTodo) {
        int filas = matriz.length;
        int columnas = matriz[0].length;

        // Set<Posicion> aprovecha la igualdad POR VALOR de los records:
        // add() devuelve false si la posición ya estaba, y ahí tenemos el fallo.
        Set<Posicion> vistas = new HashSet<>();

        for (Posicion p : camino) {
            if (p.fila() < 0 || p.fila() >= filas || p.columna() < 0 || p.columna() >= columnas) {
                return new Verificacion(false, "celda fuera de límites " + p);
            }

            if (!vistas.add(p)) {
                return new Verificacion(false, "celda repetida " + p);
            }
        }

        if (debeCubrirTodo && vistas.size() != filas * columnas) {
            return new Verificacion(false, "solo " + vistas.size() + " de " + (filas * columnas) + " celdas");
        }

        return new Verificacion(true, "ok");
    }

    // imprimirCamino: pinta la secuencia de VALORES visitados, en varias
    // líneas para que no se corte por el ancho de la consola.
    static void imprimirCamino(List<Posicion> camino, int[][] matriz, int porLinea) {
        for (int p = 0; p < camino.size(); p += porLinea) {
            List<String> trozo = new ArrayList<>();
            int fin = Math.min(p + porLinea, camino.size());

            for (int q = p; q < fin; q++) {
                Posicion celda = camino.get(q);
                trozo.add(String.format("%2d", matriz[celda.fila()][celda.columna()]));
            }

            System.out.println("      " + String.join(" ", trozo));
        }
    }

    // mostrarMatriz: tabla con los índices de fila y columna, para poder
    // localizar cualquier celda sin contar a mano.
    static void mostrarMatriz(int[][] matriz) {
        int filas = matriz.length;
        int columnas = matriz[0].length;

        System.out.println("\n--- Matriz de prueba (" + filas + "x" + columnas + ") ---");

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

        System.out.println("\nCada número es la celda en orden de lectura:");
        System.out.println("valor 1 = (0,0), valor 5 = (0,4), valor 6 = (1,0), etc.");
    }
}
