package domain;

/**
 * Efecto del poder de Camerún: el jugador queda electrocutado. No puede
 * saltar y se mueve al 50 % de su velocidad durante 3 segundos.
 */
public class Electrocutado extends Efecto {

    private static final long serialVersionUID = 1L;

    /** Segundos que dura la electrocución. */
    public static final double DURACION = 3;
    /** Fracción de la velocidad normal con la que se mueve. */
    public static final double FACTOR_VELOCIDAD = 0.5;

    /**
     * Crea un efecto de electrocución.
     */
    public Electrocutado() {
        super("Electrocutado", DURACION);
    }

    @Override
    public boolean puedeSaltar() {
        return false;
    }

    @Override
    public double getFactorVelocidad() {
        return FACTOR_VELOCIDAD;
    }
}