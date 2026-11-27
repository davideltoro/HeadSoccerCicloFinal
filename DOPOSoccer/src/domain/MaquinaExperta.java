package domain;

/**
 * Máquina experta: decide según el estado del partido. Al final ataca si va
 * perdiendo y defiende si va ganando; durante el partido defiende cuando el
 * balón viene peligroso hacia su arco y, si no, ataca.
 */
public class MaquinaExperta extends Maquina {

    private static final long serialVersionUID = 1L;

    /**
     * Crea una máquina experta.
     *
     * @param posX posición horizontal inicial
     * @param posY posición vertical inicial
     */
    public MaquinaExperta(double posX, double posY) {
        super(posX, posY);
    }

    /**
     * Elige entre atacar y defender según el marcador, si el partido está por
     * terminar y hacia dónde va el balón.
     *
     * @param p partido que se está jugando
     */
    @Override
    public void decidirAccion(Partido p) {
        int diferencia = getGoles() - p.getIzquierdo().getGoles();
        boolean finalDelPartido = p.estaPorTerminar();
        boolean enPeligro = p.getBalon().getVelocidadX() > VELOCIDAD_PELIGRO;
        if (diferencia < 0 && finalDelPartido) {
            atacar(p);
        } else if (enPeligro || (diferencia > 0 && finalDelPartido)) {
            defender(p);
        } else {
            atacar(p);
        }
    }
}
