package vectoranalizador;

import java.util.Random;
import java.util.Scanner;

// ============================================================
//
// Ejercicio INTEGRADOR de arrays 1D (resumen del punto): recorrer
// el vector en ascendente y descendente, buscar máximo y mínimo,
// calcular la media, sumar los elementos, buscar un elemento,
// comprobar si es capicúa, invertirlo, clonarlo, comparar dos
// vectores, sumar posiciones pares/impares y rotar el vector —
// cada operación en SU PROPIO método (SRP).
//
// Conceptos UD03 que repasa:
//   - int[] y recorrido con for — 2.2
//   - .length y acceso por índice — 2.2
//   - Búsqueda lineal (devuelve índice o -1) — 2.8
//   - Capicúa e invertir: extremos hacia el centro (dos punteros) — 2.2
//   - Copia profunda con clonación manual — 2.3.7
//   - Identidad (==) vs. igualdad de contenido en arrays — 2.3
//   - Posiciones pares/impares con el operador % — 2.2
//   - Rotación: recorrido desplazado con módulo — 2.2
//   - Paso de un array a métodos (se copia la referencia) — 2.3
// ============================================================

public class Main {

    static final int TAM_DEFAULT = 20; // número de lecturas del sensor
    static final int LECTURA_MIN = 10; // lectura mínima simulada
    static final int LECTURA_MAX = 99; // lectura máxima simulada

    private static final Scanner sc = new Scanner(System.in);
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        System.out.println("📡 Analizador de lecturas de sensores");
        System.out.println("Generando " + TAM_DEFAULT + " lecturas aleatorias entre " + LECTURA_MIN + " y " + LECTURA_MAX + "...");

        // Generar el array de lecturas y mostrarlo tal cual
        var lecturas = generarLecturas(TAM_DEFAULT, LECTURA_MIN, LECTURA_MAX);
        System.out.println("\n--- Lecturas iniciales ---");
        mostrarAscendente(lecturas);

        // Bucle principal con menú hasta que el usuario salga
        var salir = false;

