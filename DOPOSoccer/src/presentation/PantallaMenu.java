package presentation;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Pantalla de menú: un título y dos botones, y opcionalmente VOLVER.
 * Se usa para el inicio y para elegir el modo de juego. Qué hace cada botón
 * lo decide la ventana en su prepareActions, usando los getters.
 * Si el fondo es la imagen de inicio, el título no se dibuja: la imagen ya trae el logo.
 */
class PantallaMenu extends PanelConFondo {

    private final String titulo;
    private final String fondo;
    private final BotonDOPO izquierdo;
    private final BotonDOPO derecho;
    private final BotonDOPO volver;

    /**
     * Crea un menú con título, dos botones y, si se pide, un botón VOLVER.
     *
     * @param ventana    ventana principal
     * @param titulo     título grande de la pantalla
     * @param fondo      imagen de fondo (FONDO_INICIO o FONDO_PANTALLAS)
     * @param textoIzq   texto del botón izquierdo
     * @param textoDer   texto del botón derecho
     * @param conVolver  true si la pantalla tiene botón VOLVER
     */
    PantallaMenu(DOPOSoccerGUI ventana, String titulo, String fondo, String textoIzq, String textoDer,
                 boolean conVolver) {
        super(ventana);
        this.titulo = titulo;
        this.fondo = fondo;
        izquierdo = new BotonDOPO(textoIzq);
        derecho = new BotonDOPO(textoDer);
        if (conVolver) {
            volver = new BotonDOPO("VOLVER");
        } else {
            volver = null;
        }
        prepareElements();
    }

    /**
     * Agrega los botones al panel.
     */
    private void prepareElements() {
        agregar(izquierdo, derecho);
        if (volver != null) {
            add(volver);
        }
    }

    /** @return el botón de la izquierda */
    BotonDOPO getBotonIzquierdo() {
        return izquierdo;
    }

    /** @return el botón de la derecha */
    BotonDOPO getBotonDerecho() {
        return derecho;
    }

    /** @return el botón VOLVER, o null si la pantalla no lo tiene */
    BotonDOPO getBotonVolver() {
        return volver;
    }

    /** @return la imagen de fondo elegida al crear el menú */
    @Override
    protected String nombreFondo() {
        return fondo;
    }

    @Override
    protected void dibujarEncima(Graphics2D g2) {
        if (FONDO_INICIO.equals(fondo) && tieneImagenDeFondo()) {
            return;   // la imagen de inicio ya trae el logo
        }
        int h = getHeight();
        dibujarFranja(g2, (int) (h * 0.27), (int) (h * 0.18));
        dibujarTexto(g2, titulo, getWidth() / 2, (int) (h * 0.40), h / 8, new Color(240, 240, 232));
    }

    @Override
    protected void acomodar() {
        int w = getWidth();
        int h = getHeight();
        int ancho = (int) (w * 0.22);
        int alto = (int) (h * 0.12);
        izquierdo.setBounds((int) (w * 0.10), (int) (h * 0.72), ancho, alto);
        derecho.setBounds((int) (w * 0.90) - ancho, (int) (h * 0.72), ancho, alto);
        if (volver != null) {
            volver.setBounds((int) (w * 0.03), (int) (h * 0.04), (int) (w * 0.14), (int) (h * 0.08));
        }
    }
}
