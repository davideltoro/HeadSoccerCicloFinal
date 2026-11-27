package domain;

/**
 * Cancha del partido. Sus medidas dependen de la resolución elegida: los
 * arcos miden 1/12 del ancho y 1/3 del alto, y el suelo está al 90 % del alto.
 */
public class Cancha implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private int ancho;
    private int alto;
    private int anchoArco;
    private int altoArco;

    /**
     * Crea una cancha y calcula el tamaño de sus arcos.
     *
     * @param ancho ancho en píxeles
     * @param alto  alto en píxeles
     */
    public Cancha(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        this.anchoArco = ancho / 12;
        this.altoArco = alto / 3;
    }

    /** @return ancho de la cancha */
    public int getAncho() {
        return ancho;
    }

    /** @return alto de la cancha */
    public int getAlto() {
        return alto;
    }

    /** @return ancho (profundidad) de cada arco */
    public int getAnchoArco() {
        return anchoArco;
    }

    /** @return alto de cada arco */
    public int getAltoArco() {
        return altoArco;
    }

    /** @return altura (y) del suelo donde se paran los jugadores */
    public int getNivelSuelo() {
        return alto - alto / 10;
    }

    /**
     * @param b balón a revisar
     * @return true si el centro del balón está dentro del arco izquierdo
     */
    public boolean balonEnArcoIzq(Balon b) {
        double centroX = b.getPosX() + b.getAncho() / 2.0;
        return centroX >= 0 && centroX <= anchoArco && estaALaAlturaDelArco(b);
    }

    /**
     * @param b balón a revisar
     * @return true si el centro del balón está dentro del arco derecho
     */
    public boolean balonEnArcoDer(Balon b) {
        double centroX = b.getPosX() + b.getAncho() / 2.0;
        return centroX >= ancho - anchoArco && centroX <= ancho && estaALaAlturaDelArco(b);
    }

    /**
     * @param b balón a revisar
     * @return true si el centro del balón está entre el suelo y el travesaño
     */
    private boolean estaALaAlturaDelArco(Balon b) {
        double centroY = b.getPosY() + b.getAlto() / 2.0;
        return centroY >= getNivelSuelo() - altoArco && centroY <= getNivelSuelo();
    }
}
