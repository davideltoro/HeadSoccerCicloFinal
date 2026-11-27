package domain;

/**
 * Efecto del poder de Corea del Sur: el rival es lanzado hacia su propio arco.
 * Dura 1.5 segundos y mientras tanto el rival no controla su movimiento.
 */
public class Empuje extends Efecto {

    private static final long serialVersionUID = 1L;

    /** Segundos que dura el empuje. */
    public static final double DURACION = 1.5;
    /** Velocidad del empuje en píxeles por segundo. */
    public static final double VELOCIDAD_EMPUJE = 400;

    /**
     * Crea un efecto de empuje.
     */
    public Empuje() {
        super("Empuje", DURACION);
    }

    /**
     * Empuja al jugador hacia su propio arco mientras dura el efecto.
     *
     * @param jugador     jugador empujado
     * @param deltaTiempo segundos transcurridos
     */
    @Override
    public void actualizar(Jugador jugador, double deltaTiempo) {
        super.actualizar(jugador, deltaTiempo);
        double direccion = jugador.esIzquierdo() ? -1 : 1;
        jugador.setVelocidad(direccion * VELOCIDAD_EMPUJE, jugador.getVelocidadY());
    }

    @Override
    public boolean puedeMoverse() {
        return false;
    }
}
