package domain;

/**
 * Jugador de DOPOSoccer. Puede ser Humano o una máquina.
 * Guarda el estado que se reinicia en cada partido (goles, vida, barra de
 * poder, aura, aturdimiento) y tiene sus propias estadísticas, que se
 * mantienen entre partidos (speed, kick, jump, survival y puntos).
 * Nadie más toca esas estadísticas: se consultan y se mejoran por medio del jugador.
 */
public abstract class Jugador extends Entidad {

    private static final long serialVersionUID = 1L;

    /** Nivel máximo de cualquier estadística del jugador. */
    public static final int NIVEL_MAXIMO = Estadistica.NIVEL_MAXIMO;

    /** Daño base de una patada, antes de aplicar el multiplicador de kick. */
    private static final int DANIO_BASE_PATADA = 10;
    /** Segundos que dura el aturdimiento. */
    private static final double DURACION_ATURDIMIENTO = 3;
    /** Segundos que tarda en llenarse la barra de poder. */
    private static final double SEGUNDOS_CARGA_BARRA = 10;
    /** Fracción de barra que se gana al recibir un gol. */
    private static final double BONO_BARRA_POR_GOL = 0.25;
    /** Velocidad horizontal que da una patada. */
    private static final double IMPULSO_HORIZONTAL = 500;
    /** Velocidad vertical de una patada con el balón en el suelo. */
    private static final double IMPULSO_VERTICAL_BASE = 250;
    /** Velocidad vertical extra cuando el balón está a la altura máxima. */
    private static final double IMPULSO_VERTICAL_EXTRA = 550;
    /** Fracción de la gravedad que siente el balón tras una patada con el balón bien alto (1 = normal). */
    private static final double GRAVEDAD_MINIMA_BALON = 0.4;
    /** Altura del balón (píxeles sobre el suelo) desde la cual el impulso extra es el máximo. */
    private static final double ALTURA_PATADA_MAXIMA = 60;
    /** Tamaño del jugador en píxeles de la cancha. */
    private static final int ANCHO = 60;
    private static final int ALTO = 105;
    /** Qué tan lejos llega el pie hacia adelante. */
    private static final int ALCANCE_PIE = 38;

    private Poder poder;
    private Efecto efecto;
    private boolean izquierdo;
    private int goles;
    private int vida;
    private double barraPoder;
    private boolean auraActiva;
    private double tiempoAturdido;
    private boolean enSuelo;
    private double nivelSuelo;
    private Estadistica estadistica;

    /**
     * Crea un jugador con sus estadísticas iniciales (todas en 1, sin puntos)
     * y listo para jugar.
     *
     * @param posX      posición horizontal inicial
     * @param posY      posición vertical inicial
     * @param izquierdo true si defiende el lado izquierdo de la cancha
     */
    public Jugador(double posX, double posY, boolean izquierdo) {
        super(posX, posY);
        this.izquierdo = izquierdo;
        estadistica = new Estadistica(); // antes de prepararPartido, que usa getVidaMax()
        prepararPartido(posX, posY);
    }

    /**
     * Reinicia el estado del jugador para empezar un partido: 0 goles, vida
     * máxima, barra vacía, sin aura ni aturdimiento y en su posición inicial.
     *
     * @param posX posición horizontal de inicio
     * @param posY posición vertical de inicio
     */
    public void prepararPartido(double posX, double posY) {
        goles = 0;
        vida = getVidaMax();
        barraPoder = 0;
        auraActiva = false;
        tiempoAturdido = 0;
        efecto = null;
        reiniciarPosicion(posX, posY);
    }

    /**
     * Pone al jugador quieto en una posición (por ejemplo, después de un gol).
     *
     * @param posX nueva posición horizontal
     * @param posY nueva posición vertical
     */
    public void reiniciarPosicion(double posX, double posY) {
        setPosicion(posX, posY);
        setVelocidad(0, 0);
    }

    @Override
    public int getAncho() {
        return ANCHO;
    }

    @Override
    public int getAlto() {
        return ALTO;
    }

