package domain;

/**
 * Poder de Corea del Sur: el balón sale recto y horizontal a alta velocidad.
 * Si golpea al rival lo empuja hacia su propio arco.
 */
public class AuraAzul extends Poder {

    private static final long serialVersionUID = 1L;

    /** Daño base del tiro (8 del juego original × 5). */
    public static final int DANIO = 40;
    /** Velocidad horizontal del tiro en píxeles por segundo. */
    public static final double VELOCIDAD = 900;

    /**
     * Crea el poder de Corea del Sur.
     */
    public AuraAzul() {
        super("Corea del Sur", "Aura Azul", DANIO);
    }

    @Override
    public void lanzar(Balon balon, Jugador tirador) {
        balon.setVelocidad(direccionDe(tirador) * VELOCIDAD, 0);
    }

    @Override
    protected Efecto crearEfecto() {
        return new Empuje();
    }
}
