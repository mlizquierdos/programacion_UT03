package logger;

import java.util.logging.Level;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// ============================================================
// 02. Logger: java.util.logging frente a SLF4J + Logback
//
// Compara, lado a lado, el logger que trae Java de serie
// (java.util.logging, sin instalar nada) con la combinación más
// usada en proyectos profesionales: SLF4J (fachada) + Logback
// (implementación), que se añade al pom.xml con la dependencia
// ch.qos.logback:logback-classic.
//
// La configuración de Logback está en src/main/resources/logback.xml
// ============================================================
public class Main {

    // Logger de java.util.logging: viene con el JDK
    private static final java.util.logging.Logger julLogger =
            java.util.logging.Logger.getLogger(Main.class.getName());

    // Logger de SLF4J: la implementación (Logback) la elige la dependencia del pom.xml
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Ejemplos de uso de java.util.logging (por defecto muestra INFO o superior)
        julLogger.finest("Mensaje de traza");         // no se ve: por debajo de INFO
        julLogger.fine("Mensaje de depuración");      // no se ve: por debajo de INFO
        julLogger.info("Hola, este es un mensaje informativo.");
        julLogger.warning("¡Cuidado! Algo puede estar mal.");
        julLogger.severe("Ha ocurrido un error grave, el sistema puede caerse.");
        julLogger.log(Level.INFO, "Proceso {0} completado", "carga de notas");

        // Ejemplos de uso de SLF4J + Logback (el nivel mínimo lo fija logback.xml)
        log.trace("Mensaje de traza con SLF4J");
        log.debug("Mensaje de depuración con SLF4J");
        log.info("Hola, este es un mensaje informativo con SLF4J.");
        log.warn("¡Cuidado! Algo puede estar mal con SLF4J.");
        log.error("Ha ocurrido un error con SLF4J.");
        log.info("Proceso {} completado", "carga de notas");

        // Llamamos a métodos que también usan el logger
        procesarLogJul();
        procesarLogSlf4j();
    }

    static void procesarLogJul() {
        julLogger.info("Entrando en el método procesarLogJul()");
        // ... código ...
        julLogger.info("Saliendo del método procesarLogJul()");
    }

    static void procesarLogSlf4j() {
        log.info("Entrando en el método procesarLogSlf4j()");
        // ... código ...
        log.info("Saliendo del método procesarLogSlf4j()");
    }
}
