# 05. Paso de arrays a métodos, reemplazo, redimensionado y `final`

## Enunciado

Crea una demostración **conceptual** de cómo se pasan los arrays (vectores y matrices) a los métodos. El objetivo es ver con claridad la diferencia entre **tocar el contenido** (que afecta al original) y **reasignar el parámetro** (que se pierde), cómo hacer que un método **reemplace** el array, cómo redimensionar y el uso del modificador `final`. Cada concepto en su **propio método** (SRP).

1. **Contenido compartido**: el método modifica los elementos y el original cambia (el array es un objeto, tipo de referencia).
2. **Reasignar el parámetro**: el método apunta a otro array, pero el original **no** cambia (el parámetro es una copia de la referencia).
3. **Reemplazar devolviendo**: Java no tiene `ref`; el método **devuelve** el array nuevo y el llamador lo asigna (`vector = reemplazar(vector)`).
4. **Redimensionar un vector**: `Arrays.copyOf(vector, n)` crea un array nuevo, copia lo que cabe y lo devuelve.
5. **Redimensionar una matriz**: `Arrays.copyOf` solo copiaría las referencias de las filas, así que se crea la matriz nueva y se copia el solape a mano.
6. **`final` en un vector**: el método lee los elementos, pero no puede reasignar el parámetro (error de compilación).
7. **`final` en una matriz**: mismo principio sobre un array de arrays.

## Conceptos Clave

- **En Java todo se pasa por valor**: con un array, lo que se copia es la **referencia**, no los datos
- Cambiar `datos[i]` afecta al original (misma "caja"); reasignar `datos = new …` no (solo la copia local)
- **Reemplazar un array**: el método lo devuelve con `return` y el llamador hace `variable = metodo(variable)`
- **`Arrays.copyOf(array, n)`**: devuelve un array nuevo; al ampliar, lo nuevo vale `0`; al reducir, el sobrante se pierde. **Hay que asignar el resultado**
- **Redimensionar matrices a mano**: `new int[filas][columnas]` + copia del solape (`Math.min`)
- **`final`** (2.3.6): prohíbe **reasignar** el parámetro, no modificar sus elementos; deja escrito en la firma que el método solo lee

## Solución

1. **`modificarContenido()`**: recorre y duplica cada elemento; el original cambia porque comparten el mismo array.

2. **`reasignar()` / `reemplazar()`**: el primero apunta a otro array y el cambio se pierde; el segundo devuelve el array nuevo y `main` lo guarda en su variable.

3. **`Arrays.copyOf(vector, n)`**: se amplía (las nuevas posiciones a `0`) y se reduce (el sobrante se pierde), asignando siempre el resultado.

4. **`redimensionarMatriz()`**: crea una matriz nueva y copia solo el solape con `Math.min` en filas y columnas.

5. **`sumarContenido(final int[])` / `sumarMatriz(final int[][])`**: reciben el array como `final`; pueden leerlo, pero **no reasignar el parámetro**. Las líneas comentadas marcan lo que falla y lo que, en cambio, sí compila.

## Diagrama

```mermaid
flowchart TD
    A[main: crear array] --> B{¿El método…}
    B -->|modifica datos i| C[El original CAMBIA<br/>mismo array en memoria]
    B -->|reasigna el parámetro| D[El original NO cambia<br/>copia local de la referencia]
    B -->|devuelve un array nuevo| E[El original SÍ cambia<br/>si main asigna el resultado]
    B -->|recibe final| F[Parámetro no reasignable<br/>error de compilación]
    C --> G[Salir]
    D --> G
    E --> G
    F --> G
    style A fill:#4CAF50,color:#fff
    style B fill:#FF9800,color:#fff
    style C fill:#2196F3,color:#fff
    style D fill:#f44336,color:#fff
    style E fill:#4CAF50,color:#fff
    style F fill:#9C27B0,color:#fff
    style G fill:#607D8B,color:#fff
```

```mermaid
flowchart LR
    subgraph Paso["Paso de un array"]
        P1["main: vector"] --> P2["Copia de la REFERENCIA"]
        P2 --> P3["Mismo array<br/>(el contenido se comparte)"]
    end
    subgraph CopyOf["Arrays.copyOf"]
        R1["Array viejo"] --> R2["Array nuevo + copia"]
        R2 --> R3["return: main asigna<br/>vector = Arrays.copyOf(...)"]
    end
    style P1 fill:#607D8B,color:#fff
    style P2 fill:#FF9800,color:#fff
    style P3 fill:#2196F3,color:#fff
    style R1 fill:#607D8B,color:#fff
    style R2 fill:#9C27B0,color:#fff
    style R3 fill:#4CAF50,color:#fff
```

> 💡 **Consejo:** Dibuja en papel la "caja" del array y la "flecha" (la referencia) que apunta a ella. Cuando el método toca la caja, se ve en `main`; cuando mueve su flecha, `main` sigue apuntando a la de antes, salvo que el método la devuelva y `main` la guarde.
