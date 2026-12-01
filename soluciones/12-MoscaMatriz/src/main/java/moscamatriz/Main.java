package moscamatriz;

import java.util.Random;
import java.util.Scanner;

import moscamatriz.enums.Celda;
import moscamatriz.enums.Golpeo;
import moscamatriz.models.Configuracion;
import moscamatriz.models.Posicion;
import java.util.regex.Pattern;

// ----------------------------------------------------
// CONSTANTES GLOBALES
// ----------------------------------------------------

// Constantes para las condiciones de inicio del juego
public class Main {

    static final int MAX_TAM_MAPA = 8; // Tamaño predeterminado de la matriz: 8x8
    static final int MIN_TAM_MAPA = 3;
    static final int MIN_NUM_INTENTOS = 3; // Número de oportunidades para cazar la mosca
    static final int MAX_NUM_INTENTOS = 9; // Número máximo de oportunidades para cazar la mosca

    private static final Scanner sc = new Scanner(System.in);
    // Creamos una instancia de Random global. Esto es crucial para generar números aleatorios
    // de forma correcta, evitando que se repitan en sorteos sucesivos rápidos.
    private static final Random random = new Random();

    public static void main(String[] args) {
        // ----------------------------------------------------
        // BLOQUE PRINCIPAL (el método main)
        // ----------------------------------------------------

        // **INICIO DEL PROGRAMA PRINCIPAL**

        // 0. Limpieza de la consola al iniciar
        limpiarPantalla();

        // 0.1. Validación de la entrada del tamaño de la matriz y el número de intentos por argumentos
        var configuracion = validarArgumentosEntrada(args);

        // 1. Presentación del juego
        System.out.println("=============================================");
        System.out.println("    🎮 INICIANDO JUEGO CAZAR LA MOSCA 🪰    ");
        System.out.println("=============================================");
        System.out.println("Parámetros del juego:");
        System.out.println("\t- Tamaño de la matriz: " + configuracion.tamanho() + "x" + configuracion.tamanho());
        System.out.println("\t- Número de intentos: " + configuracion.vidas());
        System.out.println();

        // 2. Creación de la matriz
        // Se utiliza un array bidimensional (Celda[][]), la representación estándar en Java.
        // se inicializa más adelante en el código.
        var matriz = new Celda[configuracion.tamanho()][configuracion.tamanho()];

        // 3. Ejecución del juego
        // Los arrays se pasan por referencia implícita en Java, lo que permite modificar 'matriz'
        // dentro de el método 'jugarCazarMosca'.
        var result = jugarCazarMosca(matriz, configuracion.vidas());

        // 4. Mostrar el resultado final
        if (result) {
            System.out.println("=============================================");
            System.out.println("✅ ¡HAS GANADO! Has cazado la mosca.");
            System.out.println("=============================================");
        } else {
            System.out.println("=============================================");
            System.out.println("❌ ¡HAS PERDIDO! Se agotaron los intentos.");
            System.out.println("=============================================");
        }

        // 5. Imprimir la matriz final para que el jugador vea dónde estaba la mosca
        System.out.println("\n--- Posición Final de la Mosca ---");
        imprimirMatriz(matriz);

        // Localizamos la mosca viva o muerta, si salta una excepción es que la he cagado bien!
        var mosca = buscarMosca(matriz);
        if (mosca != null)
            System.out.println("\n🪰 en la posición: Fila " + (mosca.fila() + 1) + ", Columna " + (mosca.columna() + 1));

        System.out.println("\n👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    // ----------------------------------------------------
    // FUNCIONES Y PROCEDIMIENTOS AUXILIARES
    // ----------------------------------------------------

    // Valida los argumentos de entrada del programa (tamaño y número de intentos).
    // Parámetros:
    // - args: Array de strings con los argumentos de entrada.
    // Devuelve: Una estructura Configuracion con los valores validados o por defecto.

    static Configuracion validarArgumentosEntrada(String[] args) {
        // Analizamos que los argumentos siguen este formato: vidas:X tam:Y
        // Analizamos si vienen dos argumentos
        if (args.length != 2) {
            System.out.println("❌ Error: Debe ingresar dos argumentos: vidas:X tam:Y");
            return pedirConfiguracion();
        }

        // Analizamos los argumentos de entrada
        // Primero vidas:X
        var vidas = args[0].split(":");
        // Si no hay dos partes, aEntero recibe null y también devuelve null
        Integer vidasParsed = vidas.length == 2 ? aEntero(vidas[1]) : null;
        if (vidasParsed == null
                              || vidasParsed <= MIN_NUM_INTENTOS || vidasParsed >= MAX_NUM_INTENTOS) {
            System.out.println(
                "❌ Error: El argumento '" + args[0] + "' no es válido. Debe ser vidas:X, donde X es un entero entre " + MIN_NUM_INTENTOS + " y " + MAX_NUM_INTENTOS + ".");
            return pedirConfiguracion();
        }

        // Luego tam:Y
        var tam = args[1].split(":");
        Integer tamParsed = tam.length == 2 ? aEntero(tam[1]) : null;
        if (tamParsed == null || tamParsed <= MIN_TAM_MAPA ||
            tamParsed > MAX_TAM_MAPA) {
            System.out.println(
                "❌ Error: El argumento '" + args[1] + "' no es válido. Debe ser tam:Y, donde Y es un entero entre " + MIN_TAM_MAPA + " y " + MAX_TAM_MAPA + ".");
            return pedirConfiguracion();
        }

        // Si todo es correcto, asignamos los valores
        return new Configuracion(vidasParsed, tamParsed);
    }

    // Pide al usuario la configuración del juego (vidas y tamaño) si los argumentos de entrada son inválidos.
    // Devuelve: Una estructura Configuracion con los valores ingresados por el usuario
    static Configuracion pedirConfiguracion() {
        System.out.println("--- Configuración del Juego ---");
        System.out.println(
            "Por favor ingrese los parametros vidas y tamaño, de la siguiente forma: vidas:[" + MIN_NUM_INTENTOS + "-" + MAX_NUM_INTENTOS + "] tam:[" + MIN_TAM_MAPA + "-" + MAX_TAM_MAPA + "]");

        var regex = Pattern.compile("^vidas:([" + MIN_NUM_INTENTOS + "-" + MAX_NUM_INTENTOS + "])\\s+tam:([" + MIN_TAM_MAPA + "-" + MAX_TAM_MAPA + "])$");

        var input = sc.nextLine().trim();
        while (!regex.matcher(input).find()) {
            System.out.println(
                "❌ Error: Entrada inválida. Inténtalo de nuevo. Formato correcto: vidas:[" + MIN_NUM_INTENTOS + "-" + MAX_NUM_INTENTOS + "] tam:[" + MIN_TAM_MAPA + "-" + MAX_TAM_MAPA + "]");
            input = sc.nextLine().trim();
        }

        var match = regex.matcher(input);
        match.find(); // hay que ejecutar la búsqueda antes de leer los grupos
        var vidas = Integer.parseInt(match.group(1));
        var tamanho = Integer.parseInt(match.group(2));

        return new Configuracion(vidas, tamanho);
    }

    // Implementa la lógica principal del juego: bucle de intentos, pedir posición y analizar golpeo.
    // Parámetros:
    // - matriz: La matriz de juego (se modifica por referencia implícita).
    // - numIntentos: Número máximo de intentos.
    // - random: Instancia para generar números aleatorios.
    // Devuelve: True si la mosca fue cazada, False en caso contrario.
    static boolean jugarCazarMosca(Celda[][] mapa, int numIntentos) {
        var intentos = 0;
        var moscaMuerta = false;

        // Sorteamos la posición inicial de la mosca
        sortearPosicionMosca(mapa);

        // Bucle principal: se repite mientras la mosca no esté muerta Y queden intentos
        do {
            intentos++;
            System.out.println("\n--- INTENTO " + intentos + " de " + numIntentos + " ---");

            // Pedimos la posición. mapa.length devuelve el número de filas (el tamaño).
            var posicion = pedirPosicionValida(mapa.length);

            // Analizamos el resultado del golpeo
            var resultado = analizarGolpeo(mapa, posicion);

            // Usamos switch para gestionar el flujo de juego según el resultado
            switch (resultado) {
                case ACERTADO:
                    System.out.println("✅ ☠️ ¡TE LA HAS CARGADO! Has acertado en el intento " + intentos + ".");
                    // Al acertar, marcamos la celda con la mosca muerta.
                    mapa[posicion.fila()][posicion.columna()] = Celda.MUERTA;
                    moscaMuerta = true;
                    break;

                case CASI:
                    // ¡CASI! La mosca está en un lugar adyacente y se mueve.
                    System.out.println("💨 ¡CASI! Has estado cerca en el intento " + intentos + ".");
                    System.out.println("🪰 ¡La mosca revolotea y CAMBIA de posición!");
                    // 1. Limpiamos la posición anterior (la mosca se va).
                    limpiarMatriz(mapa);
                    // 2. Sorteamos una nueva posición.
                    sortearPosicionMosca(mapa);
                    break;

                case FALLADO:
                    System.out.println("❌ Has fallado en el intento " + intentos + ".");
                    break;
            }
        } while (!moscaMuerta && intentos < numIntentos);

        return moscaMuerta;
    }

    // Analiza si la posición dada es la mosca, adyacente a la mosca o está lejos.
    // Parámetros:
    // - mapa: Matriz de celdas del juego.
    // - posicion: Posición (0-indexada) a analizar.
    // Devuelve: Un valor de la enumeración Golpeo.
    static Golpeo analizarGolpeo(Celda[][] mapa, Posicion posicion) {
        // Obtenemos las dimensiones de la matriz
        var filas = mapa.length;
        var columnas = mapa[0].length;

        // 1. ACERTADO: Comprobación directa.
        // Comparamos el valor de la celda con la constante del enum (Celda.MOSCA).
        if (mapa[posicion.fila()][posicion.columna()] == Celda.MOSCA)
            return Golpeo.ACERTADO;

        // 2. CASI: Comprobación adyacente (vecindario 3x3).
        // Los bucles de -1 a 1 permiten iterar sobre todas las casillas adyacentes.
        for (var i = -1; i <= 1; i++) {
            for (var j = -1; j <= 1; j++) {
                // Omitimos el centro (i=0, j=0) porque ya se comprobó arriba
                if (i == 0 && j == 0) continue;

                var nuevaPosicion = new Posicion(posicion.fila() + i, posicion.columna() + j);

                // Verificamos que la nueva posición no esté fuera de los límites de la matriz (0 a size-1)
                if (nuevaPosicion.fila() >= 0 && nuevaPosicion.fila() < filas &&
                    nuevaPosicion.columna() >= 0 && nuevaPosicion.columna() < columnas)
                    // Si la mosca está en alguna de las casillas adyacentes, devolvemos CASI.
                    if (mapa[nuevaPosicion.fila()][nuevaPosicion.columna()] == Celda.MOSCA)
                        return Golpeo.CASI;
            }
        }

        // 3. FALLADO: Si no se encontró en el punto ni adyacente.
        return Golpeo.FALLADO;
    }

    // Pide una posición al usuario (formato Fila:Columna, 1-indexada), la valida y devuelve la posición 0-indexada.
    // Parámetros:
    // - size: Tamaño de la matriz (asumida cuadrada).
    // Devuelve: La estructura Posicion (0-indexada) válida.
    static Posicion pedirPosicionValida(int size) {
        var inputIsOk = false;
        // Creamos la instancia de Regex a partir de nuestra constante RegexPosicion

        // La expresión regular para validar la posición. Formato esperado: "F:C" (ej. 3:5).
        // OPCIÓN 1 (ACTUAL): Solo valida el formato. Los números se extraen luego con split(":").
        var regexPosicion = Pattern.compile("^([1-" + size + "]):([1-" + size + "])$");

        // OPCIÓN 2 (ALTERNATIVO): Usa grupos de captura (y requiere 9x9):
        // String REGEX_POSICION = "^([1-" + size + "]):([1-" + size + "])$";
        //Con esta opción, se pueden extraer los números directamente de los grupos capturados.
        // El uso de grupos facilitaría la extracción de los números sin usar split, accediendo a:
        // match.group(1) (Fila) y match.group(2) (Columna)
        // OPCION 3, usar un alias para el regex:
        // String REGEX_POSICION = "^(?<fila>[1-" + size + "]):(?<columna>[1-" + size + "])$";
        // Y luego acceder a match.group("fila") y match.group("columna")

        // Los records son inmutables: no podemos cambiar fila y columna después
        // de crearlo, así que creamos la Posicion cuando ya tenemos los valores.
        Posicion posicion = null;

        do {
            System.out.print("Introduce una posición válida como fila:columna (ej. 3:5): ");
            // Leemos la entrada y quitamos espacios en blanco
            var input = sc.nextLine().trim();

            // Intentamos casar la entrada con el patrón. Si es válido, matcher(input).find() es true.
            if (regexPosicion.matcher(input).find()) {
                // --- MÉTODO DE EXTRACCIÓN 1 (Usando split, el método actual y más simple) ---
                // La Regex ya asegura que hay dos números separados por ':'
                var partes = input.split(":");

                // Convertimos las partes a enteros de forma segura
                Integer fila = aEntero(partes[0]);
                Integer columna = aEntero(partes[1]);
                if (fila != null && columna != null) {
                    // Convertimos el valor (1-indexado por el usuario) a 0-indexado para la matriz
                    posicion = new Posicion(fila - 1, columna - 1);
                    inputIsOk = true;
                }

                // --- MÉTODO DE EXTRACCIÓN 2 (Usando Grupos de Captura) ---
                // NOTA: Para usar este método, el patrón debería ser: "^([1-8]):([1-8])$"
                /*
                Matcher match = regexPosicion.matcher(input);
                if (match.find()) {
                    // Los grupos se capturan. group(1) es el primer grupo '([1-8])', group(2) el segundo.
                    Integer fila = aEntero(match.group(1));
                    Integer columna = aEntero(match.group(2));
                    if (fila != null && columna != null) {
                        posicion = new Posicion(fila - 1, columna - 1);
                        inputIsOk = true;
                    }
                }

                // --- MÉTODO DE EXTRACCIÓN 3 (Usando grupos con nombre) ---
                // NOTA: Para usar este método, el patrón debería ser: "^(?<fila>[1-8]):(?<columna>[1-8])$"
                Matcher match = regexPosicion.matcher(input);
                if (match.find()) {
                    // Los grupos con nombre se capturan. Usamos los nombres 'fila' y 'columna'.
                    Integer fila = aEntero(match.group("fila"));
                    Integer columna = aEntero(match.group("columna"));
                    if (fila != null && columna != null) {
                        posicion = new Posicion(fila - 1, columna - 1);
                        inputIsOk = true;
                    }
                }
                */
            }

            if (!inputIsOk)
                System.out.println("❌ La posición no es válida. Inténtalo de nuevo con valores entre 1 y " + size + ".");
        } while (!inputIsOk);

        return posicion;
    }

    // Imprime la matriz de juego con un formato bien alineado y usando emojis para una mejor experiencia.
    // Se usa String.format para garantizar el padding.
    // Parámetros:
    // - mapa: Matriz de celdas a imprimir.
    static void imprimirMatriz(Celda[][] mapa) {
        var size = mapa.length;

        System.out.print("  "); // Espacio inicial para alinear con los números de fila
        for (var col = 1; col <= size; col++)
            // %5s garantiza que el número de columna ocupe 5 espacios
            // (alineado a la derecha; %-5s lo alinearía a la izquierda)
            System.out.print(String.format("%5s", col));
        System.out.println();

        // Línea separadora superior
        System.out.print("   +");

        // Mejor que el for
        System.out.println("-".repeat(size * 5 + 2) + "+");

        /*for (var i = 0; i < size; i++)
            System.out.print("-----"); // 5 guiones para cada celda
        System.out.println("-+");*/

        // Recorremos e imprimimos filas
        for (var i = 0; i < size; i++) {
            // Número de fila (1-indexado), alineado a la derecha en 2 espacios + el separador " |" (Total 4 caracteres)
            System.out.print(String.format("%2s |", i + 1));

            for (var j = 0; j < size; j++) {
                String celdaContenido;
                // Comprobamos si el valor almacenado es la constante MOSCA del enum
                if (mapa[i][j] == Celda.MOSCA)
                    celdaContenido = " 🪰 "; // 3 espacios
                else if (mapa[i][j] == Celda.MUERTA)
                    celdaContenido = " 💀 "; // 3 espacios
                else
                    celdaContenido = "   "; // 3 espacios

                // %5s de la columna: [ + celdaContenido(3) + ] = 5 espacios
                System.out.print(String.format("%5s", "[" + celdaContenido + "]"));
            }

            System.out.println(" |"); // Cierre de la fila
        }

        // Línea separadora inferior
        System.out.print("   +");
        System.out.println("-".repeat(size * 5 + 2) + "+");
        System.out.println();
    }

    // Sortea y establece la posición de la mosca en la matriz.
    // Este procedimiento garantiza que solo haya una mosca por turno.
    // Parámetros:
    // - mapa: Matriz de celdas del juego.
    // - random: Instancia de System.Random.
    static void sortearPosicionMosca(Celda[][] mapa) {
        // 1. Aseguramos que el tablero está limpio antes de colocar una nueva mosca
        limpiarMatriz(mapa);

        var size = mapa.length;

        // 2. Sorteamos la posición (0-indexada). 
        // nextInt(size) devuelve un valor entre 0 (inclusivo) y size (exclusivo), es decir, 0 a size-1.
        var posicionMoscaFila = random.nextInt(0, size);
        var posicionMoscaColumna = random.nextInt(size);

        // 3. Colocamos la mosca. Almacenamos la constante del enum.
        mapa[posicionMoscaFila][posicionMoscaColumna] = Celda.MOSCA;
    }

    // Pone todas las celdas de la matriz a Vacio (0).
    // Parámetros:
    // - mapa: Matriz de celdas a limpiar.
    static void limpiarMatriz(Celda[][] mapa) {
        var filas = mapa.length;
        var columnas = mapa[0].length;

        // Almacenamos la constante VACIO del enum
        for (var i = 0; i < filas; i++) {
            for (var j = 0; j < columnas; j++)
                mapa[i][j] = Celda.VACIO;
        }
    }

    // Busca la mosca y devulve la posicion
    // Devuelve una Posicion (que, al ser una referencia, podría ser null)
    static Posicion buscarMosca(Celda[][] mapa) {
        var filas = mapa.length;
        var columnas = mapa[0].length;

        for (var i = 0; i < filas; i++) {
            for (var j = 0; j < columnas; j++)
                if (mapa[i][j] == Celda.MOSCA || mapa[i][j] == Celda.MUERTA)
                    return new Posicion(i, j);
        }

        throw new IllegalStateException("No se encontró la mosca en la matriz.");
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
