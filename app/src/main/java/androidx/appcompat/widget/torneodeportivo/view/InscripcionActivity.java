package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Competidor;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import java.util.List;
import java.util.stream.Collectors;

public class InscripcionActivity extends PantallaCompetencia {
    private Spinner torneos, participantes;
    private TextView cupos, inscritos;
    private Button inscribir;
    private TorneoController controller;
    private Torneo opcionesPara;
    private boolean guardando;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_inscripcion);
        ajustarBarras(findViewById(R.id.main));
        controller = new TorneoController(this);
        torneos = findViewById(R.id.spTorneoInscripcion);
        participantes = findViewById(R.id.spJugadorInscripcion);
        cupos = findViewById(R.id.tvCuposInscripcion);
        inscritos = findViewById(R.id.tvListaInscritos);
        inscribir = findViewById(R.id.btnInscribirJugador);
        inscribir.setEnabled(false);
        inscribir.setOnClickListener(v -> guardar());
        torneos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                actualizar();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });
        ejecutar(controller::listar, lista -> {
            opciones(torneos, lista);
            if (lista.isEmpty()) cupos.setText("Primero crea un torneo");
        });
    }

    private void actualizar() {
        Torneo torneo = (Torneo) torneos.getSelectedItem();
        opcionesPara = null;
        participantes.setAdapter(null);
        inscribir.setEnabled(false);
        inscritos.setText("");
        if (torneo == null) return;
        if (!torneo.admiteCompetencia()) {
            cupos.setText("El formato de este torneo aún no está disponible");
            return;
        }
        cupos.setText("Cargando participantes…");
        ejecutar(() -> new Listas(controller.disponibles(torneo), controller.inscritos(torneo)), listas -> {
            if (torneos.getSelectedItem() != torneo) return;
            opcionesPara = torneo;
            opciones(participantes, listas.disponibles);
            cupos.setText((torneo.esPorEquipos() ? "Equipos inscritos: " : "Jugadores inscritos: ")
                    + listas.inscritos.size() + " / " + torneo.getMaxParticipantes());
            inscritos.setText(listas.inscritos.isEmpty()
                    ? (listas.disponibles.isEmpty() ? "Primero registra participantes para esta modalidad"
                            : "Todavía no hay inscritos")
                    : listas.inscritos.stream().map(c -> c.nombre).collect(Collectors.joining("\n")));
            inscribir.setEnabled(!guardando && !listas.disponibles.isEmpty());
        }, () -> cupos.setText("No se pudieron cargar los participantes"));
    }

    private void guardar() {
        Torneo torneo = (Torneo) torneos.getSelectedItem();
        Competidor competidor = (Competidor) participantes.getSelectedItem();
        if (guardando || torneo == null || torneo != opcionesPara || competidor == null) return;
        guardando = true;
        inscribir.setEnabled(false);
        ejecutar(() -> controller.inscribirCompetidor(torneo, competidor.id), error -> {
            guardando = false;
            mensaje(error == null ? "Inscripción guardada" : error);
            actualizar();
        }, () -> {
            guardando = false;
            actualizar();
        });
    }

    private static class Listas {
        final List<Competidor> disponibles, inscritos;

        Listas(List<Competidor> disponibles, List<Competidor> inscritos) {
            this.disponibles = disponibles;
            this.inscritos = inscritos;
        }
    }
}
