package domain;

/**
 * Poder de Nigeria: un remolino a ras de suelo que rebota rápidamente.
 * Si golpea al rival lo deja inconsciente.
 */
public class Tornado extends Poder {

    private static final long serialVersionUID = 1L;

    /** Daño base del tiro (8 del juego original × 5). */
    public static final int DANIO = 40;
    /** Velocidad horizontal del tiro en píxeles por segundo. */
    public static final double VELOCIDAD = 450;
    /** Velocidad vertical que hace que el balón rebote rápido contra el suelo. */
    public static final double VELOCIDAD_REBOTE = 300;

    /**
     * Crea el poder de Nigeria.
     */
    public Tornado() {
        super("Nigeria", "Tornado", DANIO);
    }

    @Override
    public void lanzar(Balon balon, Jugador tirador) {
        balon.setVelocidad(direccionDe(tirador) * VELOCIDAD, VELOCIDAD_REBOTE);
    }

    @Override
    protected Efecto crearEfecto() {
        return new Inconsciente();
    }
}