package presentation;

import domain.HeadSoccer;
import domain.HeadSoccerException;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Pantalla "ELIJAN JUGADORES": cada lado elige personaje y se configura el
 * partido (tipo, minutos o goles, cancha y perfil de la máquina).
 * Lo elegido aquí solo vive hasta crear el partido; después manda el dominio.
 */
class PantallaJugadores extends PanelConFondo {

    /** Tipos de partido: cada uno es una subclase PartidoPor + nombre en el dominio. */
    private static final String[] TIPOS_PARTIDO = {"Tiempo", "Goles"};
    private static final int[] VALOR_INICIAL = {3, 5};
    private static final int[] VALOR_MAXIMO = {10, 15};
    private static final String[] UNIDAD = {"MIN", "GOLES"};
    private static final String[] UNIDAD_SINGULAR = {"MIN", "GOL"};
    /** Perfiles de máquina: cada uno es una subclase Maquina + nombre en el dominio. */
    private static final String[] DIFICULTADES = {"Torpe", "Defensiva", "Ofensiva", "Experta"};
    private static final int CABEZA = 90;

    private final String[] personajes;
    private final String[] resoluciones;
    private final int[] elegido = {0, 1};
    private final int[] valores = VALOR_INICIAL.clone();
    private boolean contraMaquina;
    private int tipoPartido;
    private int resolucion = HeadSoccer.PEQUENA;
    private int dificultad;

    private BotonDOPO izqAtras;
    private BotonDOPO izqAdelante;
    private BotonDOPO derAtras;
    private BotonDOPO derAdelante;
    private BotonDOPO menos;
    private BotonDOPO mas;
    private BotonDOPO iniciar;
    private BotonDOPO volver;
    private BotonDOPO botonModo;
    private BotonDOPO botonResolucion;
    private BotonDOPO botonDificultad;

    /**
     * Crea la pantalla con los personajes y resoluciones que ofrece el dominio.
     *
     * @param ventana ventana principal
     */
    PantallaJugadores(DOPOSoccerGUI ventana) {
        super(ventana);
        personajes = ventana.getJuego().getPersonajes();
        resoluciones = ventana.getJuego().getResoluciones();
        elegido[1] = 1 % personajes.length;
        prepareElements();
        prepareActions();
    }

    /**
     * Crea y agrega los botones de la pantalla.
     */
    private void prepareElements() {
        izqAtras = new BotonDOPO("<");
        izqAdelante = new BotonDOPO(">");
        derAtras = new BotonDOPO("<");
        derAdelante = new BotonDOPO(">");
        menos = new BotonDOPO("-");
        mas = new BotonDOPO("+");
        iniciar = new BotonDOPO("INICIAR");
        volver = new BotonDOPO("VOLVER");
        botonModo = new BotonDOPO(textoModo());
        botonResolucion = new BotonDOPO(textoResolucion());
        botonDificultad = new BotonDOPO(textoDificultad());
        botonDificultad.setVisible(false);
        agregar(izqAtras, izqAdelante, derAtras, derAdelante, menos, mas, iniciar, volver,
                botonModo, botonResolucion, botonDificultad);
    }

