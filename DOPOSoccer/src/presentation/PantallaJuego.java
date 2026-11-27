package presentation;

import domain.HeadSoccer;
import domain.HeadSoccerException;

import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Pantalla del partido: lleva el ciclo de juego, recibe el teclado y dibuja
 * jugadores, balones, marcador y resultado.
 * Todo lo que muestra se lo pregunta al dominio (personajes, si hay máquina...),
 * así funciona igual con un partido nuevo que con uno abierto de un archivo.
 */
class PantallaJuego extends PanelConFondo {

    /** Milisegundos entre cada paso del ciclo de juego (unos 60 por segundo). */
    private static final int MS_POR_PASO = 16;
    /** Paso de tiempo máximo, para que el juego no salte si la ventana se congela. */
    private static final double DT_MAXIMO = 0.05;
    private static final int DURACION_PATADA = 250;
    private static final Color[] COLOR_ZAPATO = {new Color(210, 40, 40), new Color(40, 100, 225)};
    /** Acciones por jugador, en el orden de TECLAS. */
    private static final int IZQUIERDA = 0;
    private static final int DERECHA = 1;
    private static final int SALTAR = 2;
    private static final int PATEAR = 3;
    private static final int PODER = 4;
    /** Teclas por jugador: izquierda, derecha, saltar, patear, poder. */
    private static final int[][] TECLAS = {
        {KeyEvent.VK_A, KeyEvent.VK_D, KeyEvent.VK_W, KeyEvent.VK_SPACE, KeyEvent.VK_E},
        {KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_UP, KeyEvent.VK_ENTER, KeyEvent.VK_SHIFT}
    };

    private Timer reloj;
    private long ultimo;
    private boolean[][] teclas = new boolean[2][TECLAS[0].length];
    private final long[] patadas = new long[2];

    private BotonDOPO botonPausar;
    private BotonDOPO botonContinuar;
    private BotonDOPO botonGuardar;
    private BotonDOPO botonSalir;
    private BotonDOPO botonMejoras;
    private BotonDOPO botonOtraPartida;
    private BotonDOPO botonGuardarFinal;

    /**
     * Crea la pantalla de juego.
     *
     * @param ventana ventana principal
     */
    PantallaJuego(DOPOSoccerGUI ventana) {
        super(ventana);
        prepareElements();
        prepareActions();
    }

    /**
     * Crea los botones de pausa y de final del partido.
     */
    private void prepareElements() {
        botonPausar = new BotonDOPO("PAUSAR");
        botonContinuar = new BotonDOPO("CONTINUAR");
        botonGuardar = new BotonDOPO("GUARDAR");
        botonSalir = new BotonDOPO("SALIR");
        botonMejoras = new BotonDOPO("MEJORAS");
        botonOtraPartida = new BotonDOPO("OTRA PARTIDA");
        botonGuardarFinal = new BotonDOPO("GUARDAR");
        agregar(botonPausar, botonContinuar, botonGuardar, botonSalir,
                botonMejoras, botonOtraPartida, botonGuardarFinal);
        ocultarBotones();
    }

