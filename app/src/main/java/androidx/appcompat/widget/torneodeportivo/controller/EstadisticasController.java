package androidx.appcompat.widget.torneodeportivo.controller;

import android.content.Context;
import androidx.appcompat.widget.torneodeportivo.model.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EstadisticasController {
    private final BaseDeDatos db;
    private final PartidoController partidos;

    public EstadisticasController(Context context) {
        this(BaseDeDatos.getInstance(context), new PartidoController(context));
    }

    EstadisticasController(BaseDeDatos db, PartidoController partidos) {
        this.db = db;
        this.partidos = partidos;
    }

    public List<FilaPosiciones> posiciones(Torneo torneo) {
        return db.runInTransaction(() -> {
            ReglasCompetencia reglas = ReglasCompetencia.para(torneo.getDeporte());
            Map<Integer, FilaPosiciones> filas = new LinkedHashMap<>();
            for (Competidor competidor : TorneoController.inscritos(db, torneo)) {
                filas.putIfAbsent(competidor.id, new FilaPosiciones(competidor));
            }
            for (Partido partido : db.partidoDao().listarPorTorneo(torneo.getId())) {
                if (!partido.finalizado() || partido.esPorEquipos() != torneo.esPorEquipos()) {
                    continue;
                }
                FilaPosiciones a = filas.get(partido.lado1());
                FilaPosiciones b = filas.get(partido.lado2());
                if (a != null && b != null && a != b) {
                    a.sumar(partido.marcador1, partido.marcador2, reglas);
                    b.sumar(partido.marcador2, partido.marcador1, reglas);
                }
            }
            List<FilaPosiciones> ordenadas = new ArrayList<>(filas.values());
            ordenadas.sort(reglas.orden().thenComparing(f -> f.competidor.nombre, String.CASE_INSENSITIVE_ORDER)
                    .thenComparingInt(f -> f.competidor.id));
            return ordenadas;
        });
    }

    public List<Competidor> jugadores() {
        return db.jugadorDao().competidores();
    }

    public List<EncuentroJugador> historial(int jugadorId) {
        return db.runInTransaction(() -> {
            List<EncuentroJugador> historial = new ArrayList<>();
            for (Partido partido : db.partidoDao().historial(jugadorId)) {
                Torneo torneo = db.torneoDao().buscarPorId(partido.getTorneoId());
                boolean primero = partido.esPorEquipos() ? db.equipoDao().esIntegrante(partido.lado1(), jugadorId)
                        : partido.lado1() == jugadorId;
                historial.add(new EncuentroJugador(
                        torneo == null ? "Torneo no disponible" : torneo.getNombre(), partido,
                        partidos.encuentro(partido), primero ? partido.marcador1 : partido.marcador2,
                        primero ? partido.marcador2 : partido.marcador1));
            }
            return historial;
        });
    }

    public static class EncuentroJugador {
        public final String torneo, encuentro;
        public final Partido partido;
        public final int favor, contra;

        EncuentroJugador(String torneo, Partido partido, String encuentro, int favor, int contra) {
            this.torneo = torneo;
            this.partido = partido;
            this.encuentro = encuentro;
            this.favor = favor;
            this.contra = contra;
        }
    }
}
