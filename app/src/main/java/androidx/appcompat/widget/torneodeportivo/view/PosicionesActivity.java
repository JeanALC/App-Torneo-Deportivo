package androidx.appcompat.widget.torneodeportivo.view;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.widget.torneodeportivo.controller.EstadisticasController;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.FilaPosiciones;
import androidx.appcompat.widget.torneodeportivo.model.ReglasCompetencia;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;

public class PosicionesActivity extends PantallaCompetencia {
    private Spinner torneos;
    private LinearLayout resultados;
    private EstadisticasController controller;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        controller = new EstadisticasController(this);
        LinearLayout contenido = iniciar("Tabla de posiciones");
        texto(contenido, "Selecciona un torneo");
        torneos = new Spinner(this);
        contenido.addView(torneos);
        resultados = new LinearLayout(this);
        resultados.setOrientation(LinearLayout.VERTICAL);
        contenido.addView(resultados);
        torneos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                cargar();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });
        ejecutar(() -> new TorneoController(this).listar(), lista -> {
            opciones(torneos, lista);
            if (lista.isEmpty()) texto(resultados, "Todavía no hay torneos");
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }

    private void cargar() {
        Torneo torneo = (Torneo) torneos.getSelectedItem();
        if (torneo == null) return;
        resultados.removeAllViews();
        if (!torneo.admiteCompetencia()) {
            texto(resultados, "La clasificación está disponible para torneos de todos contra todos");
            return;
        }
        texto(resultados, "Cargando clasificación…");
        ejecutar(() -> controller.posiciones(torneo), filas -> {
            if (torneos.getSelectedItem() != torneo) return;
            resultados.removeAllViews();
            ReglasCompetencia reglas = ReglasCompetencia.para(torneo.getDeporte());
            texto(resultados, reglas.descripcion());
            if (filas.isEmpty()) {
                texto(resultados, "Todavía no hay participantes inscritos");
                return;
            }
            HorizontalScrollView desplazamiento = new HorizontalScrollView(this);
            TableLayout tabla = new TableLayout(this);
            desplazamiento.addView(tabla);
            resultados.addView(desplazamiento);
            fila(tabla, true, "#", torneo.esPorEquipos() ? "Equipo" : "Jugador", "PJ", "G", "E", "P", "AF", "EC", "Dif.", "Pts");
            int posicion = 1;
            var desempate = reglas.orden();
            FilaPosiciones anterior = null;
            for (int i = 0; i < filas.size(); i++) {
                FilaPosiciones f = filas.get(i);
                if (anterior != null && desempate.compare(anterior, f) != 0) posicion = i + 1;
                anterior = f;
                fila(tabla, false, String.valueOf(posicion), f.competidor.nombre,
                        String.valueOf(f.jugados()), String.valueOf(f.ganados), String.valueOf(f.empatados),
                        String.valueOf(f.perdidos), String.valueOf(f.favor), String.valueOf(f.contra),
                        String.valueOf(f.diferencia()), String.valueOf(f.puntos));
            }
            texto(resultados, "PJ: jugados · G: ganados · E: empatados · P: perdidos\n"
                    + "AF: a favor · EC: en contra · Dif.: diferencia · Pts: puntos");
        }, () -> {
            resultados.removeAllViews();
            texto(resultados, "No se pudo cargar la clasificación");
        });
    }

    private void fila(TableLayout tabla, boolean encabezado, String... datos) {
        TableRow fila = new TableRow(this);
        for (String dato : datos) {
            TextView celda = texto(fila, dato);
            int px = (int) (9 * getResources().getDisplayMetrics().density);
            celda.setPadding(px, px, px, px);
            if (encabezado) celda.setTypeface(null, Typeface.BOLD);
        }
        tabla.addView(fila);
    }
}