    /**
     * Prepara los botones, el teclado y el reloj del ciclo de juego.
     */
    private void prepareActions() {
        botonPausar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pausar();
            }
        });
        botonContinuar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                continuar();
            }
        });
        botonGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.guardarPartida();
            }
        });
        botonSalir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        });
        botonMejoras.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.ajustarVentanaMenu();
                ventana.mostrar(DOPOSoccerGUI.MEJORAS);
            }
        });
        botonOtraPartida.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.volverAElegirJugadores();
            }
        });
        botonGuardarFinal.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.guardarPartida();
            }
        });
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                tecla(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                tecla(e.getKeyCode(), false);
            }
        });
        reloj = new Timer(MS_POR_PASO, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pasoDeJuego();
            }
        });
    }

    /**
     * Muestra el partido que tenga el dominio y arranca el ciclo de juego.
     * Sirve para un partido nuevo y para uno abierto de un archivo.
     *
     * @throws HeadSoccerException si el dominio no tiene partido
     */
    void arrancar() throws HeadSoccerException {
        int[] medidas = ventana.getJuego().getMedidasCancha();
        ventana.ajustarVentana(medidas[0], medidas[1]);
        teclas = new boolean[2][TECLAS[0].length];
        actualizarBotones();
        ultimo = System.nanoTime();
        reloj.start();
        ventana.mostrar(DOPOSoccerGUI.JUEGO);
        requestFocusInWindow();
    }

    /**
     * Detiene el ciclo de juego.
     */
    void detener() {
        reloj.stop();
    }

    /**
     * Pausa el partido y muestra los botones de pausa.
     */
    private void pausar() {
        try {
            ventana.getJuego().pausar();
            actualizarBotones();
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
    }

    /**
     * Reanuda el partido y le devuelve el teclado a la pantalla.
     */
    private void continuar() {
        try {
            ventana.getJuego().reanudar();
            actualizarBotones();
            requestFocusInWindow();
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
    }

    /**
     * Sale al inicio. Si el partido seguía en curso, lo abandona.
     */
    private void salir() {
        try {
            if (!ventana.getJuego().estaTerminado()) {
                ventana.getJuego().terminar();
            }
            detener();
            ventana.irAlInicio();
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
    }

    /**
     * Un paso del ciclo: avanza el dominio con el tiempo real transcurrido y redibuja.
     * Si falla algo que no es del juego (un error del programa), detiene el
     * partido, lo deja en el log y avisa al usuario.
     */
    private void pasoDeJuego() {
        long ahora = System.nanoTime();
        double dt = Math.min((ahora - ultimo) / 1e9, DT_MAXIMO);
        ultimo = ahora;
        try {
            HeadSoccer juego = ventana.getJuego();
            if (!juego.estaPausado() && !juego.estaTerminado()) {
                juego.actualizar(dt);
            }
            actualizarBotones();
            if (juego.estaTerminado()) {
                detener();
            }
        } catch (HeadSoccerException e) {
            detener();
            ventana.mostrarError(e);
        } catch (Exception e) {
            ventana.errorInesperado(e);
        }
        repaint();
    }

    /**
     * Muestra PAUSAR al jugar; CONTINUAR, GUARDAR y SALIR en pausa; y
     * MEJORAS, OTRA PARTIDA y GUARDAR al terminar.
     *
     * @throws HeadSoccerException si no hay partido
     */
    private void actualizarBotones() throws HeadSoccerException {
        boolean pausado = ventana.getJuego().estaPausado();
        boolean fin = ventana.getJuego().estaTerminado();
        botonPausar.setVisible(!pausado && !fin);
        botonContinuar.setVisible(pausado && !fin);
        botonGuardar.setVisible(pausado && !fin);
        botonSalir.setVisible(pausado && !fin);
        botonMejoras.setVisible(fin);
        botonOtraPartida.setVisible(fin);
        botonGuardarFinal.setVisible(fin);
    }

    /** Deja visible solo PAUSAR (estado antes de empezar). */
    private void ocultarBotones() {
        botonContinuar.setVisible(false);
        botonGuardar.setVisible(false);
        botonSalir.setVisible(false);
        botonMejoras.setVisible(false);
        botonOtraPartida.setVisible(false);
        botonGuardarFinal.setVisible(false);
    }

    /**
     * Traduce una tecla en una acción. Ignora las teclas de un jugador máquina
     * (eso lo dice el dominio, no la pantalla).
     *
     * @param codigo código de la tecla
     * @param abajo  true si se presionó, false si se soltó
     */
    private void tecla(int codigo, boolean abajo) {
        try {
            for (int j = 0; j < TECLAS.length; j++) {
                int jugador = j + 1;
                if (ventana.getJuego().esMaquina(jugador)) {
                    continue;
                }
                for (int a = 0; a < TECLAS[j].length; a++) {
                    if (TECLAS[j][a] == codigo && teclas[j][a] != abajo) {
                        teclas[j][a] = abajo;
                        // al soltar solo importan las flechas (para detenerse)
                        if (abajo || a == IZQUIERDA || a == DERECHA) {
                            aplicarTecla(jugador, a);
                        }
                    }
                }
            }
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
    }

    /**
     * Le pide al dominio la acción de una tecla.
     *
     * @param jugador 1 o 2
     * @param accion  IZQUIERDA, DERECHA, SALTAR, PATEAR o PODER
     * @throws HeadSoccerException si el dominio rechaza la acción
     */
    private void aplicarTecla(int jugador, int accion) throws HeadSoccerException {
        HeadSoccer juego = ventana.getJuego();
        boolean[] t = teclas[jugador - 1];
        switch (accion) {
            case IZQUIERDA:
            case DERECHA:
                if (t[IZQUIERDA] && !t[DERECHA]) {
                    juego.moverIzquierda(jugador);
                } else if (t[DERECHA] && !t[IZQUIERDA]) {
                    juego.moverDerecha(jugador);
                } else {
                    juego.detener(jugador);
                }
                break;
            case SALTAR:
                juego.saltar(jugador);
                break;
            case PATEAR:
                juego.patear(jugador);
                patadas[jugador - 1] = System.currentTimeMillis();
                break;
            case PODER:
                juego.activarPoder(jugador);
                break;
            default:
                break;
        }
    }

    // ------------------------------------------------------------------
    // Dibujo
    // ------------------------------------------------------------------

    /**
     * Dibuja el fondo (imagen o dibujo) y encima los arcos y la línea del suelo
     * con las medidas del dominio, para que coincidan con donde entra el gol.
     *
     * @param g2 donde se dibuja
     */
    @Override
    protected void dibujarFondo(Graphics2D g2) {
        super.dibujarFondo(g2);
        int[] m = medidasCancha();
        if (m == null) {
            return;
        }
        double sx = (double) getWidth() / m[0];
        double sy = (double) getHeight() / m[1];
        int suelo = (int) (m[2] * sy);
        int anchoArco = (int) (m[3] * sx);
        int altoArco = (int) (m[4] * sy);
        g2.setColor(Color.WHITE);
        g2.drawLine(0, suelo, getWidth(), suelo);
        dibujarArco(g2, 0, suelo - altoArco, anchoArco, altoArco);
        dibujarArco(g2, getWidth() - anchoArco, suelo - altoArco, anchoArco, altoArco);
    }

    /**
     * Fondo por código del estadio: cielo, tribuna, pasto y línea de mitad.
     *
     * @param g2 donde se dibuja
     */
    @Override
    protected void dibujarFondoPorDefecto(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        int horizonte = (int) (h * 0.55);
        dibujarCieloYPasto(g2, horizonte, new Color(95, 170, 240), new Color(200, 230, 255));
        g2.setColor(new Color(45, 50, 60));
        g2.fillRect(0, (int) (h * 0.30), w, horizonte - (int) (h * 0.30));
        int[] m = medidasCancha();
        if (m != null) {
            int suelo = (int) (m[2] * (double) h / m[1]);
            g2.setColor(Color.WHITE);
            g2.drawLine(w / 2, horizonte, w / 2, suelo);
        }
    }

    @Override
    protected void dibujarEncima(Graphics2D g2) {
        HeadSoccer juego = ventana.getJuego();
        if (!juego.hayPartido()) {
            return;
        }
        try {
            int[] m = juego.getMedidasCancha();
            double sx = (double) getWidth() / m[0];
            double sy = (double) getHeight() / m[1];
            for (int n = 1; n <= 2; n++) {
                dibujarJugador(g2, n, sx, sy);
            }
            for (double[] b : juego.getBalones()) {
                int x = (int) (b[0] * sx);
                int y = (int) (b[1] * sy);
                int d = (int) (b[2] * sx);
                g2.setColor(Color.WHITE);
                g2.fillOval(x, y, d, d);
                g2.setColor(Color.BLACK);
                g2.drawOval(x, y, d, d);
            }
            dibujarHud(g2);
            if (juego.estaTerminado()) {
                dibujarFinal(g2);
            }
        } catch (HeadSoccerException e) {
            // sin partido no hay nada que dibujar
        }
    }

    @Override
    protected void acomodar() {
        int w = getWidth();
        int h = getHeight();
        int ancho = (int) (w * 0.15);
        int alto = (int) (h * 0.08);
        int x = (w - ancho) / 2;
        int y = (int) (h * 0.235);
        botonPausar.setBounds(x, y, ancho, alto);
        botonContinuar.setBounds(x, y, ancho, alto);
        botonGuardar.setBounds(x, y + alto + 6, ancho, alto);
        botonSalir.setBounds(x, y + 2 * (alto + 6), ancho, alto);
        int anchoFinal = (int) (w * 0.22);
        int yFinal = (int) (h * 0.64);
        int separacion = (int) (w * 0.02);
        int xFinal = (w - (3 * anchoFinal + 2 * separacion)) / 2;
        botonMejoras.setBounds(xFinal, yFinal, anchoFinal, alto);
        botonOtraPartida.setBounds(xFinal + anchoFinal + separacion, yFinal, anchoFinal, alto);
        botonGuardarFinal.setBounds(xFinal + 2 * (anchoFinal + separacion), yFinal, anchoFinal, alto);
    }

    /**
     * @return medidas de la cancha del dominio, o null si no hay partido
     */
    private int[] medidasCancha() {
        try {
            return ventana.getJuego().getMedidasCancha();
        } catch (HeadSoccerException e) {
            return null;
        }
    }

    /**
     * Dibuja a un jugador con su aura, su zapato y el efecto que tenga.
     *
     * @param g2 donde se dibuja
     * @param n  1 o 2
     * @param sx escala horizontal (pantalla / cancha)
     * @param sy escala vertical (pantalla / cancha)
     * @throws HeadSoccerException si no hay partido
     */
    private void dibujarJugador(Graphics2D g2, int n, double sx, double sy) throws HeadSoccerException {
        HeadSoccer juego = ventana.getJuego();
        double[] r = juego.getRectanguloJugador(n);
        int x = (int) (r[0] * sx);
        int y = (int) (r[1] * sy);
        int ancho = (int) (r[2] * sx);
        int alto = (int) (r[3] * sy);
        boolean haciaIzquierda = n == 2;
        if (juego.tieneAura(n)) {
            g2.setColor(new Color(80, 160, 255, 110));
            g2.fillOval(x - 6, y - 6, ancho + 12, alto + 12);
        }
        ventana.getRecursos().dibujarCabeza(g2, juego.getPersonaje(n), x, y, ancho, alto, haciaIzquierda);
        double t = (System.currentTimeMillis() - patadas[n - 1]) / (double) DURACION_PATADA;
        double impulso = 0;
        if (t >= 0 && t < 1) {
            impulso = Math.sin(t * Math.PI);
        }
        dibujarZapato(g2, x + ancho / 2.0, y + alto, (int) (ancho * 0.9), haciaIzquierda, impulso, COLOR_ZAPATO[n - 1]);
        String estado = juego.getEfecto(n);
        if (juego.estaAturdido(n)) {
            estado = "ATURDIDO";
        }
        if (estado != null) {
            dibujarTexto(g2, estado.toUpperCase(), x + ancho / 2, y - 6, 12, Color.YELLOW);
        }
    }

    /**
     * Dibuja un zapato en el pie del jugador. Al patear, la punta sube.
     *
     * @param g2             donde se dibuja
     * @param px             centro horizontal del jugador
     * @param pySuelo        parte de abajo del jugador
     * @param largo          largo del zapato
     * @param haciaIzquierda true si el jugador mira a la izquierda
     * @param impulso        0 en reposo, 1 en el punto más alto de la patada
     * @param color          color del zapato
     */
    private void dibujarZapato(Graphics2D g2, double px, double pySuelo, int largo, boolean haciaIzquierda,
                               double impulso, Color color) {
        Graphics2D z = (Graphics2D) g2.create();
        int alto = largo * 2 / 5;
        z.translate(px, pySuelo - alto / 2.0);
        if (haciaIzquierda) {
            z.scale(-1, 1);
        }
        z.rotate(-Math.toRadians(55) * impulso);
        z.setColor(color);
        z.fillRoundRect(-alto / 3, -alto / 2, largo, alto, alto, alto);
        z.setColor(Color.WHITE);
        z.fillRoundRect(-alto / 3, alto / 2 - alto / 4, largo, alto / 4, 6, 6);
        z.drawLine(largo / 3, -alto / 4, largo / 3 + alto / 4, -alto / 4);
        z.drawLine(largo / 3 - 3, 0, largo / 3 + alto / 4 - 3, 0);
        z.setColor(Color.BLACK);
        z.drawRoundRect(-alto / 3, -alto / 2, largo, alto, alto, alto);
        z.dispose();
    }

    /**
     * Dibuja marcador, reloj y las barras de vida y poder de cada jugador.
     *
     * @param g2 donde se dibuja
     * @throws HeadSoccerException si no hay partido
     */
    private void dibujarHud(Graphics2D g2) throws HeadSoccerException {
        HeadSoccer juego = ventana.getJuego();
        int w = getWidth();
        int h = getHeight();
        int ancho = (int) (w * 0.25);
        int alto = (int) (h * 0.07);
        g2.setColor(new Color(50, 75, 30, 235));
        g2.fillRect((w - ancho) / 2, 0, ancho, alto);
        dibujarTexto(g2, juego.getGoles(1) + " - " + juego.getGoles(2), w / 2, alto * 2 / 3, 16, Color.WHITE);

        String estado = juego.getEstadoPartido();
        double anchoEstado = 0.20;
        int letra = 12;
        if (estado.length() <= 5) {   // un reloj como 2:45
            anchoEstado = 0.12;
            letra = 14;
        }
        int anchoT = (int) (w * anchoEstado);
        int altoT = (int) (h * 0.09);
        int yT = (int) (h * 0.08);
        g2.setColor(new Color(215, 20, 20));
        g2.fillRoundRect((w - anchoT) / 2, yT, anchoT, altoT, 14, 14);
        dibujarTexto(g2, estado, w / 2, yT + altoT * 2 / 3, letra, Color.WHITE);

        for (int n = 1; n <= 2; n++) {
            boolean izq = n == 1;
            int bw = (int) (w * 0.25);
            int x = izq ? (int) (w * 0.02) : w - (int) (w * 0.02) - bw;
            // recuadro oscuro detrás de las barras, para leerlas sobre cualquier fondo
            g2.setColor(new Color(0, 0, 0, 130));
            g2.fillRoundRect(x - 6, (int) (h * 0.005), bw + 12, (int) (h * 0.15), 10, 10);
            String nombre = juego.getPersonaje(n).toUpperCase();
            if (juego.esMaquina(n)) {
                nombre = nombre + " (MÁQUINA)";
            }
            double vida = (double) juego.getVida(n) / juego.getVidaMax(n);
            dibujarBarra(g2, x, (int) (h * 0.05), bw, vida, new Color(60, 200, 80), nombre, izq);
            dibujarBarra(g2, x, (int) (h * 0.12), bw, juego.getBarraPoder(n), AMARILLO,
                    juego.getNombrePoder(n).toUpperCase(), izq);
        }
    }

    /**
     * Dibuja una barra con su etiqueta. La izquierda se llena desde la izquierda
     * y la derecha desde la derecha.
     *
     * @param g2        donde se dibuja
     * @param x         borde izquierdo
     * @param y         borde superior
     * @param ancho     ancho total
     * @param llenado   de 0 a 1
     * @param color     color del relleno
     * @param etiqueta  texto sobre la barra
     * @param izquierda true si es del jugador de la izquierda
     */
    private void dibujarBarra(Graphics2D g2, int x, int y, int ancho, double llenado, Color color,
                              String etiqueta, boolean izquierda) {
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        int lleno = (int) (ancho * Math.max(0, Math.min(1, llenado)));
        int xTexto = x;
        int xLleno = x;
        if (!izquierda) {
            xTexto = x + ancho - g2.getFontMetrics().stringWidth(etiqueta);
            xLleno = x + ancho - lleno;
        }
        g2.setColor(Color.WHITE);
        g2.drawString(etiqueta, xTexto, y - 4);
        g2.setColor(new Color(40, 40, 40, 200));
        g2.fillRect(x, y, ancho, 12);
        g2.setColor(color);
        g2.fillRect(xLleno, y, lleno, 12);
        g2.setColor(Color.WHITE);
        g2.drawRect(x, y, ancho, 12);
    }

    /**
     * Oscurece la cancha y muestra quién ganó y los puntos de cada uno.
     *
     * @param g2 donde se dibuja
     * @throws HeadSoccerException si no hay partido
     */
    private void dibujarFinal(Graphics2D g2) throws HeadSoccerException {
        HeadSoccer juego = ventana.getJuego();
        int w = getWidth();
        int h = getHeight();
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, w, h);
        int ganador = juego.getGanador();
        String titulo = "PARTIDO TERMINADO";   // sin ganador: se abandonó
        if (ganador != 0) {
            titulo = "GANA JUGADOR " + ganador + " (" + juego.getPersonaje(ganador) + ")";
        }
        dibujarTexto(g2, titulo, w / 2, (int) (h * 0.42), h / 14, Color.WHITE);
        String puntos = "J1 +" + juego.getPuntosGanados(1) + " pts";
        if (!juego.esMaquina(2)) {   // la máquina no acumula puntos: no se muestran
            puntos = puntos + "     J2 +" + juego.getPuntosGanados(2) + " pts";
        }
        dibujarTexto(g2, puntos, w / 2, (int) (h * 0.52), h / 24, AMARILLO);
    }
}
