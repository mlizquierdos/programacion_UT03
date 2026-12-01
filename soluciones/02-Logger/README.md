# 02. Logger

## Enunciado

Compara dos formas de hacer logging en Java lado a lado, mostrando cómo configurar y usar cada una para escribir mensajes de diferentes niveles de severidad en consola:

1. **java.util.logging**: el sistema de logging que trae Java de serie, sin añadir nada al `pom.xml`.
2. **SLF4J + Logback**: la combinación estándar en proyectos profesionales. SLF4J es la fachada (la API que usa tu código) y Logback la implementación, configurada con el fichero `logback.xml`.

Ambas se usan para mostrar los mismos niveles de log, permitiendo comparar sintaxis, configuración y formato de salida.

## Conceptos Clave

- **java.util.logging**: `Logger.getLogger(Main.class.getName())`, sin dependencias externas.
- **Dependencia Maven `ch.qos.logback:logback-classic`**: trae Logback y, con ella, la fachada SLF4J.
- **Niveles de log**: `TRACE` → `DEBUG` → `INFO` → `WARN` → `ERROR` (SLF4J) / `FINEST` → `FINE` → `INFO` → `WARNING` → `SEVERE` (java.util.logging).
- **Un logger por clase**: se guarda en una constante `private static final`.
- **`LoggerFactory.getLogger(Main.class)`**: obtiene un logger de SLF4J asociado a la clase.
- **`logback.xml`**: en `src/main/resources`; define el formato, el nivel mínimo y los destinos (*appenders*).

## Solución

### Enfoque 1: java.util.logging

1. No hay que instalar nada: viene con el JDK.
2. Crear el logger: `Logger.getLogger(Main.class.getName())`.
3. Llamar a los niveles: `finest`, `fine`, `info`, `warning`, `severe`.
4. Por defecto solo se muestran `INFO` o superior, en dos líneas por mensaje.
5. Ejemplo con datos: `logger.log(Level.INFO, "Proceso {0} completado", nombreProceso)`.

### Enfoque 2: SLF4J + Logback

1. Añadir `logback-classic` al `pom.xml`.
2. Crear el logger: `LoggerFactory.getLogger(Main.class)`.
3. Configurar en `src/main/resources/logback.xml` el formato y el nivel mínimo (`TRACE` en el ejemplo).
4. Llamar a los niveles: `trace`, `debug`, `info`, `warn`, `error`.
5. Ejemplo con datos: `log.info("Proceso {} completado", nombreProceso)`.

### Comparación

| Aspecto | java.util.logging | SLF4J + Logback |
|---------|-------------------|-----------------|
| Instalación | Ninguna (viene con el JDK) | Dependencia en el `pom.xml` |
| Configuración | Programática o `logging.properties` | Fichero `logback.xml` |
| Formato por defecto | Dos líneas por mensaje | Una línea, configurable y con color |
| Marcadores | `{0}`, `{1}`... | `{}` |
| Destinos | Handlers (consola, fichero) | Appenders (consola, fichero, BD...) |
| Uso habitual | Herramientas sencillas, el propio JDK | Proyectos profesionales (Spring Boot...) |
