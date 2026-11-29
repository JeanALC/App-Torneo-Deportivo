package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Partido;

import androidx.appcompat.widget.torneodeportivo.model.Torneo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class PartidoController {
    private BaseDeDatos db;
    public PartidoController(Context context) {
        db = BaseDeDatos.getInstance(context);
    }

    public String programar(int torneoId, int jugador1Id, int jugador2Id,
                            LocalDate fecha, LocalTime hora) {

        if (jugador1Id == jugador2Id) {
            return "Selecciona dos jugadores diferentes";
        }

        if (fecha == null) {
            return "Selecciona la fecha del partido";
        }

        if (hora == null) {
            return "Selecciona la hora del partido";
        }

        return db.runInTransaction(() -> {
            Torneo torneo = db.torneoDao().buscarPorId(torneoId);
            if (torneo == null || !torneo.admiteCrucesIndividuales()) {
                return "Este torneo no admite la programación de partidos individuales";
            }
            if (fecha.isBefore(LocalDate.parse(torneo.getFechaInicio()))) {
                return "El partido no puede ser anterior al inicio del torneo";
            }
            if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
                return "Selecciona una fecha y hora futuras";
            }
            if (!estaInscrito(torneoId, jugador1Id) || !estaInscrito(torneoId, jugador2Id)) {
                return "Ambos jugadores deben estar inscritos en el torneo";
            }
            db.partidoDao().insertar(new Partido(
                    torneoId, jugador1Id, jugador2Id, fecha.toString(), hora.toString(), "Programado"));
            return null;
        });
    }

    private boolean estaInscrito(int torneoId, int jugadorId) {
        return db.jugadorDao().buscarPorId(jugadorId) != null
                && db.inscripcionDao().verificarInscripcion(torneoId, jugadorId) > 0;
    }

    public List<Partido> listar() {
        return db.partidoDao().listar();
    }

    public List<Partido> listarPorTorneo(int torneoId) {
        return db.partidoDao().listarPorTorneo(torneoId);
    }

    public Partido buscarPorId(int id) {
        return db.partidoDao().buscarPorId(id);
    }

    public void actualizar(Partido partido) {
        db.partidoDao().actualizar(partido);
    }

    public void eliminar(Partido partido) {
        db.partidoDao().eliminar(partido);
    }
}