    /**
     * Avanza el estado del jugador: maneja el aturdimiento y el efecto
     * activo, aplica gravedad, mueve al jugador y carga la barra de poder.
     *
     * @param deltaTiempo segundos transcurridos desde la última actualización
     */
    @Override
    public void actualizar(double deltaTiempo) {
        if (estaAturdido()) {
            setVelocidad(0, getVelocidadY());
            tiempoAturdido -= deltaTiempo;
            if (tiempoAturdido <= 0) {
                tiempoAturdido = 0;
                vida = getVidaMax();
            }
        }
        actualizarEfecto(deltaTiempo);
        aplicarGravedad(deltaTiempo);
        mover(deltaTiempo);
        cargarBarra(deltaTiempo);
    }

    /**
     * Avanza el efecto activo. Si el jugador no puede moverse (efecto o
     * aturdimiento) frena su movimiento horizontal antes de que el efecto
     * actúe (el Empuje, por ejemplo, lo mueve por su cuenta). Cuando el
     * efecto termina lo quita y el jugador queda quieto.
     *
     * @param deltaTiempo segundos transcurridos
     */
    private void actualizarEfecto(double deltaTiempo) {
        if (!puedeMoverse()) {
            setVelocidad(0, getVelocidadY());
        }
        if (efecto != null) {
            efecto.actualizar(this, deltaTiempo);
            if (efecto.haTerminado()) {
                efecto = null;
                setVelocidad(0, getVelocidadY());
            }
        }
    }

    /**
     * Mantiene al jugador dentro de la cancha: lo apoya en el suelo y evita
     * que salga por los lados. Además actualiza si está en el suelo y
     * recuerda dónde está el suelo (lo usa la patada para medir la altura
     * del balón).
     *
     * @param cancha cancha donde se juega el partido
     */
    public void limitarACancha(Cancha cancha) {
        nivelSuelo = cancha.getNivelSuelo();
        enSuelo = false;
        if (getPosY() + getAlto() >= cancha.getNivelSuelo()) {
            setPosicion(getPosX(), cancha.getNivelSuelo() - getAlto());
            setVelocidad(getVelocidadX(), 0);
            enSuelo = true;
        }
        if (getPosX() < 0) {
            setPosicion(0, getPosY());
        }
        if (getPosX() + getAncho() > cancha.getAncho()) {
            setPosicion(cancha.getAncho() - getAncho(), getPosY());
        }
    }

    /**
     * Mueve al jugador a la izquierda con su velocidad (si puede actuar).
     */
    public void moverIzquierda() {
        if (puedeMoverse()) {
            setVelocidad(-getVelocidadMovimiento() * getFactorVelocidad(), getVelocidadY());
        }
    }

    /**
     * Mueve al jugador a la derecha con su velocidad (si puede actuar).
     */
    public void moverDerecha() {
        if (puedeMoverse()) {
            setVelocidad(getVelocidadMovimiento() * getFactorVelocidad(), getVelocidadY());
        }
    }

    /**
     * Detiene el movimiento horizontal del jugador.
     */
    public void detener() {
        if (!puedeMoverse()) {
            return; // el efecto (p. ej. Empuje) controla el movimiento
        }
        setVelocidad(0, getVelocidadY());
    }

    /**
     * Hace saltar al jugador si puede actuar y está en el suelo.
     */
    public void saltar() {
        if (puedeSaltar() && enSuelo) {
            setVelocidad(getVelocidadX(), -getFuerzaSalto());
            enSuelo = false;
        }
    }

    /**
     * Patea. Si el balón está al alcance del pie, solo lo impulsa (sin daño):
     * mientras más alto esté el balón, más alto sale. Si no, y el rival está
     * al alcance, le hace daño según su kick.
     *
     * @param balon balón del partido
     * @param rival jugador contrario
     */
    public void patear(Balon balon, Jugador rival) {
        if (!puedePatear()) {
            return;
        }
        if (alcanzaConElPie(balon)) {
            double direccion = izquierdo ? 1 : -1;
            double factor = getFactorAltura(balon);
            balon.setVelocidad(IMPULSO_HORIZONTAL * direccion,
                    -(IMPULSO_VERTICAL_BASE + IMPULSO_VERTICAL_EXTRA * factor));
            // mientras más alto estaba el balón, más lento cae después
            balon.setFactorGravedad(1 - (1 - GRAVEDAD_MINIMA_BALON) * factor);
        } else if (alcanzaConElPie(rival)) {
            rival.recibirDanio(getDanioPatada());
        }
    }

