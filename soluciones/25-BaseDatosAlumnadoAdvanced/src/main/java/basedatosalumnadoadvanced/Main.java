package basedatosalumnadoadvanced;

import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static basedatosalumnadoadvanced.ui.Consola.markup;
import static basedatosalumnadoadvanced.ui.Consola.markupLine;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import basedatosalumnadoadvanced.enums.OpcionMenu;
import basedatosalumnadoadvanced.enums.TipoOrdenamiento;
import basedatosalumnadoadvanced.models.Alumno;
import basedatosalumnadoadvanced.ui.Consola;

// ====================================================================
// GESTIÓN DE ALUMNOS CON ARRAYS ESTÁTICOS (y redimensionamiento manual)
//
// Base de datos en memoria de alumnos guardada en un array Alumno[] donde
// los huecos libres son null. El array crece o se reduce copiando los datos
// a un array nuevo cuando se llena o se vacía demasiado.
//
// Versión AVANZADA: igual que 24-BaseDatosAlumnado, pero con
//   - Jansi (a través de ui.Consola) para colores, preguntas y una tabla.
//   - Compactación "en sitio" del array y Arrays.copyOf para redimensionarlo.
//   - clone() para trabajar con una copia sin tocar el original.
// Librerías (pom.xml): Jansi y SLF4J + Logback. La configuración del log
// está en src/main/resources/logback.xml
// ====================================================================
public class Main {

    // ====================================================================
    // CONSTANTES DEL SISTEMA
    // ====================================================================

    // Usamos 'static final' para definir constantes.
    static final int TAMANO_INICIAL = 10;
    static final int INCREMENTO_TAMANO = 10;
    static final int PORCENTAJE_EXPANSION = 80;
    static final int PORCENTAJE_REDUCCION = 50;
    static final double NOTA_APROBADO = 5.00;

    // Expresión regular para validar nombres: letras, acentos, ñ, espacios, mínimo 3 caracteres.
    static final String REGEX_NOMBRE = "^[A-Za-zñÑáéíóúÁÉÍÓÚ\\s]{3,}$";

    // Formato regional de España (números con coma decimal)
    // Se usa para el formateo de salida (String.format)
    static final Locale LOCALE_ES = Locale.of("es", "ES");

    // Variable global (atributo static) para el contador de IDs
    static int idAlumnoContador = 0;

    private static final Scanner sc = new Scanner(System.in);

    // --------------------------------------------------------------------
    // LOGGER (SLF4J + Logback)
    // --------------------------------------------------------------------
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // El vector principal almacena records Alumno.
        // Al ser un tipo referencia, las posiciones libres valen null.
        var alumnosData = new Alumno[TAMANO_INICIAL];
        OpcionMenu opcion;

        // Inicialización de datos de prueba
        var numAlumnos = inicializarDatos(alumnosData);

        var regexOpcionMenu = "^[0-8]$";

        Consola.iniciar();
        Consola.limpiarPantalla();
        markupLine("[bold underline green]Sistema de Gestión de Alumnos DAW[/]");
        markupLine("[green]==================================[/]");

        do {
            mostrarMenu(alumnosData.length);

            // Validación de la opción de menú con Regex
            String opcionStr;
            boolean entradaOk;
            do {
                opcionStr = Consola.pedirTexto("[bold]Seleccione una opción:[/]");
                if (!validarEntrada(regexOpcionMenu, opcionStr)) {
                    markupLine("[yellow]⚠️ Opción no válida. Intente de nuevo.[/]");
                    entradaOk = false;
                } else {
                    entradaOk = true;
                }
            } while (!entradaOk);

            // Conversión a entero y luego a la constante del enum OpcionMenu (por su posición)
            opcion = OpcionMenu.values()[Integer.parseInt(opcionStr)];

            // El bucle principal delega la lógica a los métodos
            switch (opcion) {
                case LISTAR_TODOS:
                    listarAlumnos(alumnosData, numAlumnos);
                    break;
                case INFO_ID:
                    mostrarInfoAlumnoPorId(alumnosData);
                    break;
                case INFO_DNI:
                    mostrarInfoAlumnoPorDni(alumnosData);
                    break;
                case ANADIR:
                    // En Java no hay 'ref': si el método crea un array nuevo (redimensión),
                    // nos lo devuelve y lo reasignamos aquí. Después recontamos los alumnos.
                    alumnosData = anadirNuevoAlumno(alumnosData, numAlumnos);
                    numAlumnos = contarAlumnos(alumnosData);
                    break;
                case ACTUALIZAR:
                    actualizarDatosAlumno(alumnosData);
                    break;
                case ELIMINAR:
                    alumnosData = eliminarAlumnoPorDni(alumnosData, numAlumnos);
                    numAlumnos = contarAlumnos(alumnosData);
                    break;
                case LISTAR_NOTAS:
                    // Listado con ordenamiento por Nota
                    listarAlumnos(alumnosData, numAlumnos, TipoOrdenamiento.NOTA);
                    break;
                case ESTADISTICAS:
                    mostrarEstadisticas(alumnosData, numAlumnos);
                    break;
                case SALIR:
                    markupLine("[green]👋 Saliendo del programa. ¡Hasta pronto![/]");
                    break;
            }
        } while (opcion != OpcionMenu.SALIR);

