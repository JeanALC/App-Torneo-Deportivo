package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Inscripcion;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;

import java.util.List;

public class TorneoController {

    private BaseDeDatos db;

    public TorneoController(Context context) {
        db = BaseDeDatos.getInstance(context);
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

    public String validarInscripcion(int torneoId, int jugadorId) {
        Torneo torneo = db.torneoDao().buscarPorId(torneoId);

        if (torneo == null) {
            return "El torneo no existe";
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

    public void inscribirJugador(int torneoId, int jugadorId) {
        Inscripcion inscripcion = new Inscripcion(torneoId, jugadorId);
        db.inscripcionDao().insertar(inscripcion);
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

    public void actualizar(Torneo torneo) {
        db.torneoDao().actualizar(torneo);
    }

    public void eliminar(Torneo torneo) {
        db.torneoDao().eliminar(torneo);
    }

    public List<Jugador> listarJugadores() {
        return db.jugadorDao().listar();
    }


}