    /**
     * @param balon balón que se está pateando
     * @return de 0 (balón en el suelo) a 1 (balón a la altura máxima de patada)
     */
    private double getFactorAltura(Balon balon) {
        double altura = nivelSuelo - (balon.getPosY() + balon.getAlto());
        return Math.max(0, Math.min(1, altura / ALTURA_PATADA_MAXIMA));
    }

    /**
     * Indica si una entidad está dentro del alcance del pie del jugador.
     *
     * @param otra balón o jugador a revisar
     * @return true si el rectángulo del pie se cruza con el de la entidad
     */
    private boolean alcanzaConElPie(Entidad otra) {
        double izquierdaPie = izquierdo ? getPosX() + getAncho() : getPosX() - ALCANCE_PIE;
        double derechaPie = izquierdaPie + ALCANCE_PIE;
        double arribaPie = getPosY() + getAlto() / 2.0;
        double abajoPie = getPosY() + getAlto();

        double izquierdaOtra = otra.getPosX();
        double derechaOtra = otra.getPosX() + otra.getAncho();
        double arribaOtra = otra.getPosY();
        double abajoOtra = otra.getPosY() + otra.getAlto();

        return !(izquierdaPie >= derechaOtra || derechaPie <= izquierdaOtra
                || arribaPie >= abajoOtra || abajoPie <= arribaOtra);
    }

    /**
     * Resta vida al jugador. La vida nunca baja de cero y al llegar a cero
     * queda aturdido. Si ya está aturdido, no recibe daño.
     *
     * @param danio puntos de vida a restar
     */
    public void recibirDanio(int danio) {
        if (estaAturdido()) {
            return;
        }
        vida = Math.max(0, vida - danio);
        if (vida == 0) {
            tiempoAturdido = DURACION_ATURDIMIENTO;
        }
    }

    /**
     * Carga la barra de poder; se llena en segundos.
     *
     * @param deltaTiempo segundos transcurridos
     */
    public void cargarBarra(double deltaTiempo) {
        barraPoder = Math.min(1, barraPoder + deltaTiempo / SEGUNDOS_CARGA_BARRA);
    }

    /**
     * Suma un gol al marcador del jugador.
     */
    public void anotarGol() {
        goles++;
    }

    /**
     * Registra que el jugador recibió un gol: su barra de poder sube un cuarto.
     */
    public void recibirGol() {
        barraPoder = Math.min(1, barraPoder + BONO_BARRA_POR_GOL);
    }

    /**
     * Activa el poder si la barra está llena y no tiene ya un aura activa.
     * La barra se vacía y vuelve a cargarse desde ese momento.
     */
    public void activarPoder() {
        if (barraLlena() && !auraActiva) {
            barraPoder = 0;
            auraActiva = true;
        }
    }

    /**
     * @return true si la barra de poder está completa
     */
    public boolean barraLlena() {
        return barraPoder >= 1;
    }

    /**
     * @return true si el jugador no está aturdido
     */
    public boolean puedeActuar() {
        return !estaAturdido();
    }

    /**
     * @return true si puede moverse horizontalmente (ni aturdido ni con un efecto que lo impida)
     */
    public boolean puedeMoverse() {
        return puedeActuar() && (efecto == null || efecto.puedeMoverse());
    }

    /**
     * @return true si puede saltar (ni aturdido ni con un efecto que lo impida)
     */
    public boolean puedeSaltar() {
        return puedeActuar() && (efecto == null || efecto.puedeSaltar());
    }

    /**
     * @return true si puede patear (ni aturdido ni con un efecto que lo impida)
     */
    public boolean puedePatear() {
        return puedeActuar() && (efecto == null || efecto.puedePatear());
    }

    /**
     * @return factor que multiplica la velocidad del jugador (1 si no hay efecto)
     */
    private double getFactorVelocidad() {
        return efecto == null ? 1 : efecto.getFactorVelocidad();
    }

    /**
     * @return el efecto que tiene el jugador, o null si no tiene ninguno
     */
    public Efecto getEfecto() {
        return efecto;
    }

    /**
     * @return multiplicador de daño según el kick
     */
    public double getMultiplicadorKick() {
        return estadistica.getMultiplicadorKick();
    }

