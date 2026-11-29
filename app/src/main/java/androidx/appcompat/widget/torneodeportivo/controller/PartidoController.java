package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;
import androidx.appcompat.widget.torneodeportivo.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PartidoController {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private final java.util.function.IntConsumer sincronizarAviso;
    private final BaseDeDatos db;

    public PartidoController(Context context) {
        this(BaseDeDatos.getInstance(context), id -> RecordatorioPartido.sincronizar(context.getApplicationContext(), id));
    }

    PartidoController(BaseDeDatos db, java.util.function.IntConsumer sincronizarAviso) {
        this.db = db;
        this.sincronizarAviso = sincronizarAviso;
    }

    public String programar(int torneoId, int primero, int segundo, LocalDate fecha, LocalTime hora) {
        if (primero == segundo) {
            return "Selecciona dos participantes diferentes";
        }
        int[] nuevoId = new int[1];
        String error = db.runInTransaction(() -> {
            Torneo torneo = db.torneoDao().buscarPorId(torneoId);
            if (torneo == null || !torneo.admiteCompetencia()) {
                return "El torneo no admite la programación de partidos";
            }
            String problema = validarFecha(torneo, fecha, hora);
            if (problema != null) {
                return problema;
            }
            boolean equipos = torneo.esPorEquipos();
            if (!estaInscrito(torneo, primero) || !estaInscrito(torneo, segundo)) {
                return "Ambos participantes deben estar inscritos en el torneo";
            }
            Partido partido = new Partido(torneoId, equipos ? 0 : primero, equipos ? 0 : segundo,
                    fecha.toString(), hora.format(HORA), "Programado");
            if (equipos) {
                partido.equipo1Id = primero;
                partido.equipo2Id = segundo;
            }
            nuevoId[0] = (int) db.partidoDao().insertar(partido);
            return (String) null;
        });
        if (error == null) {
            sincronizarAviso.accept(nuevoId[0]);
        }
        return error;
    }

    public String reprogramar(int id, LocalDate fecha, LocalTime hora) {
        String error = db.runInTransaction(() -> {
            Partido partido = db.partidoDao().buscarPorId(id);
            if (partido == null || !"Programado".equals(partido.getEstado())) {
                return "Solo puedes reprogramar un partido pendiente";
            }
            Torneo torneo = db.torneoDao().buscarPorId(partido.getTorneoId());
            if (torneo == null) {
                return "El torneo ya no existe";
            }
            String problema = validarFecha(torneo, fecha, hora);
            if (problema != null) {
                return problema;
            }
            partido.reprogramar(fecha.toString(), hora.format(HORA));
            db.partidoDao().actualizar(partido);
            return (String) null;
        });
        if (error == null) {
            sincronizarAviso.accept(id);
        }
        return error;
    }

    public String guardarResultado(int id, int primero, int segundo) {
        String error = db.runInTransaction(() -> {
            Partido partido = db.partidoDao().buscarPorId(id);
            if (partido == null) {
                return "El partido ya no existe";
            }
            Torneo torneo = db.torneoDao().buscarPorId(partido.getTorneoId());
            if (torneo == null) {
                return "El torneo ya no existe";
            }
            if (!partido.finalizado() && !"Programado".equals(partido.getEstado())) {
                return "Este partido no admite resultados";
            }
            String problema = ReglasCompetencia.para(torneo.getDeporte()).validar(primero, segundo);
            if (problema != null) {
                return problema;
            }
            if ("Eliminación directa".equals(torneo.getFormato()) && primero == segundo) {
                return "Este formato requiere un ganador";
            }
            partido.marcador1 = primero;
            partido.marcador2 = segundo;
            partido.setEstado("Finalizado");
            db.partidoDao().actualizar(partido);
            return (String) null;
        });
        if (error == null) {
            sincronizarAviso.accept(id);
        }
        return error;
    }

    private String validarFecha(Torneo torneo, LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            return "Selecciona la fecha y hora del partido";
        }
        if (fecha.isBefore(LocalDate.parse(torneo.getFechaInicio()))) {
            return "El partido no puede ser anterior al inicio del torneo";
        }
        if (!LocalDateTime.of(fecha, hora).isAfter(LocalDateTime.now())) {
            return "Selecciona una fecha y hora futuras";
        }
        return null;
    }

    private boolean estaInscrito(Torneo torneo, int id) {
        if (torneo.esPorEquipos()) {
            return db.equipoDao().estaInscrito(torneo.getId(), id);
        }
        return db.jugadorDao().buscarPorId(id) != null
                && db.inscripcionDao().verificarInscripcion(torneo.getId(), id) > 0;
    }

    public List<Partido> listarPorTorneo(int torneoId) {
        return db.partidoDao().listarPorTorneo(torneoId);
    }

    public Partido buscarPorId(int id) {
        return db.partidoDao().buscarPorId(id);
    }

    public String nombre(Partido partido, boolean primero) {
        int id = primero ? partido.lado1() : partido.lado2();
        if (partido.esPorEquipos()) {
            String equipo = db.equipoDao().nombre(id);
            return equipo == null ? "Equipo no disponible" : equipo;
        }
        Jugador jugador = db.jugadorDao().buscarPorId(id);
        return jugador == null ? "Jugador no disponible" : jugador.getNombre();
    }

    public String encuentro(Partido partido) {
        return nombre(partido, true) + " vs. " + nombre(partido, false);
    }
}