    /**
     * Le dice a cada botón qué hacer cuando lo presionan.
     */
    private void prepareActions() {
        izqAtras.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarJugador(0, -1);
            }
        });
        izqAdelante.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarJugador(0, 1);
            }
        });
        derAtras.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarJugador(1, -1);
            }
        });
        derAdelante.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarJugador(1, 1);
            }
        });
        menos.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarValor(-1);
            }
        });
        mas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarValor(1);
            }
        });
        iniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                iniciarPartido();
            }
        });
        volver.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ventana.mostrar(DOPOSoccerGUI.MODOS);
            }
        });
        botonModo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarModo();
            }
        });
        botonResolucion.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarResolucion();
            }
        });
        botonDificultad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarDificultad();
            }
        });
    }

    /**
     * Prepara la pantalla para un modo: el perfil de máquina solo se muestra contra la máquina.
     *
     * @param contraMaquina true si el jugador 2 será la máquina
     */
    void prepararModo(boolean contraMaquina) {
        this.contraMaquina = contraMaquina;
        botonDificultad.setVisible(contraMaquina);
        repaint();
    }

    @Override
    protected void dibujarEncima(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        dibujarFranja(g2, (int) (h * 0.20), (int) (h * 0.55));
        dibujarTexto(g2, "ELIJAN JUGADORES", w / 2, (int) (h * 0.30), h / 11, new Color(240, 240, 232));
        dibujarElegido(g2, elegido[0], (int) (w * 0.22), (int) (h * 0.36), false);
        dibujarElegido(g2, elegido[1], (int) (w * 0.78), (int) (h * 0.36), true);
        dibujarTexto(g2, "TIPO DE PARTIDO", w / 2, (int) (h * 0.42), 14, Color.WHITE);
        dibujarTexto(g2, textoValor(), w / 2, (int) (h * 0.695), 16, AMARILLO);
    }

    @Override
    protected void acomodar() {
        int w = getWidth();
        int h = getHeight();
        int lado = (int) (h * 0.11);
        int y = (int) (h * 0.62);
        int anchoModo = (int) (w * 0.20);
        botonModo.setBounds((w - anchoModo) / 2, (int) (h * 0.45), anchoModo, (int) (h * 0.09));
        menos.setBounds(w / 2 - (int) (w * 0.08) - lado, y, lado, lado);
        mas.setBounds(w / 2 + (int) (w * 0.08), y, lado, lado);
        int centroIzq = (int) (w * 0.22);
        int centroDer = (int) (w * 0.78);
        izqAtras.setBounds(centroIzq - lado - 12, y, lado, lado);
        izqAdelante.setBounds(centroIzq + 12, y, lado, lado);
        derAtras.setBounds(centroDer - lado - 12, y, lado, lado);
        derAdelante.setBounds(centroDer + 12, y, lado, lado);
        volver.setBounds((int) (w * 0.03), (int) (h * 0.04), (int) (w * 0.14), (int) (h * 0.08));
        int ancho = (int) (w * 0.24);
        iniciar.setBounds((w - ancho) / 2, (int) (h * 0.80), ancho, (int) (h * 0.12));
        int anchoLado = (int) (w * 0.27);
        botonResolucion.setBounds((int) (w * 0.05), (int) (h * 0.80), anchoLado, (int) (h * 0.12));
        botonDificultad.setBounds((int) (w * 0.95) - anchoLado, (int) (h * 0.80), anchoLado, (int) (h * 0.12));
    }

    /**
     * Dibuja el nombre y la cabeza de un personaje elegido.
     *
     * @param g2             donde se dibuja
     * @param indice         posición del personaje en la lista
     * @param centroX        centro horizontal
     * @param y              altura del nombre
     * @param haciaIzquierda true si mira a la izquierda
     */
    private void dibujarElegido(Graphics2D g2, int indice, int centroX, int y, boolean haciaIzquierda) {
        dibujarTexto(g2, personajes[indice].toUpperCase(), centroX, y, 15, Color.WHITE);
        ventana.getRecursos().dibujarCabeza(g2, personajes[indice], centroX - CABEZA / 2, y + 10,
                CABEZA, CABEZA, haciaIzquierda);
    }

    /**
     * Crea el partido en el dominio con lo elegido y pasa a la pantalla de juego.
     */
    private void iniciarPartido() {
        HeadSoccer juego = ventana.getJuego();
        String tipo = TIPOS_PARTIDO[tipoPartido];
        int valor = valores[tipoPartido];
        try {
            if (contraMaquina) {
                juego.crearPartido(resolucion, elegido[0], elegido[1], tipo, valor, DIFICULTADES[dificultad]);
            } else {
                juego.crearPartido(resolucion, elegido[0], elegido[1], tipo, valor);
            }
            ventana.empezarPartido();
        } catch (HeadSoccerException e) {
            ventana.mostrarError(e);
        }
    }

    /**
     * Cambia el personaje de un lado, dando la vuelta a la lista.
     *
     * @param lado 0 izquierdo, 1 derecho
     * @param paso 1 siguiente, -1 anterior
     */
    private void cambiarJugador(int lado, int paso) {
        elegido[lado] = (elegido[lado] + paso + personajes.length) % personajes.length;
        repaint();
    }

    /**
     * Sube o baja el valor del tipo de partido, entre 1 y su máximo.
     *
     * @param paso 1 para subir, -1 para bajar
     */
    private void cambiarValor(int paso) {
        int nuevo = valores[tipoPartido] + paso;
        valores[tipoPartido] = Math.max(1, Math.min(VALOR_MAXIMO[tipoPartido], nuevo));
        repaint();
    }

    /** Pasa al siguiente tipo de partido. */
    private void cambiarModo() {
        tipoPartido = (tipoPartido + 1) % TIPOS_PARTIDO.length;
        botonModo.setText(textoModo());
        repaint();
    }

    /** Pasa a la siguiente resolución de cancha. */
    private void cambiarResolucion() {
        resolucion = (resolucion + 1) % resoluciones.length;
        botonResolucion.setText(textoResolucion());
    }

    /** Pasa al siguiente perfil de máquina. */
    private void cambiarDificultad() {
        dificultad = (dificultad + 1) % DIFICULTADES.length;
        botonDificultad.setText(textoDificultad());
    }

    /** @return texto del botón de tipo de partido, por ejemplo "POR TIEMPO" */
    private String textoModo() {
        return "POR " + TIPOS_PARTIDO[tipoPartido].toUpperCase();
    }

    /** @return texto del botón de cancha, por ejemplo "CANCHA: 800 x 450" */
    private String textoResolucion() {
        return "CANCHA: " + resoluciones[resolucion];
    }

    /** @return texto del botón de máquina, por ejemplo "MAQUINA: TORPE" */
    private String textoDificultad() {
        return "MAQUINA: " + DIFICULTADES[dificultad].toUpperCase();
    }

    /** @return el valor elegido con su unidad, por ejemplo "3 MIN" o "1 GOL" */
    private String textoValor() {
        int valor = valores[tipoPartido];
        if (valor == 1) {
            return "1 " + UNIDAD_SINGULAR[tipoPartido];
        }
        return valor + " " + UNIDAD[tipoPartido];
    }
}
