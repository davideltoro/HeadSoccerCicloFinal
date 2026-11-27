package domain;

/**
 * Máquina torpe: cada cierto número de actualizaciones escoge al azar una
 * acción (moverse, saltar, patear, usar el poder o quedarse quieta).
 */
public class MaquinaTorpe extends Maquina {

    private static final long serialVersionUID = 1L;

    /** Actualizaciones que mantiene una decisión antes de escoger otra. */
    private static final int TICKS_POR_DECISION = 10;
    /** Cantidad de acciones posibles (incluida quedarse quieta). */
    private static final int ACCIONES = 6;

    private int ticksRestantes;

    /**
     * Crea una máquina torpe.
     *
     * @param posX posición horizontal inicial
     * @param posY posición vertical inicial
     */
    public MaquinaTorpe(double posX, double posY) {
        super(posX, posY);
    }

    /**
     * Si ya pasó el tiempo de su decisión anterior, escoge otra al azar.
     *
     * @param p partido que se está jugando
     */
    @Override
    public void decidirAccion(Partido p) {
        if (ticksRestantes <= 0) {
            ticksRestantes = TICKS_POR_DECISION;
            detener();
            switch ((int) (Math.random() * ACCIONES)) {
                case 0:
                    moverIzquierda();
                    break;
                case 1:
                    moverDerecha();
                    break;
                case 2:
                    saltar();
                    break;
                case 3:
                    patear(p.getBalon(), p.getIzquierdo());
                    break;
                case 4:
                    activarPoder();
                    break;
                default:
                    break;   // se queda quieta
            }
        }
        ticksRestantes--;
    }
}
