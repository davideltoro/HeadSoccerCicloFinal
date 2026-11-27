package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Un partido de DOPOSoccer entre dos jugadores. Maneja lo que tienen en común
 * todos los partidos: el balón (y los balones falsos que crean algunos poderes), los tiros de
 * poder, los goles, la pausa y el reparto de puntos.
 *
 * Lo que cambia entre tipos de partido (cuándo se acaba) lo definen las
 * subclases: PartidoPorTiempo y PartidoPorGoles.
 */
public abstract class Partido implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /** Puntos que recibe el ganador. */
    public static final int PUNTOS_GANADOR = 100;
    /** Puntos que recibe el perdedor. */
    public static final int PUNTOS_PERDEDOR = 25;
    /** Grosor del travesaño (la barra de arriba de cada arco) en píxeles. */
    public static final int GROSOR_TRAVESANO = 8;

    private Cancha cancha;
    private Balon balon;                 // el balón real
    private List<Balon> falsos;          // balones falsos que crea algún poder
    private double tiempoFalsos;
    private Jugador izquierdo;
    private Jugador derecho;

    private double tiempoTranscurrido;
    private boolean pausado;
    private boolean terminado;
    private Jugador ganador;

    /**
     * Crea un partido listo para jugar: marcador 0-0, barras vacías, vida
     * al máximo y todos en su posición inicial.
     *
     * @param cancha    cancha donde se juega
     * @param izquierdo jugador que defiende el lado izquierdo
     * @param derecho   jugador que defiende el lado derecho
     */
    protected Partido(Cancha cancha, Jugador izquierdo, Jugador derecho) {
        this.cancha = cancha;
        this.izquierdo = izquierdo;
        this.derecho = derecho;
        balon = new Balon(0, 0, Balon.DIAMETRO);
        falsos = new ArrayList<Balon>();
        izquierdo.prepararPartido(0, 0);
        derecho.prepararPartido(0, 0);
        reiniciarPosiciones();
    }

    /**
     * Cada subclase decide qué pasa después de un gol (por ejemplo, si con
     * ese gol ya hay ganador).
     *
     * @param anotador jugador que acaba de anotar
     */
    protected abstract void alAnotar(Jugador anotador);

    /**
     * Cada subclase revisa si el tiempo cambia algo (solo importa en el
     * partido por tiempo). Se llama en cada actualización.
     */
    protected abstract void revisarTiempo();

    /**
     * Describe en pocas palabras cómo va el partido según su tipo
     * (por ejemplo "1:25", "MUERTE SUBITA" o "META: 5 GOLES").
     *
     * @return texto con el estado del partido
     */
    public abstract String getEstado();

    /**
     * @return true si al partido le falta poco para terminar (cada tipo
     *         de partido decide qué significa "poco")
     */
    public abstract boolean estaPorTerminar();

    /**
     * Avanza el partido. No hace nada si está pausado o terminado.
     *
     * @param deltaTiempo segundos transcurridos desde la última actualización
     */
    public void actualizar(double deltaTiempo) {
        if (pausado || terminado) {
            return;
        }
        izquierdo.decidirAccion(this);
        derecho.decidirAccion(this);
        tiempoTranscurrido += deltaTiempo;

        double antesIzquierdo = izquierdo.getPosX();
        double antesDerecho = derecho.getPosX();
        izquierdo.actualizar(deltaTiempo);
        derecho.actualizar(deltaTiempo);
        izquierdo.limitarACancha(cancha);
        derecho.limitarACancha(cancha);
        evitarQueSeTraspasen(antesIzquierdo, antesDerecho);
        balon.actualizar(deltaTiempo);
        for (Balon f : falsos) {
            f.actualizar(deltaTiempo);
        }

        // primero el poder y el impacto, porque dependen de que el balón
        // todavía esté tocando al jugador (el rebote los separa)
        revisarPoder(izquierdo);
        revisarPoder(derecho);
        revisarImpacto();
        rebotarBalones();
        actualizarFalsos(deltaTiempo);

        revisarGol();
        if (!terminado) {
            revisarTiempo();
        }
    }

    /**
     * Hace que un jugador patee. Si el balón está al alcance de su pie lo
     * impulsa; si no, y el rival está al alcance, le hace daño. No hace
     * nada si el partido está pausado o terminado.
     *
     * @param jugador jugador que patea (debe ser el izquierdo o el derecho)
     */
    public void patear(Jugador jugador) {
        if (pausado || terminado) {
            return;
        }
        jugador.patear(balon, rivalDe(jugador));
    }

    /**
     * Mueve a un jugador a la izquierda. No hace nada si el partido está
     * pausado o terminado.
     *
     * @param jugador jugador que se mueve
     */
    public void moverIzquierda(Jugador jugador) {
        if (!pausado && !terminado) {
            jugador.moverIzquierda();
        }
    }

    /**
     * Mueve a un jugador a la derecha. No hace nada si el partido está
     * pausado o terminado.
     *
     * @param jugador jugador que se mueve
     */
    public void moverDerecha(Jugador jugador) {
        if (!pausado && !terminado) {
            jugador.moverDerecha();
        }
    }

    /**
     * Detiene el movimiento horizontal de un jugador. No hace nada si el
     * partido está pausado o terminado.
     *
     * @param jugador jugador que se detiene
     */
    public void detener(Jugador jugador) {
        if (!pausado && !terminado) {
            jugador.detener();
        }
    }

    /**
     * Hace saltar a un jugador. No hace nada si el partido está pausado o
     * terminado.
     *
     * @param jugador jugador que salta
     */
    public void saltar(Jugador jugador) {
        if (!pausado && !terminado) {
            jugador.saltar();
        }
    }
    

    /**
     * Activa el poder de un jugador. No hace nada si el partido está pausado
     * o terminado.
     *
     * @param jugador jugador que activa su poder
     */
    public void activarPoder(Jugador jugador) {
        if (!pausado && !terminado) {
            jugador.activarPoder();
        }
    }

    /**
     * Si el jugador tiene el aura activa y toca el balón, ejecuta su tiro
     * de poder y el aura desaparece. El poder decide si aparecen balones
     * falsos y cuánto duran.
     *
     * @param j jugador a revisar
     */
    private void revisarPoder(Jugador j) {
        if (j.tieneAura() && j.getPoder() != null && j.colisionaCon(balon)) {
            Poder poder = j.getPoder();
            poder.lanzar(balon, j);
            balon.cargarPoder(poder, j);
            j.consumirAura();
            falsos = poder.crearFalsos(balon);
            tiempoFalsos = poder.getDuracionFalsos();
        }
    }

    /**
     * Si el balón lleva un tiro de poder y golpea al rival del lanzador, le
     * aplica el daño y el efecto. El balón queda sin poder.
     */
    private void revisarImpacto() {
        Poder poder = balon.getPoder();
        if (poder == null) {
            return;
        }
        Jugador lanzador = balon.getLanzador();
        Jugador rival = rivalDe(lanzador);
        if (rival.colisionaCon(balon)) {
            poder.aplicarAlRival(rival, lanzador);
            balon.quitarPoder();
            if (!falsos.isEmpty()) {
                tiempoFalsos = poder.getDuracionFalsos(); // los falsos duran lo que dura el efecto
            }
        }
    }

    /**
     * Rebota todos los balones (el real y los falsos) contra los jugadores
     * y contra la cancha.
     */
    private void rebotarBalones() {
        rebotar(balon);
        for (Balon f : falsos) {
            rebotar(f);
        }
    }

    /**
     * Rebota un balón contra los jugadores, las paredes y los travesaños.
     * Si llevaba un tiro de poder y toca un travesaño, el tiro termina
     * (las paredes y el techo los revisa el propio balón; el rival, revisarImpacto).
     *
     * @param b balón que se rebota
     */
    private void rebotar(Balon b) {
        b.actualizarSalida();
        rebotarContraJugador(b, izquierdo);
        rebotarContraJugador(b, derecho);
        b.rebotar(cancha);
        // travesaños: el del arco izquierdo y el del derecho
        // (se usa | y no || para que siempre se revisen los dos)
        boolean tocoTravesano = chocarCon(b, 0, cancha.getNivelSuelo() - cancha.getAltoArco(),
                cancha.getAnchoArco(), GROSOR_TRAVESANO)
                | chocarCon(b, cancha.getAncho() - cancha.getAnchoArco(),
                cancha.getNivelSuelo() - cancha.getAltoArco(),
                cancha.getAnchoArco(), GROSOR_TRAVESANO);
        if (tocoTravesano) {
            b.quitarPoder();
        }
    }

    /**
     * Rebota el balón contra un jugador. Un tiro de poder recién lanzado
     * atraviesa a su lanzador hasta separarse de él (si no, rebotaría en
     * el mismo instante del tiro). Después, si vuelve a tocar al lanzador,
     * rebota en él y sigue siendo tiro de poder.
     *
     * @param b       balón que puede chocar
     * @param jugador jugador contra el que puede chocar
     */
    private void rebotarContraJugador(Balon b, Jugador jugador) {
        if (b.estaSaliendoDe(jugador)) {
            return;
        }
        chocarCon(b, jugador.getPosX(), jugador.getPosY(), jugador.getAncho(), jugador.getAlto());
    }

    /**
     * Si el balón se cruza con un rectángulo fijo (un jugador o un travesaño)
     * lo saca por el lado por el que menos se metió y lo hace rebotar en esa
     * dirección. Así el balón no atraviesa nada.
     *
     * @param b     balón que puede chocar
     * @param x     borde izquierdo del rectángulo
     * @param y     borde superior del rectángulo
     * @param ancho ancho del rectángulo
     * @param alto  alto del rectángulo
     * @return true si chocaron
     */
    private boolean chocarCon(Balon b, double x, double y, double ancho, double alto) {
        double d = b.getAncho();
        double bx = b.getPosX();
        double by = b.getPosY();
        double porIzquierda = bx + d - x;   // cuánto se metió viniendo desde la izquierda
        double porDerecha = x + ancho - bx;
        double porArriba = by + d - y;
        double porAbajo = y + alto - by;
        if (porIzquierda <= 0 || porDerecha <= 0 || porArriba <= 0 || porAbajo <= 0) {
            return false;   // no se cruzan
        }
        double minimo = Math.min(Math.min(porIzquierda, porDerecha), Math.min(porArriba, porAbajo));
        if (minimo == porArriba) {
            b.setPosicion(bx, y - d);
            b.setVelocidad(b.getVelocidadX(), -Math.abs(b.getVelocidadY()) * Balon.REBOTE);
        } else if (minimo == porAbajo) {
            b.setPosicion(bx, y + alto);
            b.setVelocidad(b.getVelocidadX(), Math.abs(b.getVelocidadY()) * Balon.REBOTE);
        } else if (minimo == porIzquierda) {
            b.setPosicion(x - d, by);
            b.setVelocidad(-Math.abs(b.getVelocidadX()) * Balon.REBOTE, b.getVelocidadY());
        } else {
            b.setPosicion(x + ancho, by);
            b.setVelocidad(Math.abs(b.getVelocidadX()) * Balon.REBOTE, b.getVelocidadY());
        }
        return true;
    }

    /**
     * Quita los balones falsos cuando se acaba su tiempo: lo que diga el
     * poder que los creó, contado desde que el tiro golpea al rival (o desde
     * que sale, si no lo golpea).
     *
     * @param deltaTiempo segundos transcurridos
     */
    private void actualizarFalsos(double deltaTiempo) {
        if (falsos.isEmpty()) {
            return;
        }
        tiempoFalsos -= deltaTiempo;
        if (tiempoFalsos <= 0) {
            quitarFalsos();
        }
    }

    /**
     * Quita todos los balones falsos de la cancha.
     */
    private void quitarFalsos() {
        falsos.clear();
    }

    /**
     * Si el balón entró a un arco, suma el gol, sube la barra de quien lo
     * recibió y reinicia posiciones. Después revisa si ya hay ganador.
     */
    private void revisarGol() {
        if (cancha.balonEnArcoDer(balon)) {
            registrarGol(izquierdo, derecho);
        } else if (cancha.balonEnArcoIzq(balon)) {
            registrarGol(derecho, izquierdo);
        }
    }

    /**
     * Suma el gol, sube la barra de quien lo recibió, reinicia posiciones
     * y deja que el tipo de partido decida si ya hay ganador.
     *
     * @param anotador jugador que hizo el gol
     * @param receptor jugador que lo recibió
     */
    private void registrarGol(Jugador anotador, Jugador receptor) {
        anotador.anotarGol();
        receptor.recibirGol();
        reiniciarPosiciones();
        alAnotar(anotador);
    }

    /**
     * Cierra el partido con un ganador y reparte los puntos (100 y 25).
     *
     * @param ganador jugador que ganó el partido
     */
    protected void terminar(Jugador ganador) {
        this.ganador = ganador;
        terminado = true;
        ganador.agregarPuntos(PUNTOS_GANADOR);
        rivalDe(ganador).agregarPuntos(PUNTOS_PERDEDOR);
    }

    /**
     * Termina el partido antes de tiempo (los jugadores deciden salir).
     * No hay ganador ni se reparten puntos.
     */
    public void abandonar() {
        terminado = true;
        ganador = null;
    }

    /**
     * Pone a los dos jugadores en su zona y suelta el balón desde el centro.
     * El balón queda sin tiro de poder y se quitan los balones falsos.
     */
    public void reiniciarPosiciones() {
        double suelo = cancha.getNivelSuelo();
        izquierdo.reiniciarPosicion(cancha.getAncho() / 4.0 - izquierdo.getAncho() / 2.0,
                suelo - izquierdo.getAlto());
        derecho.reiniciarPosicion(3 * cancha.getAncho() / 4.0 - derecho.getAncho() / 2.0,
                suelo - derecho.getAlto());
        balon.reiniciar(cancha.getAncho() / 2.0 - balon.getAncho() / 2.0, cancha.getAlto() / 4.0);
        balon.quitarPoder();
        quitarFalsos();
    }

    /**
     * @param jugador uno de los dos jugadores del partido
     * @return el otro jugador
     */
    /**
     * Evita que los jugadores se atraviesen. Si chocan de lado, el que venía
     * avanzando se queda pegado al otro, sin empujarlo. Si uno cae sobre el
     * otro, queda parado en su cabeza. Saltar por encima sí se puede, porque
     * en el aire los cuerpos no se tocan.
     *
     * @param antesIzquierdo posición x del jugador izquierdo antes de moverse
     * @param antesDerecho   posición x del jugador derecho antes de moverse
     */
    private void evitarQueSeTraspasen(double antesIzquierdo, double antesDerecho) {
        if (!izquierdo.colisionaCon(derecho)) {
            return;
        }
        boolean estabanDeLado = antesIzquierdo + izquierdo.getAncho() <= antesDerecho
                || antesDerecho + derecho.getAncho() <= antesIzquierdo;
        if (estabanDeLado) {
            frenarChoqueDeLado(antesIzquierdo, antesDerecho);
        } else {
            pararEncima();
        }
    }

    /**
     * Choque de lado: devuelve hasta el punto de contacto solo al jugador
     * (o a los jugadores) que venía avanzando hacia el otro.
     *
     * @param antesIzquierdo posición x del jugador izquierdo antes de moverse
     * @param antesDerecho   posición x del jugador derecho antes de moverse
     */
    private void frenarChoqueDeLado(double antesIzquierdo, double antesDerecho) {
        boolean izquierdoAntes = antesIzquierdo <= antesDerecho;
        Jugador a = izquierdoAntes ? izquierdo : derecho;   // el que estaba a la izquierda
        Jugador b = rivalDe(a);
        double antesA = izquierdoAntes ? antesIzquierdo : antesDerecho;
        double antesB = izquierdoAntes ? antesDerecho : antesIzquierdo;
        double avanceA = Math.max(0, a.getPosX() - antesA);  // lo que a se acercó
        double avanceB = Math.max(0, antesB - b.getPosX());  // lo que b se acercó
        double cruce = a.getPosX() + a.getAncho() - b.getPosX();
        double total = avanceA + avanceB;
        double retrocesoA = total > 0 ? cruce * avanceA / total : cruce / 2;
        a.setPosicion(a.getPosX() - retrocesoA, a.getPosY());
        b.setPosicion(b.getPosX() + (cruce - retrocesoA), b.getPosY());
    }

    /**
     * Uno cayó sobre el otro: el de arriba queda apoyado en la cabeza del de abajo.
     */
    private void pararEncima() {
        Jugador arriba = izquierdo.getPosY() < derecho.getPosY() ? izquierdo : derecho;
        Jugador abajo = rivalDe(arriba);
        arriba.setPosicion(arriba.getPosX(), abajo.getPosY() - arriba.getAlto());
        if (arriba.getVelocidadY() > 0) {
            arriba.setVelocidad(arriba.getVelocidadX(), 0);
        }
    }

    private Jugador rivalDe(Jugador jugador) {
        return (jugador == izquierdo) ? derecho : izquierdo;
    }

    /** Pausa el partido. */
    public void pausar() {
        pausado = true;
    }

    /** Reanuda el partido. */
    public void reanudar() {
        pausado = false;
    }

    /** @return segundos que han pasado desde el inicio */
    public double getTiempoTranscurrido() {
        return tiempoTranscurrido;
    }

    /** @return true si está en pausa */
    public boolean estaPausado() {
        return pausado;
    }

    /** @return true si el partido ya terminó */
    public boolean estaTerminado() {
        return terminado;
    }

    /** @return el ganador, o null si no ha terminado o se abandonó */
    public Jugador getGanador() {
        return ganador;
    }

    /** @return jugador del lado izquierdo */
    public Jugador getIzquierdo() {
        return izquierdo;
    }

    /** @return jugador del lado derecho */
    public Jugador getDerecho() {
        return derecho;
    }

    /** @return el balón real del partido */
    public Balon getBalon() {
        return balon;
    }

    /**
     * @return todos los balones que hay en la cancha, el real primero y
     *         después los falsos (para dibujarlos igual)
     */
    public List<Balon> getBalones() {
        List<Balon> todos = new ArrayList<Balon>();
        todos.add(balon);
        todos.addAll(falsos);
        return todos;
    }

    /** @return la cancha del partido */
    public Cancha getCancha() {
        return cancha;
    }
}
