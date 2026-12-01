package cine.enums;

// MenuOpcion.java
// ----------------------------------------------------------------------------------
// Enumeración: MenuOpcion
// Propósito: Define las opciones del menú principal, asignando un valor entero a
// cada una para poder mostrarlo en el menú y convertir lo que teclea el usuario.
// ----------------------------------------------------------------------------------

// Nota: en Java un enum NO es un entero. Para asociar un número a cada constante
// le añadimos un atributo (valor) y un constructor.
public enum MenuOpcion {
    // Las opciones se definen con sus valores.
    MOSTRAR(1),
    COMPRAR(2),
    DEVOLVER(3),
    INFORME(4), // Opción 4 ahora es INFORME.
    SALIR(5);

    private final int valor;

    MenuOpcion(int valor) {
        this.valor = valor;
    }

    public int getValor() {
        return valor;
    }

    // Convierte un número tecleado por el usuario en la opción del menú (null si no existe)
    public static MenuOpcion desdeValor(int valor) {
        for (MenuOpcion opcion : values()) {
            if (opcion.valor == valor) {
                return opcion;
            }
        }
        return null;
    }
}
