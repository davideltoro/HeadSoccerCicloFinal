package presentation;

import domain.HeadSoccer;
import domain.HeadSoccerException;
import domain.Log;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

/**
 * Ventana principal de DOPOSoccer. Tiene la fachada HeadSoccer y coordina las
 * pantallas: cuál se muestra, el tamaño de la ventana, guardar/abrir y los errores.
 * Cada pantalla es su propia clase y le pide a esta ventana lo que necesita.
 */
public class DOPOSoccerGUI extends JFrame {

    static final String INICIO = "inicio";
    static final String MODOS = "modos";
    static final String JUGADORES = "jugadores";
    static final String JUEGO = "juego";
    static final String MEJORAS = "mejoras";

    /** Extensión de los archivos de partida (guardan objetos, no texto). */
    private static final String EXTENSION = "dat";
    /** Parte de la pantalla del computador que puede ocupar la ventana. */
    private static final double MAX_ANCHO_PANTALLA = 0.95;
    private static final double MAX_ALTO_PANTALLA = 0.85;

    private HeadSoccer juego;
    private Recursos recursos;
    private CardLayout cartas;
    private JPanel contenedor;
    private PantallaMenu menuInicio;
    private PantallaMenu menuModos;
    private PantallaJugadores pantallaJugadores;
    private PantallaJuego pantallaJuego;
    private PantallaMejoras pantallaMejoras;

    /**
     * Crea la ventana con un juego nuevo y muestra el inicio.
     */
    public DOPOSoccerGUI() {
        super("DOPOSoccer");
        juego = new HeadSoccer();
        prepareElements();
        prepareActions();
    }

    /**
     * Carga los recursos y crea todas las pantallas.
     */
    private void prepareElements() {
        recursos = new Recursos(juego.getPersonajes());
        cartas = new CardLayout();
        contenedor = new JPanel(cartas);
        menuInicio = new PantallaMenu(this, "HEAD SOCCER", PanelConFondo.FONDO_INICIO,
                "INICIAR", "ABRIR", false);
        menuModos = new PantallaMenu(this, "MODOS DE JUEGO", PanelConFondo.FONDO_PANTALLAS,
                "PLAYER VS PLAYER", "PLAYER VS MACHINE", true);
        pantallaJugadores = new PantallaJugadores(this);
        pantallaJuego = new PantallaJuego(this);
        pantallaMejoras = new PantallaMejoras(this);
        contenedor.add(menuInicio, INICIO);
        contenedor.add(menuModos, MODOS);
        contenedor.add(pantallaJugadores, JUGADORES);
        contenedor.add(pantallaJuego, JUEGO);
        contenedor.add(pantallaMejoras, MEJORAS);
        add(contenedor);
        setResizable(false);
        ajustarVentanaMenu();
        mostrar(INICIO);
    }

