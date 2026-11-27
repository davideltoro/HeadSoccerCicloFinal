package domain;

/**
 * Error propio de DOPOSoccer. Su mensaje explica qué pasó y está pensado
 * para mostrárselo directamente al usuario.
 */
public class HeadSoccerException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Se intentó subir una estadística que ya está en 10. */
    public static final String ESTADISTICA_MAXIMA = "La estadística ya está en su valor máximo (10).";
    /** Los puntos del jugador no alcanzan para la mejora. */
    public static final String PUNTOS_INSUFICIENTES = "No hay puntos suficientes para esta mejora.";
    /** No existe una clase PartidoPor + tipo. */
    public static final String TIPO_PARTIDO_INVALIDO = "El tipo de partido elegido no existe.";
    /** Los minutos o goles del partido no son mayores que cero. */
    public static final String VALOR_PARTIDO_INVALIDO = "Los minutos o los goles del partido deben ser mayores que cero.";
    /** El personaje elegido no está en la lista. */
    public static final String PERSONAJE_INVALIDO = "El personaje elegido no existe.";
    /** Se pidió un jugador distinto de 1 o 2. */
    public static final String JUGADOR_INVALIDO = "El jugador debe ser el 1 o el 2.";
    /** Se pidió algo del partido antes de crearlo. */
    public static final String SIN_PARTIDO = "Todavía no se ha creado un partido.";
    /** La acción no se permite con un partido en juego. */
    public static final String PARTIDO_EN_CURSO = "No se puede hacer esto mientras hay un partido en curso.";
    /** La resolución elegida no está en la lista. */
    public static final String RESOLUCION_INVALIDA = "La resolución elegida no es válida.";
    /** No existe una clase Maquina + perfil. */
    public static final String DIFICULTAD_INVALIDA = "La dificultad de la máquina no es válida.";
    /** El archivo que se quiere abrir no existe. */
    public static final String ARCHIVO_NO_ENCONTRADO = "No se encontró el archivo de la partida.";
    /** El archivo existe pero no es una partida de DOPOSoccer, o está dañado. */
    public static final String ARCHIVO_CORRUPTO = "El archivo no es una partida de DOPOSoccer o está dañado.";
    /** No se pudo leer el archivo (por ejemplo, por falta de permisos). */
    public static final String ERROR_ABRIR = "No se pudo leer el archivo de la partida.";
    /** No se pudo escribir el archivo (por ejemplo, carpeta sin permisos). */
    public static final String ERROR_GUARDAR = "No se pudo guardar la partida en ese archivo.";

    /**
     * Crea el error con uno de los mensajes de esta clase.
     *
     * @param message mensaje que verá el usuario
     */
    public HeadSoccerException(String message) {
        super(message);
    }
}
