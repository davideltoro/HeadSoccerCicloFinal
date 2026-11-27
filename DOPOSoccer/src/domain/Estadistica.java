package domain;

/**
 * Estadísticas de un jugador: speed, kick, jump y survival, más los puntos
 * que se usan para mejorarlas.
 * 
 * Todas empiezan en 1 y pueden subir hasta un nivel maximo. Cada punto
 * por encima de 1 suma un 10 % sobre el valor base. Estas estadísticas se
 * mantienen entre partidas (no se reinician como los goles o la vida).
 */
public class Estadistica implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /** Nivel máximo que puede tener cualquier estadística. */
    public static final int NIVEL_MAXIMO = 10;

    private int speed;
    private int kick;
    private int jump;
    private int survival;
    private int puntos;

    /**
     * Crea las estadísticas iniciales: todas en 1 y sin puntos.
     */
    public Estadistica() {
        speed = 1;
        kick = 1;
        jump = 1;
        survival = 1;
        puntos = 0;
    }

    /**
     * Calcula el multiplicador de daño según el nivel de kick.
     * Fórmula: 1 + 0,10 * (kick - 1).
     *
     * @return multiplicador de daño (1.0 con kick 1, 1.9 con kick 10)
     */
    public double getMultiplicadorKick() {
        return 1 + 0.10 * (kick - 1);
    }

    /**
     * Calcula la vida máxima según el nivel de survival.
     * Fórmula: 100 * (1 + 0,10 * (survival - 1)).
     *
     * @return vida máxima (100 con survival 1, 190 con survival 10)
     */
    public int getVidaMax() {
        return 100 + 10 * (survival - 1);
    }

    /**
     * Calcula la velocidad de desplazamiento según el nivel de speed.
     *
     * @return velocidad horizontal en píxeles por segundo
     */
    public double getVelocidadMovimiento() {
        return 200 * (1 + 0.10 * (speed - 1));
    }

    /**
     * Calcula la fuerza del salto según el nivel de jump.
     *
     * @return velocidad vertical inicial del salto en píxeles por segundo
     */
    public double getFuerzaSalto() {
        return 600 * (1 + 0.10 * (jump - 1));
    }

    /**
     * Suma puntos al jugador (por ejemplo, 100 al ganador y 25 al perdedor).
     *
     * @param cantidad puntos a sumar
     */
    public void agregarPuntos(int cantidad) {
        puntos += cantidad;
    }

    /**
     * Calcula cuánto cuesta subir una estadística desde su nivel actual.
     * El costo empieza en 500 y se duplica en cada nivel (500, 1000, 2000...).
     *
     * @param nivelActual nivel actual de la estadística (entre 1 y 9)
     * @return costo en puntos de la siguiente mejora
     */
    public static int getCostoMejora(int nivelActual) {
        return 500 * (int) Math.pow(2, nivelActual - 1);
    }

    /**
     * Sube un nivel la velocidad.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarSpeed() throws HeadSoccerException {
        speed = mejorar(speed);
    }

    /**
     * Sube un nivel la patada (daño al rival).
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarKick() throws HeadSoccerException {
        kick = mejorar(kick);
    }

    /**
     * Sube un nivel el salto.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarJump() throws HeadSoccerException {
        jump = mejorar(jump);
    }

    /**
     * Sube un nivel la vida máxima.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarSurvival() throws HeadSoccerException {
        survival = mejorar(survival);
    }

    /**
     * Valida y cobra una mejora.
     *
     * @param nivelActual nivel actual de la estadística
     * @return el nuevo nivel (nivelActual + 1)
     * @throws HeadSoccerException si el nivel ya es el máximo
     *         ({@link HeadSoccerException#ESTADISTICA_MAXIMA}) o si los puntos
     *         no alcanzan ({@link HeadSoccerException#PUNTOS_INSUFICIENTES})
     */
    private int mejorar(int nivelActual) throws HeadSoccerException {
        if (nivelActual >= NIVEL_MAXIMO) {
            throw new HeadSoccerException(HeadSoccerException.ESTADISTICA_MAXIMA);
        }
        int costo = getCostoMejora(nivelActual);
        if (puntos < costo) {
            throw new HeadSoccerException(HeadSoccerException.PUNTOS_INSUFICIENTES);
        }
        puntos -= costo;
        return nivelActual + 1;
    }

    /** @return nivel de speed (1 a 10) */
    public int getSpeed() {
        return speed;
    }

    /** @return nivel de kick (1 a 10) */
    public int getKick() {
        return kick;
    }

    /** @return nivel de jump (1 a 10) */
    public int getJump() {
        return jump;
    }

    /** @return nivel de survival (1 a 10) */
    public int getSurvival() {
        return survival;
    }

    /** @return puntos acumulados disponibles para mejoras */
    public int getPuntos() {
        return puntos;
    }
}
