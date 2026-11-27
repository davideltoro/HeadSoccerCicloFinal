package domain;

/**
 * Balón del partido. Cae por la gravedad y rebota en el suelo, el techo y los
 * lados de la cancha. Puede llevar un tiro de poder: el tiro termina cuando el
 * balón toca al rival, una pared, el techo o un travesaño. Ni el suelo (para
 * que tiros como el Tornado puedan rebotar) ni el propio lanzador lo terminan.
 * Algunos poderes crean balones falsos, que se ven igual pero no hacen goles.
 */
public class Balon extends Entidad {

    private static final long serialVersionUID = 1L;

    /** Fracción de la velocidad que conserva el balón al rebotar. */
    public static final double REBOTE = 0.7;
    /** Diámetro normal del balón en píxeles. */
    public static final int DIAMETRO = 30;

    private int diametro;
    private boolean esReal;
    private Poder poder;
    private Jugador lanzador;
    /** true cuando el tiro de poder ya dejó de tocar a quien lo lanzó. */
    private boolean separadoDelLanzador;
    /** Qué fracción de la gravedad siente el balón (1 = normal, menos = cae más lento). */
    private double factorGravedad = 1;

    /**
     * Crea un balón real, quieto.
     *
     * @param posX     posición horizontal (borde izquierdo)
     * @param posY     posición vertical (borde superior)
     * @param diametro diámetro en píxeles
     */
    public Balon(double posX, double posY, int diametro) {
        this(posX, posY, diametro, true);
    }

    /**
     * Crea un balón real o falso, quieto.
     *
     * @param posX     posición horizontal (borde izquierdo)
     * @param posY     posición vertical (borde superior)
     * @param diametro diámetro en píxeles
     * @param esReal   false si es un balón falso (no hace goles)
     */
    public Balon(double posX, double posY, int diametro, boolean esReal) {
        super(posX, posY);
        this.diametro = diametro;
        this.esReal = esReal;
    }

    /** @return el diámetro del balón */
    @Override
    public int getAncho() {
        return diametro;
    }

    /** @return el diámetro del balón */
    @Override
    public int getAlto() {
        return diametro;
    }

    /**
     * Avanza el balón. Si tiene un factor de gravedad menor que 1 (después de
     * una patada alta), la gravedad lo acelera hacia abajo más despacio.
     *
     * @param deltaTiempo segundos transcurridos
     */
    @Override
    public void actualizar(double deltaTiempo) {
        double velocidadAntes = getVelocidadY();
        aplicarGravedad(deltaTiempo);
        if (factorGravedad != 1) {
            setVelocidad(getVelocidadX(),
                    velocidadAntes + (getVelocidadY() - velocidadAntes) * factorGravedad);
        }
        mover(deltaTiempo);
    }

    /** @return true si es el balón real; false si es uno falso */
    public boolean esReal() {
        return esReal;
    }

    /**
     * Pone el balón quieto en una posición, con gravedad normal.
     *
     * @param posX nueva posición horizontal
     * @param posY nueva posición vertical
     */
    public void reiniciar(double posX, double posY) {
        setPosicion(posX, posY);
        setVelocidad(0, 0);
        factorGravedad = 1;
    }

    /**
     * Rebota el balón contra el suelo, el techo y los lados de la cancha.
     * Si toca el techo o un lado, el tiro de poder que llevaba termina.
     *
     * @param cancha cancha del partido
     */
    public void rebotar(Cancha cancha) {
        boolean tocoPared = false;
        if (getPosY() + diametro > cancha.getNivelSuelo()) {
            setPosicion(getPosX(), cancha.getNivelSuelo() - diametro);
            setVelocidad(getVelocidadX(), -getVelocidadY() * REBOTE);
            factorGravedad = 1;   // al tocar el suelo vuelve la gravedad normal
        }
        if (getPosY() < 0) {
            setPosicion(getPosX(), 0);
            setVelocidad(getVelocidadX(), -getVelocidadY() * REBOTE);
            tocoPared = true;
        }
        if (getPosX() < 0) {
            setPosicion(0, getPosY());
            setVelocidad(-getVelocidadX() * REBOTE, getVelocidadY());
            tocoPared = true;
        }
        if (getPosX() + diametro > cancha.getAncho()) {
            setPosicion(cancha.getAncho() - diametro, getPosY());
            setVelocidad(-getVelocidadX() * REBOTE, getVelocidadY());
            tocoPared = true;
        }
        if (tocoPared) {
            quitarPoder();
        }
    }

    /**
     * Cambia cuánta gravedad siente el balón.
     *
     * @param factor 1 para gravedad normal; menor que 1 para que suba más y caiga más lento
     */
    public void setFactorGravedad(double factor) {
        factorGravedad = factor;
    }

    /**
     * Marca el balón como un tiro de poder. Al salir, el balón todavía está
     * tocando al lanzador; hasta que se separe de él, lo atraviesa.
     *
     * @param poder    poder que lleva el balón
     * @param lanzador jugador que lo lanzó
     */
    public void cargarPoder(Poder poder, Jugador lanzador) {
        this.poder = poder;
        this.lanzador = lanzador;
        separadoDelLanzador = false;
        factorGravedad = 1;   // los tiros de poder usan su propia trayectoria
    }

    /**
     * Quita el poder del balón: vuelve a ser un balón normal.
     */
    public void quitarPoder() {
        poder = null;
        lanzador = null;
        separadoDelLanzador = false;
    }

    /**
     * Revisa si el tiro de poder ya dejó de tocar a su lanzador. Se llama en
     * cada actualización, antes de los rebotes.
     */
    public void actualizarSalida() {
        if (lanzador != null && !separadoDelLanzador && !colisionaCon(lanzador)) {
            separadoDelLanzador = true;
        }
    }

    /**
     * @param jugador jugador a revisar
     * @return true si el balón es un tiro de poder recién lanzado por ese
     *         jugador y todavía no se ha separado de él
     */
    public boolean estaSaliendoDe(Jugador jugador) {
        return jugador == lanzador && !separadoDelLanzador;
    }

    /** @return el poder que lleva el balón, o null si es un balón normal */
    public Poder getPoder() {
        return poder;
    }

    /** @return el jugador que lanzó el tiro de poder, o null */
    public Jugador getLanzador() {
        return lanzador;
    }
}
