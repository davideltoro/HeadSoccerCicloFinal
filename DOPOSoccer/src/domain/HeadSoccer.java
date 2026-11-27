package domain;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

/**
 * Fachada de DOPOSoccer: la única clase del dominio que usa la presentación.
 * Crea los partidos, recibe las acciones de cada jugador (1 izquierdo, 2 derecho),
 * da la información para dibujar, maneja las mejoras y guarda o abre partidas.
 *
 * Tiene a los dos jugadores humanos durante todo el juego: cada partido los
 * reutiliza, así conservan sus puntos y estadísticas. Contra la máquina, el
 * lado derecho lo ocupa una máquina nueva y el humano 2 no juega ese partido.
 */
public class HeadSoccer implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    /** Jugador del lado izquierdo. */
    public static final int JUGADOR_1 = 1;
    /** Jugador del lado derecho (humano o máquina). */
    public static final int JUGADOR_2 = 2;

    /** Nivel máximo de una estadística (speed, kick, jump o survival). */
    public static final int NIVEL_MAXIMO = Jugador.NIVEL_MAXIMO;

    /** Cancha de 800 x 450 (posición en getResoluciones()). */
    public static final int PEQUENA = 0;
    /** Cancha de 1024 x 576 (posición en getResoluciones()). */
    public static final int MEDIANA = 1;
    /** Cancha de 1280 x 720 (posición en getResoluciones()). */
    public static final int GRANDE = 2;

    /** Tamaños de cancha disponibles (ancho, alto), en el orden PEQUENA, MEDIANA, GRANDE. */
    private static final int[][] RESOLUCIONES = { { 800, 450 }, { 1024, 576 }, { 1280, 720 } };

    /** Prefijo del nombre de las clases de máquina: "Torpe" se vuelve domain.MaquinaTorpe. */
    private static final String PREFIJO_MAQUINA = "domain.Maquina";
    /** Prefijo del nombre de las clases de partido: "Tiempo" se vuelve domain.PartidoPorTiempo. */
    private static final String PREFIJO_PARTIDO = "domain.PartidoPor";

    /** Personajes disponibles, representados por su poder. */
    private static final Poder[] PERSONAJES = { new AuraAzul(), new Rayo(), new Tornado(), new Ilusion() };

    private Humano jugador1;
    private Humano jugador2;
    private Partido partido;

    /**
     * Crea el juego sin partido y con los dos jugadores humanos en su estado inicial.
     */
    public HeadSoccer() {
        jugador1 = new Humano(0, 0, true);
        jugador2 = new Humano(0, 0, false);
        partido = null;
    }

    /**
     * @return nombre del país de cada personaje, en el orden en que se eligen
     */
    public String[] getPersonajes() {
        String[] nombres = new String[PERSONAJES.length];
        for (int i = 0; i < PERSONAJES.length; i++) {
            nombres[i] = PERSONAJES[i].getPais();
        }
        return nombres;
    }

    /**
     * @return las resoluciones de cancha como texto, por ejemplo "800 x 450"
     */
    public String[] getResoluciones() {
        String[] textos = new String[RESOLUCIONES.length];
        for (int i = 0; i < RESOLUCIONES.length; i++) {
            textos[i] = RESOLUCIONES[i][0] + " x " + RESOLUCIONES[i][1];
        }
        return textos;
    }

    /**
     * @param resolucion posición en getResoluciones()
     * @return ancho y alto de la cancha de esa resolución
     * @throws HeadSoccerException si la resolución no existe
     */
    public int[] getDimensiones(int resolucion) throws HeadSoccerException {
        validarResolucion(resolucion);
        return RESOLUCIONES[resolucion].clone();
    }

    /**
     * Crea un partido entre dos humanos.
     *
     * @param resolucion posición en getResoluciones()
     * @param personaje1 personaje del jugador 1 (posición en getPersonajes())
     * @param personaje2 personaje del jugador 2 (posición en getPersonajes())
     * @param tipo       tipo de partido: "Tiempo" (PartidoPorTiempo) o "Goles" (PartidoPorGoles)
     * @param valor      minutos o goles del partido
     * @throws HeadSoccerException si hay un partido en curso o algún dato no es válido
     */
    public void crearPartido(int resolucion, int personaje1, int personaje2,
                             String tipo, int valor) throws HeadSoccerException {
        validarPartido(resolucion, personaje1, personaje2);
        iniciarPartido(resolucion, personaje1, personaje2, tipo, valor, jugador2);
    }

    /**
     * Crea un partido contra la máquina: el jugador 2 lo controla la máquina
     * del perfil indicado ("Torpe" crea una MaquinaTorpe). Para agregar un
     * perfil basta con crear la subclase; esta clase no cambia.
     *
     * @param resolucion posición en getResoluciones()
     * @param personaje1 personaje del jugador 1
     * @param personaje2 personaje de la máquina
     * @param tipo       tipo de partido: "Tiempo" o "Goles"
     * @param valor      minutos o goles del partido
     * @param dificultad perfil de la máquina: "Torpe", "Defensiva", "Ofensiva" o "Experta"
     * @throws HeadSoccerException si hay un partido en curso o algún dato no es válido
     */
    public void crearPartido(int resolucion, int personaje1, int personaje2,
                             String tipo, int valor, String dificultad) throws HeadSoccerException {
        validarPartido(resolucion, personaje1, personaje2);
        iniciarPartido(resolucion, personaje1, personaje2, tipo, valor,
                crearMaquina(dificultad));
    }

    /**
     * Revisa que se pueda crear un partido con esos datos.
     *
     * @param resolucion posición en getResoluciones()
     * @param personaje1 personaje del jugador 1
     * @param personaje2 personaje del jugador 2
     * @throws HeadSoccerException si hay un partido en curso, o la resolución o un personaje no existen
     */
    private void validarPartido(int resolucion, int personaje1, int personaje2) throws HeadSoccerException {
        if (hayPartidoEnCurso()) {
            throw new HeadSoccerException(HeadSoccerException.PARTIDO_EN_CURSO);
        }
        validarResolucion(resolucion);
        if (personaje1 < 0 || personaje1 >= PERSONAJES.length
                || personaje2 < 0 || personaje2 >= PERSONAJES.length) {
            throw new HeadSoccerException(HeadSoccerException.PERSONAJE_INVALIDO);
        }
    }

    /**
     * @param resolucion posición en getResoluciones()
     * @throws HeadSoccerException si la resolución no existe
     */
    private void validarResolucion(int resolucion) throws HeadSoccerException {
        if (resolucion < 0 || resolucion >= RESOLUCIONES.length) {
            throw new HeadSoccerException(HeadSoccerException.RESOLUCION_INVALIDA);
        }
    }

    /**
     * Arma la cancha, les da a los jugadores su personaje y crea el partido.
     *
     * @param resolucion posición en getResoluciones()
     * @param personaje1 personaje del jugador 1
     * @param personaje2 personaje del jugador 2
     * @param tipo       tipo de partido
     * @param valor      minutos o goles
     * @param derecho    jugador 2 (humano o máquina)
     * @throws HeadSoccerException si el tipo o el valor del partido no son válidos
     */
    private void iniciarPartido(int resolucion, int personaje1, int personaje2,
                                String tipo, int valor, Jugador derecho) throws HeadSoccerException {
        Cancha cancha = new Cancha(RESOLUCIONES[resolucion][0], RESOLUCIONES[resolucion][1]);
        jugador1.setPoder(PERSONAJES[personaje1]);
        derecho.setPoder(PERSONAJES[personaje2]);
        partido = crearTipoPartido(tipo, cancha, jugador1, derecho, valor);
    }

    /**
     * Crea el partido del tipo indicado buscando su clase por nombre
     * (por ejemplo "Tiempo" crea un PartidoPorTiempo), sin preguntar por cada tipo.
     *
     * @param tipo      final del nombre de la clase
     * @param cancha    cancha del partido
     * @param izquierdo jugador 1
     * @param derecho   jugador 2
     * @param valor     minutos o goles
     * @return el partido creado
     * @throws HeadSoccerException si el tipo no existe o el valor no es válido
     */
    private Partido crearTipoPartido(String tipo, Cancha cancha, Jugador izquierdo,
                                     Jugador derecho, int valor) throws HeadSoccerException {
        Class<? extends Partido> clase;
        try {
            clase = Class.forName(PREFIJO_PARTIDO + tipo).asSubclass(Partido.class);
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new HeadSoccerException(HeadSoccerException.TIPO_PARTIDO_INVALIDO);
        }
        try {
            return clase.getConstructor(Cancha.class, Jugador.class, Jugador.class, int.class)
                    .newInstance(cancha, izquierdo, derecho, valor);
        } catch (InvocationTargetException e) {
            throw errorDelConstructor(e);   // por ejemplo, minutos o goles inválidos
        } catch (ReflectiveOperationException e) {
            throw new HeadSoccerException(HeadSoccerException.TIPO_PARTIDO_INVALIDO);
        }
    }

    /**
     * Recupera el error que lanzó el constructor del partido (por ejemplo,
     * VALOR_PARTIDO_INVALIDO). Si fue otro error, el tipo no es válido.
     *
     * @param e error que envuelve al del constructor
     * @return el error para el usuario
     */
    private HeadSoccerException errorDelConstructor(InvocationTargetException e) {
        try {
            throw e.getCause();
        } catch (HeadSoccerException error) {
            return error;
        } catch (Throwable otro) {
            return new HeadSoccerException(HeadSoccerException.TIPO_PARTIDO_INVALIDO);
        }
    }

    /**
     * Crea la máquina del perfil indicado buscando su clase por nombre
     * (por ejemplo "Torpe" crea una MaquinaTorpe), sin preguntar por cada perfil.
     *
     * @param dificultad final del nombre de la clase
     * @return la máquina creada
     * @throws HeadSoccerException si el perfil no existe
     */
    private Maquina crearMaquina(String dificultad) throws HeadSoccerException {
        try {
            Class<? extends Maquina> clase = Class.forName(PREFIJO_MAQUINA + dificultad)
                    .asSubclass(Maquina.class);
            return clase.getConstructor(double.class, double.class).newInstance(0.0, 0.0);
        } catch (ReflectiveOperationException | ClassCastException e) {
            throw new HeadSoccerException(HeadSoccerException.DIFICULTAD_INVALIDA);
        }
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return true si ese jugador lo controla la máquina
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public boolean esMaquina(int numero) throws HeadSoccerException {
        return jugador(numero).esMaquina();
    }

    /**
     * @return true si ya se creó algún partido (aunque haya terminado)
     */
    public boolean hayPartido() {
        return partido != null;
    }

    /**
     * @return true si hay un partido que todavía no termina
     */
    public boolean hayPartidoEnCurso() {
        return partido != null && !partido.estaTerminado();
    }

    /**
     * Mueve un jugador a la izquierda (no hace nada en pausa o al terminar).
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void moverIzquierda(int numero) throws HeadSoccerException {
        partido.moverIzquierda(jugador(numero));
    }

    /**
     * Mueve un jugador a la derecha (no hace nada en pausa o al terminar).
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void moverDerecha(int numero) throws HeadSoccerException {
        partido.moverDerecha(jugador(numero));
    }

    /**
     * Detiene el movimiento horizontal de un jugador (no hace nada en pausa o al terminar).
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void detener(int numero) throws HeadSoccerException {
        partido.detener(jugador(numero));
    }

    /**
     * Hace saltar a un jugador (no hace nada en pausa o al terminar).
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void saltar(int numero) throws HeadSoccerException {
        partido.saltar(jugador(numero));
    }

    /**
     * Hace patear a un jugador: impulsa el balón o, si no lo alcanza, golpea al rival.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void patear(int numero) throws HeadSoccerException {
        partido.patear(jugador(numero));
    }

    /**
     * Activa el poder de un jugador si su barra está llena.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public void activarPoder(int numero) throws HeadSoccerException {
        partido.activarPoder(jugador(numero));
    }

    /**
     * Avanza el partido. Sin partido no hace nada.
     *
     * @param deltaTiempo segundos transcurridos desde la última actualización
     */
    public void actualizar(double deltaTiempo) {
        if (partido != null) {
            partido.actualizar(deltaTiempo);
        }
    }

    /**
     * Pausa el partido.
     *
     * @throws HeadSoccerException si no hay partido
     */
    public void pausar() throws HeadSoccerException {
        verificarPartido();
        partido.pausar();
    }

    /**
     * Reanuda el partido.
     *
     * @throws HeadSoccerException si no hay partido
     */
    public void reanudar() throws HeadSoccerException {
        verificarPartido();
        partido.reanudar();
    }

    /**
     * Termina el partido antes de tiempo, sin ganador ni puntos.
     *
     * @throws HeadSoccerException si no hay partido
     */
    public void terminar() throws HeadSoccerException {
        verificarPartido();
        partido.abandonar();
    }

    /**
     * @return true si el partido está en pausa
     * @throws HeadSoccerException si no hay partido
     */
    public boolean estaPausado() throws HeadSoccerException {
        verificarPartido();
        return partido.estaPausado();
    }

    /**
     * @return true si el partido ya terminó
     * @throws HeadSoccerException si no hay partido
     */
    public boolean estaTerminado() throws HeadSoccerException {
        verificarPartido();
        return partido.estaTerminado();
    }

    /**
     * @return cómo va el partido según su tipo, por ejemplo "1:25",
     *         "MUERTE SUBITA" o "META: 5 GOLES"
     * @throws HeadSoccerException si no hay partido
     */
    public String getEstadoPartido() throws HeadSoccerException {
        verificarPartido();
        return partido.getEstado();
    }

    /**
     * @return JUGADOR_1 o JUGADOR_2 si hay ganador; 0 si no ha terminado o se abandonó
     * @throws HeadSoccerException si no hay partido
     */
    public int getGanador() throws HeadSoccerException {
        verificarPartido();
        Jugador ganador = partido.getGanador();
        if (ganador == null) {
            return 0;
        }
        return ganador == partido.getIzquierdo() ? JUGADOR_1 : JUGADOR_2;
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return puntos que ganó en el partido (100 o 25), o 0 si no hay ganador
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public int getPuntosGanados(int numero) throws HeadSoccerException {
        Jugador j = jugador(numero);
        Jugador ganador = partido.getGanador();
        if (!partido.estaTerminado() || ganador == null) {
            return 0;
        }
        return j == ganador ? Partido.PUNTOS_GANADOR : Partido.PUNTOS_PERDEDOR;
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return país del personaje del jugador
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public String getPersonaje(int numero) throws HeadSoccerException {
        return jugador(numero).getPoder().getPais();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return nombre del tiro de poder del jugador
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public String getNombrePoder(int numero) throws HeadSoccerException {
        return jugador(numero).getPoder().getNombre();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return goles del jugador en el partido
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public int getGoles(int numero) throws HeadSoccerException {
        return jugador(numero).getGoles();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return vida actual del jugador
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public int getVida(int numero) throws HeadSoccerException {
        return jugador(numero).getVida();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return vida máxima del jugador
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public int getVidaMax(int numero) throws HeadSoccerException {
        return jugador(numero).getVidaMax();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return carga de la barra de poder, de 0 a 1
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public double getBarraPoder(int numero) throws HeadSoccerException {
        return jugador(numero).getBarraPoder();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return true si el jugador tiene el aura del poder activa
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public boolean tieneAura(int numero) throws HeadSoccerException {
        return jugador(numero).tieneAura();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return true si el jugador está aturdido
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public boolean estaAturdido(int numero) throws HeadSoccerException {
        return jugador(numero).estaAturdido();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return nombre del efecto que tiene el jugador, o null si no tiene
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public String getEfecto(int numero) throws HeadSoccerException {
        Efecto efecto = jugador(numero).getEfecto();
        return efecto == null ? null : efecto.getNombre();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return x, y, ancho y alto del jugador en la cancha
     * @throws HeadSoccerException si no hay partido o el jugador no existe
     */
    public double[] getRectanguloJugador(int numero) throws HeadSoccerException {
        Jugador j = jugador(numero);
        return new double[] { j.getPosX(), j.getPosY(), j.getAncho(), j.getAlto() };
    }

    /**
     * @return x, y y diámetro de cada balón (el real primero y luego los falsos)
     * @throws HeadSoccerException si no hay partido
     */
    public List<double[]> getBalones() throws HeadSoccerException {
        verificarPartido();
        List<double[]> balones = new ArrayList<double[]>();
        for (Balon b : partido.getBalones()) {
            balones.add(new double[] { b.getPosX(), b.getPosY(), b.getAncho() });
        }
        return balones;
    }

    /**
     * @return ancho, alto, nivel del suelo, ancho del arco y alto del arco
     * @throws HeadSoccerException si no hay partido
     */
    public int[] getMedidasCancha() throws HeadSoccerException {
        verificarPartido();
        Cancha c = partido.getCancha();
        return new int[] { c.getAncho(), c.getAlto(), c.getNivelSuelo(), c.getAnchoArco(), c.getAltoArco() };
    }

    /**
     * Puntos y mejoras son de los jugadores humanos: contra la máquina,
     * el 2 es el humano 2, no la máquina.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return puntos acumulados del jugador humano
     * @throws HeadSoccerException si el jugador no existe
     */
    public int getPuntos(int numero) throws HeadSoccerException {
        return humano(numero).getPuntos();
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return niveles de speed, kick, jump y survival del jugador humano, en ese orden
     * @throws HeadSoccerException si el jugador no existe
     */
    public int[] getNiveles(int numero) throws HeadSoccerException {
        return humano(numero).getNiveles();
    }

    /**
     * @param nivelActual nivel actual de una estadística
     * @return puntos que cuesta subirla un nivel (500, 1000, 2000...)
     */
    public int getCostoMejora(int nivelActual) {
        return Jugador.getCostoMejora(nivelActual);
    }

    /**
     * Sube un nivel el speed del jugador humano.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si hay partido en curso, el jugador no existe,
     *         ya está en el máximo o no le alcanzan los puntos
     */
    public void mejorarSpeed(int numero) throws HeadSoccerException {
        verificarSinPartidoEnCurso();
        humano(numero).mejorarSpeed();
    }

    /**
     * Sube un nivel el kick del jugador humano.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si hay partido en curso, el jugador no existe,
     *         ya está en el máximo o no le alcanzan los puntos
     */
    public void mejorarKick(int numero) throws HeadSoccerException {
        verificarSinPartidoEnCurso();
        humano(numero).mejorarKick();
    }

    /**
     * Sube un nivel el jump del jugador humano.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si hay partido en curso, el jugador no existe,
     *         ya está en el máximo o no le alcanzan los puntos
     */
    public void mejorarJump(int numero) throws HeadSoccerException {
        verificarSinPartidoEnCurso();
        humano(numero).mejorarJump();
    }

    /**
     * Sube un nivel el survival del jugador humano.
     *
     * @param numero JUGADOR_1 o JUGADOR_2
     * @throws HeadSoccerException si hay partido en curso, el jugador no existe,
     *         ya está en el máximo o no le alcanzan los puntos
     */
    public void mejorarSurvival(int numero) throws HeadSoccerException {
        verificarSinPartidoEnCurso();
        humano(numero).mejorarSurvival();
    }

    /**
     * Guarda todo el juego (partido y jugadores con sus estadísticas) en un archivo.
     *
     * @param archivo archivo donde se guarda
     * @throws HeadSoccerException si no se pudo escribir el archivo
     */
    public void guardar(File archivo) throws HeadSoccerException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo))) {
            salida.writeObject(this);
        } catch (IOException e) {
            Log.record(e);
            throw new HeadSoccerException(HeadSoccerException.ERROR_GUARDAR);
        }
    }

    /**
     * Lee un juego guardado con guardar(). Es estático porque fabrica un
     * HeadSoccer nuevo: no necesita uno existente para funcionar.
     *
     * @param archivo archivo que se quiere abrir
     * @return el juego que estaba guardado
     * @throws HeadSoccerException si el archivo no existe, no es una partida
     *         de DOPOSoccer o no se pudo leer
     */
    public static HeadSoccer abrir(File archivo) throws HeadSoccerException {
        if (!archivo.isFile()) {
            throw new HeadSoccerException(HeadSoccerException.ARCHIVO_NO_ENCONTRADO);
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo))) {
            return (HeadSoccer) entrada.readObject();
        } catch (ClassNotFoundException | ClassCastException | ObjectStreamException | EOFException e) {
            Log.record(e);   // no es una partida, es de otra versión o está incompleto
            throw new HeadSoccerException(HeadSoccerException.ARCHIVO_CORRUPTO);
        } catch (IOException e) {
            Log.record(e);   // existe, pero no se pudo leer (permisos, disco...)
            throw new HeadSoccerException(HeadSoccerException.ERROR_ABRIR);
        }
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return el jugador de ese lado en el partido actual
     * @throws HeadSoccerException si no hay partido o el número no es 1 ni 2
     */
    private Jugador jugador(int numero) throws HeadSoccerException {
        verificarPartido();
        if (numero == JUGADOR_1) {
            return partido.getIzquierdo();
        }
        if (numero == JUGADOR_2) {
            return partido.getDerecho();
        }
        throw new HeadSoccerException(HeadSoccerException.JUGADOR_INVALIDO);
    }

    /**
     * @param numero JUGADOR_1 o JUGADOR_2
     * @return el jugador humano con ese número (exista o no un partido)
     * @throws HeadSoccerException si el número no es 1 ni 2
     */
    private Humano humano(int numero) throws HeadSoccerException {
        if (numero == JUGADOR_1) {
            return jugador1;
        }
        if (numero == JUGADOR_2) {
            return jugador2;
        }
        throw new HeadSoccerException(HeadSoccerException.JUGADOR_INVALIDO);
    }

    /**
     * @throws HeadSoccerException si todavía no se ha creado un partido
     */
    private void verificarPartido() throws HeadSoccerException {
        if (partido == null) {
            throw new HeadSoccerException(HeadSoccerException.SIN_PARTIDO);
        }
    }

    /**
     * @throws HeadSoccerException si hay un partido que no ha terminado
     */
    private void verificarSinPartidoEnCurso() throws HeadSoccerException {
        if (hayPartidoEnCurso()) {
            throw new HeadSoccerException(HeadSoccerException.PARTIDO_EN_CURSO);
        }
    }
}
