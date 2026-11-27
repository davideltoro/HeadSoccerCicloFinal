package presentation;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Base de todas las pantallas. Pinta siempre en el mismo orden (método plantilla):
 * primero el fondo y luego lo propio de cada pantalla.
 *
 * El fondo es una imagen de resources/fondos si existe; si no, se dibuja con código.
 * Cada pantalla decide su imagen con nombreFondo() y lo que va encima con dibujarEncima().
 */
abstract class PanelConFondo extends JPanel {

    /** Fondo de la pantalla de inicio (trae el logo del juego). */
    protected static final String FONDO_INICIO = "menu";
    /** Fondo que usan las demás pantallas si no eligen otro. */
    protected static final String FONDO_PANTALLAS = "partido";
    /** Color de los puntos, valores y barra de poder. */
    protected static final Color AMARILLO = new Color(250, 190, 0);
    /** Color de las franjas que hacen legible el texto sobre una imagen. */
    private static final Color FRANJA = new Color(0, 0, 0, 120);

    /** Ventana a la que pertenece la pantalla (da el juego, los recursos y la navegación). */
    protected final DOPOSoccerGUI ventana;

    /**
     * Crea un panel sin layout: cada pantalla acomoda sus botones en acomodar().
     *
     * @param ventana ventana principal
     */
    protected PanelConFondo(DOPOSoccerGUI ventana) {
        super(null);
        this.ventana = ventana;
    }

    /**
     * Dibuja la pantalla siempre en el mismo orden: fondo y luego lo de encima.
     *
     * @param g contexto gráfico del panel
     */
    @Override
    protected final void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujarFondo(g2);
        dibujarEncima(g2);
        g2.dispose();
    }

    /**
     * Acomoda los botones cada vez que cambia el tamaño del panel.
     */
    @Override
    public final void doLayout() {
        acomodar();
    }

    /**
     * Dibuja lo propio de la pantalla (títulos, jugadores, HUD...).
     *
     * @param g2 donde se dibuja
     */
    protected abstract void dibujarEncima(Graphics2D g2);

    /**
     * Ubica los botones según el tamaño actual del panel.
     */
    protected abstract void acomodar();

    /**
     * @return nombre de la imagen de fondo en resources/fondos, sin extensión
     */
    protected String nombreFondo() {
        return FONDO_PANTALLAS;
    }

    /**
     * @return true si esta pantalla tiene una imagen de fondo (y no el dibujo por código)
     */
    protected boolean tieneImagenDeFondo() {
        return ventana.getRecursos().getFondo(nombreFondo()) != null;
    }

    /**
     * Dibuja una franja oscura semitransparente de lado a lado, para que el
     * texto se lea sobre la imagen de fondo. Sin imagen no hace falta y no dibuja nada.
     *
     * @param g2   donde se dibuja
     * @param y    borde superior de la franja
     * @param alto alto de la franja
     */
    protected void dibujarFranja(Graphics2D g2, int y, int alto) {
        if (tieneImagenDeFondo()) {
            g2.setColor(FRANJA);
            g2.fillRect(0, y, getWidth(), alto);
        }
    }

    /**
     * Dibuja la imagen de fondo estirada al panel; si no existe, el fondo por código.
     *
     * @param g2 donde se dibuja
     */
    protected void dibujarFondo(Graphics2D g2) {
        BufferedImage imagen = ventana.getRecursos().getFondo(nombreFondo());
        if (imagen != null) {
            g2.drawImage(imagen, 0, 0, getWidth(), getHeight(), null);
        } else {
            dibujarFondoPorDefecto(g2);
        }
    }

    /**
     * Fondo dibujado con código cuando no hay imagen: cielo, pasto y un arco al fondo.
     *
     * @param g2 donde se dibuja
     */
    protected void dibujarFondoPorDefecto(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        int horizonte = (int) (h * 0.60);
        dibujarCieloYPasto(g2, horizonte, new Color(25, 60, 150), new Color(120, 170, 240));
        int anchoArco = (int) (w * 0.30);
        int altoArco = (int) (h * 0.13);
        dibujarArco(g2, (w - anchoArco) / 2, horizonte - altoArco + 4, anchoArco, altoArco);
    }

    /**
     * Cielo con degradado hasta el horizonte y, debajo, pasto en franjas.
     *
     * @param g2          donde se dibuja
     * @param horizonte   altura donde termina el cielo
     * @param cieloArriba color del cielo arriba
     * @param cieloAbajo  color del cielo en el horizonte
     */
    protected void dibujarCieloYPasto(Graphics2D g2, int horizonte, Color cieloArriba, Color cieloAbajo) {
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, cieloArriba, 0, horizonte, cieloAbajo));
        g2.fillRect(0, 0, w, horizonte);
        int franja = Math.max(1, (h - horizonte) / 8);
        for (int y = horizonte, i = 0; y < h; y += franja, i++) {
            if (i % 2 == 0) {
                g2.setColor(new Color(155, 200, 80));
            } else {
                g2.setColor(new Color(105, 160, 50));
            }
            g2.fillRect(0, y, w, franja + 1);
        }
    }

    /**
     * Dibuja un arco semitransparente con borde blanco.
     *
     * @param g2    donde se dibuja
     * @param x     borde izquierdo
     * @param y     borde superior
     * @param ancho ancho del arco
     * @param alto  alto del arco
     */
    protected void dibujarArco(Graphics2D g2, int x, int y, int ancho, int alto) {
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillRect(x, y, ancho, alto);
        g2.setColor(Color.WHITE);
        g2.drawRect(x, y, ancho, alto);
    }

    /**
     * Agrega varios componentes al panel.
     *
     * @param componentes botones u otros componentes
     */
    protected void agregar(JComponent... componentes) {
        for (JComponent c : componentes) {
            add(c);
        }
    }

    /**
     * Texto en negrita con sombra, centrado en cx. Lo usan también los botones.
     *
     * @param g2     donde se dibuja
     * @param texto  texto a escribir
     * @param cx     centro horizontal
     * @param baseY  línea base del texto
     * @param tamano tamaño de la letra
     * @param color  color del texto
     */
    static void dibujarTexto(Graphics2D g2, String texto, int cx, int baseY, int tamano, Color color) {
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamano));
        int x = cx - g2.getFontMetrics().stringWidth(texto) / 2;
        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawString(texto, x + 2, baseY + 2);
        g2.setColor(color);
        g2.drawString(texto, x, baseY);
    }
}
