package domain;

/**
 * Jugador controlado por el computador. Siempre juega a la derecha: ataca
 * hacia la izquierda y defiende el arco derecho. Cada perfil decide qué hacer
 * en decidirAccion, usando atacar y defender.
 * La máquina no acumula progreso: juega siempre con las estadísticas base
 * (todas en 1) y los puntos que gane no se usan.
 * Para crear un perfil nuevo basta con una subclase MaquinaNombre con un
 * constructor (double, double).
 */
public abstract class Maquina extends Jugador {

    private static final long serialVersionUID = 1L;

    /** Distancia entre su centro y el del balón desde la que patea. */
    private static final double DISTANCIA_PATADA = 45;
    /** Distancia al balón desde la que intenta jugarlo. */
    private static final double ALCANCE = 80;
    /** Margen para considerar que ya llegó a donde iba. */
    private static final double TOLERANCIA = 8;
    /** Velocidad del balón hacia su arco a partir de la cual lo espera. */
    protected static final double VELOCIDAD_PELIGRO = 50;

    /**
     * Crea una máquina en el lado derecho.
     *
     * @param posX posición horizontal inicial
     * @param posY posición vertical inicial
     */
    protected Maquina(double posX, double posY) {
        super(posX, posY, false);
    }

    /**
     * Decide qué hacer en este instante según el perfil.
     *
     * @param p partido que se está jugando
     */
    @Override
    public abstract void decidirAccion(Partido p);

    /** @return siempre true */
    @Override
    public boolean esMaquina() {
        return true;
    }

    /**
     * Se pone detrás del balón y lo patea hacia el arco rival. Si el balón
     * viene hacia su arco, lo espera en vez de correr hacia él (si corre, el
     * balón le pasa por encima y no lo alcanza). Usa el poder apenas puede.
     *
     * @param p partido que se está jugando
     */
    protected void atacar(Partido p) {
        Balon b = p.getBalon();
        activarPoder();
        double objetivo = centroX(b) + DISTANCIA_PATADA;
        if (b.getVelocidadX() > VELOCIDAD_PELIGRO && objetivo < centroX(this)) {
            detener();
        } else {
            irHacia(objetivo);
        }
        if (Math.abs(centroX(b) - centroX(this)) > ALCANCE) {
            return;
        }
        if (centroX(b) < centroX(this) && b.getPosY() + b.getAlto() > getPosY()) {
            patear(b, p.getIzquierdo());
        } else {
            saltar();
        }
    }

    /**
     * Espera frente a su arco y sale a despejar si el balón entra en su mitad.
     *
     * @param p partido que se está jugando
     */
    protected void defender(Partido p) {
        if (balonEnMiMitad(p)) {
            atacar(p);
        } else {
            Cancha c = p.getCancha();
            irHacia(c.getAncho() - c.getAnchoArco() - getAncho());
        }
    }

    /**
     * @param p partido que se está jugando
     * @return true si el balón está en la mitad derecha de la cancha
     */
    protected boolean balonEnMiMitad(Partido p) {
        return centroX(p.getBalon()) > p.getCancha().getAncho() / 2.0;
    }

    /**
     * Camina hacia una posición horizontal y se detiene al llegar.
     *
     * @param x posición a la que quiere llegar (su centro)
     */
    private void irHacia(double x) {
        double dx = x - centroX(this);
        if (dx > TOLERANCIA) {
            moverDerecha();
        } else if (dx < -TOLERANCIA) {
            moverIzquierda();
        } else {
            detener();
        }
    }

    /**
     * @param e entidad
     * @return centro horizontal de la entidad
     */
    private static double centroX(Entidad e) {
        return e.getPosX() + e.getAncho() / 2.0;
    }
}
