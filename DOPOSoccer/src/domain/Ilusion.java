package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Poder de Estados Unidos: el balón se divide en 8 balones idénticos, uno real
 * y siete falsos. Si golpea al rival lo confunde.
 */
public class Ilusion extends Poder {

    private static final long serialVersionUID = 1L;

    /** Daño base del tiro (6 del juego original × 5). */
    public static final int DANIO = 30;
    /** Velocidad horizontal del tiro en píxeles por segundo. */
    public static final double VELOCIDAD = 600;
    /** Total de balones que aparecen (1 real y 7 falsos). */
    public static final int CANTIDAD_BALONES = 8;
    /** Diferencia de velocidad vertical entre un balón falso y el siguiente. */
    public static final double SEPARACION_FALSOS = 120;

    /**
     * Crea el poder de Estados Unidos.
     */
    public Ilusion() {
        super("Estados Unidos", "Ilusión", DANIO);
    }

    @Override
    public void lanzar(Balon balon, Jugador tirador) {
        balon.setVelocidad(direccionDe(tirador) * VELOCIDAD, 0);
    }

    /**
     * Crea los 7 balones falsos: salen del mismo punto que el real y se
     * abren en abanico, uno hacia arriba y otro hacia abajo.
     */
    @Override
    public List<Balon> crearFalsos(Balon real) {
        List<Balon> falsos = new ArrayList<Balon>();
        for (int i = 0; i < CANTIDAD_BALONES - 1; i++) {
            Balon f = new Balon(real.getPosX(), real.getPosY(), real.getAncho(), false);
            double desvio = (i / 2 + 1) * SEPARACION_FALSOS * (i % 2 == 0 ? -1 : 1);
            f.setVelocidad(real.getVelocidadX(), real.getVelocidadY() + desvio);
            falsos.add(f);
        }
        return falsos;
    }

    /** @return los falsos duran lo mismo que la confusión que causa el poder */
    @Override
    public double getDuracionFalsos() {
        return Confusion.DURACION;
    }

    @Override
    protected Efecto crearEfecto() {
        return new Confusion();
    }
}
