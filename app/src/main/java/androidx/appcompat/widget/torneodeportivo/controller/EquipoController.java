package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;
import androidx.appcompat.widget.torneodeportivo.model.*;
import java.util.List;
import java.util.Set;

public class EquipoController {
    private final BaseDeDatos db;

    public EquipoController(Context context) {
        this(BaseDeDatos.getInstance(context));
    }

    EquipoController(BaseDeDatos db) {
        this.db = db;
    }

    public String crear(String nombre, Set<Integer> jugadores) {
        if (nombre.trim().isEmpty()) {
            return "Ingresa el nombre del equipo";
        }
        if (jugadores.isEmpty()) {
            return "Selecciona al menos un integrante";
        }
        return db.runInTransaction(() -> {
            for (int id : jugadores) {
                if (db.jugadorDao().buscarPorId(id) == null) {
                    return "Uno de los jugadores ya no existe";
                }
            }
            int equipoId = (int) db.equipoDao().insertar(new Equipo(nombre.trim()));
            for (int jugadorId : jugadores) {
                db.equipoDao().insertar(new Integrante(equipoId, jugadorId));
            }
            return (String) null;
        });
    }

    public List<Competidor> listar() {
        return db.equipoDao().listar();
    }

    public List<Jugador> integrantes(int equipoId) {
        return db.equipoDao().integrantes(equipoId);
    }
}
