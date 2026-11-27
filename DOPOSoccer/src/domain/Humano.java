package domain;

/**
 * Jugador controlado por una persona con el teclado. No decide nada por sí
 * solo: sus acciones llegan desde la presentación. Es quien acumula puntos y
 * mejora sus estadísticas de un partido a otro.
 */
public class Humano extends Jugador {

    private static final long serialVersionUID = 1L;

    /**
     * Crea un jugador humano con estadísticas iniciales.
     *
     * @param posX      posición horizontal inicial
     * @param posY      posición vertical inicial
     * @param izquierdo true si defiende el lado izquierdo
     */
    public Humano(double posX, double posY, boolean izquierdo) {
        super(posX, posY, izquierdo);
    }
}
