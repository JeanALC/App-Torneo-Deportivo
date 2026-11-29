package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;
import android.util.Patterns;

import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;

import java.util.List;

public class JugadorController {
    private BaseDeDatos db;
    public JugadorController(Context context) {
        db = BaseDeDatos.getInstance(context);
    }

    public String validarJugador(String nombre, String correo) {

        if (nombre.isEmpty()) {
            return "Ingresa el nombre del jugador";
        }

        if (!correo.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            return "Ingresa un correo válido";
        }

        return null;
    }

    public void insertar(Jugador jugador) {
        db.jugadorDao().insertar(jugador);
    }

    public List<Jugador> listar() {
        return db.jugadorDao().listar();
    }

    public Jugador buscarPorId(int id) {
        return db.jugadorDao().buscarPorId(id);
    }

    public boolean actualizar(Jugador jugador) {
        return db.jugadorDao().actualizar(jugador) > 0;
    }

    public boolean eliminar(Jugador jugador) {
        return db.runInTransaction(() -> {
            if (db.inscripcionDao().tieneJugador(jugador.getId())
                    || db.partidoDao().tieneJugador(jugador.getId())
                    || db.equipoDao().contieneJugador(jugador.getId())) {
                return false;
            }
            db.jugadorDao().eliminar(jugador);
            return true;
        });
    }
}