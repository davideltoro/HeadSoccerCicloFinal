package presentation;

import domain.HeadSoccer;
import domain.HeadSoccerException;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Pantalla de mejoras: cada jugador ve sus puntos, el nivel de sus cuatro
 * estadísticas y lo que cuesta subirlas. Todos los datos vienen del dominio.
 */
class PantallaMejoras extends PanelConFondo {

    /** Estadísticas mejorables, en el mismo orden que HeadSoccer.getNiveles(). */
    private static final String[] ESTADISTICAS = {"SPEED", "KICK", "JUMP", "SURVIVAL"};
    private final BotonDOPO[][] botones = new BotonDOPO[2][ESTADISTICAS.length];
    private BotonDOPO continuar;
    private BotonDOPO volver;

    /**
     * Crea la pantalla de mejoras.
     *
     * @param ventana ventana principal
     */
    PantallaMejoras(DOPOSoccerGUI ventana) {
        super(ventana);
        prepareElements();
        prepareActions();
    }

    /**
     * Crea un botón "+" por estadística y jugador, y los botones CONTINUAR y VOLVER.
     */
    private void prepareElements() {
        for (int lado = 0; lado < 2; lado++) {
            for (int i = 0; i < ESTADISTICAS.length; i++) {
                botones[lado][i] = new BotonDOPO("+");
                add(botones[lado][i]);
            }
        }
        continuar = new BotonDOPO("CONTINUAR");
        volver = new BotonDOPO("VOLVER");
        agregar(continuar, volver);
    }

    /**
     * Le dice a cada botón qué hacer. Cada "+" recuerda a qué jugador y a
     * qué estadística pertenece.
     */
    private void prepareActions() {
        for (int lado = 0; lado < 2; lado++) {
            for (int i = 0; i < ESTADISTICAS.length; i++) {
                final int jugador = lado + 1;
                final int estadistica = i;
                botones[lado][i].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        mejorar(jugador, estadistica);
                    }
                });
            }
        }
        continuar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.volverAElegirJugadores();
            }
        });
        volver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.volverAlResultado();
            }
        });
    }

    @Override
    protected void dibujarEncima(Graphics2D g2) {
        dibujarFranja(g2, (int) (getHeight() * 0.10), (int) (getHeight() * 0.70));
        dibujarTexto(g2, "MEJORAS", getWidth() / 2, (int) (getHeight() * 0.20), getHeight() / 10,
                new Color(240, 240, 232));
        try {
            for (int lado = 0; lado < 2; lado++) {
                dibujarJugador(g2, lado);
            }
        } catch (HeadSoccerException e) {
            // las estadísticas siempre existen: si falla, no hay nada que dibujar
        }
    }

    @Override
    protected void acomodar() {
        int w = getWidth();
        int h = getHeight();
        int lado = (int) (h * 0.075);
        for (int j = 0; j < 2; j++) {
            int cx = (int) (w * (j == 0 ? 0.25 : 0.75));
            for (int i = 0; i < ESTADISTICAS.length; i++) {
                int y = (int) (h * (0.42 + 0.11 * i));
                botones[j][i].setBounds(cx + (int) (w * 0.14), y - lado + 6, lado, lado);
            }
        }
        int ancho = (int) (w * 0.24);
        continuar.setBounds((w - ancho) / 2, (int) (h * 0.88), ancho, (int) (h * 0.09));
        volver.setBounds((int) (w * 0.03), (int) (h * 0.02), (int) (w * 0.14), (int) (h * 0.07));
    }

    /**
     * Dibuja la columna de un jugador: puntos, nivel y costo de cada estadística.
     *
     * @param g2   donde se dibuja
     * @param lado 0 jugador 1, 1 jugador 2
     * @throws HeadSoccerException si el jugador no existe
     */
    private void dibujarJugador(Graphics2D g2, int lado) throws HeadSoccerException {
        HeadSoccer juego = ventana.getJuego();
        int w = getWidth();
        int h = getHeight();
        int jugador = lado + 1;
        int cx = (int) (w * (lado == 0 ? 0.25 : 0.75));
        int[] niveles = juego.getNiveles(jugador);
        int tamano = Math.max(11, h / 32);
        dibujarTexto(g2, "JUGADOR " + jugador, cx, (int) (h * 0.30), h / 20, Color.WHITE);
        dibujarTexto(g2, "PUNTOS: " + juego.getPuntos(jugador), cx, (int) (h * 0.36), h / 28, AMARILLO);
        for (int i = 0; i < ESTADISTICAS.length; i++) {
            String costo = niveles[i] >= HeadSoccer.NIVEL_MAXIMO ? "MAX" : "COSTO " + juego.getCostoMejora(niveles[i]);
            String texto = ESTADISTICAS[i] + " " + niveles[i] + "/" + HeadSoccer.NIVEL_MAXIMO + "  " + costo;
            dibujarTexto(g2, texto, cx - (int) (w * 0.04), (int) (h * (0.42 + 0.11 * i)), tamano, Color.WHITE);
        }
    }

    /**
     * Sube un nivel la estadística de un jugador y redibuja. Si no se
     * puede (sin puntos o ya en el máximo), muestra el mensaje.
     *
     * @param jugador     1 o 2
     * @param estadistica posición en ESTADISTICAS
     */
    private void mejorar(int jugador, int estadistica) {
        HeadSoccer juego = ventana.getJuego();
        try {
            switch (estadistica) {
                case 0:
                    juego.mejorarSpeed(jugador);
                    break;
                case 1:
                    juego.mejorarKick(jugador);
                    break;
                case 2:
                    juego.mejorarJump(jugador);
                    break;
                default:
                    juego.mejorarSurvival(jugador);
            }
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
        repaint();
    }
}
