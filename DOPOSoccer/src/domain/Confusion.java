package domain;

/**
 * Efecto del poder de Estados Unidos: el rival no sabe cuál es el balón real.
 * Dura 2.5 segundos. No restringe al jugador; solo marca el tiempo durante el
 * cual los balones falsos siguen en la cancha Partido los quita
 * cuando el efecto termina).
 */
public class Confusion extends Efecto {

    private static final long serialVersionUID = 1L;

    /** Segundos que dura la confusión. */
    public static final double DURACION = 2.5;

    /**
     * Crea un efecto de confusión.
     */
    public Confusion() {
        super("Confusión", DURACION);
    }
}
