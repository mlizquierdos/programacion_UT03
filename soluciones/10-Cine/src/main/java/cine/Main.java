package cine;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

import cine.enums.Estado;
import cine.enums.MenuOpcion;
import cine.models.Butaca;
import cine.models.Entrada;
import cine.models.Posicion;
import java.util.regex.Pattern;

public class Main {

    static final int TAM_FILAS = 5;
    static final int TAM_COLUMNAS = 6;
    static final int NUM_BUTACAS_FUERA_SERVICIO = 3;
    static final BigDecimal PRECIO_ENTRADA = new BigDecimal("5.50");

    private static final Scanner sc = new Scanner(System.in);
    private static final Random random = new Random();
    // Formato español: moneda (5,50 €), números y fechas
    private static final Locale localeEs = Locale.of("es", "ES");
    private static final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(localeEs);
    private static final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(localeEs);

    public static void main(String[] args) {
        limpiarPantalla();

        var sala = new Butaca[TAM_FILAS][TAM_COLUMNAS];

        // Inicializar miSala
        initButacas(sala);

        // Mensaje bienvenida
        System.out.println("🎞️ Bienvenido a CineDaw 🎞️");
        System.out.println("=========================");
        System.out.println();

        MenuOpcion opcion;

        do {
            // Barra de progreso
            System.out.println("Estado de ocupación de la sala:");
            dibujarBarraProgreso(calcularButacasOcupadasOFueraServicio(sala), TAM_FILAS * TAM_COLUMNAS);
            System.out.println("\n");
            System.out.println("Menú:");
            System.out.println(MenuOpcion.MOSTRAR.getValor() + ". Mostrar miSala");
            System.out.println(MenuOpcion.COMPRAR.getValor() + ". Comprar entrada");
            System.out.println(MenuOpcion.DEVOLVER.getValor() + ". Devolver entrada");
            System.out.println(MenuOpcion.INFORME.getValor() + ". Informe final (Estadísticas)");
            System.out.println(MenuOpcion.SALIR.getValor() + ". Salir");
            System.out.print("Ingrese una opción: ");

            var inputOpcion = (sc.nextLine()).trim();

            var patronOpcion = "^[1-5]$";
            var regexOpcion = Pattern.compile(patronOpcion);

            opcion = null;
            if (regexOpcion.matcher(inputOpcion).find())
                opcion = MenuOpcion.desdeValor(Integer.parseInt(inputOpcion));

            // Un switch sobre null lanzaría una excepción: lo tratamos antes
            if (opcion == null) {
                System.out.println("Opción no válida");
                System.out.println();
                continue;
            }

            switch (opcion) {
                case MOSTRAR:
                    mostrarSala(sala);
                    break;
                case COMPRAR:
                    comprarEntrada(sala);
                    break;
                case DEVOLVER:
                    devolverEntrada(sala);
                    break;
                case INFORME:
                    generarInforme(sala);
                    break;
                case SALIR:
                    System.out.println("¡Hasta luego!");
                    break;
                default:
                    System.out.println("Opción no válida");
                    break;
            }

            System.out.println();
        } while (opcion != MenuOpcion.SALIR);

        System.out.println("\n👋 Pulsa Intro para salir...");
        esperarIntro();
    }

    // Inicializa la miSala de cine con butacas

    static void initButacas(Butaca[][] miSala) {
        for (var i = 0; i < TAM_FILAS; i++)
            for (var j = 0; j < TAM_COLUMNAS; j++)
                miSala[i][j] = new Butaca(new Posicion(i, j), PRECIO_ENTRADA, Estado.LIBRE);

        var countFs = 0;
        while (countFs < NUM_BUTACAS_FUERA_SERVICIO) {
            var f = random.nextInt(TAM_FILAS); // Generar una fila aleatoria entre 0 y TAM_FILAS-1
            var c = random.nextInt(TAM_COLUMNAS); // Generar una columna aleatoria entre 0 y TAM_COLUMNAS-1
            if (miSala[f][c].estado() != Estado.FUERA_SERVICIO) {
                miSala[f][c] = miSala[f][c].conEstado(Estado.FUERA_SERVICIO);
                countFs++;
            }
        }
    }

    // Muestra la miSala de cine
    static void mostrarSala(Butaca[][] miSala) {
        System.out.println("\nEstado de la sala de cine\n");

        var ancho = 3; // fijo para todos

        // Usamos String.format("%3s", ...) para alinear a la derecha

        // Encabezados de columnas
        System.out.print("    ");
        for (var i = 1; i <= TAM_COLUMNAS; i++)
            System.out.print(String.format("%" + ancho + "s", i));

        System.out.println();

        // Filas con butacas
        for (var fila = 0; fila < TAM_FILAS; fila++) {
            System.out.print(" " + obtenerLetraFila(fila) + "  "); // Esto funciona porque 'A' + 0 = 'A', 'A' + 1 = 'B', etc.

            for (var col = 0; col < TAM_COLUMNAS; col++) {
                // switch como expresión (Java 14+): devuelve un valor
                var icono = switch (miSala[fila][col].estado()) {
                    case OCUPADA -> "🔴";
                    case FUERA_SERVICIO -> "🚫";
                    default -> "💺";
                };

                System.out.print(String.format("%" + ancho + "s", icono));
            }

            System.out.println();
        }

        System.out.println();
    }

