package domain;

/**
 * Objeto que se mueve en la cancha (jugadores y balones). Tiene posición
 * (esquina superior izquierda), velocidad y un rectángulo para los choques.
 * El eje y crece hacia abajo, como en la pantalla.
 */
public abstract class Entidad implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /** Aceleración de la gravedad en píxeles por segundo al cuadrado. */
    public static final int GRAVEDAD = 1500;

    private double posX;
    private double posY;
    private double velX;
    private double velY;

    /**
     * Crea la entidad quieta en una posición.
     *
     * @param posX posición horizontal (borde izquierdo)
     * @param posY posición vertical (borde superior)
     */
    public Entidad(double posX, double posY) {
        this.posX = posX;
        this.posY = posY;
        this.velX = 0;
        this.velY = 0;
    }

    /** @return posición horizontal (borde izquierdo) */
    public double getPosX() {
        return posX;
    }

    /** @return posición vertical (borde superior) */
    public double getPosY() {
        return posY;
    }

    /** @return velocidad horizontal en píxeles por segundo (positiva hacia la derecha) */
    public double getVelocidadX() {
        return velX;
    }

    /** @return velocidad vertical en píxeles por segundo (positiva hacia abajo) */
    public double getVelocidadY() {
        return velY;
    }

    /**
     * Pone la entidad en una posición.
     *
     * @param posX nueva posición horizontal
     * @param posY nueva posición vertical
     */
    public void setPosicion(double posX, double posY) {
        this.posX = posX;
        this.posY = posY;
    }

    /**
     * Cambia la velocidad de la entidad.
     *
     * @param velX nueva velocidad horizontal
     * @param velY nueva velocidad vertical
     */
    public void setVelocidad(double velX, double velY) {
        this.velX = velX;
        this.velY = velY;
    }

    /**
     * Suma la gravedad a la velocidad vertical.
     *
     * @param deltaTiempo segundos transcurridos
     */
    public void aplicarGravedad(double deltaTiempo) {
        velY += GRAVEDAD * deltaTiempo;
    }

    /**
     * Mueve la entidad según su velocidad.
     *
     * @param deltaTiempo segundos transcurridos
     */
    public void mover(double deltaTiempo) {
        posX += velX * deltaTiempo;
        posY += velY * deltaTiempo;
    }

    /** @return ancho del rectángulo de choque */
    public abstract int getAncho();

    /** @return alto del rectángulo de choque */
    public abstract int getAlto();

    /**
     * Avanza la entidad un paso de tiempo (cada subclase decide cómo).
     *
     * @param deltaTiempo segundos transcurridos
     */
    public abstract void actualizar(double deltaTiempo);

    /**
     * Indica si los rectángulos de las dos entidades se cruzan.
     *
     * @param entidad otra entidad
     * @return true si se tocan
     */
    public boolean colisionaCon(Entidad entidad) {
        double izquierdaA = this.posX;
        double derechaA = this.posX + this.getAncho();
        double arribaA = this.posY;
        double abajoA = this.posY + this.getAlto();

        double izquierdaB = entidad.getPosX();
        double derechaB = entidad.getPosX() + entidad.getAncho();
        double arribaB = entidad.getPosY();
        double abajoB = entidad.getPosY() + entidad.getAlto();

        return !(izquierdaA >= derechaB || derechaA <= izquierdaB || arribaA >= abajoB || abajoA <= arribaB);
    }
}