        markupLine("\n[silver]⌨️ Pulsa Intro para salir...[/]");
        Consola.esperarIntro();
        Consola.terminar();
    }

    // --------------------------------------------------------------------
    // MÉTODOS (Funciones y Procedimientos)
    // --------------------------------------------------------------------

    /*
     * Inicializa el vector de alumnos con datos de prueba.
     * * alumnos Vector de Alumno (posiciones null para huecos libres).
     * return int Número de alumnos insertados.
     */
    static int inicializarDatos(Alumno[] alumnos) {
        var a1 = new Alumno(nextIdAlumno(), "48612345M", "Juan Pérez", 8.50);
        var a2 = new Alumno(nextIdAlumno(), "87654321X", "Ana García", 4.25);
        var a3 = new Alumno(nextIdAlumno(), "11111111H", "Carlos Ruiz", 10.00);

        // Asignación a las primeras posiciones del vector
        alumnos[0] = a1; // ID 1
        alumnos[1] = a2; // ID 2
        alumnos[2] = a3; // ID 3

        var total = 3;
        // Log de inicialización: las llaves {} se sustituyen por los parámetros
        log.info("Datos de prueba inicializados. Alumnos activos: {}", total);
        return total;
    }

    /*
     * Cuenta las posiciones ocupadas (no null) del vector.
     * * alumnos Vector de Alumno.
     * return int Número de alumnos.
     */
    static int contarAlumnos(Alumno[] alumnos) {
        var total = 0;
        for (var alumno : alumnos)
            if (alumno != null)
                total++;
        return total;
    }

    /*
     * Muestra el menú de operaciones al usuario.
     * * capacidad La capacidad actual del vector.
     */
    static void mostrarMenu(int capacidad) {
        // ordinal() devuelve la posición de la constante, que coincide con su número de opción
        markupLine("\n[bold aqua]--- MENÚ DE OPERACIONES (Capacidad: " + capacidad + ") ---[/]");
        markupLine("[silver]" + OpcionMenu.LISTAR_TODOS.ordinal() + "[/]. [bold]Listar todos los alumnos[/] (Ordenado por DNI)");
        markupLine("[silver]" + OpcionMenu.INFO_ID.ordinal() + "[/]. Información de alumno por ID");
        markupLine("[silver]" + OpcionMenu.INFO_DNI.ordinal() + "[/]. Información de alumno por DNI");
        markupLine("[silver]" + OpcionMenu.ANADIR.ordinal() + "[/]. Añadir alumno");
        markupLine("[silver]" + OpcionMenu.ACTUALIZAR.ordinal() + "[/]. Actualizar alumno");
        markupLine("[silver]" + OpcionMenu.ELIMINAR.ordinal() + "[/]. Eliminar alumno");
        markupLine("[silver]" + OpcionMenu.LISTAR_NOTAS.ordinal() + "[/]. Listado ordenado por notas (Descendente)");
        markupLine("[silver]" + OpcionMenu.ESTADISTICAS.ordinal() + "[/]. Mostrar Estadísticas");
        markupLine("[silver]" + OpcionMenu.SALIR.ordinal() + "[/]. Salir");
        markupLine("[aqua]---------------------------[/]");
    }

    /*
     * Retorna el siguiente ID autoincremental.
     * * return int El siguiente ID.
     */
    static int nextIdAlumno() {
        idAlumnoContador++;
        return idAlumnoContador;
    }

    /*
     * Valida una cadena de entrada usando una expresión regular.
     * * patron El patrón de expresión regular (String).
     * entrada La cadena a validar (String).
     * return boolean Retorna true si la cadena coincide con el patrón, false en caso contrario.
     */
    static boolean validarEntrada(String patron, String entrada) {
        return Pattern.compile(patron).matcher(entrada).find();
    }

    /*
     * Calcula la letra de control que le corresponde a un DNI.
     * * dni El DNI completo (ej: 12345678A).
     * return char La letra que correspondería al número del DNI, o '?' si el formato no es válido.
     * (En Java no hay parámetros de salida 'out': por eso este cálculo va en su propio método)
     */
    static char letraEsperadaDni(String dni) {
        var letrasDni = "TRWAGMYFPDXBNJZSQVHLCKE";
        Matcher match = Pattern.compile("^(\\d{8})([A-Z])$").matcher(dni);
        if (!match.find())
            return '?'; // valor por defecto si el formato no es válido

        // group(1) contiene los 8 dígitos
        var dniNumero = Integer.parseInt(match.group(1));
        return letrasDni.charAt(dniNumero % 23);
    }

    /*
     * Valida la letra de control del DNI español.
     * * dni El DNI completo (ej: 12345678A).
     * return boolean Retorna true si la letra es correcta para el número.
     */
    static boolean validarDniCompleto(String dni) {
        // La expresión regular solo valida formato: 8 dígitos + 1 letra mayúscula
        var regexDniFormato = "^(\\d{8})([A-Z])$";

        // 1. Validar el formato base
        if (!Pattern.compile(regexDniFormato).matcher(dni).find()) {
            log.warn("Validación DNI fallida por formato (no 8 dígitos + 1 letra A-Z): '{}'", dni);
            return false;
        }

        // 2. Extraer la letra (ahora que sabemos que el formato es 8+1)
        var dniLetra = dni.charAt(8); // Ya está en mayúscula por leerDniValido

        // 3. Cálculo de la letra esperada
        var letraEsperada = letraEsperadaDni(dni);

        // 4. Comparamos (los char son primitivos: se comparan con ==)
        var resultado = letraEsperada == dniLetra;

        if (!resultado)
            log.warn("Validación DNI fallida por letra. DNI: '{}'. Esperada: '{}'.", dni, letraEsperada);

        return resultado;
    }

    // --------------------------------------------------------------------
    // MÉTODOS DE BÚSQUEDA
    // --------------------------------------------------------------------

    /*
     * Encuentra el índice de un alumno basándose en su DNI.
     * Este método se mantiene para ser usado internamente por otros métodos.
     * * dni El DNI a buscar (String).
     * alumnos Vector de Alumno (puede tener posiciones null)
     * return int Retorna el índice del alumno o -1 si no se encuentra.
     */
    static int buscarIndicePorDni(String dni, Alumno[] alumnos) {
        // Pattern Matching con instanceof: descarta los null y nos da la variable 'alumno'
        for (var i = 0; i < alumnos.length; i++)
            if (alumnos[i] instanceof Alumno alumno && alumno.dni().equals(dni))
                return i;

        return -1; // No encontrado
    }

    /*
     * Encuentra el índice de un alumno basándose en su ID.
     * * id El ID a buscar (int).
     * alumnos Vector de Alumno
     * return int Retorna el índice del alumno o -1 si no se encuentra.
     */
    static int buscarIndicePorId(int id, Alumno[] alumnos) {
        for (var i = 0; i < alumnos.length; i++)
            if (alumnos[i] != null && alumnos[i].id() == id)
                return i; // Devolvemos el índice 'i', no el 'id'.

        return -1; // No encontrado
    }

    /*
     * Encuentra un alumno basándose en su DNI y devuelve el Alumno (o null).
     * Esto simplifica los métodos que lo usan (mostrarInfo, actualizar).
     * * dni El DNI a buscar (String).
     * * alumnos Vector de Alumno
     * return Alumno Retorna el alumno o null si no se encuentra.
     */
    static Alumno buscarAlumnoPorDni(String dni, Alumno[] alumnos) {
        var indice = buscarIndicePorDni(dni, alumnos);
        // Si se encuentra, devolvemos el valor de esa posición
        return indice != -1 ? alumnos[indice] : null;
    }

    /*
     * Encuentra un alumno basándose en su ID y devuelve el Alumno (o null).
     * * id El ID a buscar (int).
     * * alumnos Vector de Alumno
     * return Alumno Retorna el alumno o null si no se encuentra.
     */
    static Alumno buscarAlumnoPorId(int id, Alumno[] alumnos) {
        var indice = buscarIndicePorId(id, alumnos);
        return indice != -1 ? alumnos[indice] : null;
    }

    // --------------------------------------------------------------------
    // MÉTODOS DE REFACTORIZACIÓN (Entrada/Salida y Confirmación)
    // --------------------------------------------------------------------

    /*
     * Imprime los detalles de un único alumno de forma formateada.
     * Este método evita repetir el bloque de markupLine en mostrarInfo...
     * * alumno El Alumno a mostrar.
     */
    static void imprimirInfoAlumno(Alumno alumno) {
        markupLine("[aqua]-----------------------------------[/]");
        markupLine("[bold]👤 ID:[/] [silver]" + alumno.id() + "[/]");
        markupLine("[bold]💳 DNI:[/] [silver]" + alumno.dni() + "[/]");
        markupLine("[bold]📝 Nombre:[/] [silver]" + alumno.nombreCompleto() + "[/]");
        markupLine("[bold]💯 Nota:[/] [silver]" + String.format(LOCALE_ES, "%.2f", alumno.nota()) + "[/]");
        markupLine("[aqua]-----------------------------------[/]");
    }

    /*
     * Pide confirmación al usuario (S/s) para continuar con una operación.
     * * mensaje El mensaje de acción a confirmar.
     * return boolean True si el usuario escribe 'S' o 's', false en caso contrario.
     */
    static boolean pedirConfirmacion(String mensaje) {
        markupLine("\n[aqua]-----------------------------------[/]");
        markupLine("[yellow]⚠️ " + mensaje + " Se requiere confirmación.[/]");
        // Usamos nuestra Consola para la pregunta de sí/no
        var confirmado = Consola.confirmar(mensaje + " ¿Confirmar?");
        if (confirmado) {
            markupLine("[green]✅ Operación CONFIRMADA.[/]");
            return true;
        }

        markupLine("[red]🚫 Operación CANCELADA por el usuario.[/]");
        return false;
    }

    /*
     * Solicita una cadena al usuario, la valida contra un patrón Regex y permite cancelar.
     * Este método simplifica la lógica de los bucles de validación.
     * * prompt Mensaje a mostrar al usuario.
     * * regexPattern Patrón de expresión regular para validación.
     * * errorMsg Mensaje de error a mostrar si falla la validación.
     * return String La cadena validada y recortada, o null si el usuario cancela (Enter vacío).
     */
    static String leerCadenaValidada(String prompt, String regexPattern, String errorMsg) {
        log.info("Solicitando entrada: '{}' con patrón '{}'", prompt, regexPattern);

        while (true) {
            var input = Consola.pedirTexto(prompt);

            // Cancelar: Enter vacío
            if (input.isEmpty()) {
                markupLine("[yellow]Operación cancelada.[/]");
                return null;
            }

            if (validarEntrada(regexPattern, input)) {
                log.info("Validación de entrada: completada");
                return input;
            }

            markupLine("[red]❌ ERROR: " + errorMsg + "[/]");
        }
    }

    /*
     * Solicita un DNI y valida formato, letra de control y existencia/unicidad.
     * Este método centraliza toda la lógica de entrada de DNI y es reutilizable
     * para añadir, mostrar, actualizar y eliminar.
     * * alumnos Vector de alumnos.
     * * debeSerNuevo Si true, el DNI NO debe existir (para añadir). Si false, el DNI SÍ debe existir (para CRUD).
     * return String El DNI validado, o null si el usuario cancela (Enter vacío o "0").
     */
    static String leerDniValido(Alumno[] alumnos, boolean debeSerNuevo) {
        while (true) {
            var entrada = Consola.pedirTexto("DNI (Enter para cancelar):").toUpperCase();

            // Cancelar: Enter vacío o "0"
            if (entrada.isEmpty() || entrada.equals("0")) {
                markupLine("[yellow]Operación cancelada.[/]");
                return null;
            }

            if (!entrada.matches("^\\d{8}[A-Z]$")) {
                markupLine("[red]❌ ERROR: Formato incorrecto. Debe ser 8 dígitos + letra (A-Z).[/]");
                continue;
            }

            if (!validarDniCompleto(entrada)) {
                markupLine("[red]❌ ERROR: Letra de control incorrecta: para " + entrada.substring(0, 8)
                        + " la letra correcta es '" + letraEsperadaDni(entrada) + "'.[/]");
                continue;
            }

            // Verificar existencia/unicidad del DNI
            var existe = buscarAlumnoPorDni(entrada, alumnos) != null;

            if (debeSerNuevo) {
                // Caso AÑADIR: Debe ser nuevo (NO debe existir)
                if (existe) {
                    markupLine("[red]❌ ERROR: Ya existe un alumno con ese DNI.[/]");
                    continue;
                }
            } else {
                // Caso ACTUALIZAR/ELIMINAR/MOSTRAR: Debe existir
                if (!existe) {
                    markupLine("[red]❌ ERROR: Alumno con DNI " + entrada
                            + " no encontrado. Usa la opción 1 (Listar todos) para ver los DNIs existentes.[/]");
                    continue;
                }
            }

            return entrada;
        }
    }

    /*
     * Solicita la nota al usuario y valida que esté entre 0.00 y 10.00.
     * Normaliza la coma decimal a punto, porque Double.parseDouble solo entiende el punto.
     * * return Double La nota validada, o null si el usuario cancela (Enter vacío);
     *   "0" sigue siendo una nota válida.
     */
    static Double leerNotaValida() {
        // Patrón que acepta coma o punto como separador decimal.
        var regexNotaLocale = "^(?:0([,.]\\d{1,2})?|[1-9]([,.]\\d{1,2})?|10([,.]0{1,2})?)$";

        var notaStr = leerCadenaValidada(
                "Nota (0.00 - 10.00, use punto o coma para decimales):",
                regexNotaLocale,
                "La nota debe estar entre 0.00 y 10.00 y tener hasta dos decimales.");
        if (notaStr == null)
            return null; // el usuario ha cancelado

        // Normalizamos la coma decimal a punto: así las dos formas ("7.5" y "7,5")
        // las entiende Double.parseDouble, que solo usa el punto como separador decimal.
        notaStr = notaStr.replace(',', '.');
        return Double.parseDouble(notaStr);
    }

    // --------------------------------------------------------------------
    // GESTIÓN DE LA CAPACIDAD DEL VECTOR (Redimensionamiento)
    // --------------------------------------------------------------------

    /*
     * Compacta un vector EN EL SITIO: los elementos válidos quedan al principio
     * (desde la posición 0) y todos los huecos (null) al final.
     * * v Vector a compactar (se modifica él mismo: el array se pasa como referencia).
     */
    static void compactarEnSitu(Alumno[] v) {
        log.debug("Iniciando compactación en sitio de {} posiciones", v.length);

        // Algoritmo de dos punteros: r lee, w escribe; w nunca pasa de r
        var w = 0;
        for (var r = 0; r < v.length; r++)
            // Pattern Matching: si no es null, lo movemos al primer hueco libre
            if (v[r] instanceof Alumno alumno) {
                v[w] = alumno;
                w++;
            }

        // Al terminar: [0..w) con datos; limpiamos la cola para no dejar duplicados
        for (var i = w; i < v.length; i++)
            v[i] = null;

        log.debug("Compactación finalizada. Elementos válidos: {}", w);
    }

    /*
     * Redimensiona el vector de alumnos si se alcanza o supera el 80% de capacidad.
     * * alumnos Vector de alumnos.
     * total Número actual de alumnos.
     * return Alumno[] El vector a usar a partir de ahora (el mismo o uno nuevo más grande).
     * (En Java no hay 'ref': como el método puede crear un array nuevo, lo devuelve
     *  y el llamador lo reasigna)
     */
    static Alumno[] redimensionarSiNecesario(Alumno[] alumnos, int total) {
        // Usamos la división entera.
        var porcentajeUso = total * 100 / alumnos.length;
        var tamanoActual = alumnos.length;
        var nuevoTamano = tamanoActual + INCREMENTO_TAMANO;

        // Condición de Expansión
        if (porcentajeUso >= PORCENTAJE_EXPANSION) {
            // Log Warning para alertar sobre la necesidad de expansión
            log.warn("EXPANSION NECESARIA. Uso: {}%. Expandiendo de {} a {}", porcentajeUso, tamanoActual, nuevoTamano);

            // 1. Compactar en sitio: los datos válidos al principio, los huecos al final
            compactarEnSitu(alumnos);

            // 2. Arrays.copyOf hace el "acordeón" entero: crea el vector nuevo del
            //    tamaño indicado y copia lo que quepa (las posiciones nuevas quedan a null)
            var nuevoVector = Arrays.copyOf(alumnos, nuevoTamano);

            // 3. Devolvemos la referencia del nuevo vector (el llamador la reasigna)
            log.info("Expansión exitosa. Nuevo tamaño: {}", nuevoTamano);
            return nuevoVector;
        }

        return alumnos;
    }

    /*
     * Reduce el vector de alumnos si el uso es inferior al 50% de la capacidad
     * y el tamaño actual es mayor que el inicial.
     * * alumnos Vector de alumnos.
     * total Número actual de alumnos.
     * return Alumno[] El vector a usar a partir de ahora (el mismo o uno nuevo más pequeño).
     */
    static Alumno[] reducirSiNecesario(Alumno[] alumnos, int total) {
        var porcentajeUso = total * 100 / alumnos.length;

        // Condición de Reducción
        if (alumnos.length > TAMANO_INICIAL && porcentajeUso < PORCENTAJE_REDUCCION) {
            var tamanoActual = alumnos.length;
            var nuevoTamano = tamanoActual - INCREMENTO_TAMANO;

            // Asegurar que el nuevo tamaño no sea menor al tamaño inicial
            if (nuevoTamano < TAMANO_INICIAL) nuevoTamano = TAMANO_INICIAL;

            // Log Warning para alertar sobre la necesidad de reducción
            log.warn("REDUCCION NECESARIA. Uso: {}%. Reduciendo de {} a {}", porcentajeUso, tamanoActual, nuevoTamano);

            // 1. Compactar en sitio: así los datos válidos están al principio
            //    y al recortar no se pierde ninguno
            compactarEnSitu(alumnos);

            // 2. System.arraycopy: copia la parte que cabe al vector del nuevo tamaño
            var nuevoVector = new Alumno[nuevoTamano];
            System.arraycopy(alumnos, 0, nuevoVector, 0, nuevoTamano);

            // 3. Devolver la referencia (sin devolverla, el llamador seguiría con el array viejo)
            log.info("Reducción exitosa. Nuevo tamaño: {}", nuevoTamano);
            return nuevoVector;
        }

        return alumnos;
    }

    // --------------------------------------------------------------------
    // CRUD Y OPERACIONES DE ALUMNO (con Confirmación)
    // --------------------------------------------------------------------

    /*
     * Añade un nuevo alumno al primer hueco libre.
     * * alumnos Vector de alumnos.
     * totalAlumnos Número actual de alumnos.
     * return Alumno[] El vector a usar a partir de ahora (puede ser uno nuevo si se ha redimensionado).
     */
    static Alumno[] anadirNuevoAlumno(Alumno[] alumnos, int totalAlumnos) {
        markupLine("\n[bold aqua]--- AÑADIR NUEVO ALUMNO ---[/]");
        markupLine("[silver]Introduzca los datos del nuevo alumno:[/]");

        // 1. Lectura y Validación de DNI (debe ser nuevo)
        var dni = leerDniValido(alumnos, true);
        if (dni == null)
            return alumnos; // el usuario ha cancelado: volvemos al menú principal

        // 2. Lectura y Validación de Nombre
        var nombre = leerCadenaValidada(
                "Nombre Completo:",
                REGEX_NOMBRE,
                "Nombre inválido. Mínimo 3 caracteres, solo letras y espacios.");
        if (nombre == null)
            return alumnos; // el usuario ha cancelado

        // 3. Lectura y Validación de Nota
        var nota = leerNotaValida();
        if (nota == null)
            return alumnos; // el usuario ha cancelado

        // 4. Crear el nuevo Alumno
        var nuevoAlumno = new Alumno(nextIdAlumno(), dni, nombre, nota);

        // 5. Redimensionar antes de insertar si es necesario
        alumnos = redimensionarSiNecesario(alumnos, totalAlumnos);

        // 6. Insertar en el primer hueco libre
        for (var i = 0; i < alumnos.length; i++)
            if (alumnos[i] == null) { // Si la posición es null (está libre)
                alumnos[i] = nuevoAlumno;
                markupLine("[green]" + "✅ INFO: Alumno (ID: " + nuevoAlumno.id() + ") añadido exitosamente en el índice " + i + "." + "[/]");
                return alumnos;
            }

        markupLine("[red]" + "❌ ERROR: No se pudo encontrar un hueco libre. Revisar lógica de redimensionamiento." + "[/]");
        return alumnos;
    }

    /*
     * Muestra la información de un alumno dado su DNI.
     * * alumnos Vector de Alumno
     */
    static void mostrarInfoAlumnoPorDni(Alumno[] alumnos) {
        markupLine("\n[bold aqua]--- INFORMACIÓN DE ALUMNO POR DNI ---[/]");

        // 1. Lectura y Validación de DNI (debe existir)
        var dni = leerDniValido(alumnos, false);
        if (dni == null)
            return; // el usuario ha cancelado: volvemos al menú principal

        // 2. Usamos el método que devuelve el Alumno o null
        var alumno = buscarAlumnoPorDni(dni, alumnos);

        // 3. Pattern Matching: si no es null, lo asignamos a alumnoValido
        if (alumno instanceof Alumno alumnoValido) {
            var indice = buscarIndicePorDni(dni, alumnos);
            markupLine("\n[silver]🔍 INFO: Alumno encontrado (índice: " + indice + ").[/]");
            imprimirInfoAlumno(alumnoValido);
        } else
            // En teoría, este else nunca se debería alcanzar si leerDniValido funciona correctamente.
            markupLine("[red]" + "❌ ERROR Crítico: No se pudo recuperar el alumno después de la búsqueda." + "[/]");
    }

    /*
     * Muestra la información de un alumno dado su ID.
     * * alumnos Vector de Alumno
     */
    static void mostrarInfoAlumnoPorId(Alumno[] alumnos) {
        var regexId = "^\\d+$";

        markupLine("\n[bold aqua]--- INFORMACIÓN DE ALUMNO POR ID ---[/]");
        var idStr = leerCadenaValidada("Introduzca el ID del alumno a buscar:", regexId, "Formato de ID no válido.");
        if (idStr == null)
            return; // el usuario ha cancelado: volvemos al menú principal

        // Conversión a entero
        var id = Integer.parseInt(idStr);

        // Usamos el método que devuelve el Alumno o null
        var alumno = buscarAlumnoPorId(id, alumnos);

        if (alumno instanceof Alumno alumnoValido) {
            var indice = buscarIndicePorId(id, alumnos);
            markupLine("\n[silver]🔍 INFO: Alumno encontrado (índice: " + indice + ").[/]");
            imprimirInfoAlumno(alumnoValido);
        } else
            markupLine("[red]" + "❌ ERROR: Alumno con ID " + id + " no encontrado. Usa la opción 1 (Listar todos) para ver los IDs existentes." + "[/]");
    }

    /*
     * Actualiza el nombre y la nota de un alumno existente
     * con MUESTRA DE DATOS ANTIGUOS/NUEVOS y CONFIRMACIÓN.
     * * alumnos Vector de Alumno
     */
    static void actualizarDatosAlumno(Alumno[] alumnos) {
        markupLine("\n[bold aqua]--- ACTUALIZAR ALUMNO ---[/]");
        markupLine("[silver]Introduzca el DNI del alumno cuyos datos desea actualizar:[/]");

        // 1. Lectura y Validación de DNI (debe existir)
        var dni = leerDniValido(alumnos, false);
        if (dni == null)
            return; // el usuario ha cancelado: volvemos al menú principal

        // Usamos buscarIndicePorDni porque necesitamos la POSICIÓN para modificar el array.
        var indice = buscarIndicePorDni(dni, alumnos);

        // 2. Guardar datos antiguos y mostrarlos
        var alumnoAntiguo = alumnos[indice]; // Sabemos que no es null

        markupLine("\n[silver]--- DATOS ACTUALES (ANTIGUOS) ---[/]");
        imprimirInfoAlumno(alumnoAntiguo);

        // 3. Recoger nuevos datos con validación
        markupLine("[silver]" + "\n✏️ Introduzca los nuevos datos para " + alumnoAntiguo.nombreCompleto() + ":" + "[/]");

        // ¿Desea cambiar el nombre? Si no, se mantiene el antiguo
        var cambiar = pedirConfirmacion("¿Desea cambiar el nombre?");
        String nombreActualizado;
        if (cambiar) {
            nombreActualizado = leerCadenaValidada(
                    "Nuevo Nombre Completo:",
                    REGEX_NOMBRE,
                    "Nombre inválido. Mínimo 3 caracteres, solo letras y espacios.");
            if (nombreActualizado == null)
                return; // el usuario ha cancelado
        } else {
            nombreActualizado = alumnoAntiguo.nombreCompleto();
        }

        // ¿Desea cambiar la nota? Si no, se mantiene la antigua
        cambiar = pedirConfirmacion("¿Desea cambiar la nota?");
        double notaActualizada;
        if (cambiar) {
            var nota = leerNotaValida();
            if (nota == null)
                return; // el usuario ha cancelado
            notaActualizada = nota;
        } else {
            notaActualizada = alumnoAntiguo.nota();
        }

        // 4. Crear el registro PROPUESTO con los datos nuevos (para mostrar la vista previa)
        var alumnoNuevo = new Alumno(
                alumnoAntiguo.id(), // Mantenemos el mismo ID
                alumnoAntiguo.dni(), // Mantenemos el mismo DNI
                nombreActualizado,
                notaActualizada);

        // 5. Mostrar los datos propuestos
        markupLine("\n[silver]--- DATOS PROPUESTOS (NUEVOS) ---[/]");
        imprimirInfoAlumno(alumnoNuevo);

        // 6. Pedir confirmación antes de aplicar
        if (pedirConfirmacion("Actualizar el alumno " + alumnoAntiguo.nombreCompleto() + " (ID: " + alumnoAntiguo.id() + ")")) {
            // 7. Si confirma, aplicar la modificación
            alumnos[indice] = alumnoNuevo; // Reasignar el nuevo record
            markupLine("[green]" + "\n✅ INFO: Datos del alumno con DNI " + dni + " actualizados con éxito." + "[/]");
        } else {
            markupLine("[red]" + "\n🚫 CANCELADO: Actualización de datos para " + dni + " cancelada. Los datos antiguos se mantienen." + "[/]");
        }
    }

    /*
     * Elimina un alumno del vector con MUESTRA DE DATOS y CONFIRMACIÓN.
     * * alumnos Vector de alumnos.
     * total Número actual de alumnos.
     * return Alumno[] El vector a usar a partir de ahora (puede ser uno nuevo si se ha reducido).
     */
    static Alumno[] eliminarAlumnoPorDni(Alumno[] alumnos, int total) {
        markupLine("\n[bold aqua]--- ELIMINAR ALUMNO ---[/]");

        markupLine("[silver]Introduzca el DNI del alumno a eliminar:[/]");
        // Validamos que el DNI exista (false: debe existir)
        var dni = leerDniValido(alumnos, false);
        if (dni == null)
            return alumnos; // el usuario ha cancelado: volvemos al menú principal

        var indice = buscarIndicePorDni(dni, alumnos);

        if (indice != -1) {
            var alumnoAEliminar = alumnos[indice]; // Obtener el alumno antes de borrar

            // 1. Mostrar datos a eliminar
            markupLine("\n[silver]--- ALUMNO A ELIMINAR PERMANENTEMENTE ---[/]");
            imprimirInfoAlumno(alumnoAEliminar);

            // 2. Pedir confirmación
            if (pedirConfirmacion("Eliminar permanentemente al alumno " + alumnoAEliminar.nombreCompleto()
                    + " (ID: " + alumnoAEliminar.id() + ")")) {
                // 3. Si confirma, eliminar y reducir
                alumnos[indice] = null; // Borrado (null)
                total--;
                markupLine("[green]" + "\n✅ INFO: Alumno con DNI " + dni + " eliminado (posición " + indice + ")." + "[/]");

                // Intentar reducir el tamaño del vector si es necesario
                alumnos = reducirSiNecesario(alumnos, total);
            } else {
                // 4. Si cancela, no hacer nada
                markupLine("[red]" + "\n🚫 CANCELADO: Eliminación del alumno con DNI " + dni + " cancelada." + "[/]");
            }
        } else {
            // En teoría, este else nunca se debería alcanzar si leerDniValido funciona correctamente.
            markupLine("[red]" + "❌ ERROR: Alumno con DNI " + dni + " no encontrado. Revisa la lógica." + "[/]");
        }

        return alumnos;
    }

    // --------------------------------------------------------------------
    // ORDENAMIENTO Y LISTADO (USANDO BUBBLE SORT DE RECORDS)
    // --------------------------------------------------------------------

    /*
     * Muestra la lista de alumnos ordenada por DNI.
     * Java no tiene parámetros con valor por defecto: se usa una SOBRECARGA
     * (mismo nombre, distintos parámetros) que llama a la versión completa.
     */
    static void listarAlumnos(Alumno[] alumnos, int total) {
        listarAlumnos(alumnos, total, TipoOrdenamiento.DNI);
    }

    /*
     * Muestra la lista de alumnos, ordenada por DNI o Nota (desc).
     * * alumnos Vector de Alumno.
     * total Número actual de alumnos.
     * ordenamiento Tipo de ordenamiento a aplicar.
     */
    static void listarAlumnos(Alumno[] alumnos, int total, TipoOrdenamiento ordenamiento) {
        markupLine("\n[bold aqua]--- LISTADO DE ALUMNOS ---[/]");

        if (total == 0) {
            markupLine("[yellow]" + "⚠️ INFO: No hay alumnos registrados." + "[/]");
            return;
        }

        // 1. Obtener una copia compacta de los datos válidos
        var vectorAOrdenar = obtenerVectorCompacto(alumnos, total);

        // 2. Ordenar el vector (usando Bubble Sort)
        ordenarVectorAlumnos(vectorAOrdenar, ordenamiento);

        // 3. Imprimir el resultado
        imprimirListado(vectorAOrdenar);
    }

    /*
     * Realiza una copia de los datos válidos a un vector auxiliar sin huecos.
     * * alumnos Vector de origen (con posibles null).
     * total Número actual de alumnos.
     * return Alumno[] Vector de Alumno sin nulos.
     */
    static Alumno[] obtenerVectorCompacto(Alumno[] alumnos, int total) {
        log.debug("Iniciando obtenerVectorCompacto: Preparando {} elementos válidos de un array de {}",
                total, alumnos.length);

        if (total == 0)
            return new Alumno[0]; // Creamos un array vacío.

        // 1. clone(): el array se copia a sí mismo (con sus huecos) y el original no se toca
        var copia = alumnos.clone();

        // 2. Compactar en sitio la copia: datos válidos al principio, huecos al final
        compactarEnSitu(copia);

        // 3. Pasar los datos al vector del tamaño exacto (en [0..total) ya no hay huecos)
        var vectorCompacto = Arrays.copyOf(copia, total);

        log.debug("Vector compacto creado con {} elementos listos para ordenar.", total);

        return vectorCompacto;
    }

    /*
     * Implementación de Bubble Sort para ordenar un vector de Alumno.
     * * alumnosArr El vector de Alumno a ordenar.
     * ordenamiento Tipo de ordenamiento (DNI o NOTA).
     */
    static void ordenarVectorAlumnos(Alumno[] alumnosArr, TipoOrdenamiento ordenamiento) {
        var n = alumnosArr.length;
        if (n <= 1) return;

        log.debug("Iniciando ordenarVectorAlumnos ({}): {} elementos", ordenamiento, n);

        for (var i = 0; i < n - 1; i++) {
            for (var j = 0; j < n - i - 1; j++) {
                var debeIntercambiar = false;
                var alumnoJ = alumnosArr[j];
                var alumnoJ1 = alumnosArr[j + 1];

                if (ordenamiento == TipoOrdenamiento.DNI) {
                    // Ordenar por DNI (Ascendente). compareTo > 0 significa que alumnoJ es lexicográficamente mayor.
                    // Se usa así porque no es un número sino una cadena: String
                    if (alumnoJ.dni().compareTo(alumnoJ1.dni()) > 0) debeIntercambiar = true;
                } else if (ordenamiento == TipoOrdenamiento.NOTA) {
                    // Ordenar por Nota (Descendente). Si la nota actual es MENOR que la siguiente, debe intercambiarse.
                    if (alumnoJ.nota() < alumnoJ1.nota()) debeIntercambiar = true;
                }

                if (debeIntercambiar) {
                    // Intercambio clásico con una variable temporal
                    var temp = alumnosArr[j];
                    alumnosArr[j] = alumnosArr[j + 1];
                    alumnosArr[j + 1] = temp;
                }
            }
        }

        log.debug("Ordenamiento finalizado.");
    }

    /*
     * Muestra el listado de alumnos a partir del vector ordenado, incluyendo el ID.
     * * alumnos Vector de Alumno ordenado.
     */
    static void imprimirListado(Alumno[] alumnos) {
        // Tabla con bordes redondeados dibujada con caracteres de caja.
        // Las columnas se centran/alinean con String.format y anchos fijos.
        markupLine("╭──────┬────────────┬───────────────────────────┬────────╮");
        markupLine("│ [underline]" + centrar("ID", 4) + "[/] │ [underline]" + centrar("DNI", 10)
                + "[/] │ [underline]" + centrar("Nombre", 25) + "[/] │ [underline]" + centrar("Nota", 6) + "[/] │");
        markupLine("├──────┼────────────┼───────────────────────────┼────────┤");

        for (var i = 0; i < alumnos.length; i++) {
            var alumno = alumnos[i];
            markupLine("│ [silver]" + centrar(String.valueOf(alumno.id()), 4) + "[/] │ [silver]"
                    + centrar(alumno.dni(), 10) + "[/] │ [silver]"
                    + centrar(alumno.nombreCompleto(), 25) + "[/] │ [silver]"
                    + centrar(String.format(LOCALE_ES, "%.2f", alumno.nota()), 6) + "[/] │");
        }

        markupLine("╰──────┴────────────┴───────────────────────────┴────────╯");
    }

    // Centra un texto en un ancho fijo rellenando con espacios a ambos lados
    static String centrar(String texto, int ancho) {
        if (texto.length() >= ancho) return texto;
        var izquierda = (ancho - texto.length()) / 2;
        var derecha = ancho - texto.length() - izquierda;
        return " ".repeat(izquierda) + texto + " ".repeat(derecha);
    }

    // --------------------------------------------------------------------
    // ESTADÍSTICAS
    // --------------------------------------------------------------------

    /*
     * Calcula y muestra el número de aprobados, suspensos y la nota media.
     * * alumnos Vector de Alumno.
     * total Número actual de alumnos.
     */
    static void mostrarEstadisticas(Alumno[] alumnos, int total) {
        markupLine("\n[bold aqua]--- ESTADÍSTICAS DEL ALUMNADO ---[/]");
        if (total == 0) {
            markupLine("[yellow]" + "⚠️ INFO: No hay alumnos para calcular estadísticas." + "[/]");
            return;
        }

        var totalNotas = 0.0;
        var aprobados = 0;
        var suspensos = 0;

        // Se recorre el vector principal directamente
        for (var i = 0; i < alumnos.length; i++)
            // Pattern Matching para evitar nulls y asignación directa a 'alumno'
            if (alumnos[i] instanceof Alumno alumno) {
                totalNotas += alumno.nota();
                if (alumno.nota() >= NOTA_APROBADO) // Criterio de aprobado (constante 5.00)
                    aprobados = aprobados + 1;
                else
                    suspensos = suspensos + 1;
            }

        // División con decimales (double) para mantener la precisión
        var notaMedia = totalNotas / total;

        markupLine("[silver]" + "📊 Alumnos totales: " + total + "[/]");
        markupLine("[silver]" + String.format(LOCALE_ES, "🎖️ Aprobados (Nota >= %.2f): %d", NOTA_APROBADO, aprobados) + "[/]");
        markupLine("[silver]" + String.format(LOCALE_ES, "Porcentaje Aprobados: %.2f%%", aprobados * 100.0 / total) + "[/]");
        markupLine("[silver]" + String.format(LOCALE_ES, "🔴 Suspensos (Nota < %.2f): %d", NOTA_APROBADO, suspensos) + "[/]");
        markupLine("[silver]" + String.format(LOCALE_ES, "Porcentaje Suspensos: %.2f%%", suspensos * 100.0 / total) + "[/]");
        markupLine("[bold]" + String.format(LOCALE_ES, "⭐ Nota Media: %.2f", notaMedia) + "[/]");
    }
}
