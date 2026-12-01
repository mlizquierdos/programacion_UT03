package validadoresstring;

import java.util.regex.Pattern;

// ============================================================
// Validadores de DNI/NIE, matrícula, tarjeta y fecha
// Cada uno en dos versiones: MANUAL y con REGEX
//
// 1. DNI / NIF  : 8 números + letra.  letra = Tabla[numero % 23]
// 2. NIE        : X|Y|Z + 7 números + letra, con X -> 0, Y -> 1, Z -> 2
// 3. Matrícula  : NNNNLLL, con solo 20 letras admitidas
// 4. Tarjeta    : 16 cifras, prefijo Visa/Mastercard, dígito Luhn
// 5. Fecha      : dd-mm-yyyy o dd/mm/yyyy, con grupos de captura
//
// El objetivo es ver cuánto código ahorra la regex... y, sobre todo,
// DÓNDE no puede sustituirnos: la regex valida el FORMATO, pero no
// sabe dividir entre 23, aplicar Luhn ni comprobar rangos.
//
// Temas UD03: 5 (cadenas de texto) y 6 (expresiones regulares)
//
// Fuentes:
//   - Ministerio del Interior, "Cálculo del dígito de control del
//     NIF-NIE" (art. 12 del Real Decreto 255/2025)
//   - Wikipedia, "Matrículas automovilísticas de España"
//   - Wikipedia, "Algoritmo de Luhn" (módulo 10, ISO/IEC 7812-1)
//
// Ejecutar: Run As > Java Application en Eclipse, o mvn compile exec:java
// ============================================================

// ------------------------------------------------------------
// TABLAS OFICIALES
// ------------------------------------------------------------

// El resto de dividir entre 23 dice qué letra corresponde. Indexamos
// con (numero % 23) y el índice YA es la posición de la tabla.
// Ejemplo: 12345678 % 23 = 14 -> posición 14 = 'Z' -> 12345678Z
public class Main {

    static final String LETRAS_DNI = "TRWAGMYFPDXBNJZSQVHLCKE"; // 23 letras
    static final String LETRAS_MATRICULA = "BCDFGHJKLMNPRSTVWXYZ"; // 20 letras
    static final String INICIALES_NIE = "XYZ"; // 3 letras


