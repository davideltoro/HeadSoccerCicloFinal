package DOPOSoccer.test.domain;
import domain.Balon;
import domain.Cancha;
import domain.Confusion;
import domain.HeadSoccer;
import domain.Humano;
import domain.Ilusion;
import domain.PartidoPorGoles;
import domain.PartidoPorTiempo;
import domain.Rayo;
import domain.HeadSoccerException;
import domain.Partido;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

public class HeadSoccerTest {

    private static final double TICK = 0.016;
    private static final String[] MAQUINAS = {"Torpe", "Defensiva", "Ofensiva", "Experta"};

    private HeadSoccer juego;

    @Before
    public void setUp() {
        juego = new HeadSoccer();
    }


    /** Partido por tiempo de 1 minuto entre dos humanos en cancha pequeña. */
    private void crearPartidoBasico() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1);
    }

    /** Avanza el juego hasta que termine o se agoten los segundos simulados. */
    private void simularHastaFinal(double segundosMaximos) throws HeadSoccerException {
        double t = 0;
        while (!juego.estaTerminado() && t < segundosMaximos) {
            juego.actualizar(TICK);
            t += TICK;
        }
    }


    @Test
    public void deberiaListarLosPersonajes() {
        String[] personajes = juego.getPersonajes();
        assertEquals(4, personajes.length);
        assertEquals("Corea del Sur", personajes[0]);
    }

    @Test
    public void deberiaListarLasResoluciones() {
        String[] resoluciones = juego.getResoluciones();
        assertEquals(3, resoluciones.length);
        assertEquals("800 x 450", resoluciones[HeadSoccer.PEQUENA]);
        assertEquals("1024 x 576", resoluciones[HeadSoccer.MEDIANA]);
        assertEquals("1280 x 720", resoluciones[HeadSoccer.GRANDE]);
    }

    // Crear partido
   

    @Test
    public void noDeberiaHaberPartidoAlComenzar() {
        assertFalse(juego.hayPartido());
        assertFalse(juego.hayPartidoEnCurso());
    }

    @Test
    public void deberiaCrearPartidoPorTiempo() throws HeadSoccerException {
        crearPartidoBasico();
        assertTrue(juego.hayPartido());
        assertTrue(juego.hayPartidoEnCurso());
        assertFalse(juego.estaPausado());
        assertFalse(juego.estaTerminado());
        assertEquals("1:00", juego.getEstadoPartido());
    }

    @Test
    public void deberiaCrearPartidoPorGoles() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.MEDIANA, 2, 3, "Goles", 5);
        assertTrue(juego.hayPartidoEnCurso());
        assertEquals("META: 5 GOLES", juego.getEstadoPartido());
    }

    @Test
    public void deberiaDecirGolEnSingularSiLaMetaEsUno() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 1);
        assertEquals("META: 1 GOL", juego.getEstadoPartido());
    }

    @Test
    public void noDeberiaCrearConTipoDePartidoInvalido() {
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Inexistente", 1);
            fail("Debía lanzar " + HeadSoccerException.TIPO_PARTIDO_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.TIPO_PARTIDO_INVALIDO, e.getMessage());
        }
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, (String) null, 1);
            fail("Debía lanzar " + HeadSoccerException.TIPO_PARTIDO_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.TIPO_PARTIDO_INVALIDO, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void deberiaDarLasDimensionesDeCadaResolucion() throws HeadSoccerException {
        assertArrayEquals(new int[] {800, 450}, juego.getDimensiones(HeadSoccer.PEQUENA));
        assertArrayEquals(new int[] {1024, 576}, juego.getDimensiones(HeadSoccer.MEDIANA));
        assertArrayEquals(new int[] {1280, 720}, juego.getDimensiones(HeadSoccer.GRANDE));
        try {
            juego.getDimensiones(3);
            fail("Debía lanzar " + HeadSoccerException.RESOLUCION_INVALIDA);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.RESOLUCION_INVALIDA, e.getMessage());
        }
    }

    @Test
    public void noDeberiaCrearConResolucionInvalida() {
        try {
            juego.crearPartido(-1, 0, 1, "Tiempo", 1);
            fail("Debía lanzar " + HeadSoccerException.RESOLUCION_INVALIDA);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.RESOLUCION_INVALIDA, e.getMessage());
        }
        try {
            juego.crearPartido(3, 0, 1, "Tiempo", 1);
            fail("Debía lanzar " + HeadSoccerException.RESOLUCION_INVALIDA);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.RESOLUCION_INVALIDA, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void noDeberiaCrearConPersonajeInvalido() {
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, -1, 1, "Tiempo", 1);
            fail("Debía lanzar " + HeadSoccerException.PERSONAJE_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.PERSONAJE_INVALIDO, e.getMessage());
        }
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 4, "Tiempo", 1);
            fail("Debía lanzar " + HeadSoccerException.PERSONAJE_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.PERSONAJE_INVALIDO, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void noDeberiaCrearConValorInvalido() {
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 0);
            fail("Debía lanzar " + HeadSoccerException.VALOR_PARTIDO_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.VALOR_PARTIDO_INVALIDO, e.getMessage());
        }
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", -3);
            fail("Debía lanzar " + HeadSoccerException.VALOR_PARTIDO_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.VALOR_PARTIDO_INVALIDO, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void noDeberiaCrearConDificultadInvalida() {
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1, "Inexistente");
            fail("Debía lanzar " + HeadSoccerException.DIFICULTAD_INVALIDA);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.DIFICULTAD_INVALIDA, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void noDeberiaCrearOtroPartidoMientrasHayUnoEnCurso() throws HeadSoccerException {
        crearPartidoBasico();
        try {
            crearPartidoBasico();
            fail("Debía lanzar " + HeadSoccerException.PARTIDO_EN_CURSO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.PARTIDO_EN_CURSO, e.getMessage());
        }
    }

    @Test
    public void deberiaCrearOtroPartidoDespuesDeTerminar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.terminar();
        crearPartidoBasico();
        assertTrue(juego.hayPartidoEnCurso());
    }

  
    // Sin partido / jugador inválido
   

    @Test
    public void deberiaFallarSinPartido() {
        try {
            juego.pausar();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.reanudar();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.terminar();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.estaPausado();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.estaTerminado();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.getBalones();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.getMedidasCancha();
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.getVida(1);
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.moverDerecha(1);
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.patear(1);
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
        try {
            juego.esMaquina(2);
            fail("Debía lanzar " + HeadSoccerException.SIN_PARTIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.SIN_PARTIDO, e.getMessage());
        }
    }

    @Test
    public void actualizarSinPartidoNoDeberiaFallar() {
        juego.actualizar(TICK);
        assertFalse(juego.hayPartido());
    }

    @Test
    public void noDeberiaAceptarUnJugadorInvalido() throws HeadSoccerException {
        crearPartidoBasico();
        try {
            juego.getVida(0);
            fail("Debía lanzar " + HeadSoccerException.JUGADOR_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.JUGADOR_INVALIDO, e.getMessage());
        }
        try {
            juego.getGoles(3);
            fail("Debía lanzar " + HeadSoccerException.JUGADOR_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.JUGADOR_INVALIDO, e.getMessage());
        }
        try {
            juego.saltar(-1);
            fail("Debía lanzar " + HeadSoccerException.JUGADOR_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.JUGADOR_INVALIDO, e.getMessage());
        }
        try {
            juego.getPuntos(0);
            fail("Debía lanzar " + HeadSoccerException.JUGADOR_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.JUGADOR_INVALIDO, e.getMessage());
        }
        try {
            juego.getNiveles(3);
            fail("Debía lanzar " + HeadSoccerException.JUGADOR_INVALIDO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.JUGADOR_INVALIDO, e.getMessage());
        }
    }

    // Estado inicial del partido
   

    @Test
    public void deberiaEmpezarConElMarcadorEnCero() throws HeadSoccerException {
        crearPartidoBasico();
        assertEquals(0, juego.getGoles(1));
        assertEquals(0, juego.getGoles(2));
        assertEquals(0, juego.getGanador());
    }

    @Test
    public void deberiaEmpezarConVidaCompletaYSinEfectos() throws HeadSoccerException {
        crearPartidoBasico();
        for (int n = 1; n <= 2; n++) {
            assertEquals(juego.getVidaMax(n), juego.getVida(n));
            assertTrue(juego.getVidaMax(n) > 0);
            assertEquals(0, juego.getBarraPoder(n), 0.001);
            assertFalse(juego.tieneAura(n));
            assertFalse(juego.estaAturdido(n));
            assertNull(juego.getEfecto(n));
        }
    }

    @Test
    public void deberiaAsignarLosPersonajesElegidos() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1);
        assertEquals(juego.getPersonajes()[0], juego.getPersonaje(1));
        assertEquals(juego.getPersonajes()[1], juego.getPersonaje(2));
        assertEquals("Aura Azul", juego.getNombrePoder(1));
        assertNotEquals(juego.getNombrePoder(1), juego.getNombrePoder(2));
    }

    @Test
    public void deberiaDevolverLasMedidasDeLaCancha() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.GRANDE, 0, 1, "Tiempo", 1);
        int[] m = juego.getMedidasCancha();
        assertEquals(1280, m[0]);
        assertEquals(720, m[1]);
        assertEquals(1280 / 12, m[3]);
        assertEquals(720 / 3, m[4]);
        assertTrue(m[2] > 0 && m[2] <= m[1]);
    }

    @Test
    public void deberiaUbicarLosJugadoresCadaUnoEnSuLado() throws HeadSoccerException {
        crearPartidoBasico();
        double[] r1 = juego.getRectanguloJugador(1);
        double[] r2 = juego.getRectanguloJugador(2);
        assertEquals(4, r1.length);
        assertTrue(r1[0] < r2[0]);
        assertTrue(r1[2] > 0 && r1[3] > 0);
        assertTrue(r1[0] + r1[2] / 2 < 400);
        assertTrue(r2[0] + r2[2] / 2 > 400);
    }

    @Test
    public void deberiaTenerUnBalonAlComenzar() throws HeadSoccerException {
        crearPartidoBasico();
        assertEquals(1, juego.getBalones().size());
        double[] b = juego.getBalones().get(0);
        assertEquals(3, b.length);
        assertTrue(b[2] > 0);
    }

    // Movimiento
    

    @Test
    public void deberiaMoverAlJugadorADerecha() throws HeadSoccerException {
        crearPartidoBasico();
        double antes = juego.getRectanguloJugador(1)[0];
        juego.moverDerecha(1);
        for (int i = 0; i < 10; i++) {
            juego.actualizar(TICK);
        }
        assertTrue(juego.getRectanguloJugador(1)[0] > antes);
    }

    @Test
    public void deberiaMoverAlJugadorAIzquierda() throws HeadSoccerException {
        crearPartidoBasico();
        double antes = juego.getRectanguloJugador(2)[0];
        juego.moverIzquierda(2);
        for (int i = 0; i < 10; i++) {
            juego.actualizar(TICK);
        }
        assertTrue(juego.getRectanguloJugador(2)[0] < antes);
    }

    @Test
    public void deberiaDetenerAlJugador() throws HeadSoccerException {
        crearPartidoBasico();
        juego.moverDerecha(1);
        juego.actualizar(TICK);
        juego.detener(1);
        double x = juego.getRectanguloJugador(1)[0];
        for (int i = 0; i < 10; i++) {
            juego.actualizar(TICK);
        }
        assertEquals(x, juego.getRectanguloJugador(1)[0], 0.001);
    }

    @Test
    public void deberiaSaltar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.actualizar(TICK);   // el primer paso apoya al jugador en el suelo
        double y = juego.getRectanguloJugador(1)[1];
        juego.saltar(1);
        for (int i = 0; i < 5; i++) {
            juego.actualizar(TICK);
        }
        assertTrue(juego.getRectanguloJugador(1)[1] < y);
    }

    @Test
    public void noDeberiaMoverNiSaltarEnPausa() throws HeadSoccerException {
        crearPartidoBasico();
        juego.pausar();
        double[] antes = juego.getRectanguloJugador(1);
        juego.moverDerecha(1);
        juego.saltar(1);
        juego.actualizar(TICK);
        juego.actualizar(TICK);
        assertArrayEquals(antes, juego.getRectanguloJugador(1), 0.001);
    }

   
    // Pausa, tiempo y final
    
    @Test
    public void deberiaPausarYReanudar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.pausar();
        assertTrue(juego.estaPausado());
        juego.reanudar();
        assertFalse(juego.estaPausado());
    }

    @Test
    public void noDeberiaAvanzarElTiempoEnPausa() throws HeadSoccerException {
        crearPartidoBasico();
        juego.pausar();
        juego.actualizar(1.0);
        assertEquals("1:00", juego.getEstadoPartido());
    }

    @Test
    public void deberiaAvanzarElTiempo() throws HeadSoccerException {
        crearPartidoBasico();
        juego.actualizar(1.0);
        assertEquals("0:59", juego.getEstadoPartido());
    }

    @Test
    public void deberiaTerminarSinGanadorNiPuntosAlAbandonar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.terminar();
        assertTrue(juego.estaTerminado());
        assertFalse(juego.hayPartidoEnCurso());
        assertTrue(juego.hayPartido());
        assertEquals(0, juego.getGanador());
        assertEquals(0, juego.getPuntosGanados(1));
        assertEquals(0, juego.getPuntosGanados(2));
        assertEquals(0, juego.getPuntos(1));
        assertEquals(0, juego.getPuntos(2));
    }

    @Test
    public void noDeberiaAvanzarElTiempoDespuesDeTerminar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.terminar();
        juego.actualizar(5.0);
        assertEquals("1:00", juego.getEstadoPartido());
    }

    @Test
    public void noDeberiaMoverDespuesDeTerminar() throws HeadSoccerException {
        crearPartidoBasico();
        juego.terminar();
        double[] antes = juego.getRectanguloJugador(1);
        juego.moverDerecha(1);
        juego.actualizar(TICK);
        assertArrayEquals(antes, juego.getRectanguloJugador(1), 0.001);
    }

    @Test
    public void deberiaEntrarEnMuerteSubitaSiHayEmpateAlAcabarElTiempo() throws HeadSoccerException {
        crearPartidoBasico();
        for (int i = 0; i < 61; i++) {
            juego.actualizar(1.0);
        }
        assertEquals(0, juego.getGoles(1));
        assertEquals(0, juego.getGoles(2));
        assertEquals("MUERTE SUBITA", juego.getEstadoPartido());
        assertFalse(juego.estaTerminado());
    }

    // Máquinas
   

    @Test
    public void deberiaCrearJugadoresHumanosPorDefecto() throws HeadSoccerException {
        crearPartidoBasico();
        assertFalse(juego.esMaquina(1));
        assertFalse(juego.esMaquina(2));
    }

    @Test
    public void noDeberiaCrearMaquinaSinDificultad() {
        try {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1, (String) null);
            fail("Debía lanzar " + HeadSoccerException.DIFICULTAD_INVALIDA);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.DIFICULTAD_INVALIDA, e.getMessage());
        }
        assertFalse(juego.hayPartido());
    }

    @Test
    public void deberiaCrearUnaMaquinaPorCadaDificultad() throws HeadSoccerException {
        for (String dificultad : MAQUINAS) {
            juego = new HeadSoccer();
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1, dificultad);
            assertFalse(juego.esMaquina(1));
            assertTrue(juego.esMaquina(2));
        }
    }

    @Test
    public void deberiaJugarContraCadaMaquinaSinErrores() throws HeadSoccerException {
        for (String dificultad : MAQUINAS) {
            juego = new HeadSoccer();
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1, dificultad);
            for (int i = 0; i < 2000; i++) {
                juego.actualizar(TICK);
            }
            assertNotEquals("1:00", juego.getEstadoPartido());
        }
    }

    @Test
    public void laMaquinaOfensivaDeberiaMoverseSola() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 5, "Ofensiva");
        double antes = juego.getRectanguloJugador(2)[0];
        for (int i = 0; i < 60; i++) {
            juego.actualizar(TICK);
        }
        assertNotEquals(antes, juego.getRectanguloJugador(2)[0], 0.001);
    }

    @Test
    public void laMaquinaNoDeberiaActuarEnPausa() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 5, "Ofensiva");
        juego.pausar();
        double[] antes = juego.getRectanguloJugador(2);
        for (int i = 0; i < 60; i++) {
            juego.actualizar(TICK);
        }
        assertArrayEquals(antes, juego.getRectanguloJugador(2), 0.001);
    }

    @Test
    public void deberiaTerminarUnPartidoPorGolesYRepartirPuntos() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 1, "Ofensiva");
        simularHastaFinal(600);
        assertTrue("El partido debería terminar", juego.estaTerminado());
        int ganador = juego.getGanador();
        int perdedor = ganador == 1 ? 2 : 1;
        assertTrue(ganador == 1 || ganador == 2);
        assertEquals(1, juego.getGoles(ganador));
        assertEquals(Partido.PUNTOS_GANADOR, juego.getPuntosGanados(ganador));
        assertEquals(Partido.PUNTOS_PERDEDOR, juego.getPuntosGanados(perdedor));
        // el humano 1 acumula sus puntos; el humano 2 no jugó (jugó la máquina)
        assertEquals(juego.getPuntosGanados(1), juego.getPuntos(1));
        assertEquals(0, juego.getPuntos(2));
    }

    // Las estadísticas son de cada jugador y duran entre partidos

    @Test
    public void losPuntosDeberianMantenerseEntrePartidos() throws HeadSoccerException {
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 1, "Ofensiva");
        simularHastaFinal(600);
        int puntos1 = juego.getPuntos(1);
        assertTrue(puntos1 == Partido.PUNTOS_GANADOR || puntos1 == Partido.PUNTOS_PERDEDOR);
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1);
        assertEquals("los puntos siguen en el jugador 1", puntos1, juego.getPuntos(1));
    }

    @Test
    public void unaMejoraDeberiaNotarseEnElSiguientePartido() throws HeadSoccerException {
        for (int i = 0; i < 20; i++) {
            juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Goles", 1, "Ofensiva");
            simularHastaFinal(600);
        }
        assertTrue(juego.getPuntos(1) >= 500);
        juego.mejorarSurvival(1);
        assertEquals(2, juego.getNiveles(1)[3]);
        juego.crearPartido(HeadSoccer.PEQUENA, 0, 1, "Tiempo", 1);
        assertEquals(110, juego.getVidaMax(1));
        assertEquals(110, juego.getVida(1));
        assertEquals("el jugador 2 sigue con lo suyo", 100, juego.getVidaMax(2));
    }

    @Test
    public void noDeberiaMejorarSinPuntosNiDuranteElPartido() throws HeadSoccerException {
        try {
            juego.mejorarKick(1);
            fail("Debía lanzar " + HeadSoccerException.PUNTOS_INSUFICIENTES);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.PUNTOS_INSUFICIENTES, e.getMessage());
        }
        crearPartidoBasico();
        try {
            juego.mejorarKick(1);
            fail("Debía lanzar " + HeadSoccerException.PARTIDO_EN_CURSO);
        } catch (HeadSoccerException e) {
            assertEquals(HeadSoccerException.PARTIDO_EN_CURSO, e.getMessage());
        }
    }

    // Poderes que crean balones falsos

    @Test
    public void ilusionDeberiaCrearSieteFalsosQueDuranLoQueLaConfusion() {
        Ilusion ilusion = new Ilusion();
        assertEquals(7, ilusion.crearFalsos(new Balon(100, 100, 20)).size());
        assertEquals(Confusion.DURACION, ilusion.getDuracionFalsos(), 0.001);
    }

    @Test
    public void unPoderNormalNoDeberiaCrearFalsos() {
        Rayo rayo = new Rayo();
        assertTrue(rayo.crearFalsos(new Balon(100, 100, 20)).isEmpty());
        assertEquals(0, rayo.getDuracionFalsos(), 0.001);
    }

    // Cada tipo de partido decide cuándo está por terminar

    @Test
    public void unPartidoPorGolesDeberiaEstarPorTerminarSiAlguienEstaAUnGol() throws HeadSoccerException {
        Cancha cancha = new Cancha(800, 450);
        assertTrue(new PartidoPorGoles(cancha, new Humano(0, 0, true), new Humano(0, 0, false), 1).estaPorTerminar());
        assertFalse(new PartidoPorGoles(cancha, new Humano(0, 0, true), new Humano(0, 0, false), 5).estaPorTerminar());
    }

    @Test
    public void unPartidoPorTiempoDeberiaEstarPorTerminarEnLosUltimosSegundos() throws HeadSoccerException {
        PartidoPorTiempo partido = new PartidoPorTiempo(new Cancha(800, 450),
                new Humano(0, 0, true), new Humano(0, 0, false), 1);
        assertFalse(partido.estaPorTerminar());
        partido.actualizar(31);
        assertTrue(partido.estaPorTerminar());
    }
}
