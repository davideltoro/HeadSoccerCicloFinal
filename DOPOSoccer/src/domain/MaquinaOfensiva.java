package domain;

/**
 * Máquina ofensiva: su prioridad es anotar, así que siempre va por el balón.
 */
public class MaquinaOfensiva extends Maquina {

    private static final long serialVersionUID = 1L;

    /**
     * Crea una máquina ofensiva.
     *
     * @param posX posición horizontal inicial
     * @param posY posición vertical inicial
     */
    public MaquinaOfensiva(double posX, double posY) {
        super(posX, posY);
    }

    /**
     * Siempre ataca.
     *
     * @param p partido que se está jugando
     */
    @Override
    public void decidirAccion(Partido p) {
        atacar(p);
    }
}
