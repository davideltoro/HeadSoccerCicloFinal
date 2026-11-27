package domain;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;


/**
 * Log de errores para los programadores. Cada error se agrega al final del
 * archivo HeadSoccer.log con la fecha, el mensaje y la traza completa.
 */
public class Log {

    /** Nombre del registro y del archivo (NOMBRE + ".log"). */
    public static final String NOMBRE = "HeadSoccer";

    private Log() {
    }

    /**
     * Registra un error en el archivo de log. Si el archivo no se puede
     * escribir, lo avisa por consola sin cerrar el juego.
     *
     * @param e error que se quiere registrar
     */
    public static void record(Throwable e) {
        Logger logger = Logger.getLogger(NOMBRE);
        logger.setUseParentHandlers(false);
        try {
            FileHandler file = new FileHandler(NOMBRE + ".log", true);
            file.setFormatter(new SimpleFormatter());
            logger.addHandler(file);
            logger.log(Level.SEVERE, e.toString(), e);
            logger.removeHandler(file);
            file.close();
        } catch (IOException | SecurityException oe) {
            System.err.println("No se pudo escribir el log: " + oe.getMessage());
        }
    }
}