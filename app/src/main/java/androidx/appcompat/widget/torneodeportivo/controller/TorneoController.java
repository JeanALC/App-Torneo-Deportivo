package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Inscripcion;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;

import androidx.appcompat.widget.torneodeportivo.model.Competidor;
import androidx.appcompat.widget.torneodeportivo.model.InscripcionEquipo;
import java.util.List;

public class TorneoController {

    private final BaseDeDatos db;

    public TorneoController(Context context) {
        this(BaseDeDatos.getInstance(context));
    }

    TorneoController(BaseDeDatos db) {
        this.db = db;
    }

    public String validarTorneo(String nombre, String maxParticipantes) {

        if (nombre.isEmpty()) {
            return "Ingresa el nombre del torneo";
        }

        if (maxParticipantes.isEmpty()) {
            return "Ingresa la cantidad máxima";
        }

        try {
            int cantidad = Integer.parseInt(maxParticipantes);

            if (cantidad < 2) {
                return "La cantidad mínima debe ser 2";
            }

        } catch (NumberFormatException e) {
            return "Ingresa una cantidad válida";
        }

        return null;
    }

    private String validarInscripcion(int torneoId, int jugadorId) {
        Torneo torneo = db.torneoDao().buscarPorId(torneoId);

        if (torneo == null) {
            return "El torneo no existe";
        }

        if (!torneo.admiteCompetencia() || torneo.esPorEquipos()) {
            return "Este torneo tiene una modalidad o un formato aún no disponible";
        }

        if (db.jugadorDao().buscarPorId(jugadorId) == null) {
            return "El jugador ya no existe";
        }

        int inscritos = db.inscripcionDao().contarInscritos(torneoId);

        if (inscritos >= torneo.getMaxParticipantes()) {
            return "El torneo ya alcanzó su capacidad máxima";
        }

        int existe = db.inscripcionDao().verificarInscripcion(torneoId, jugadorId);

        if (existe > 0) {
            return "El jugador ya está inscrito en este torneo";
        }

        return null;
    }

    public String inscribirJugador(int torneoId, int jugadorId) {
        return db.runInTransaction(() -> {
            String error = validarInscripcion(torneoId, jugadorId);
            if (error != null) {
                return error;
            }
            db.inscripcionDao().insertar(new Inscripcion(torneoId, jugadorId));
            return null;
        });
    }

    public List<Competidor> disponibles(Torneo torneo) {
        return torneo.esPorEquipos() ? db.equipoDao().listar() : db.jugadorDao().competidores();
    }

    public static List<Competidor> inscritos(BaseDeDatos db, Torneo torneo) {
        return torneo.esPorEquipos() ? db.equipoDao().inscritos(torneo.getId())
                : db.inscripcionDao().competidores(torneo.getId());
    }

    public List<Competidor> inscritos(Torneo torneo) {
        return inscritos(db, torneo);
    }

    public String inscribirCompetidor(Torneo torneo, int id) {
        if (!torneo.esPorEquipos()) {
            return inscribirJugador(torneo.getId(), id);
        }

        return db.runInTransaction(() -> {
            Torneo actual = db.torneoDao().buscarPorId(torneo.getId());
            if (actual == null || !actual.esPorEquipos() || !actual.admiteCompetencia()) {
                return "El torneo no admite inscripciones de equipos";
            }
            if (db.equipoDao().nombre(id) == null) {
                return "El equipo ya no existe";
            }
            if (db.equipoDao().estaInscrito(actual.getId(), id)) {
                return "El equipo ya está inscrito";
            }
            if (db.equipoDao().contarInscritos(actual.getId()) >= actual.getMaxParticipantes()) {
                return "El torneo ya alcanzó su capacidad máxima";
            }
            if (db.equipoDao().comparteIntegrantes(actual.getId(), id)) {
                return "Un integrante ya participa con otro equipo en este torneo";
            }
            db.equipoDao().inscribir(new InscripcionEquipo(actual.getId(), id));
            return (String) null;
        });
    }

    public List<Jugador> listarInscritos(int torneoId) {
        return db.inscripcionDao().listarJugadoresInscritos(torneoId);
    }

    public int contarInscritos(int torneoId) {
        return db.inscripcionDao().contarInscritos(torneoId);
    }

    public void insertar(Torneo torneo) {
        db.torneoDao().insertar(torneo);
    }

    public List<Torneo> listar() {
        return db.torneoDao().listar();
    }

    public Torneo buscarPorId(int id) {
        return db.torneoDao().buscarPorId(id);
    }

    public String actualizar(int id, String nombre, String deporte, String fechaInicio, int cupo) {
        return db.runInTransaction(() -> {
            Torneo actual = db.torneoDao().buscarPorId(id);
            if (actual == null) {
                return "El torneo ya no existe";
            }
            String error = validarTorneo(nombre, Integer.toString(cupo));
            if (error != null) {
                return error;
            }
            int inscritos = Math.max(db.inscripcionDao().contarInscritos(id),
                    db.equipoDao().contarInscritos(id));
            if (cupo < inscritos) {
                return "El cupo no puede ser menor que el número de inscritos";
            }
            String primerPartido = db.partidoDao().primeraFecha(id);
            if (primerPartido != null && fechaInicio.compareTo(primerPartido) > 0) {
                return "El torneo no puede comenzar después de su primer partido";
            }

            if (primerPartido != null && !java.util.Objects.equals(deporte, actual.getDeporte())) {
                return "El deporte no se puede cambiar cuando hay partidos registrados";
            }
            Torneo torneo = new Torneo(nombre, deporte, actual.getModalidad(), actual.getFormato(), fechaInicio, cupo);
            torneo.setId(id);
            db.torneoDao().actualizar(torneo);
            return null;
        });
    }

    public String eliminar(int id) {
        return db.runInTransaction(() -> {
            Torneo torneo = db.torneoDao().buscarPorId(id);
            if (torneo == null) {
                return "El torneo ya no existe";
            }
            if (db.inscripcionDao().contarInscritos(id) > 0 || db.equipoDao().contarInscritos(id) > 0
                    || db.partidoDao().tienePartidos(id)) {
                return "El torneo tiene inscripciones o partidos asociados";
            }
            db.torneoDao().eliminar(torneo);
            return null;
        });
    }

    public List<Jugador> listarJugadores() {
        return db.jugadorDao().listar();
    }


}