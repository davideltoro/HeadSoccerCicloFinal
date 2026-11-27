package domain;

/**
 * Máquina defensiva: su prioridad es cuidar su arco. Espera frente a él y
 * solo sale cuando el balón entra en su mitad.
 */
public class MaquinaDefensiva extends Maquina {

    private static final long serialVersionUID = 1L;

    /**
     * Crea una máquina defensiva.
     *
     * @param posX posición horizontal inicial
     * @param posY posición vertical inicial
     */
    public MaquinaDefensiva(double posX, double posY) {
        super(posX, posY);
    }

    /**
     * Siempre defiende.
     *
     * @param p partido que se está jugando
     */
    @Override
    public void decidirAccion(Partido p) {
        defender(p);
    }
}
