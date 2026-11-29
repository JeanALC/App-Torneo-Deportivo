package androidx.appcompat.widget.torneodeportivo.controller;

import androidx.room.Room;
import android.Manifest;
import android.app.Notification;
import android.app.NotificationManager;
import android.os.Build;
import android.os.SystemClock;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.appcompat.widget.torneodeportivo.model.ReglasCompetencia;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CompetenciaTest {
    private BaseDeDatos db;
    private LocalDate inicio;
    private TorneoController torneos;
    private EquipoController equipos;
    private PartidoController partidos;
    private EstadisticasController estadisticas;
    private List<Integer> avisos;

    @Before
    public void preparar() {
        var contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = Room.inMemoryDatabaseBuilder(contexto, BaseDeDatos.class).build();
        inicio = LocalDate.now().plusDays(1);
        avisos = new ArrayList<>();
        equipos = new EquipoController(db);
        torneos = new TorneoController(db);
        partidos = new PartidoController(db, avisos::add);
        estadisticas = new EstadisticasController(db, partidos);
    }

    @After
    public void cerrar() {
        db.close();
    }

    @Test
    public void ligaPorEquiposConResultadoCorregido() {
        int ana = jugador("Ana");
        int ben = jugador("Ben");
        int celia = jugador("Celia");
        assertNull(equipos.crear("Azul", Set.of(ana)));
        assertNull(equipos.crear("Rojo", Set.of(ben, celia)));
        assertNull(equipos.crear("Verde", Set.of(celia)));
        var listado = equipos.listar();
        int azul = listado.get(0).id;
        int rojo = listado.get(1).id;
        int verde = listado.get(2).id;
        Torneo torneo = torneo("Equipos", "Vóley");
        int id = torneo.getId();
        assertNull(torneos.inscribirCompetidor(torneo, azul));
        assertNull(torneos.inscribirCompetidor(torneo, rojo));
        assertNotNull(torneos.inscribirCompetidor(torneo, rojo));
        assertNotNull(torneos.inscribirCompetidor(torneo, verde));
        assertNotNull(torneos.eliminar(id));
        assertNull(partidos.programar(id, azul, rojo, inicio, LocalTime.NOON));
        assertEquals(1, partidos.listarPorTorneo(id).size());
        int partido = partidos.listarPorTorneo(id).get(0).getId();
        assertNull(partidos.reprogramar(partido, inicio.plusDays(1), LocalTime.NOON));
        assertNotNull(torneos.actualizar(id, "Liga", "Vóley", inicio.plusDays(2).toString(), 5));
        assertNotNull(partidos.guardarResultado(partido, 2, 1));
        assertNull(partidos.guardarResultado(partido, 3, 2));
        var tabla = estadisticas.posiciones(torneo);
        assertEquals(azul, tabla.get(0).competidor.id);
        assertEquals(2, tabla.get(0).puntos);
        assertEquals(1, tabla.get(1).puntos);
        assertNull(partidos.guardarResultado(partido, 0, 3));
        tabla = estadisticas.posiciones(torneo);
        assertEquals(rojo, tabla.get(0).competidor.id);
        assertEquals(3, tabla.get(0).puntos);
        assertEquals(1, tabla.get(0).jugados());
        assertEquals(1, estadisticas.historial(ana).size());
        assertEquals(0, estadisticas.historial(ana).get(0).favor);
        assertEquals(3, estadisticas.historial(celia).get(0).favor);
        assertNotNull(partidos.reprogramar(partido, inicio.plusDays(2), LocalTime.NOON));
        assertEquals(List.of(partido, partido, partido, partido), avisos);
    }

    @Test
    public void ligaIndividualAplicaEmpateYProtegeElCupo() {
        Torneo torneo = torneo("Individual", "Fútbol");
        int id = torneo.getId();
        int ana = jugador("Ana");
        int ben = jugador("Ben");
        int celia = jugador("Celia");
        assertNull(torneos.inscribirCompetidor(torneo, ana));
        assertNull(torneos.inscribirCompetidor(torneo, ben));
        assertNotNull(partidos.programar(id, ana, celia, inicio, LocalTime.NOON));
        assertNull(torneos.inscribirCompetidor(torneo, celia));
        assertNotNull(torneos.actualizar(id, "Liga", "Fútbol", inicio.toString(), 2));
        assertNull(partidos.programar(id, ana, ben, inicio, LocalTime.NOON));
        int partido = partidos.listarPorTorneo(id).get(0).getId();
        assertNull(partidos.guardarResultado(partido, 2, 2));
        assertEquals(1, estadisticas.historial(ana).size());
        assertEquals(0, estadisticas.historial(celia).size());
        var tabla = estadisticas.posiciones(torneo);
        assertEquals(1, tabla.get(0).puntos);
        assertEquals(1, tabla.get(1).puntos);
        assertEquals(0, tabla.get(2).jugados());
        assertNotNull(ReglasCompetencia.BASQUET.validar(20, 20));
        assertEquals(2, ReglasCompetencia.BASQUET.puntos(40, 20));
        assertEquals(1, ReglasCompetencia.BASQUET.puntos(20, 40));
    }

    @Test
    public void avisoCambiaConElHorarioYDesapareceAlFinalizar() {
        var instrumentacion = InstrumentationRegistry.getInstrumentation();
        var contexto = instrumentacion.getTargetContext();
        if (Build.VERSION.SDK_INT >= 33) {
            instrumentacion.getUiAutomation().grantRuntimePermission(
                    contexto.getPackageName(), Manifest.permission.POST_NOTIFICATIONS);
        }
        var manager = contexto.getSystemService(NotificationManager.class);
        var datos = BaseDeDatos.getInstance(contexto);
        var torneosReales = new TorneoController(contexto);
        var partidosReales = new PartidoController(contexto);
        LocalDateTime primerHorario = LocalDateTime.now().plusMinutes(25).withSecond(0).withNano(0);
        LocalDateTime nuevoHorario = primerHorario.plusMinutes(15);
        int partido = 0;
        datos.beginTransaction();
        try {
            datos.jugadorDao().insertar(new Jugador("Prueba aviso uno", "", "", false, true));
            datos.jugadorDao().insertar(new Jugador("Prueba aviso dos", "", "", false, true));
            int uno = datos.jugadorDao().competidores().stream()
                    .filter(j -> j.nombre.equals("Prueba aviso uno")).findFirst().orElseThrow().id;
            int dos = datos.jugadorDao().competidores().stream()
                    .filter(j -> j.nombre.equals("Prueba aviso dos")).findFirst().orElseThrow().id;
            torneosReales.insertar(new Torneo("Prueba recordatorio", "Fútbol", "Individual", "Todos contra todos",
                    primerHorario.toLocalDate().toString(), 2));
            Torneo torneo = torneosReales.listar().get(0);
            assertNull(torneosReales.inscribirCompetidor(torneo, uno));
            assertNull(torneosReales.inscribirCompetidor(torneo, dos));
            assertNull(partidosReales.programar(torneo.getId(), uno, dos,
                    primerHorario.toLocalDate(), primerHorario.toLocalTime()));
            partido = partidosReales.listarPorTorneo(torneo.getId()).get(0).getId();
            assertEquals(textoAviso(primerHorario), esperarAviso(manager, partido, textoAviso(primerHorario)));
            assertNull(partidosReales.reprogramar(partido, nuevoHorario.toLocalDate(), nuevoHorario.toLocalTime()));
            assertEquals(textoAviso(nuevoHorario), esperarAviso(manager, partido, textoAviso(nuevoHorario)));
            assertNull(partidosReales.guardarResultado(partido, 1, 0));
            assertNull(esperarAviso(manager, partido, null));
        } finally {
            datos.endTransaction();
            if (partido > 0) RecordatorioPartido.sincronizar(contexto, partido);
        }
    }

    private String textoAviso(LocalDateTime fecha) {
        return "Próximo partido · " + fecha.format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm"));
    }

    private String esperarAviso(NotificationManager manager, int id, String esperado) {
        String resultado = null;
        for (int i = 0; i < 20; i++) {
            resultado = null;
            for (var aviso : manager.getActiveNotifications()) {
                if (aviso.getId() == id) {
                    resultado = aviso.getNotification().extras.getString(Notification.EXTRA_TEXT);
                }
            }
            if (java.util.Objects.equals(resultado, esperado)) return resultado;
            SystemClock.sleep(75);
        }
        return resultado;
    }

    private int jugador(String nombre) {
        db.jugadorDao().insertar(new Jugador(nombre, "", "", false, true));
        return db.jugadorDao().competidores().stream().filter(j -> j.nombre.equals(nombre))
                .findFirst().orElseThrow().id;
    }

    private Torneo torneo(String modalidad, String deporte) {
        torneos.insertar(new Torneo("Liga", deporte, modalidad, "Todos contra todos", inicio.toString(), 5));
        return torneos.listar().get(0);
    }
}