    public static void main(String[] args) {
        // Las 20 letras que admite una matrícula española: solo consonantes,
        // sin vocales, sin Q y sin la Ñ. Si cambia el reglamento, se cambia
        // ESTA cadena y nada más.

        // Las tres iniciales válidas de un NIE. Cada una vale un número
        // distinto (X -> 0, Y -> 1, Z -> 2), así que en el patrón van tal cual.

        // ------------------------------------------------------------
        // BATERÍA DE PRUEBAS
        // ------------------------------------------------------------
        // Cada caso se pasa por los dos validadores y se compara con lo que
        // esperamos. Si algún validador se equivoca, se marca con ⚠️.

        System.out.println("==================================================");
        System.out.println(" Validadores: DNI, NIE, matrícula, tarjeta y fecha - MANUAL vs REGEX");
        System.out.println("==================================================");

        System.out.println();
        System.out.println("--- 1. DNI / NIF: 8 números y una letra ---");
        imprimirCabecera();
        probarCaso("12345678Z", true, isDniManual("12345678Z"), isDniRegex("12345678Z"));
        probarCaso("12345678A", false, isDniManual("12345678A"), isDniRegex("12345678A"));
        probarCaso("00000000T", true, isDniManual("00000000T"), isDniRegex("00000000T"));
        probarCaso("99999999R", true, isDniManual("99999999R"), isDniRegex("99999999R"));
        probarCaso("12.345.678 z", true, isDniManual("12.345.678 z"), isDniRegex("12.345.678 z"));
        probarCaso("1234567", false, isDniManual("1234567"), isDniRegex("1234567"));
        probarCaso("123456789Z", false, isDniManual("123456789Z"), isDniRegex("123456789Z"));
        probarCaso("123456781", false, isDniManual("123456781"), isDniRegex("123456781"));
        probarCaso("12345678", false, isDniManual("12345678"), isDniRegex("12345678"));
        probarCaso("ABCDEFGH Z", false, isDniManual("ABCDEFGH Z"), isDniRegex("ABCDEFGH Z"));

        System.out.println();
        System.out.println("--- 2. NIE: X|Y|Z, 7 números y una letra ---");
        imprimirCabecera();
        probarCaso("X1234567L", true, isNieManual("X1234567L"), isNieRegex("X1234567L"));
        probarCaso("Y1234567X", true, isNieManual("Y1234567X"), isNieRegex("Y1234567X"));
        probarCaso("Z1234567R", true, isNieManual("Z1234567R"), isNieRegex("Z1234567R"));
        probarCaso("X1234567A", false, isNieManual("X1234567A"), isNieRegex("X1234567A"));
        probarCaso("W1234567L", false, isNieManual("W1234567L"), isNieRegex("W1234567L"));
        probarCaso("X123A567L", false, isNieManual("X123A567L"), isNieRegex("X123A567L"));
        probarCaso("X1234567", false, isNieManual("X1234567"), isNieRegex("X1234567"));
        probarCaso("12345678Z", false, isNieManual("12345678Z"), isNieRegex("12345678Z"));

        System.out.println();
        System.out.println("--- 3. Matrícula: NNNNLLL con 20 letras ---");
        imprimirCabecera();
        probarCaso("1234BCD", true, isMatriculaManual("1234BCD"), isMatriculaRegex("1234BCD"));
        probarCaso("0000BBB", true, isMatriculaManual("0000BBB"), isMatriculaRegex("0000BBB"));
        probarCaso("9999ZZZ", true, isMatriculaManual("9999ZZZ"), isMatriculaRegex("9999ZZZ"));
        probarCaso("7137CHW", true, isMatriculaManual("7137CHW"), isMatriculaRegex("7137CHW"));
        probarCaso("1234 BCD", true, isMatriculaManual("1234 BCD"), isMatriculaRegex("1234 BCD"));
        probarCaso("1234-FTY", true, isMatriculaManual("1234-FTY"), isMatriculaRegex("1234-FTY"));
        probarCaso("1234ABC", false, isMatriculaManual("1234ABC"), isMatriculaRegex("1234ABC"));
        probarCaso("1234QQQ", false, isMatriculaManual("1234QQQ"), isMatriculaRegex("1234QQQ"));
        probarCaso("1234EEE", false, isMatriculaManual("1234EEE"), isMatriculaRegex("1234EEE"));
        probarCaso("12345BC", false, isMatriculaManual("12345BC"), isMatriculaRegex("12345BC"));
        probarCaso("ABCD123", false, isMatriculaManual("ABCD123"), isMatriculaRegex("ABCD123"));
        probarCaso("12345678BCD", false, isMatriculaManual("12345678BCD"), isMatriculaRegex("12345678BCD"));

        System.out.println();
        System.out.println("--- 4. Tarjeta de crédito: 16 cifras + Luhn ---");
        imprimirCabecera();
        probarCaso("4111111111111111", true, isTarjetaManual("4111111111111111"), isTarjetaRegex("4111111111111111"));
        probarCaso("5105105105105100", true, isTarjetaManual("5105105105105100"), isTarjetaRegex("5105105105105100"));
        probarCaso("5555555555554444", true, isTarjetaManual("5555555555554444"), isTarjetaRegex("5555555555554444"));
        probarCaso("4111 1111 1111 1111", true, isTarjetaManual("4111 1111 1111 1111"), isTarjetaRegex("4111 1111 1111 1111"));
        probarCaso("4111-1111-1111-1111", true, isTarjetaManual("4111-1111-1111-1111"), isTarjetaRegex("4111-1111-1111-1111"));
        probarCaso("4111111111111112", false, isTarjetaManual("4111111111111112"), isTarjetaRegex("4111111111111112"));
        probarCaso("5555555555554445", false, isTarjetaManual("5555555555554445"), isTarjetaRegex("5555555555554445"));
        probarCaso("1234567890123452", false, isTarjetaManual("1234567890123452"), isTarjetaRegex("1234567890123452"));
        probarCaso("411111111111111", false, isTarjetaManual("411111111111111"), isTarjetaRegex("411111111111111"));
        probarCaso("378282246310005", false, isTarjetaManual("378282246310005"), isTarjetaRegex("378282246310005"));
        probarCaso("41111111111111111", false, isTarjetaManual("41111111111111111"), isTarjetaRegex("41111111111111111"));
        probarCaso("411111111111111a", false, isTarjetaManual("411111111111111a"), isTarjetaRegex("411111111111111a"));

        System.out.println();
        System.out.println("--- 5. Fecha: dd-mm-yyyy o dd/mm/yyyy ---");
        imprimirCabecera();
        probarCaso("01-02-2020", true, isFechaManual("01-02-2020"), isFechaRegex("01-02-2020"));
        probarCaso("01/02/2020", true, isFechaManual("01/02/2020"), isFechaRegex("01/02/2020"));
        probarCaso("31-12-1999", true, isFechaManual("31-12-1999"), isFechaRegex("31-12-1999"));
        probarCaso("15-06-2026", true, isFechaManual("15-06-2026"), isFechaRegex("15-06-2026"));
        probarCaso("01-02/2020", true, isFechaManual("01-02/2020"), isFechaRegex("01-02/2020"));
        probarCaso(" 15-06-2026 ", true, isFechaManual(" 15-06-2026 "), isFechaRegex(" 15-06-2026 "));
        probarCaso("32-01-2020", false, isFechaManual("32-01-2020"), isFechaRegex("32-01-2020"));
        probarCaso("00-01-2020", false, isFechaManual("00-01-2020"), isFechaRegex("00-01-2020"));
        probarCaso("15-13-2020", false, isFechaManual("15-13-2020"), isFechaRegex("15-13-2020"));
        probarCaso("1-02-2020", false, isFechaManual("1-02-2020"), isFechaRegex("1-02-2020"));
        probarCaso("15.06.2020", false, isFechaManual("15.06.2020"), isFechaRegex("15.06.2020"));
        probarCaso("15-06-20", false, isFechaManual("15-06-20"), isFechaRegex("15-06-20"));
        probarCaso("15-06-1800", false, isFechaManual("15-06-1800"), isFechaRegex("15-06-1800"));
        probarCaso("hola", false, isFechaManual("hola"), isFechaRegex("hola"));

        System.out.println();
        System.out.println("Fin de la batería: 56 comprobaciones.");
    }


