package domain;

/**
 * Partido por tiempo: dura un número de minutos. Gana quien tenga más goles
 * al acabar el tiempo. Si hay empate entra en muerte súbita y gana el primero
 * que marque.
 */
public class PartidoPorTiempo extends Partido {

    private static final long serialVersionUID = 1L;

    /** Segundos finales en los que se considera que el partido está por terminar. */
    public static final double TIEMPO_CRITICO = 30;

    private double segundosLimite;
    private boolean muerteSubita;

    /**
     * Crea un partido por tiempo.
     *
     * @param cancha    cancha donde se juega
     * @param izquierdo jugador del lado izquierdo
     * @param derecho   jugador del lado derecho
     * @param minutos   duración del partido en minutos
     * @throws HeadSoccerException si los minutos no son mayores que cero
     */
    public PartidoPorTiempo(Cancha cancha, Jugador izquierdo, Jugador derecho, int minutos)
            throws HeadSoccerException {
        super(cancha, izquierdo, derecho);
        if (minutos <= 0) {
            throw new HeadSoccerException(HeadSoccerException.VALOR_PARTIDO_INVALIDO);
        }
        segundosLimite = minutos * 60.0;
    }

    /**
     * En muerte súbita el primer gol decide el partido.
     */
    @Override
    protected void alAnotar(Jugador anotador) {
        if (muerteSubita) {
            terminar(anotador);
        }
    }

    /**
     * Al acabarse el tiempo gana quien tenga más goles; si hay empate pasa
     * a muerte súbita.
     */
    @Override
    protected void revisarTiempo() {
        if (muerteSubita || getTiempoTranscurrido() < segundosLimite) {
            return;
        }
        if (getIzquierdo().getGoles() > getDerecho().getGoles()) {
            terminar(getIzquierdo());
        } else if (getDerecho().getGoles() > getIzquierdo().getGoles()) {
            terminar(getDerecho());
        } else {
            muerteSubita = true;
        }
    }

    /** @return segundos que faltan para que se acabe el tiempo */
    public double getSegundosRestantes() {
        return Math.max(0, segundosLimite - getTiempoTranscurrido());
    }

    /** @return true si el partido está empatado al acabar el tiempo y gana el próximo gol */
    public boolean estaEnMuerteSubita() {
        return muerteSubita;
    }

    /** @return "MUERTE SUBITA" si hay empate al acabar el tiempo; si no, el reloj (m:ss) */
    @Override
    public String getEstado() {
        if (muerteSubita) {
            return "MUERTE SUBITA";
        }
        int segundos = (int) Math.ceil(getSegundosRestantes());
        return (segundos / 60) + ":" + String.format("%02d", segundos % 60);
    }

    /** @return true en los últimos TIEMPO_CRITICO segundos (o en muerte súbita) */
    @Override
    public boolean estaPorTerminar() {
        return getSegundosRestantes() <= TIEMPO_CRITICO;
    }
}