    // Compra una entrada para el usuario
    static int obtenerIndiceFila(char letra) {
        //¿Por qué esto funciona?
        // Porque en Java, los caracteres se pueden tratar como números enteros
        // basados en su valor Unicode. Al restar 'A', obtenemos la posición
        // relativa de la letra en el alfabeto (A=0, B=1, C=2, etc.).
        // Si 'A' tiene un valor Unicode de 65, entonces 'B' es 66, 'C' es 67, y así sucesivamente.
        return letra - 'A';
        // Otra forma de hacerlo es usando indexOf en una cadena:
        // "ABCDE".indexOf(letra);
        // La otra forma es:
        /*switch (letra) {
            case 'A': return 0;
            case 'B': return 1;
            case 'C': return 2;
            case 'D': return 3;
            case 'E': return 4;
            default: return -1; // Valor inválido
        }*/
    }

    // Convierte un índice de fila a su letra correspondiente
    // Sabiendo que 0 = A, 1 = B, 2 = C, etc.
    static char obtenerLetraFila(int indice) {
        return (char)('A' + indice);
    }

    // Verifica si hay alguna butaca libre en la miSala
    static boolean hayButacaPorEstado(Butaca[][] miSala, Estado estado) {
        // Una matriz es un array de arrays: necesitamos dos for-each
        for (var fila : miSala)
            for (var b : fila)
                if (b.estado() == estado)
                    return true;
        return false;
    }

    // Verifica si la butaca está ocupada en la miSala
    static boolean isOcupada(Butaca[][] miSala, Posicion posicion) {
        // No necesitamos el if, podemos devolver directamente la comparación booleana
        return miSala[posicion.fila()][posicion.columna()].estado() == Estado.OCUPADA;
    }

    // Obtiene una butaca aleatoria libre en la miSala
    static void ocuparButaca(Butaca[][] miSala, Posicion posicion) {
        // El record es inmutable: creamos una copia con el nuevo estado y la guardamos
        var b = miSala[posicion.fila()][posicion.columna()];
        miSala[posicion.fila()][posicion.columna()] = b.conEstado(Estado.OCUPADA);
    }

    // Libera una butaca en la miSala
    static void liberarButaca(Butaca[][] miSala, Posicion posicion) {
        var b = miSala[posicion.fila()][posicion.columna()];
        miSala[posicion.fila()][posicion.columna()] = b.conEstado(Estado.LIBRE);
    }