    // ------------------------------------------------------------
    // LIMPIEZA DE LA ENTRADA (compartida por los seis validadores)
    // ------------------------------------------------------------

    // Deja el texto como lo escribiría una persona: quita espacios de los
    // extremos, puntos, guiones y espacios intermedios, y lo pasa todo a
    // mayúsculas.
    //   "12.345.678 z"  ->  "12345678Z"
    //   "1234 BCD"      ->  "1234BCD"

    static String limpiar(String texto) {
        return texto.trim()
                    .replace(".", "")
                    .replace("-", "")
                    .replace(" ", "")
                    .toUpperCase();
    }

    // ------------------------------------------------------------
    // 1. DNI / NIF - VERSIÓN MANUAL
    // ------------------------------------------------------------

    // Valida un DNI sin usar ninguna regex: longitud, tipo de cada
    // carácter, parseo del número y módulo 23.
    static boolean isDniManual(String dni) {
        var texto = limpiar(dni);

        // Longitud exacta: 8 números + 1 letra
        if (texto.length() != 9) return false;

        // Con Substring separamos la parte numérica de la letra
        var numeros = texto.substring(0, 8);   // "12345678"
        var letra = texto.substring(8);        // "Z"

        // Antes de parsear, comprobamos uno por uno que sean dígitos:
        // si no lo son, int.Parse lanzaría excepción en vez de decirnos nada
        for (var c : numeros.toCharArray())
            if (c < '0' || c > '9') return false;

        // Parseamos el trozo extraído. Por dentro int.Parse hace el bucle
        // clásico (n = n * 10 + c - '0'), pero eso ya lo delegamos.
        var numero = Integer.parseInt(numeros);
    
        // Aunque no es necesario porque con el modulo lo ya esta "implicito"
        // La letra debe ser una letra válida en el conjunto de letras
        // Pero no es necesario con lo de abajo
        //if(!LETRAS_DNI.contains(letra)) return false;

        // Módulo 23: aquí la regex no llega, es aritmética pura
        var esperada = String.valueOf(LETRAS_DNI.charAt(numero % 23));
        // ¡Ojo! En Java los String se comparan con equals(), nunca con ==
        return letra.equals(esperada);
    }