        do {
            var opcion = leerOpcionMenu();

            switch (opcion) {
                case 1:
                    mostrarAscendente(lecturas);
                    break;

                case 2:
                    mostrarDescendente(lecturas);
                    break;

                case 3:
                    var indiceMax = buscarIndiceMaximo(lecturas);
                    System.out.println("📈 Máximo: " + lecturas[indiceMax] + " (posición " + indiceMax + ")");
                    break;

                case 4:
                    var indiceMin = buscarIndiceMinimo(lecturas);
                    System.out.println("📉 Mínimo: " + lecturas[indiceMin] + " (posición " + indiceMin + ")");
                    break;

                case 5:
                    System.out.println(String.format("📊 Media: %.2f", calcularMedia(lecturas)));
                    break;

                case 6:
                    System.out.println("🧮 Suma de los " + lecturas.length + " elementos: " + sumarElementos(lecturas));
                    break;

                case 7:
                    buscarElementoInteractivo(lecturas);
                    break;

                case 8:
                    generarInforme(lecturas);
                    break;

                case 9:
                    demostrarCapicua(lecturas);
                    break;

                case 10:
                    demostrarInversion(lecturas);
                    break;

                case 11:
                    demostrarCopiasYComparacion(lecturas);
                    break;

                case 12:
                    mostrarSumasParesImpares(lecturas);
                    break;

                case 13:
                    lecturas = demostrarRotacion(lecturas);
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

    // Genera un array de "lecturas" con valores aleatorios en [min..max].

    static int[] generarLecturas(int cantidad, int min, int max) {
        var datos = new int[cantidad];

        // nextInt(min, max) es exclusivo en el máximo: se suma 1 para incluirlo
        for (var i = 0; i < datos.length; i++)
            datos[i] = rnd.nextInt(min, max + 1);

        return datos;
    }

    // Muestra el vector recorriéndolo en ORDEN ASCENDENTE de índice (0 → length-1).
    static void mostrarAscendente(int[] datos) {
        System.out.println("➡️  Ascendente (de la primera a la última posición):");
        System.out.print("   ");

        for (var i = 0; i < datos.length; i++)
            System.out.print(String.format("[%s]=%3s  ", i, datos[i]));

        System.out.println();
    }

    // Muestra el vector recorriéndolo en ORDEN DESCENDENTE (length-1 → 0).
    static void mostrarDescendente(int[] datos) {
        System.out.println("⬅️  Descendente (de la última a la primera posición):");
        System.out.print("   ");

        // El bucle arranca en el último índice y va restando hasta 0
        for (var i = datos.length - 1; i >= 0; i--)
            System.out.print(String.format("[%s]=%3s  ", i, datos[i]));

        System.out.println();
    }

    // Devuelve el ÍNDICE donde está el valor máximo (bucle con guarda).
    static int buscarIndiceMaximo(int[] datos) {
        var indiceMax = 0; // suponemos que el mayor está en el 0

        for (var i = 1; i < datos.length; i++)
            if (datos[i] > datos[indiceMax])
                indiceMax = i;

        return indiceMax;
    }

    static int buscarMaximoElemento(int[] datos) {
        var maximo = datos[0]; // suponemos que el mayor está en el 0
        // El máximo si puedo sacarlo con un for-each porque lo recorro 
        // ascendentemente
        for (var dato : datos)
            if (dato > maximo)
                maximo = dato;

        return maximo;
    }

    // Devuelve el ÍNDICE donde está el valor mínimo (bucle con guarda).
    static int buscarIndiceMinimo(int[] datos) {
        var indiceMin = 0; // suponemos que el menor está en el 0

        for (var i = 1; i < datos.length; i++)
            if (datos[i] < datos[indiceMin])
                indiceMin = i;
    
    
        return indiceMin;
    }

    static int buscarMinimoElemento(int[] datos) {
        var minimo = datos[0]; // suponemos que el menor está en el 0
        // El mínimo si puedo sacarlo con un for-each porque lo recorro 
        // ascendentemente
        for (var dato : datos)
            if (dato < minimo)
                minimo = dato;
    
        // Y haciéndolo con for, con comentarios
        /*for(var i =0; i<datos.length; i++)
            if(datos[i]<minimo)
                minimo = datos[i];*/

        return minimo;
    }

    // Calcula la MEDIA aritmética acumulando la suma en un acumulador.
    static double calcularMedia(int[] datos) {
        var suma = 0;

        for (var dato : datos)
            suma += dato;

        return (double)suma / datos.length;
    }

    // Suma TODOS los elementos del vector (acumulador).
    static int sumarElementos(int[] datos) {
        var suma = 0;
    
        for (var dato : datos)
            suma += dato;

        return suma;
    }

    // Búsqueda LINEAL: devuelve el primer ÍNDICE donde está el objetivo, o -1 si no existe.
    static int buscarElemento(int[] datos, int objetivo) {
        for (var i = 0; i < datos.length; i++)
            if (datos[i] == objetivo)
                return i; // ¡encontrado!

        return -1; // recorrimos todo y no estaba
    }

    // Pide un valor a buscar y muestra el resultado de la búsqueda lineal.
    static void buscarElementoInteractivo(int[] datos) {
        var objetivo = leerEntero("🔍 Valor a buscar: ");
        var indice = buscarElemento(datos, objetivo);

        if (indice == -1)
            System.out.println("   El valor " + objetivo + " NO está en el vector.");
        else
            System.out.println("   ¡Encontrado! El valor " + objetivo + " está en la posición " + indice + ".");
    }

    // Genera el INFORME completo llamando a todos los métodos de análisis.
    static void generarInforme(int[] datos) {
        var indiceMax = buscarIndiceMaximo(datos);
        var indiceMin = buscarIndiceMinimo(datos);

        System.out.println("\n========== 📋 INFORME DE LECTURAS ==========");
        System.out.println("Total de lecturas : " + datos.length);
        System.out.println("Suma              : " + sumarElementos(datos));
        System.out.println(String.format("Media             : %.2f", calcularMedia(datos)));
        System.out.println("Máximo            : " + datos[indiceMax] + " (posición " + indiceMax + ")");
        System.out.println("Mínimo            : " + datos[indiceMin] + " (posición " + indiceMin + ")");

        // Máximo y mínimo también con for-each (devuelven el VALOR, no el índice)
        System.out.println("Máximo (for-each)  : " + buscarMaximoElemento(datos));
        System.out.println("Mínimo (for-each)  : " + buscarMinimoElemento(datos));

        // Dato extra: cuántas lecturas superan la media (aplicando CalcularMedia)
        var media = calcularMedia(datos);
        var sobreMedia = contarMayoresQue(datos, media);
        System.out.println("Sobre la media    : " + sobreMedia + " de " + datos.length + " lecturas");
        System.out.println("=============================================\n");
    }

    // Cuenta cuántos elementos superan un umbral dado (filtro con contador).
    static int contarMayoresQue(int[] datos, double umbral) {
        var contador = 0;

        for (var i = 0; i < datos.length; i++)
            if (datos[i] > umbral)
                contador++;

        return contador;
    }

    // Comprueba si el vector es CAPICÚA: se lee igual de izquierda a derecha
    // que de derecha a izquierda. Compara los extremos hacia el centro con
    // dos índices que convergen; basta un desajuste para descartar.
    static boolean esCapicua(int[] datos) {
        var izquierda = 0; // puntero al inicio
        var derecha = datos.length - 1; // puntero al final

        while (izquierda < derecha) {
            if (datos[izquierda] != datos[derecha])
                return false; // los extremos no coinciden: ya no puede ser capicúa

            izquierda++; // avanza el puntero izquierdo
            derecha--; // avanza el puntero derecho
        }
    
    
        // Con un for sería equivalente:
        // for (int i = 0; i < datos.length / 2; i++)
        //     if (datos[i] != datos[datos.length - 1 - i])
        //         return false;

        return true; // todos los pares simétricos coincidían
    }

    // Demuestra el capicúa con el vector real y con un vector de prueba sí capicúa.
    static void demostrarCapicua(int[] datos) {
        System.out.println("🔄 ¿Es capicúa? (se compara cada extremo hacia el centro)");

        System.out.println("Vector real (lecturas aleatorias):");
        imprimirLinea(datos);
        if (esCapicua(datos))
            System.out.println("   → SÍ es capicúa: se lee igual en ambos sentidos.");
        else
            System.out.println("   → NO es capicúa: los extremos no coinciden.");

        // Vector de prueba sí capicúa: la segunda mitad es el reflejo de la primera
        var prueba = new int[] { 12, 40, 7, 99, 7, 40, 12 };

        System.out.println("\nVector de prueba (reflejado):");
        imprimirLinea(prueba);
        if (esCapicua(prueba))
            System.out.println("   → SÍ es capicúa: se lee igual en ambos sentidos.");
        else
            System.out.println("   → NO es capicúa: los extremos no coinciden.");
    }

    // Invierte el vector INTERCAMBIANDO los extremos hacia el centro, sin
    // array auxiliar. Modifica el vector original (tipo de referencia: el
    // cambio se ve en quien lo llamó, porque el método recibe la referencia).
    static void invertirVector(int[] datos) {
        var izquierda = 0; // puntero al inicio
        var derecha = datos.length - 1; // puntero al final

        while (izquierda < derecha) {
            // Intercambio de los dos extremos con una variable auxiliar
            var aux = datos[izquierda];
            datos[izquierda] = datos[derecha];
            datos[derecha] = aux;

            izquierda++; // los punteros convergen hacia el centro
            derecha--;
        }
    }

    // Demuestra la inversión mostrando el vector antes y después.
    // ATENCIÓN: el vector original queda invertido (se modifica el original).
    static void demostrarInversion(int[] datos) {
        System.out.println("🔁 Invertir vector (extremos hacia el centro, sin auxiliar):");
        System.out.println("Antes:");
        imprimirLinea(datos);

        invertirVector(datos); // esta llamada modifica datos "en el origen"

        System.out.println("Después (el original queda invertido):");
        imprimirLinea(datos);
    }

    // Devuelve una COPIA PROFUNDA del vector: un array nuevo e independiente
    // que comparte ningún estado con el original (cada posición se copia a mano).
    static int[] clonarVector(int[] datos) {
        var copia = new int[datos.length]; // array nuevo con la misma longitud

        for (var i = 0; i < datos.length; i++)
            copia[i] = datos[i]; // copia el valor de cada posición

        return copia; // el llamador decide qué hacer con la copia
    }

    // Compara dos vectores por CONTENIDO: mismo tamaño y mismo valor en cada
    // posición. OJO: es distinto del == de arrays, que compara REFERENCIAS.
    static boolean vectoresIguales(int[] a, int[] b) {
        if (a.length != b.length)
            return false; // tamaños distintos: ni hace falta recorrer

        for (var i = 0; i < a.length; i++)
            if (a[i] != b[i])
                return false; // un solo valor distinto ya descarta

        return true; // todo el contenido coincide
    }

    // Demuestra clonar (copia profunda) y comparar por contenido, y deja
    // claro la diferencia entre IDENTIDAD (==) e IGUALDAD de contenido.
    static void demostrarCopiasYComparacion(int[] datos) {
        System.out.println("📋 Copia y comparación de vectores:");

        System.out.println("Original:");
        imprimirLinea(datos);

        // 1) Clonar: se crea un array NUEVO con los mismos elementos
        var copia = clonarVector(datos);
        System.out.println("Copia (ClonarVector):");
        imprimirLinea(copia);

        // 2) Comparar por contenido: mismo contenido → true, aunque sean arrays distintos
        if (vectoresIguales(datos, copia))
            System.out.println("✅ vectoresIguales(original, copia) → SÍ (mismo contenido).");
        else
            System.out.println("❌ vectoresIguales(original, copia) → NO.");

        // 3) El == de los arrays compara REFERENCIAS (misma dirección de memoria)
        if (datos == copia)
            System.out.println("🔗 original == copia → SÍ (misma referencia).");
        else
            System.out.println("🔗 original == copia → NO (son dos arrays distintos en memoria).");

        // 4) Modifico la copia: el original NO debe enterarse (es copia profunda)
        copia[0] = 999;
        System.out.println("Tras poner copia[0] = 999, la copia:");
        imprimirLinea(copia);
        System.out.println("El original sigue intacto:");
        imprimirLinea(datos);

        if (vectoresIguales(datos, copia))
            System.out.println("   ✅ El contenido sigue coincidiendo.");
        else
            System.out.println("   ❌ Ya NO coinciden: la copia era independiente del original.");
    }

    // Suma los elementos en posiciones PARES del vector (índice 0, 2, 4...).
    // El operador % (módulo) da el resto de la división: i % 2 == 0 es par.
    static int sumarPosicionesPares(int[] datos) {
        var suma = 0;

        for (var i = 0; i < datos.length; i += 2) // se avanza de 2 en 2
            suma += datos[i];

        return suma;
    }

    // Suma los elementos en posiciones IMPARES del vector (índice 1, 3, 5...).
    static int sumarPosicionesImpares(int[] datos) {
        var suma = 0;

        // Se arranca en 1 (la primera posición impar) y se avanza de 2 en 2
        for (var i = 1; i < datos.length; i += 2)
            suma += datos[i];

        return suma;
    }

    // Muestra ambas sumas (pares e impares) y su total de control.
    static void mostrarSumasParesImpares(int[] datos) {
        var pares = sumarPosicionesPares(datos);
        var impares = sumarPosicionesImpares(datos);

        System.out.println("🔢 Suma por paridad de posición:");
        System.out.println("   Posiciones PARES  (0, 2, 4...): " + pares);
        System.out.println("   Posiciones IMPARES (1, 3, 5...): " + impares);
        System.out.println("   Control (suma total)           : " + (pares + impares));
    }

    // Rota el vector N posiciones a la IZQUIERDA y devuelve un vector NUEVO.
    // Cada elemento pasa a la posición (i - desplazamiento + length) % length;
    // el módulo hace que el índice "vuelva a empezar" al salir por el final.
    // Devuelve un array nuevo: el original NO se modifica.
    static int[] rotarVector(int[] datos, int desplazamiento) {
        var n = datos.length;

        // Normalizar el desplazamiento para que valga menos que n (evita vueltas de más)
        var k = (desplazamiento % n + n) % n;

        var resultado = new int[n];

        for (var i = 0; i < n; i++) {
            // El elemento de la posición i se recoloca en (i - k), girando con módulo
            var destino = (i - k + n) % n;
            resultado[destino] = datos[i];
        }

        return resultado; // el llamador decide si reasignar (aquí, sí)
    }

    // Demuestra la rotación con el vector real, pidiendo el desplazamiento.
    // Devuelve el vector YA ROTADO para que el menú pueda reasignarlo
    // (lección: los métodos devuelven el resultado y el main lo guarda).
    static int[] demostrarRotacion(int[] datos) {
        var desplazamiento = leerEntero("⟳ Posiciones a rotar a la izquierda: ");

        System.out.println("Antes:");
        imprimirLinea(datos);

        var rotado = rotarVector(datos, desplazamiento);

        System.out.println("Después de rotar " + desplazamiento + " a la izquierda:");
        imprimirLinea(rotado);

        // Aviso didáctico: RotarVector NO toca el original; hay que reasignarlo
        System.out.println("   (el original sigue intacto; hay que hacer: vector = rotarVector(...))");

        return rotado; // el main hará: lecturas = demostrarRotacion(lecturas)
    }

    // Imprime los elementos del vector en una sola línea, separados por comas.
    static void imprimirLinea(int[] datos) {
        System.out.print("   [");

        for (var i = 0; i < datos.length; i++) {
            System.out.print(datos[i]);
            if (i < datos.length - 1)
                System.out.print(", ");
        }

        System.out.println("]");
    }

    // Lee y valida una opción del menú (entero entre 0 y 13).
    static int leerOpcionMenu() {
        var valido = false;
        var opcion = -1;

        do {
            System.out.println("--- MENÚ ---");
            System.out.println("1. Mostrar ascendente");
            System.out.println("2. Mostrar descendente");
            System.out.println("3. Buscar máximo");
            System.out.println("4. Buscar mínimo");
            System.out.println("5. Calcular media");
            System.out.println("6. Sumar elementos");
            System.out.println("7. Buscar un elemento");
            System.out.println("8. Informe completo");
            System.out.println("9. Comprobar capicúa");
            System.out.println("10. Invertir vector");
            System.out.println("11. Clonar y comparar vectores");
            System.out.println("12. Suma posiciones pares/impares");
            System.out.println("13. Rotar vector");
            System.out.println("0. Salir");
            System.out.print("Elige opción: ");

            var entrada = sc.nextLine().trim();

            Integer valor = aEntero(entrada);
            if (valor != null && valor >= 0 && valor <= 13) {
                opcion = valor;
                valido = true;
            }
            else {
                System.out.println("❌ Entrada no válida. Debes escribir un número del 0 al 13.");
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
            }
            else {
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
