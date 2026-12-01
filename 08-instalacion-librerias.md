- [8. Instalación de librerías con Maven](#8-instalación-de-librerías-con-maven)
  - [8.1. Maven, el fichero `pom.xml` y los comandos `mvn`](#81-maven-el-fichero-pomxml-y-los-comandos-mvn)
  - [8.2. Configuración: el repositorio local y el fichero `settings.xml`](#82-configuración-el-repositorio-local-y-el-fichero-settingsxml)
  - [8.3. Maven en Eclipse](#83-maven-en-eclipse)
  - [8.4. ¿Qué es un log y sus niveles?](#84-qué-es-un-log-y-sus-niveles)
  - [8.5. java.util.logging](#85-javautillogging)
  - [8.6. SLF4J + Logback](#86-slf4j--logback)
  - [8.7. Jansi: color en la consola](#87-jansi-color-en-la-consola)
  - [8.8. Tabla comparativa de las tres librerías](#88-tabla-comparativa-de-las-tres-librerías)
  - [8.9. Errores comunes al instalar dependencias](#89-errores-comunes-al-instalar-dependencias)
  - [¿Qué viene después?](#qué-viene-después)
  - [Buenas prácticas](#buenas-prácticas)



# 8. Instalación de librerías con Maven

> 💡 **Punto de partida:** ¿De dónde salen los colores de un texto en consola o los mensajes "con estilo" de un programa? No los escribes a mano: se **instalan**. Java viene de serie con una biblioteca estándar enorme, pero para casi todo lo demás —logging serio, consolas con color, validaciones— se usan **librerías de terceros**, que se gestionan con **Maven**. En este punto aprendes a instalarlas y configurarlas con las librerías que usaremos en la unidad.

**Objetivos de aprendizaje:**

- Entender qué es Maven, buscar librerías en Maven Central y añadirlas al `pom.xml`
- Conocer el repositorio local y la configuración de Maven (`settings.xml`) en Windows, Linux y macOS
- Crear, importar y actualizar proyectos Maven desde Eclipse
- Entender qué es un log y elegir el nivel adecuado: de TRACE a ERROR
- Usar el logger que trae Java de serie: `java.util.logging`
- Configurar y usar SLF4J + Logback, logging con múltiples destinos (appenders)
- Dar color a la consola con Jansi y dibujar tablas con `printf`
- Comparar las tres librerías y saber cuándo conviene cada una

## 8.1. Maven, el fichero `pom.xml` y los comandos `mvn`

**Maven** es la **herramienta de construcción y gestión de dependencias** más usada en Java: compila el proyecto, ejecuta las pruebas, lo empaqueta y, sobre todo, **descarga las librerías** que necesita. Una "dependencia" es código ya escrito, empaquetado (un fichero `.jar`) y publicado por alguien (una fundación, una empresa, un desarrollador) que tú descargas y usas en tu proyecto en lugar de reinventarlo.

> 📝 **Nota:** Existe otra herramienta muy usada, **Gradle** (la de los proyectos Android). Hace lo mismo con otra sintaxis; en esta unidad usamos Maven porque Eclipse lo trae integrado.

El repositorio oficial es **Maven Central**, que se consulta en **https://central.sonatype.com/**: ahí buscas la librería por nombre, lees su descripción, sus **versiones** y sus dependencias **antes** de instalarla. Por ejemplo, si buscas `logback-classic` verás su ficha con la última versión publicada y el fragmento XML exacto para añadirla.

**Cómo funciona por dentro:** cada proyecto Maven tiene un fichero **`pom.xml`** (*Project Object Model*) en su carpeta raíz. Al añadir una dependencia a ese fichero, Maven la descarga a un **repositorio local** (se descarga una vez y la aprovechan todos tus proyectos) y la añade al *classpath* al compilar. Esa entrada del `pom.xml` es **la instalación hecha y versionada**: quien clone el proyecto (por ejemplo, desde GitHub) obtendrá exactamente esa versión.

Cada librería se identifica con **tres coordenadas**:

| Coordenada | Significado | Ejemplo |
| :--- | :--- | :--- |
| `groupId` | Organización que la publica (como un paquete al revés) | `ch.qos.logback` |
| `artifactId` | Nombre de la librería | `logback-classic` |
| `version` | Versión concreta | `1.5.12` |

Así queda un `pom.xml` mínimo con dos dependencias, como los de los ejemplos de esta unidad:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <!-- Las coordenadas de TU proyecto -->
  <groupId>dev.dam</groupId>
  <artifactId>logger</artifactId>
  <version>1.0.0</version>

  <properties>
    <maven.compiler.release>21</maven.compiler.release>   <!-- versión de Java -->
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  </properties>

  <!-- Las librerías que usa tu proyecto -->
  <dependencies>
    <dependency>
      <groupId>ch.qos.logback</groupId>
      <artifactId>logback-classic</artifactId>
      <version>1.5.12</version>
    </dependency>
    <dependency>
      <groupId>org.fusesource.jansi</groupId>
      <artifactId>jansi</artifactId>
      <version>2.4.2</version>
    </dependency>
  </dependencies>
</project>
```

Los proyectos Maven siguen siempre la misma **estructura de carpetas**:

```
mi-proyecto/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/          ← tu código (.java), organizado en paquetes
    │   └── resources/     ← ficheros de configuración (p. ej. logback.xml)
    └── test/java/         ← pruebas (las verás más adelante)
```

Los comandos, uno por uno. Todos se ejecutan **dentro de la carpeta del proyecto** (la que contiene el `pom.xml`):

```bash
# Compilar: descarga las dependencias que falten y compila src/main/java
mvn compile

# Empaquetar el proyecto en un .jar dentro de la carpeta target/
mvn package

# Borrar todo lo generado (la carpeta target/)
mvn clean

# Ver el árbol de dependencias: las tuyas y las que traen ellas
mvn dependency:tree

# Truco: ver si hay versiones más nuevas publicadas de tus dependencias
mvn versions:display-dependency-updates

# Ejecutar la clase principal (configurada en el pom.xml con el plugin exec)
mvn exec:java
```

Qué hace cada uno:

- **Añadir una dependencia** — en Maven no hay un comando "instalar": se **edita el `pom.xml`** añadiendo el bloque `<dependency>` (el que copias de Maven Central). Al compilar, Maven la descarga.
- **`mvn compile`** — compila y, de paso, **descarga** al repositorio local todo lo que el `pom.xml` pide y aún no tienes. Conviene ejecutarlo tras clonar un proyecto.
- **`mvn dependency:tree`** — inventario de lo que tienes, con versiones, incluidas las **dependencias transitivas** (las que traen tus dependencias: por ejemplo, Logback trae SLF4J).
- **Quitar una dependencia** — es "desinstalar": borras su bloque del `pom.xml`. La librería sigue en el repositorio local por si la usan otros proyectos, pero tu proyecto ya no la referencia.

📌 Ejemplo real: **Eclipse** tiene un asistente gráfico para añadir dependencias, pero en el ámbito profesional se trabaja directamente con el `pom.xml`: queda en Git, en la documentación y en los pipelines de integración continua sin depender de un IDE.

> 📝 **Nota:** la versión de la dependencia se fija en el `pom.xml`. No se compila "la última" a ciegas: se usa la versión con la que se probó el código, para que mañana el ejemplo siga compilando igual.

> 💡 **Consejo:** tras añadir una dependencia, compila de inmediato (`mvn compile` o, en Eclipse, guardar el `pom.xml`). Si la librería no existe o la versión es errónea, el error aparece al **resolver las dependencias**, no en el código.

## 8.2. Configuración: el repositorio local y el fichero `settings.xml`

Maven guarda todo lo que descarga en el **repositorio local**, una carpeta oculta en tu directorio de usuario. Si alguna vez una descarga se corrompe, borrar la carpeta de esa librería y volver a compilar suele arreglarlo.

| Sistema | Repositorio local | Configuración de usuario |
| :--- | :--- | :--- |
| **Windows** | `C:\Users\<tu-usuario>\.m2\repository` | `C:\Users\<tu-usuario>\.m2\settings.xml` |
| **Linux** | `~/.m2/repository` | `~/.m2/settings.xml` |
| **macOS** | `~/.m2/repository` | `~/.m2/settings.xml` |

De serie, Maven ya sabe descargar de **Maven Central**, así que el fichero `settings.xml` **no es obligatorio**: no existe hasta que lo creas. Se usa cuando hay que cambiar de dónde se descargan las librerías, por ejemplo para usar un **espejo** (*mirror*) del repositorio:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.2.0">
  <mirrors>
    <mirror>
      <id>empresa</id>
      <name>Repositorio interno</name>
      <url>https://repo.empresa.local/maven2</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
```

Cada `<mirror>` sustituye a un repositorio: `url` es la dirección del servidor y `mirrorOf` indica a qué repositorio reemplaza (`central` es Maven Central). Para comprobar la configuración que Maven está usando realmente:

```bash
mvn help:effective-settings
```

📌 Ejemplo real: en una empresa se configura en ese fichero el servidor interno de librerías (un *Nexus* o un *Artifactory*), que guarda copia de lo que se descarga de Maven Central y además publica las librerías propias de la empresa. Mismo fichero, otro repositorio.

> 📝 **Nota:** Si el fichero ya existe, **no lo reescribas a ciegas**: puede tener configuración del centro (un *proxy*, un espejo). Añade tus cambios sin borrar lo que hay, o podrías dejar de poder descargar nada.

## 8.3. Maven en Eclipse

Eclipse (en su paquete *Eclipse IDE for Java Developers*) trae integrado Maven mediante el plugin **m2e**, así que no hace falta instalar Maven aparte para trabajar desde el IDE.

1. **Crear un proyecto:** *File → New → Other... → Maven → Maven Project*. Marca *Create a simple project (skip archetype selection)* e indica el `groupId` y el `artifactId`. Eclipse genera la estructura de carpetas y el `pom.xml`.
2. **Importar un proyecto que ya tiene `pom.xml`** (por ejemplo, uno clonado de GitHub): *File → Import... → Maven → Existing Maven Projects* y selecciona la carpeta. Así se abren todas las soluciones de esta unidad.
3. **Añadir una dependencia:** abre el `pom.xml`, pega el bloque `<dependency>` copiado de Maven Central y **guarda**. Eclipse descarga la librería y la añade al proyecto (aparece en *Maven Dependencies*, en el explorador de paquetes).
4. **Si algo no cuadra:** botón derecho sobre el proyecto → *Maven → Update Project...* (`Alt+F5`). Vuelve a leer el `pom.xml` y resuelve las dependencias.
5. **Ejecutar:** botón derecho sobre la clase con el `main` → *Run As → Java Application*, como cualquier otro proyecto.

El resultado es **idéntico** al de la línea de comandos: Eclipse usa el mismo `pom.xml` y el mismo repositorio local `.m2`.

> 💡 **Consejo:** usa la pestaña *Dependency Hierarchy* del editor del `pom.xml` para **explorar** qué librerías trae cada dependencia, y escribe tú el bloque `<dependency>` en el `pom.xml`: al subir el proyecto a GitHub, todos tendremos exactamente las mismas versiones.

> 📝 **Nota:** Si quieres usar `mvn` también desde la terminal, hay que instalar Maven aparte (https://maven.apache.org/) y añadir su carpeta `bin` al `PATH`. Para trabajar en clase con Eclipse no es imprescindible.

## 8.4. ¿Qué es un log y sus niveles?

Un **log** (o bitácora) es un **registro cronológico de lo que hace un programa**: fecha y hora, un **nivel** y un mensaje —por ejemplo, `2026-11-10 09:15:02 INFO  Usuario ana inició sesión`. A diferencia de un `System.out.println`, un log se puede **filtrar por nivel**, enviar a varios **destinos** (consola, fichero…) y subir o bajar de nivel sin tocar el código. Sirve para diagnosticar: cuando algo falla en producción, lo primero que se mira es el log.

Los mensajes se clasifican en **niveles**, de menos a más grave:

| Nivel (SLF4J) | Cuándo se usa | Ejemplo |
| :--- | :--- | :--- |
| **TRACE** | Detalle extremo, para rastrear el camino interno | "Entrando en calcularPrecio()" |
| **DEBUG** | Información para desarrollador durante la depuración | "Leídos 120 registros de la base de datos" |
| **INFO** | Hechos normales de la aplicación | "Servidor arrancado en el puerto 8080" |
| **WARN** | Algo raro, pero la aplicación sigue funcionando | "Quedan 3 reintentos antes de fallar" |
| **ERROR** | Una operación falló; puede que la aplicación continúe o no | "No se pudo enviar el email a ana@..." |

La regla práctica: en **desarrollo** puedes dejar `DEBUG` o `TRACE` activos para verlo todo; en **producción** se muestra `INFO` o superior, para que el log no se llene de ruido. Cada librería usa sus nombres: SLF4J va de `TRACE` a `ERROR` y `java.util.logging` de `FINEST` a `SEVERE` — los mismos niveles con otras etiquetas.

| SLF4J / Logback | java.util.logging |
| :--- | :--- |
| `TRACE` | `FINEST` / `FINER` |
| `DEBUG` | `FINE` / `CONFIG` |
| `INFO` | `INFO` |
| `WARN` | `WARNING` |
| `ERROR` | `SEVERE` |

📌 Ejemplo real: cuando Netflix te avisa de "hemos detectado un problema en tu cuenta", alguien (o una alarma automática) leyó un log con nivel `ERROR`, con la hora exacta y el identificador de tu sesión.

## 8.5. java.util.logging

`java.util.logging` (conocido como **JUL**) es el **sistema de logging que trae Java de serie**: no hace falta añadir nada al `pom.xml`. Ofrece un `Logger` con niveles y destinos (*handlers*) para consola y fichero. Por defecto muestra en consola los mensajes de nivel `INFO` o superior.

Este es el patrón básico, tal y como aparece en el ejemplo `02-Logger` de esta unidad:

```java
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    // Un logger por clase, con el nombre de la clase
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Niveles, de menos a más grave
        logger.finest("Mensaje de traza");               // no se ve: está por debajo de INFO
        logger.fine("Mensaje de depuración");            // no se ve: está por debajo de INFO
        logger.info("Hola, este es un mensaje informativo.");
        logger.warning("¡Cuidado! Algo puede estar mal.");
        logger.severe("Ha ocurrido un error grave.");

        // Con datos: {0}, {1}... se sustituyen por los parámetros
        logger.log(Level.INFO, "Usuario {0} hizo login", "ana");
    }
}
```

📌 Ejemplo real: muchas herramientas del propio JDK y servidores de aplicaciones Java escriben su traza con JUL. Si un día depuras un programa Java de un banco desde sus logs, es fácil que veas este formato de mensaje.

Dos detalles importantes del uso:

- `Logger.getLogger(Main.class.getName())` — se crea **un logger por clase**, guardado en una constante `static final`; así cada mensaje indica de qué clase viene.
- Su formato por defecto ocupa **dos líneas** por mensaje (fecha y clase en la primera, nivel y texto en la segunda). Se puede cambiar, pero es farragoso; por eso en proyectos reales se suele usar SLF4J + Logback.

## 8.6. SLF4J + Logback

**SLF4J** (*Simple Logging Facade for Java*) es una **fachada**: una API común para escribir logs (`Logger`, `logger.info(...)`). **Logback** es una **implementación** de esa fachada: la que de verdad decide el formato y los **destinos (appenders)**: consola, fichero, base de datos… (web oficial: **https://logback.qos.ch/**). Es la combinación estándar *de facto* en Java: la usan, por ejemplo, las aplicaciones Spring Boot.

Basta una dependencia, porque `logback-classic` trae SLF4J consigo:

```xml
<dependency>
  <groupId>ch.qos.logback</groupId>
  <artifactId>logback-classic</artifactId>
  <version>1.5.12</version>
</dependency>
```

El código solo habla con SLF4J (fíjate en los `import`). También del ejemplo `02-Logger`:

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Niveles de SLF4J (ERROR es el más grave)
        log.debug("Mensaje de depuración con SLF4J");
        log.info("Hola, este es un mensaje informativo con SLF4J.");
        log.warn("¡Cuidado! Algo puede estar mal con SLF4J.");
        log.error("Ha ocurrido un error con SLF4J.");

        // Marcadores de posición {}: no se construye el texto si el nivel está desactivado
        String usuario = "ana";
        log.info("Usuario {} hizo login a las {}", usuario, "09:15");
    }
}
```

La configuración de Logback va en el fichero **`src/main/resources/logback.xml`**. Sin él, Logback muestra todo en consola desde `DEBUG`. Con él decides formato, nivel y destinos:

```xml
<configuration>
  <!-- Destino 1: consola -->
  <appender name="CONSOLA" class="ch.qos.logback.core.ConsoleAppender">
    <encoder>
      <pattern>%d{HH:mm:ss} %-5level %logger{20} - %msg%n</pattern>
    </encoder>
  </appender>

  <!-- Destino 2: fichero (usado en los ejemplos "Advanced") -->
  <appender name="FICHERO" class="ch.qos.logback.core.FileAppender">
    <file>logs/app.log</file>
    <encoder>
      <pattern>%d{yyyy-MM-dd HH:mm:ss} %-5level %logger - %msg%n</pattern>
    </encoder>
  </appender>

  <!-- Nivel mínimo y destinos que se usan -->
  <root level="INFO">
    <appender-ref ref="CONSOLA" />
    <appender-ref ref="FICHERO" />
  </root>
</configuration>
```

📌 Ejemplo real: SLF4J + Logback es el estándar en el ecosistema Java profesional. Las aplicaciones Spring Boot lo traen configurado de serie y guardan en fichero y en sistemas centralizados lo que ocurre en producción, con campos consultables (usuario, operación, duración).

> 💡 **Consejo:** para añadir un segundo destino basta declarar otro `<appender>` y referenciarlo en `<root>`. Los **appenders** se combinan: consola *y* fichero a la vez sin tocar una sola línea de código Java.

> 📝 **Nota:** Usa siempre los marcadores `{}` en lugar de concatenar (`log.debug("Leídos " + n + " registros")`): con `{}`, si el nivel `DEBUG` está desactivado, el texto ni siquiera se construye.

## 8.7. Jansi: color en la consola

**Jansi** no hace logging: hace que tu consola se vea **con color**. Las consolas modernas entienden los **códigos de escape ANSI** (secuencias especiales que cambian el color del texto); Jansi te permite escribirlos sin memorizarlos y, en Windows, se encarga de activarlos en las consolas que no lo hacen solas.

```xml
<dependency>
  <groupId>org.fusesource.jansi</groupId>
  <artifactId>jansi</artifactId>
  <version>2.4.2</version>
</dependency>
```

Este es el corazón del ejemplo `01-JansiBasico` de esta unidad:

```java
import static org.fusesource.jansi.Ansi.ansi;
import static org.fusesource.jansi.Ansi.Color.*;

import org.fusesource.jansi.AnsiConsole;

public class Main {

    public static void main(String[] args) {
        AnsiConsole.systemInstall();   // activa los colores (necesario en Windows)

        // Texto con color: fg = color del texto, reset = vuelve al color normal
        System.out.println(ansi().fg(GREEN).a("Aprobados:").reset().a(" 4 de 5"));
        System.out.println(ansi().fg(RED).bold().a("Suspensos: 1").reset());

        // Una tabla con bordes: se dibuja a mano con printf y caracteres de caja
        System.out.println("┌──────────┬──────┐");
        System.out.printf("│ %-8s │ %4s │%n", "Alumno", "Nota");
        System.out.println("├──────────┼──────┤");
        System.out.printf("│ %-8s │ %4.1f │%n", "Lucía", 7.5);
        System.out.println("└──────────┴──────┘");

        AnsiConsole.systemUninstall(); // deja la consola como estaba
    }
}
```

📌 Ejemplo real: herramientas de línea de comandos escritas en Java, como el propio **Maven**, usan Jansi para colorear su salida (`BUILD SUCCESS` en verde, `ERROR` en rojo); con Jansi obtienes ese acabado en tus propios programas de consola.

> ⚠️ **Advertencia:** La consola **integrada de Eclipse** no interpreta todos los códigos ANSI igual que una terminal de verdad. Si ves símbolos raros en lugar de colores, activa *Window → Preferences → Run/Debug → Console → Interpret ANSI escape sequences* o ejecuta el programa desde una terminal.

> 💡 **Consejo:** Para alinear columnas usa los especificadores de ancho de `printf`: `%-10s` (texto alineado a la izquierda en 10 posiciones), `%5d` (entero alineado a la derecha en 5), `%6.2f` (decimal con 2 decimales en 6 posiciones).

## 8.8. Tabla comparativa de las tres librerías

| Aspecto | java.util.logging | SLF4J + Logback | Jansi |
| :--- | :--- | :--- | :--- |
| **Para qué sirve** | Traza y diagnóstico de la app | Traza y diagnóstico de la app | Presentación en consola (color) |
| **¿Hay que instalarla?** | No: viene con el JDK | Sí: `logback-classic` | Sí: `jansi` |
| **API** | `Logger.getLogger(...)` | `LoggerFactory.getLogger(...)` | Estática (`ansi()`, `AnsiConsole`) |
| **Configuración** | Programática o `logging.properties` | Fichero `logback.xml` | No necesita |
| **Destinos** | Consola, fichero… (handlers) | Consola, fichero, BD… (appenders) | La propia consola |
| **Niveles** | FINEST → SEVERE | TRACE → ERROR | No aplica (colores) |
| **Versiones en los ejemplos** | La del JDK (21) | `1.5.12` | `2.4.2` |
| **Ejemplos de la UD** | `02-Logger` | `02-Logger`, `13`, `15`, `24`, `25` | `01-JansiBasico`, `13`, `15`, `25` |

Como ves, las dos primeras **no compiten**: se dedican a loguear (y el ejemplo `02-Logger` las compara), mientras que Jansi es de **presentación**. Son complementarias: primero registras lo que pasa, luego lo muestras bonito.

## 8.9. Errores comunes al instalar dependencias

- **`Could not resolve dependencies` / `Missing artifact`** — error en el `groupId`, el `artifactId` o la versión, o no hay conexión con Maven Central. Revisa las tres coordenadas copiándolas de Maven Central y, en Eclipse, haz *Maven → Update Project...*.
- **Versión de Java incompatible** — la librería necesita una versión de Java más moderna que la del proyecto. Comprueba `<maven.compiler.release>` en el `pom.xml` y la versión del JDK que usa Eclipse.
- **Olvidar el `import`** — la dependencia está instalada pero falta `import org.slf4j.Logger;` (o el equivalente): el compilador no reconoce los tipos. En Eclipse, `Ctrl+Shift+O` organiza los `import` automáticamente.
- **Editar el `pom.xml` equivocado o dejarlo mal formado** — una etiqueta sin cerrar rompe todo el proyecto. Eclipse marca el error en rojo en el propio `pom.xml`.
- **`SLF4J: No SLF4J providers were found`** — has añadido solo la fachada (`slf4j-api`) sin una implementación. Añade `logback-classic`, que ya incluye la fachada.
- **Mezclar loggers a lo loco** — usar `java.util.logging` y SLF4J a la vez es válido (el ejemplo `02-Logger` los compara), pero en un proyecto real se elige uno para no mantener dos configuraciones.

## ¿Qué viene después?

En el siguiente punto cerraremos la unidad con un resumen completo: mapa conceptual, errores comunes, checklist de supervivencia y glosario de términos clave.

---

**Resumen del punto:**

| Concepto | Descripción |
| :--- | :--- |
| **Maven** | Herramienta de construcción y gestión de dependencias de Java |
| **`pom.xml`** | Fichero del proyecto con sus coordenadas y sus dependencias (`groupId`, `artifactId`, `version`) |
| **Maven Central** | Repositorio oficial de librerías (https://central.sonatype.com/) |
| **Repositorio local / `settings.xml`** | Carpeta `.m2` con lo descargado / configuración opcional de Maven |
| **Log y niveles** | Registro cronológico filtrable: TRACE → ERROR (JUL: FINEST → SEVERE) |
| **java.util.logging** | Logger que trae Java de serie, sin instalar nada |
| **SLF4J + Logback** | Fachada de logging + implementación; configuración en `logback.xml` |
| **Appenders** | Destinos de Logback (consola, fichero…); se combinan en `logback.xml` |
| **Jansi** | Colores en consola con códigos ANSI: `ansi().fg(GREEN).a("...").reset()` |

## Buenas prácticas

- [ ] Declarar las dependencias en el `pom.xml` y no añadir `.jar` sueltos a mano
- [ ] Fijar versiones en el `pom.xml` y no depender de "la última" sin probar
- [ ] Elegir UN logger por proyecto (SLF4J + Logback *o* java.util.logging)
- [ ] Usar marcadores `{}` en los mensajes de SLF4J en lugar de concatenar
- [ ] Separar responsabilidades: el logger registra, Jansi decora la consola
- [ ] Buscar la librería en Maven Central y leer su ficha antes de añadirla
- [ ] Elegir el nivel del log según el entorno: INFO o superior en producción, DEBUG al depurar