    // ------------------------------------------------------------
    // 1. DNI / NIF - VERSIÓN REGEX
    // ------------------------------------------------------------

    static boolean isDniRegex(String dni) {
        var texto = limpiar(dni);

        // Montamos el patrón con la MISMA tabla que usa la versión manual:
        //   ^\d{8}[TRWAGMYFPDXBNJZSQVHLCKE]$
        // \d{8} = los 8 dígitos y, entre corchetes, las 23 letras que puede
        // tener un DNI. Si algún día cambia la tabla, cambia el patrón solo.
        var patron = "^\\d{8}[" + LETRAS_DNI + "]$";
        if (!Pattern.compile(patron).matcher(texto).find()) return false;

        // La regex ya nos dice que los 8 primeros son dígitos, así que ni
        // siquiera hace falta comprobarlos: parseamos directamente el trozo.
        var numeros = texto.substring(0, 8);
        var letra = texto.substring(8);
        var numero = Integer.parseInt(numeros);

        // El módulo 23 sigue siendo nuestro: la regex no puede con él
        var esperada = String.valueOf(LETRAS_DNI.charAt(numero % 23));
        return letra.equals(esperada);
    }

    // ------------------------------------------------------------
    // 2. NIE - VERSIÓN MANUAL
    // ------------------------------------------------------------

    // Mismo esqueleto que el DNI, con un paso más: la primera posición no
    // es un dígito, es X, Y o Z, y además vale 0, 1 o 2.
    static boolean isNieManual(String nie) {
        var texto = limpiar(nie);

        // Inicial + 7 números + letra de control = 9
        if (texto.length() != 9) return false;

        // La inicial debe ser X, Y o Z, y nos dice por qué número hay que
        // sustituirla antes de montar el total.
        var inicial = texto.charAt(0);
        var prefijo = "";
        if (inicial == 'X') prefijo = "0";
        else if (inicial == 'Y') prefijo = "1";
        else if (inicial == 'Z') prefijo = "2";
        else return false;

        // Extraemos las partes con Substring y las juntamos:
        //   "0" + "1234567" = "01234567"
        var numeros = texto.substring(1, 8);
        var letra = texto.substring(8);
        var montado = prefijo + numeros;

        // Comprobamos que las 7 cifras sean dígitos, igual que en el DNI
        for (var c : numeros.toCharArray())
            if (c < '0' || c > '9') return false;

        var numero = Integer.parseInt(montado);

        var esperada = String.valueOf(LETRAS_DNI.charAt(numero % 23));
        return letra.equals(esperada);
    }

    // ------------------------------------------------------------
    // 2. NIE - VERSIÓN REGEX
    // ------------------------------------------------------------

    static boolean isNieRegex(String nie) {
        var texto = limpiar(nie);

        // Montamos el patrón igual que en el DNI: las iniciales posibles
        // desde su constante y la letra de control desde la tabla.
        //   ^[XYZ]\d{7}[TRWAGMYFPDXBNJZSQVHLCKE]$
        var patron = "^[" + INICIALES_NIE + "]\\d{7}[" + LETRAS_DNI + "]$";
        if (!Pattern.compile(patron).matcher(texto).find()) return false;

        // La regex nos dice QUE la inicial es X, Y o Z, pero no PUEDE
        // convertirla en 0, 1 o 2: eso es aritmética, no formato.
        var inicial = texto.charAt(0);
        var prefijo = "";
        if (inicial == 'X') prefijo = "0";
        else if (inicial == 'Y') prefijo = "1";
        else prefijo = "2";

        var numeros = texto.substring(1, 8);
        var letra = texto.substring(8);
        var montado = prefijo + numeros;

        var numero = Integer.parseInt(montado);
        var esperada = String.valueOf(LETRAS_DNI.charAt(numero % 23));
        return letra.equals(esperada);
    }

