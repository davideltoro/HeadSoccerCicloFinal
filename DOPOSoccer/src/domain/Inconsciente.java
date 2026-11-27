package domain;

/**
 * Efecto del poder de Nigeria: el jugador queda inconsciente. Es lanzado al
 * aire y durante 3 segundos no puede moverse, saltar ni patear.
 */
public class Inconsciente extends Efecto {

    private static final long serialVersionUID = 1L;

    /** Segundos que dura la inconsciencia. */
    public static final double DURACION = 3;
    /** Velocidad vertical con la que es lanzado al aire, en píxeles por segundo. */
    public static final double VELOCIDAD_LANZAMIENTO = 500;

    /**
     * Crea un efecto de inconsciencia.
     */
    public Inconsciente() {
        super("Inconsciente", DURACION);
    }

    /**
     * Lanza al jugador hacia arriba al empezar el efecto.
     *
     * @param jugador jugador afectado
     */
    @Override
    public void iniciar(Jugador jugador) {
        jugador.setVelocidad(0, -VELOCIDAD_LANZAMIENTO);
    }

    @Override
    public boolean puedeMoverse() {
        return false;
    }

    @Override
    public boolean puedeSaltar() {
        return false;
    }

    @Override
    public boolean puedePatear() {
        return false;
    }
}