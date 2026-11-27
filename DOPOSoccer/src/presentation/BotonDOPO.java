package presentation;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Botón azul redondeado del boceto de DOPOSoccer.
 * No toma el foco del teclado, para que las teclas sigan llegando al partido.
 */
class BotonDOPO extends JButton {

    private static final Color AZUL_CLARO = new Color(120, 175, 245);
    private static final Color AZUL_OSCURO = new Color(52, 110, 205);
    private static final Color BORDE = new Color(255, 255, 255, 120);
    private static final int CURVA = 16;

    /**
     * Crea un botón con su texto. Lo que hace al presionarlo se agrega
     * después, en el prepareActions de la pantalla que lo usa.
     *
     * @param texto texto del botón
     */
    BotonDOPO(String texto) {
        super(texto);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Pinta el fondo degradado, el borde y el texto centrado.
     *
     * @param g contexto gráfico del botón
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, AZUL_CLARO, 0, getHeight(), AZUL_OSCURO));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CURVA, CURVA);
        g2.setColor(BORDE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CURVA, CURVA);
        FontMetrics fm = g2.getFontMetrics(getFont());
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        PanelConFondo.dibujarTexto(g2, getText(), getWidth() / 2, y, getFont().getSize(), Color.WHITE);
        g2.dispose();
    }
}