    // ------------------------------------------------------------
    // 3. MATRÍCULA - VERSIÓN MANUAL
    // ------------------------------------------------------------

    // Aquí la regex gana TODO, porque la matrícula es puro formato: no
    // hay módulo 23 ni ningún cálculo. La versión manual son dos bucles
    // y una comprobación contra la lista de 20 letras.
    static boolean isMatriculaManual(String matricula) {
        var mayuscula = limpiar(matricula);

        // NNNNLLL -> 7 caracteres
        if (mayuscula.length() != 7) return false;

        var numeros = mayuscula.substring(0, 4);
        var letras = mayuscula.substring(4);

        // Los 4 primeros deben ser números
        for (var n : numeros.toCharArray())
            if (n < '0' || n > '9') return false;

        // Las 3 últimas deben estar entre las 20 ADMITIDAS.
        // No basta con que sean letras: la A, la E o la Q no se usan,
        // y aquí es donde la comprobación manual se complica.
        for (var l : letras.toCharArray())
            if (LETRAS_MATRICULA.indexOf(l) < 0) return false;

        return true;
    }

    // ------------------------------------------------------------
    // 3. MATRÍCULA - VERSIÓN REGEX
    // ------------------------------------------------------------

    static boolean isMatriculaRegex(String matricula) {
        var mayuscula = limpiar(matricula);

        // Montamos el patrón con la MISMA lista de 20 letras que comprueba
        // la versión manual:
        //   ^\d{4}[BCDFGHJKLMNPRSTVWXYZ]{3}$
        // \d{4} = las 4 cifras y, entre corchetes y con {3}, tres letras
        // de las admitidas. Si cambian las letras, cambia el patrón solo.
        var patron = "^\\d{4}[" + LETRAS_MATRICULA + "]{3}$";
        return Pattern.compile(patron).matcher(mayuscula).find();
    }

    // ------------------------------------------------------------
    // 4. TARJETA DE CRÉDITO - VERSIÓN MANUAL
    // ------------------------------------------------------------

    // Algoritmo de Luhn: el dígito de control de las tarjetas, el primo
    // pobre del módulo 23 del DNI. Se recorre de derecha a izquierda,
    // duplicando cada segundo dígito; si el resultado pasa de 9 se restan
    // 9 (que es lo mismo que sumar sus dos cifras: 16 -> 1+6 = 7).
    // Si la suma total es múltiplo de 10, la tarjeta cuadra.
    static boolean isLuhnValido(String numeros) {
        var suma = 0;
        var doble = false; // empezamos por la derecha, sin duplicar

        for (var i = numeros.length() - 1; i >= 0; i--) {
            var d = numeros.charAt(i) - '0';
            if (doble) {
                d *= 2;
                if (d > 9) d -= 9;
            }
            suma += d;
            doble = !doble;
        }

        return suma % 10 == 0;
    }

    static boolean isTarjetaManual(String tarjeta) {
        var texto = limpiar(tarjeta); // los espacios y guiones no cuentan

        // 16 cifras
        if (texto.length() != 16) return false;

        // Todas deben ser dígitos
        for (var c : texto.toCharArray())
            if (c < '0' || c > '9') return false;

        // Prefijo: Visa empieza por 4, Mastercard por 51-55
        var esVisa = texto.charAt(0) == '4';
        var esMastercard = texto.charAt(0) == '5' && texto.charAt(1) >= '1' && texto.charAt(1) <= '5';
        if (!esVisa && !esMastercard) return false;

        // Y ahora la aritmética: el Luhn. Otro cálculo que la regex no hace.
        return isLuhnValido(texto);
    }

    // ------------------------------------------------------------
    // 4. TARJETA DE CRÉDITO - VERSIÓN REGEX
    // ------------------------------------------------------------

    static boolean isTarjetaRegex(String tarjeta) {
        var texto = limpiar(tarjeta);

        // ^(4\d{15}|5[1-5]\d{14})$
        //   4\d{15}      Visa: un 4 y 15 cifras más = 16
        //   5[1-5]\d{14} Mastercard: un 5, un dígito del 1 al 5 y 14 más = 16
        //   |            o (aquí se ve el operador "o" del tema 6)
        if (!Pattern.compile("^(4\\d{15}|5[1-5]\\d{14})$").matcher(texto).find()) return false;

        // El formato lo resuelve el patrón; el dígito de control, Luhn
        return isLuhnValido(texto);
    }

