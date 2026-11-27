package domain;

/**
 * Partido por goles: gana el primero que llegue a un número de goles
 * predefinido, sin límite de tiempo.
 */
public class PartidoPorGoles extends Partido {

    private static final long serialVersionUID = 1L;

    private int golesMeta;

    /**
     * Crea un partido por goles.
     *
     * @param cancha    cancha donde se juega
     * @param izquierdo jugador del lado izquierdo
     * @param derecho   jugador del lado derecho
     * @param golesMeta goles que hay que alcanzar para ganar
     * @throws HeadSoccerException si la meta no es mayor que cero
     */
    public PartidoPorGoles(Cancha cancha, Jugador izquierdo, Jugador derecho, int golesMeta)
            throws HeadSoccerException {
        super(cancha, izquierdo, derecho);
        if (golesMeta <= 0) {
            throw new HeadSoccerException(HeadSoccerException.VALOR_PARTIDO_INVALIDO);
        }
        this.golesMeta = golesMeta;
    }

    /**
     * Gana el jugador que llegue a la meta de goles.
     */
    @Override
    protected void alAnotar(Jugador anotador) {
        if (anotador.getGoles() >= golesMeta) {
            terminar(anotador);
        }
    }

    /**
     * Este tipo de partido no tiene límite de tiempo.
     */
    @Override
    protected void revisarTiempo() {
    }

    /** @return goles necesarios para ganar */
    public int getGolesMeta() {
        return golesMeta;
    }

    /** @return la meta de goles, por ejemplo "META: 5 GOLES" */
    @Override
    public String getEstado() {
        return "META: " + golesMeta + (golesMeta == 1 ? " GOL" : " GOLES");
    }

    /** @return true si a alguno de los dos le falta un gol para ganar */
    @Override
    public boolean estaPorTerminar() {
        int maximo = Math.max(getIzquierdo().getGoles(), getDerecho().getGoles());
        return maximo >= golesMeta - 1;
    }
}