    /**
     * Prepara el cierre de la ventana y los botones de los dos menús.
     */
    private void prepareActions() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menuInicio.getBotonIzquierdo().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrar(MODOS);
            }
        });
        menuInicio.getBotonDerecho().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirPartida();
            }
        });
        menuModos.getBotonIzquierdo().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                elegirModo(false);
            }
        });
        menuModos.getBotonDerecho().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                elegirModo(true);
            }
        });
        menuModos.getBotonVolver().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                irAlInicio();
            }
        });
    }

    /**
     * @return la fachada del juego. Pídanla siempre aquí: abrir una partida la reemplaza
     */
    HeadSoccer getJuego() {
        return juego;
    }

    /**
     * @return imágenes de personajes y fondos
     */
    Recursos getRecursos() {
        return recursos;
    }

    /**
     * Muestra una pantalla y la redibuja.
     *
     * @param pantalla INICIO, MODOS, JUGADORES, JUEGO o MEJORAS
     */
    void mostrar(String pantalla) {
        cartas.show(contenedor, pantalla);
        contenedor.repaint();
    }

    /**
     * Vuelve al inicio. Los jugadores conservan sus puntos y estadísticas.
     */
    void irAlInicio() {
        ajustarVentanaMenu();
        mostrar(INICIO);
    }

    /**
     * Desde Mejoras, vuelve a mostrar el resultado del partido que terminó.
     */
    void volverAlResultado() {
        try {
            int[] medidas = juego.getMedidasCancha();
            ajustarVentana(medidas[0], medidas[1]);
            mostrar(JUEGO);
        } catch (HeadSoccerException e) {
            mostrarError(e);
        }
    }

    /**
     * Vuelve a la elección de jugadores; las estadísticas siguen en el dominio.
     */
    void volverAElegirJugadores() {
        ajustarVentanaMenu();
        mostrar(JUGADORES);
    }

    /**
     * Pasa a la pantalla de juego con el partido que tenga el dominio.
     *
     * @throws HeadSoccerException si el dominio no tiene partido
     */
    void empezarPartido() throws HeadSoccerException {
        pantallaJuego.arrancar();
    }

    /**
     * Guarda el juego (en pausa o al terminar el partido) en el archivo que
     * elija el usuario. Al terminar sirve para no perder los puntos ganados.
     */
    void guardarPartida() {
        File archivo = elegirArchivo(false);
        if (archivo == null) {
            return;
        }
        try {
            juego.guardar(archivo);
            JOptionPane.showMessageDialog(this, "Partida guardada en " + archivo.getName(),
                    "DOPOSoccer", JOptionPane.INFORMATION_MESSAGE);
        } catch (HeadSoccerException e) {
            mostrarError(e);
        }
    }

    /**
     * Abre un partido guardado, reemplaza el juego actual y lo muestra.
     */
    void abrirPartida() {
        File archivo = elegirArchivo(true);
        if (archivo == null) {
            return;
        }
        try {
            juego = HeadSoccer.abrir(archivo);
            if (juego.hayPartido()) {
                empezarPartido();
            } else {
                mostrar(MODOS);
            }
        } catch (HeadSoccerException e) {
            mostrarError(e);
        }
    }

    /**
     * Ajusta la ventana a un tamaño de cancha. Si no cabe en la pantalla la
     * reduce sin deformarla (el dibujo se escala solo).
     *
     * @param ancho ancho de la cancha
     * @param alto  alto de la cancha
     */
    void ajustarVentana(int ancho, int alto) {
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        double factor = Math.min(1, Math.min(pantalla.width * MAX_ANCHO_PANTALLA / ancho,
                pantalla.height * MAX_ALTO_PANTALLA / alto));
        contenedor.setPreferredSize(new Dimension((int) (ancho * factor), (int) (alto * factor)));
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Deja la ventana del tamaño de la cancha pequeña, que es el de los menús.
     */
    void ajustarVentanaMenu() {
        try {
            int[] medidas = juego.getDimensiones(HeadSoccer.PEQUENA);
            ajustarVentana(medidas[0], medidas[1]);
        } catch (HeadSoccerException e) {
            mostrarError(e);
        }
    }

    /**
     * Muestra el mensaje de un error del juego.
     *
     * @param e error del dominio
     */
    void mostrarError(HeadSoccerException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "DOPOSoccer", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Atiende un error que no es del juego (lo usa el ciclo de PantallaJuego):
     * detiene el partido, lo registra en el log y le avisa al usuario.
     *
     * @param error error inesperado
     */
    void errorInesperado(Exception error) {
        pantallaJuego.detener();
        Log.record(error);
        JOptionPane.showMessageDialog(this,
                "Ocurrió un error inesperado. Quedó registrado en " + Log.NOMBRE + ".log.",
                "DOPOSoccer", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Guarda el modo elegido y pasa a la elección de jugadores.
     *
     * @param contraMaquina true si el jugador 2 es la máquina
     */
    private void elegirModo(boolean contraMaquina) {
        pantallaJugadores.prepararModo(contraMaquina);
        mostrar(JUGADORES);
    }

    /**
     * Pide un archivo de partida al usuario. Al guardar, agrega la extensión si falta.
     *
     * @param abrir true para abrir, false para guardar
     * @return el archivo elegido, o null si canceló
     */
    private File elegirArchivo(boolean abrir) {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Partidas DOPOSoccer (*." + EXTENSION + ")", EXTENSION));
        int opcion;
        if (abrir) {
            opcion = selector.showOpenDialog(this);
        } else {
            opcion = selector.showSaveDialog(this);
        }
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!abrir && !archivo.getName().toLowerCase().endsWith("." + EXTENSION)) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + "." + EXTENSION);
        }
        return archivo;
    }

    /**
     * Arranca DOPOSoccer.
     *
     * @param args no se usan
     */
    public static void main(String[] args) {
        DOPOSoccerGUI gui = new DOPOSoccerGUI();
        gui.setVisible(true);
    }
}
