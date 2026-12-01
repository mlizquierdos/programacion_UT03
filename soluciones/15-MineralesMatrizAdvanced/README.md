# 15. Minerales Matriz - Advanced

## Enunciado

Versión pulida de la exploración mineral 2D (ejemplo 14) que incorpora mejoras profesionales:

- **Barra de progreso**: Una barra de progreso con descripción, barra coloreada y porcentaje que avanza en cada paso de la exploración.
- **SLF4J + Logback**: Registro (log) de cada movimiento, recolección y evento del robot: en un fichero diario se guarda todo desde `DEBUG` y en la consola solo los avisos (`WARN`).
- **Texto con estilos (Jansi)**: `markupLine("[bold cyan]...[/]")` para salida con colores y formato en lugar de códigos ANSI escritos a mano.
- **Estado devuelto en un record**: Java no tiene paso por referencia de variables (`ref`), así que el método de cada paso devuelve un record `EstadoRobot` con el mineral, la posición y la dirección actualizados.
- **`switch` como expresión**: Para convertir la dirección (fila, columna) en su texto con flecha.

Se mantiene la lógica base del ejemplo 14 (matriz 10x10, 8 direcciones, records, movimiento) y se profesionaliza la presentación y el registro.

## Conceptos Clave

- **Todo lo del ejemplo 14**: `int[][]`, records `Posicion` y `Direccion`, movimiento en 8 direcciones, limpiar pantalla.
- **Dependencias Maven**: `logback-classic` y `jansi` en el `pom.xml`.
- **SLF4J + Logback**: `logback.xml` con un `ConsoleAppender` filtrado con `ThresholdFilter` (solo `WARN`) y un `RollingFileAppender` diario (`log-AAAA-MM-DD.txt`).
- **`markupLine`**: Método de nuestra clase `ui.Consola` (sobre Jansi) para imprimir líneas con colores, negrita, etc.
- **Sin `ref` en Java**: Los parámetros se pasan siempre por valor; para "devolver varias cosas" se agrupan en un record (`EstadoRobot`).
- **`switch` sobre texto**: `switch (dir.fila() + "," + dir.columna()) { case "-1,-1" -> ...; }`.

## Solución

1. **Configurar el log** en `src/main/resources/logback.xml`:
   - Nivel `DEBUG` al fichero y `WARN` a la consola.
   - Registrar cada movimiento, recolección y evento significativo.

2. **Inicializar la matriz 10x10** y los records de posición y dirección (similar al ejemplo 14).

3. **Bucle de exploración con barra de progreso**:
   - Hasta `MAX_TIME` pasos o hasta que no quede mineral.
   - Tras cada paso, `dibujarBarraProgreso("Explorando minerales...", t, MAX_TIME)`.

4. **Método de cada paso que devuelve el nuevo estado**:
   ```java
   static EstadoRobot accionJuego(int t, EstadoRobot estado, int[][] mapa) {
       // ... buscar mineral, decidir dirección, mover ...
       return new EstadoRobot(cantidadMineral, posicionActual, direccionBusqueda);
   }
   ```

5. **`switch` como expresión** para la dirección:
   ```java
   return switch (dir.fila() + "," + dir.columna()) {
       case "-1,-1" -> "Dirección de búsqueda: ↖️ NW";
       case "-1,0" -> "Dirección de búsqueda: ⬆️ N";
       // ...
       default -> "Dirección de búsqueda: -";
   };
   ```

6. **Salida con `markupLine`**: Colores y formato para el mapa, posición del robot y estadísticas.

> Comparte diagrama de flujo con el ejemplo 14 (MineralesMatriz), ya que la lógica es esencialmente la misma. Las diferencias están en la capa de presentación (Jansi) y en el registro (SLF4J + Logback).
