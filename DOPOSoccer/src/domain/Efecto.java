package domain;

/**
 * Efecto temporal que un tiro de poder deja sobre el jugador que golpea.
 * Un jugador solo puede tener un efecto a la vez: si recibe uno nuevo, este
 * reemplaza al anterior. Por defecto un efecto no restringe nada; cada
 * subclase sobrescribe lo que le corresponde.
 */
public abstract class Efecto implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final double duracion;
    private double tiempoRestante;

    /**
     * Crea un efecto.
     *
     * @param nombre   nombre del efecto (para mostrarlo en la interfaz)
     * @param duracion segundos que dura el efecto
     */
    public Efecto(String nombre, double duracion) {
        this.nombre = nombre;
        this.duracion = duracion;
        this.tiempoRestante = duracion;
    }

    /**
     * Se llama una sola vez, cuando el efecto empieza a afectar al jugador.
     * Por defecto no hace nada.
     *
     * @param jugador jugador afectado
     */
    public void iniciar(Jugador jugador) {
    }

    /**
     * Avanza el efecto con el paso del tiempo. Las subclases pueden
     * sobrescribirlo para seguir actuando sobre el jugador en cada actualización.
     *
     * @param jugador     jugador afectado
     * @param deltaTiempo segundos transcurridos
     */
    public void actualizar(Jugador jugador, double deltaTiempo) {
        tiempoRestante = Math.max(0, tiempoRestante - deltaTiempo);
    }

    /**
     * @return true si el efecto ya terminó
     */
    public boolean haTerminado() {
        return tiempoRestante <= 0;
    }

    /**
     * @return true si el jugador puede moverse horizontalmente
     */
    public boolean puedeMoverse() {
        return true;
    }

    /**
     * @return true si el jugador puede saltar
     */
    public boolean puedeSaltar() {
        return true;
    }

    /**
     * @return true si el jugador puede patear
     */
    public boolean puedePatear() {
        return true;
    }

    /**
     * @return factor por el que se multiplica la velocidad del jugador (1 = sin cambio)
     */
    public double getFactorVelocidad() {
        return 1;
    }

    /**
     * @return nombre del efecto
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * @return duración total del efecto en segundos
     */
    public double getDuracion() {
        return duracion;
    }

    /**
     * @return segundos que le quedan al efecto
     */
    public double getTiempoRestante() {
        return tiempoRestante;
    }
}
