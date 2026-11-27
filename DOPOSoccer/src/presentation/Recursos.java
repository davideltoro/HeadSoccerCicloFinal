package presentation;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Imágenes del juego: la cabeza de cada personaje y los fondos.
 * Todo se carga una sola vez (nunca mientras se dibuja).
 *
 * Archivos esperados dentro de la carpeta resources (en .png, .jpg o .jpeg):
 * jugadores/País_sin_tildes (por ejemplo Corea_del_Sur.png) y
 * fondos/nombre (por ejemplo menu.jpeg o partido.jpeg).
 */
class Recursos {

    private static final String CARPETA = "resources";
    private static final String JUGADORES = "jugadores";
    private static final String FONDOS = "fondos";
    /** Formatos de imagen que se aceptan, en el orden en que se buscan. */
    private static final String[] EXTENSIONES = {".png", ".jpg", ".jpeg"};
    /** Cuántas carpetas hacia adentro se busca la carpeta resources. */
    private static final int NIVELES_BUSQUEDA = 3;

    private final File carpeta;
    private final Map<String, BufferedImage> cabezas;
    private final Map<String, BufferedImage> fondos;

    /**
     * Busca la carpeta resources y carga la cabeza de cada personaje.
     *
     * @param paises nombres de los personajes, como los da el dominio
     */
    Recursos(String[] paises) {
        File trabajo = new File("").getAbsoluteFile();
        File encontrada = buscarCarpeta(trabajo, NIVELES_BUSQUEDA);
        if (encontrada == null) {
            encontrada = buscarCarpeta(trabajo.getParentFile(), 0);   // por si se ejecuta desde src
        }
        carpeta = encontrada;
        cabezas = new HashMap<>();
        fondos = new HashMap<>();
        for (String pais : paises) {
            BufferedImage imagen = cargar(JUGADORES, nombreArchivo(pais));
            if (imagen == null) {
                System.err.println("Imagen no encontrada: " + JUGADORES + "/" + nombreArchivo(pais));
            }
            cabezas.put(pais, imagen);
        }
    }

    /**
     * Da la imagen de fondo con ese nombre. La lee del disco solo la primera vez.
     *
     * @param nombre nombre del archivo sin extensión, por ejemplo "partido"
     * @return la imagen, o null si no existe (se usa el fondo dibujado)
     */
    BufferedImage getFondo(String nombre) {
        if (!fondos.containsKey(nombre)) {
            fondos.put(nombre, cargar(FONDOS, nombre));
        }
        return fondos.get(nombre);
    }

    /**
     * Dibuja la cabeza de un personaje. Si no hay imagen, dibuja un círculo
     * con la inicial del país.
     *
     * @param g2             donde se dibuja
     * @param pais           personaje, como lo da el dominio
     * @param x              borde izquierdo
     * @param y              borde superior
     * @param ancho          ancho de la cabeza
     * @param alto           alto de la cabeza
     * @param haciaIzquierda true para dibujarla en espejo (mirando a la izquierda)
     */
    void dibujarCabeza(Graphics2D g2, String pais, int x, int y, int ancho, int alto, boolean haciaIzquierda) {
        BufferedImage imagen = cabezas.get(pais);
        if (imagen != null) {
            if (haciaIzquierda) {
                g2.drawImage(imagen, x + ancho, y, -ancho, alto, null);
            } else {
                g2.drawImage(imagen, x, y, ancho, alto, null);
            }
            return;
        }
        g2.setColor(new Color(235, 185, 150));
        g2.fillOval(x, y, ancho, alto);
        g2.setColor(new Color(60, 40, 25));
        g2.drawOval(x, y, ancho, alto);
        PanelConFondo.dibujarTexto(g2, pais.substring(0, 1), x + ancho / 2, y + alto * 2 / 3, alto / 2, Color.WHITE);
    }

    /**
     * Lee una imagen de una subcarpeta de resources.
     *
     * @param subcarpeta jugadores o fondos
     * @param nombre     nombre del archivo sin extensión
     * @return la imagen, o null si no existe o no se pudo leer
     */
    private BufferedImage cargar(String subcarpeta, String nombre) {
        if (carpeta == null) {
            return null;
        }
        for (String extension : EXTENSIONES) {
            File archivo = new File(new File(carpeta, subcarpeta), nombre + extension);
            if (archivo.isFile()) {
                try {
                    return ImageIO.read(archivo);
                } catch (IOException e) {
                    return null;
                }
            }
        }
        return null;
    }

    /**
     * Convierte un país en nombre de archivo: sin tildes y con _ en vez de espacios.
     *
     * @param pais por ejemplo "Camerún"
     * @return por ejemplo "Camerun"
     */
    private static String nombreArchivo(String pais) {
        String sinTildes = Normalizer.normalize(pais, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.replace(' ', '_');
    }

    /**
     * Busca la carpeta resources (la que tiene jugadores adentro) en una carpeta
     * y en sus subcarpetas.
     *
     * @param inicio  carpeta donde empieza a buscar
     * @param niveles cuántas carpetas hacia adentro puede bajar
     * @return la carpeta resources, o null si no la encuentra
     */
    private static File buscarCarpeta(File inicio, int niveles) {
        if (inicio == null) {
            return null;
        }
        File recursos = new File(inicio, CARPETA);
        if (new File(recursos, JUGADORES).isDirectory()) {
            return recursos;
        }
        File[] contenido = inicio.listFiles();
        if (niveles == 0 || contenido == null) {
            return null;
        }
        for (File archivo : contenido) {
            if (archivo.isDirectory()) {
                File encontrada = buscarCarpeta(archivo, niveles - 1);
                if (encontrada != null) {
                    return encontrada;
                }
            }
        }
        return null;
    }
}
