package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Partido;

import java.util.List;

public class PartidoController {
    private BaseDeDatos db;
    public PartidoController(Context context) {
        db = BaseDeDatos.getInstance(context);
    }

    public String validarPartido(int torneoId, int jugador1Id,
                                 int jugador2Id, String fecha, String hora) {

        if (jugador1Id == jugador2Id) {
            return "Selecciona dos jugadores diferentes";
        }

        if (fecha.isEmpty()) {
            return "Selecciona la fecha del partido";
        }

        if (hora.isEmpty()) {
            return "Selecciona la hora del partido";
        }

        return null;
    }

    public void insertar(Partido partido) {
        db.partidoDao().insertar(partido);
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