    /**
     * @return vida máxima según el survival
     */
    public int getVidaMax() {
        return estadistica.getVidaMax();
    }

    /**
     * @return daño que causa una patada normal (10 por el multiplicador de kick)
     */
    private int getDanioPatada() {
        return (int) Math.round(DANIO_BASE_PATADA * getMultiplicadorKick());
    }

    /**
     * @return velocidad de desplazamiento según el speed
     */
    private double getVelocidadMovimiento() {
        return estadistica.getVelocidadMovimiento();
    }

    /**
     * @return fuerza de salto según el jump
     */
    private double getFuerzaSalto() {
        return estadistica.getFuerzaSalto();
    }

    /**
     * Suma puntos al jugador (al terminar un partido).
     *
     * @param cantidad puntos ganados
     */
    public void agregarPuntos(int cantidad) {
        estadistica.agregarPuntos(cantidad);
    }

    /**
     * Sube un nivel el speed, pagando con los puntos del jugador.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarSpeed() throws HeadSoccerException {
        estadistica.mejorarSpeed();
    }

    /**
     * Sube un nivel el kick, pagando con los puntos del jugador.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarKick() throws HeadSoccerException {
        estadistica.mejorarKick();
    }

    /**
     * Sube un nivel el jump, pagando con los puntos del jugador.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarJump() throws HeadSoccerException {
        estadistica.mejorarJump();
    }

    /**
     * Sube un nivel el survival, pagando con los puntos del jugador.
     * La vida nueva se aplica al empezar el siguiente partido.
     *
     * @throws HeadSoccerException si ya está en el máximo o no hay puntos suficientes
     */
    public void mejorarSurvival() throws HeadSoccerException {
        estadistica.mejorarSurvival();
    }

    /**
     * @return niveles de speed, kick, jump y survival, en ese orden
     */
    public int[] getNiveles() {
        return new int[] { estadistica.getSpeed(), estadistica.getKick(),
                estadistica.getJump(), estadistica.getSurvival() };
    }

    /**
     * @param nivelActual nivel actual de una estadística
     * @return puntos que cuesta subirla un nivel (500, 1000, 2000...)
     */
    public static int getCostoMejora(int nivelActual) {
        return Estadistica.getCostoMejora(nivelActual);
    }

    /**
     * @return goles anotados en el partido actual
     */
    public int getGoles() {
        return goles;
    }

    /**
     * @return vida actual
     */
    public int getVida() {
        return vida;
    }

    /**
     * @return progreso de la barra de poder (de 0 a 1)
     */
    public double getBarraPoder() {
        return barraPoder;
    }

    /**
     * @return true si tiene el aura del poder activa
     */
    public boolean tieneAura() {
        return auraActiva;
    }

    /**
     * @return true si el jugador está aturdido
     */
    public boolean estaAturdido() {
        return tiempoAturdido > 0;
    }

    /**
     * @return puntos acumulados del jugador
     */
    public int getPuntos() {
        return estadistica.getPuntos();
    }

    /**
     * @return true si el jugador defiende el lado izquierdo de la cancha
     */
    public boolean esIzquierdo() {
        return izquierdo;
    }

    /**
     * Asigna el poder del personaje que eligió el jugador.
     *
     * @param poder poder del personaje
     */
    public void setPoder(Poder poder) {
        this.poder = poder;
    }

    /**
     * @return el poder del personaje del jugador
     */
    public Poder getPoder() {
        return poder;
    }

    /**
     * Consume el aura: el jugador ya ejecutó su tiro de poder.
     */
    public void consumirAura() {
        auraActiva = false;
    }

    /**
     * Aplica un efecto al jugador. Si ya tenía uno, el nuevo lo reemplaza.
     *
     * @param nuevo efecto que recibe el jugador
     */
    public void recibirEfecto(Efecto nuevo) {
        efecto = nuevo;
        efecto.iniciar(this);
    }

    /**
     * Decide qué hacer en este instante del partido. Un jugador humano no
     * decide nada por sí solo (lo controla el usuario); las máquinas lo redefinen.
     *
     * @param p partido que se está jugando
     */
    public void decidirAccion(Partido p) {
    }

    /** @return true si el jugador lo controla el computador */
    public boolean esMaquina() {
        return false;
    }

}