    // ------------------------------------------------------------
    // 5. FECHA - VERSIÓN MANUAL
    // ------------------------------------------------------------

    // dd-mm-yyyy o dd/mm/yyyy. Ojo: aquí NO vale limpiar, porque el guion
    // y la barra son precisamente el separador que queremos conservar.
    static boolean isFechaManual(String fecha) {
        // Quitamos solo los espacios y unificamos el separador en guion,
        // así el Split de después trocea igual con guion que con barra.
        var texto = fecha.trim().replace('/', '-');

        // 10 caracteres: 2 + 1 + 2 + 1 + 4
        if (texto.length() != 10) return false;

        var partes = texto.split("-");
        if (partes.length != 3) return false;

        // Que todo sean dígitos antes de tocar int.Parse
        for (var parte : partes)
            for (var c : parte.toCharArray())
                if (c < '0' || c > '9') return false;

        // Día: 2 cifras y entre 1 y 31
        if (partes[0].length() != 2) return false;
        var dia = Integer.parseInt(partes[0]);
        if (dia < 1 || dia > 31) return false;

        // Mes: 2 cifras y entre 1 y 12
        if (partes[1].length() != 2) return false;
        var mes = Integer.parseInt(partes[1]);
        if (mes < 1 || mes > 12) return false;

        // Año: 4 cifras y en un rango razonable
        if (partes[2].length() != 4) return false;
        var anio = Integer.parseInt(partes[2]);
        if (anio < 1900 || anio > 2100) return false;

        return true;
    }

    // ------------------------------------------------------------
    // 5. FECHA - VERSIÓN REGEX
    // ------------------------------------------------------------

    // Mismo caso que en 13-EntradasStrings, pero aquí el patrón admite
    // guion O barra y usa grupos con nombre para quedarse con cada trozo.
    static boolean isFechaRegex(String fecha) {
        var texto = fecha.trim();

        // ^(?<dia>\d{2})[-/](?<mes>\d{2})[-/](?<anio>\d{4})$
        //   (?<dia>...)  grupo de captura con nombre: cada paréntesis
        //                guarda una parte y se lee con group("dia")
        //   [-/]         una posición que puede ser guion o barra
        var match = Pattern.compile("^(?<dia>\\d{2})[-/](?<mes>\\d{2})[-/](?<anio>\\d{4})$").matcher(texto);
        if (!match.find()) return false;

        // La regex ya garantiza el formato y los dígitos: parseamos sin miedo
        var dia = Integer.parseInt(match.group("dia"));
        var mes = Integer.parseInt(match.group("mes"));
        var anio = Integer.parseInt(match.group("anio"));

        // Pero los rangos los comprobamos nosotros: la regex no sabe que
        // un mes no puede ser 13
        if (dia < 1 || dia > 31) return false;
        if (mes < 1 || mes > 12) return false;
        if (anio < 1900 || anio > 2100) return false;

        return true;
    }

    // ------------------------------------------------------------
    // IMPRESIÓN DE LA BATERÍA
    // ------------------------------------------------------------

    // Cabecera de las tres tablas, con las columnas alineadas.
    static void imprimirCabecera() {
        var entrada = "Entrada";
        var esperado = "Esperado";
        var manual = "Manual";
        System.out.println(String.format("   %-15s %-9s %-9s Regex", entrada, esperado, manual));
    }

    // Pinta una fila: lo que esperábamos y lo que dicen los dos
    // validadores. Si alguno se aparta de lo esperado, se marca con ⚠️.
    static void probarCaso(String entrada, boolean esperado, boolean manual, boolean regex) {
        var e = esperado ? "válido" : "inválido";
        var m = manual ? "válido" : "inválido";
        var r = regex ? "válido" : "inválido";

        // Si el validador se equivoca, se avisa en lugar de fallar en silencio
        if (manual != esperado) m = "⚠️ " + m;
        if (regex != esperado) r = "⚠️ " + r;

        System.out.println(String.format("   %-15s %-9s %-12s %s", entrada, e, m, r));
    }
}
