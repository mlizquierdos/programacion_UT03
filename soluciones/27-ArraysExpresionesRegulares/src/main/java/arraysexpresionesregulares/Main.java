package arraysexpresionesregulares;

import java.util.Random;
import java.util.Scanner;

import arraysexpresionesregulares.enums.DiasSemana;
import java.util.regex.Pattern;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("✅ ✅");

        arraysMultidimensionalesNormales();
        arraysMultidimensionalesJagged();
        expresioneRegularesinGrupos();
        expresionesRegularesConGrupos();
        jugandoConEnums();

        System.out.println("Pulsa una tecla para finalizar...");
        esperarIntro();
    }

    static void arraysMultidimensionalesNormales() {
        var array = new int[3][4];

        // En Java un array 2D es un array de arrays: length da el número de FILAS.
        // El total de celdas es filas * columnas
        System.out.println("Total:" + array.length * array[0].length);
        // En Java no existe una propiedad "número de dimensiones": un array 2D es un
        // array de arrays, así que el número de dimensiones lo conocemos por su tipo (int[][])
        System.out.println("Dimensiones: 2");
        System.out.println("Filas:" + array.length);
        System.out.println("Columnas:" + array[0].length);

        for (var i = 0; i < array.length; i++) {
            for (var j = 0; j < array[0].length; j++)
                array[i][j] = i + j;
        }

        for (var i = 0; i < array.length; i++) {
            for (var j = 0; j < array[0].length; j++)
                System.out.print(array[i][j] + " ");
            System.out.println();
        }
    }

    static void arraysMultidimensionalesJagged() {
        var array = new int[3][];

        // obligatoriamente debes inicializar cada una de las filas
        for (var i = 0; i < array.length; i++)
            array[i] = new int[4];

        System.out.println("Total:" + array.length);
        System.out.println("Dimensiones: 2 (array de arrays)");

        for (var i = 0; i < array.length; i++) {
            for (var j = 0; j < array[i].length; j++)
                array[i][j] = i + j;
        }

        for (var i = 0; i < array.length; i++) {
            for (var j = 0; j < array[i].length; j++)
                System.out.print(array[i][j] + " ");
            System.out.println();
        }
    }

    static void expresioneRegularesinGrupos() {
        var dni = "69696969X";
        var expresionRegular = "^\\d{8}[A-Z]$";
        var regex = Pattern.compile(expresionRegular);

        if (regex.matcher(dni).find()) {
            System.out.println("DNI válido");
            // El parseo es seguro porque ha pasado la validación
            System.out.println("DNI Completo: " + dni);
            var numero = Integer.parseInt(dni.substring(0, 8));
            var letra = dni.charAt(8);
            System.out.println("Número: " + numero + ", Letra: " + letra);
        } else {
            System.out.println("DNI inválido");
        }
    }

    static void expresionesRegularesConGrupos() {
        var dni = "69696969X";
        // Usando grupos sin alias
        var expresionRegular = "^(\\d{8})([A-Z])$";
        // Usando grupos y alias para el grupo
        //var expresionRegular = "^(?<numero>\\d{8})(?<letra>[A-Z])$";
        var regex = Pattern.compile(expresionRegular);
    
        // Creamos el Matcher y ejecutamos la búsqueda con find()
        var match = regex.matcher(dni);

        if (match.find()) {
            System.out.println("DNI válido");
            // El parseo es seguro porque ha pasado la validación
            // group(0) es la coincidencia completa; group(1), group(2)... los grupos
            System.out.println("DNI Completo: " + match.group(0));
            var numero = Integer.parseInt(match.group(1));
            var letra = match.group(2).charAt(0);
            System.out.println("Número: " + numero + ", Letra: " + letra);

            // Usando alias para el grupo (con el patrón de grupos con nombre)
            //numero = Integer.parseInt(match.group("numero"));
            //letra = match.group("letra").charAt(0);
            System.out.println("Número: " + numero + ", Letra: " + letra);
        } else {
            System.out.println("DNI inválido");
        }
    }

    static void jugandoConEnums() {
        var dia = DiasSemana.LUNES;
        System.out.println("Día de la semana: " + dia);
        // Posición de la constante dentro del enum (empieza en 0)
        System.out.println("Posición (ordinal) del enum: " + dia.ordinal());
        // Valor personalizado que le hemos asignado en el enum
        System.out.println("Valor del enum: " + dia.getValor());

        // Convertimos un entero (posición) a enum: values() devuelve un array con
        // todas las constantes, así que basta con indexarlo
        DiasSemana diaConvertido = DiasSemana.values()[1]; // diaConvertido será MARTES
        System.out.println("Día convertido: " + diaConvertido);

        // ¿Qué pasa si el día no existe en el enum? En Java NO podemos tener un
        // enum con un valor que no sea una de sus constantes:
        //   - DiasSemana.values()[10] lanzaría ArrayIndexOutOfBoundsException
        //   - con nuestro método desdeValor() obtenemos null
        diaConvertido = DiasSemana.desdeValor(10);
        System.out.println("Día convertido: " + diaConvertido);
        diaConvertido = DiasSemana.desdeValor(12);
        System.out.println("Día con valor 12: " + diaConvertido);

        // Obtener el nombre directamente de la constante del enum
        String nombreConstante = DiasSemana.LUNES.name();
        System.out.println("Nombre de la constante: " + nombreConstante);

        // array de dias de la semana aleatorios
        DiasSemana[] diasSemana = new DiasSemana[10];
        Random random = new Random();
        for (int i = 0; i < diasSemana.length; i++) {
            var numeroAleatorio = random.nextInt(0, DiasSemana.values().length); // 0 a 6
            System.out.println("Número aleatorio: " + numeroAleatorio);
            diasSemana[i] = DiasSemana.values()[numeroAleatorio];
            System.out.println("Día aleatorio: " + diasSemana[i]);
        }

        // Mostramos los dias de la semana aleatorios
        System.out.println("Dias de la semana aleatorios:");
        for (var d : diasSemana) {
            System.out.println(d);
        }

        // Casar un String con la clave del enum: valueOf() distingue mayúsculas,
        // por eso pasamos el texto a mayúsculas antes
        var diaString = "Lunes";
        DiasSemana diaCasado = DiasSemana.valueOf(diaString.toUpperCase());
        System.out.println("Día casado: " + diaCasado);
        System.out.println("Valor del enum del día casado: " + diaCasado.getValor());
    }

    // Espera a que el usuario pulse Intro (si hay entrada disponible)
    static void esperarIntro() {
        if (sc.hasNextLine())
            sc.nextLine();
    }
}