    // Lee una posición de butaca desde la entrada del usuario.
    // Devuelve null si el usuario cancela (Enter vacío o "0"), o la Posicion si es válida.
    // (En Java no hay parámetros de salida: devolvemos la posición o null)
    static Posicion leerPosicionButaca(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            var input = sc.nextLine().trim().toUpperCase();

            // Cancelar: Enter vacío o "0" (los String se comparan con equals)
            if (input.isEmpty() || input.equals("0")) {
                System.out.println("Operación cancelada.");
                return null;
            }

            if (Pattern.compile("^[A-E]:[1-6]$").matcher(input).find()) {
                var partes = input.split(":");
                return new Posicion(
                        obtenerIndiceFila(partes[0].charAt(0)), // "A" -> 'A'
                        Integer.parseInt(partes[1]) - 1);
            }

            System.out.println("Formato incorrecto. Usa A-E:1-6 (ej. B:3) o pulsa Enter para salir.");
        }
    }

    // Solicita confirmación al usuario
    static boolean confirmar(String mensaje) {
        System.out.print(mensaje);
        // En consola Java no podemos leer una sola tecla: leemos la línea y miramos su primer carácter
        var respuesta = sc.nextLine().trim();
        var k = respuesta.isEmpty() ? ' ' : respuesta.charAt(0);
        System.out.println();
        return k == 's' || k == 'S'; // Si la respuesta es 's' o 'S'
    }

    // Compra la entrada para el usuario
    static void comprarButaca(Butaca[][] miSala, Posicion posicion) {
        ocuparButaca(miSala, posicion);

        var entrada = new Entrada(miSala[posicion.fila()][posicion.columna()], LocalDateTime.now(), miSala[posicion.fila()][posicion.columna()].precio());

        System.out.println("\n--- 🎟️ ENTRADA DE CINE ---");
        System.out.println(
            "Butaca: " + obtenerLetraFila(entrada.butaca().posicion().fila()) + ":" + (entrada.butaca().posicion().columna() + 1));
        System.out.println("Precio: " + formatoMoneda.format(entrada.precio()));
        System.out.println("Fecha:  " + entrada.fechaCompra().format(formatoFecha));
        System.out.println("------------------------------\n");
    }

    // Devuelve la entrada para el usuario
    static void devolverButaca(Butaca[][] miSala, Posicion posicion) {
        var importe = miSala[posicion.fila()][posicion.columna()].precio();
        liberarButaca(miSala, posicion);

        System.out.println(
            "✅ Devolución realizada de la entrada (" + obtenerLetraFila(posicion.fila()) + "," + (posicion.columna() + 1) + ").");
        System.out.println("💰 Importe devuelto: " + formatoMoneda.format(importe) + "\n");
    }

    // Compra una entrada para el usuario
    static void comprarEntrada(Butaca[][] miSala) {
        if (!hayButacaPorEstado(miSala, Estado.LIBRE)) {
            System.out.println("❌ No hay butacas libres.");
            return;
        }

        boolean repetir; // bandera
        do {
            var pos = leerPosicionButaca("Ingrese butaca (A-E:1-6, Enter para salir): ");
            if (pos == null)
                return; // el usuario ha cancelado: volvemos al menú principal

            if (miSala[pos.fila()][pos.columna()].estado() != Estado.LIBRE) {
                System.out.println("❌ La butaca no está disponible.");
                repetir = true;
                //return; // salimos del bucle para volver al menú principal
            } else {
                var precioStr = formatoMoneda.format(miSala[pos.fila()][pos.columna()].precio());
                if (confirmar(
                        "⚠️ confirmar compra de (" + obtenerLetraFila(pos.fila()) + ":" + (pos.columna() + 1) + ") por " + precioStr + " (s/n): ")) {
                    comprarButaca(miSala, pos);
                    repetir = false;
                } else {
                    System.out.println("❌ Compra cancelada.");
                    repetir = false;
                }
            }
        } while (repetir);
    }

    // Devuelve una entrada para el usuario
    static void devolverEntrada(Butaca[][] miSala) {
        if (!hayButacaPorEstado(miSala, Estado.OCUPADA)) {
            System.out.println("❌ No hay butacas ocupadas.");
            return;
        }

        boolean repetir; // bandera
        do {
            var pos = leerPosicionButaca("Ingrese butaca a devolver (A-E:1-6, Enter para salir): ");
            if (pos == null)
                return; // el usuario ha cancelado: volvemos al menú principal

            if (!isOcupada(miSala, pos)) {
                System.out.println("❌ La butaca no estaba ocupada.");
                repetir = true;
            } else {
                var precioStr = formatoMoneda.format(miSala[pos.fila()][pos.columna()].precio());
                if (confirmar(
                        "⚠️ confirmar la devolución de (" + obtenerLetraFila(pos.fila()) + ":" + (pos.columna() + 1) + ") por " + precioStr + " (s/n): ")) {
                    devolverButaca(miSala, pos);
                    repetir = false;
                } else {
                    System.out.println("❌ Operación cancelada.");
                    repetir = false;
                }
            }
        } while (repetir);
    }

    // Genera un informe del estado de la miSala de cine
    static void generarInforme(Butaca[][] miSala) {
        int vendidas = 0, libres = 0, fueraServicio = 0;
        for (var fila : miSala)
            for (var b : fila)
                switch (b.estado()) {
                    case OCUPADA:
                        vendidas++;
                        break;
                    case LIBRE:
                        libres++;
                        break;
                    default:
                        fueraServicio++;
                        break;
                }

        var disponibles = vendidas + libres;
        var ocup = disponibles == 0 ? 0 : (double)vendidas / disponibles * 100;
        // Con BigDecimal no se usan los operadores + - * /: se usan sus métodos
        var recaudacion = PRECIO_ENTRADA.multiply(BigDecimal.valueOf(vendidas));

        System.out.println("\n--- 📈 INFORME CINEDAW 📈 ---");
        System.out.println("🎟️ Entradas Vendidas: " + vendidas);
        System.out.println("💺 Asientos Libres: " + libres);
        System.out.println("🚫 Fuera de Servicio: " + fueraServicio);
        System.out.println("📽️ Ocupación: " + String.format(localeEs, "%.2f", ocup) + "%");
        System.out.println("💵 Recaudación Total: " + formatoMoneda.format(recaudacion) + "\n");
    }

    static void dibujarBarraProgreso(int actual, int maximo) {
        var largo = 30; // ancho de la barra
        var porcentaje = actual / (double)maximo;
        var llenado = (int)(largo * porcentaje);

        // Construimos la barra
        var barra = "■".repeat(llenado) + "─".repeat(largo - llenado);

        // Color simulado con ANSI (opcional)
        String color;
        if (porcentaje < 0.5) color = "\u001b[32m"; // verde
        else if (porcentaje < 0.8) color = "\u001b[33m"; // amarillo
        else color = "\u001b[31m"; // rojo

        var reset = "\u001b[0m";

        // Imprimimos en la misma línea, es el \\r
        System.out.print("\r" + color + "[" + barra + "]" + reset + " " + ((int)(porcentaje * 100)) + "%");
    }

    static int calcularButacasOcupadasOFueraServicio(Butaca[][] miSala) {
        var contador = 0;
        for (var fila : miSala)
            for (var b : fila)
                if (b.estado() == Estado.OCUPADA || b.estado() == Estado.FUERA_SERVICIO)
                    contador++;
        return contador;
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
