package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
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
}