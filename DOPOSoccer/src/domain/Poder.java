package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Poder de un personaje. Es el tiro especial que el jugador ejecuta cuando,
 * con el aura activa, toca el balón.
 * Cada subclase define cómo sale el tiro y qué  Efecto deja en el rival
 * si lo golpea. El daño base del tiro se multiplica por el multiplicador de
 * kick del jugador que lo lanza.
 */
public abstract class Poder implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private final String pais;
    private final String nombre;
    private final int danioTiro;

    /**
     * Crea un poder.
     *
     * @param pais      país del personaje que lo usa
     * @param nombre    nombre del tiro de poder
     * @param danioTiro daño base del tiro (antes del multiplicador de kick)
     */
    public Poder(String pais, String nombre, int danioTiro) {
        this.pais = pais;
        this.nombre = nombre;
        this.danioTiro = danioTiro;
    }

    /**
     * Hace que el balón salga con el tiro de poder (dirección y velocidad).
     *
     * @param balon   balón que se va a lanzar
     * @param tirador jugador que ejecuta el poder
     */
    public abstract void lanzar(Balon balon, Jugador tirador);

    /**
     * Crea el efecto que recibe el rival si el tiro lo golpea.
     *
     * @return un efecto nuevo
     */
    protected abstract Efecto crearEfecto();

    /**
     * Crea los balones falsos que acompañan al real cuando se lanza el poder.
     * Por defecto un poder no crea ninguno; los poderes que sí lo hacen
     * (como Ilusión) lo redefinen.
     *
     * @param real balón real, ya lanzado
     * @return balones falsos (vacía si no hay)
     */
    public List<Balon> crearFalsos(Balon real) {
        return new ArrayList<Balon>();
    }

    /**
     * @return segundos que duran los balones falsos de este poder (0 si no crea)
     */
    public double getDuracionFalsos() {
        return 0;
    }

    /**
     * Calcula el daño del tiro: danioTiro × multiplicadorKick del tirador.
     *
     * @param tirador jugador que lanzó el tiro
     * @return daño que recibe el rival
     */
    public int calcularDanio(Jugador tirador) {
        return (int) Math.round(danioTiro * tirador.getMultiplicadorKick());
    }

    /**
     * Aplica el daño y el efecto del tiro al rival. Se usa solo cuando el tiro
     * golpea al rival; si entra al arco sin tocarlo, no se llama.
     *
     * @param rival   jugador golpeado
     * @param tirador jugador que lanzó el tiro
     */
    public void aplicarAlRival(Jugador rival, Jugador tirador) {
        rival.recibirDanio(calcularDanio(tirador));
        rival.recibirEfecto(crearEfecto());
    }

    /**
     * @param tirador jugador que lanza el tiro
     * @return 1 si el tirador defiende la izquierda (dispara hacia la derecha), -1 si no
     */
    protected double direccionDe(Jugador tirador) {
        return tirador.esIzquierdo() ? 1 : -1;
    }

    /** @return país del personaje */
    public String getPais() {
        return pais;
    }

    /** @return nombre del tiro de poder */
    public String getNombre() {
        return nombre;
    }

    /** @return daño base del tiro */
    public int getDanioTiro() {
        return danioTiro;
    }
}