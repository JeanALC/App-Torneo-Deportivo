package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import androidx.appcompat.widget.torneodeportivo.controller.EstadisticasController;
import androidx.appcompat.widget.torneodeportivo.model.Competidor;

public class HistorialActivity extends PantallaCompetencia {
    private Spinner jugadores;
    private LinearLayout resultados;
    private EstadisticasController controller;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        controller = new EstadisticasController(this);
        LinearLayout contenido = iniciar("Historial por jugador");
        texto(contenido, "Selecciona un jugador");
        jugadores = new Spinner(this);
        contenido.addView(jugadores);
        resultados = new LinearLayout(this);
        resultados.setOrientation(LinearLayout.VERTICAL);
        contenido.addView(resultados);
        jugadores.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                cargar();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });
        ejecutar(controller::jugadores, lista -> {
            opciones(jugadores, lista);
            if (lista.isEmpty()) texto(resultados, "Todavía no hay jugadores registrados");
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Competidor jugador = (Competidor) jugadores.getSelectedItem();
        if (jugador == null) return;
        resultados.removeAllViews();
        texto(resultados, "Cargando historial…");
        ejecutar(() -> controller.historial(jugador.id), historial -> {
            if (jugadores.getSelectedItem() != jugador) return;
            resultados.removeAllViews();
            if (historial.isEmpty()) {
                texto(resultados, "Todavía no hay partidos finalizados para este jugador");
                return;
            }
            long ganados = historial.stream().filter(e -> e.favor > e.contra).count();
            long empates = historial.stream().filter(e -> e.favor == e.contra).count();
            texto(resultados, historial.size() + " jugados · " + ganados + " ganados · "
                    + empates + " empatados · " + (historial.size() - ganados - empates) + " perdidos");
            texto(resultados, "En torneos por equipos, el historial refleja el resultado del equipo al que pertenecía el jugador.");
            for (var e : historial) {
                texto(resultados, e.partido.getFecha() + " · " + e.torneo + "\n"
                        + e.encuentro + " · " + e.partido.marcador1 + "–" + e.partido.marcador2);
            }
        }, () -> {
            resultados.removeAllViews();
            texto(resultados, "No se pudo cargar el historial");
        });
    }
}
