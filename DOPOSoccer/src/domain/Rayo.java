package domain;

/**
 * Poder de Camerún: el balón sale recto, cubierto de electricidad.
 * Si golpea al rival lo electrocuta.
 */
public class Rayo extends Poder {

    private static final long serialVersionUID = 1L;

    /** Daño base del tiro (12 del juego original × 5). */
    public static final int DANIO = 60;
    /** Velocidad horizontal del tiro en píxeles por segundo. */
    public static final double VELOCIDAD = 700;

    /**
     * Crea el poder de Camerún.
     */
    public Rayo() {
        super("Camerún", "Rayo", DANIO);
    }

    @Override
    public void lanzar(Balon balon, Jugador tirador) {
        balon.setVelocidad(direccionDe(tirador) * VELOCIDAD, 0);
    }

    @Override
    protected Efecto crearEfecto() {
        return new Electrocutado();
    }
}