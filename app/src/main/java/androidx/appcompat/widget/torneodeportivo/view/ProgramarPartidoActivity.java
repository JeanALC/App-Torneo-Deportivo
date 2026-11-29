package androidx.appcompat.widget.torneodeportivo.view;

import android.Manifest;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.controller.PartidoController;
import androidx.appcompat.widget.torneodeportivo.controller.RecordatorioPartido;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Competidor;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ProgramarPartidoActivity extends PantallaCompetencia {
    private Spinner torneos, primero, segundo;
    private Button programar, avisos;
    private LinearLayout encuentros;
    private TorneoController torneoController;
    private PartidoController partidoController;
    private LocalDate fecha;
    private LocalTime hora;
    private Torneo opcionesPara;
    private boolean guardando;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_programar_partido);
        ajustarBarras(findViewById(R.id.main));
        torneoController = new TorneoController(this);
        partidoController = new PartidoController(this);
        torneos = findViewById(R.id.spTorneoPartido);
        primero = findViewById(R.id.spJugador1Partido);
        segundo = findViewById(R.id.spJugador2Partido);
        programar = findViewById(R.id.btnProgramarPartido);
        avisos = findViewById(R.id.btnActivarAvisos);
        encuentros = findViewById(R.id.tvListaPartidos);
        programar.setEnabled(false);
        programar.setOnClickListener(v -> guardar());
        avisos.setOnClickListener(v -> activarAvisos());
        findViewById(R.id.btnFechaPartido).setOnClickListener(v -> seleccionarFecha(fecha, elegida -> {
            fecha = elegida;
            ((TextView) findViewById(R.id.tvFechaPartido)).setText(fecha.toString());
        }));
        findViewById(R.id.btnHoraPartido).setOnClickListener(v -> seleccionarHora(hora, elegida -> {
            hora = elegida;
            ((TextView) findViewById(R.id.tvHoraPartido)).setText(hora.toString());
        }));
        torneos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                actualizar();
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });
        ejecutar(torneoController::listar, lista -> {
            opciones(torneos, lista);
            if (lista.isEmpty()) texto(encuentros, "Primero crea un torneo");
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        comprobarAvisos();
        if (torneos.getSelectedItem() != null) actualizar();
    }

    private void comprobarAvisos() {
        boolean activo = RecordatorioPartido.permitido(this);
        avisos.setVisibility(activo ? View.GONE : View.VISIBLE);
        if (activo) {
            ejecutar(() -> {
                RecordatorioPartido.restaurar(this);
                return true;
            }, ok -> {});
        }
    }

    private void activarAvisos() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                && (!getPreferences(MODE_PRIVATE).getBoolean("permiso_solicitado", false)
                    || shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))) {
            getPreferences(MODE_PRIVATE).edit().putBoolean("permiso_solicitado", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 17);
        } else {
            startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
        }
    }

    @Override
    public void onRequestPermissionsResult(int codigo, String[] permisos, int[] resultados) {
        super.onRequestPermissionsResult(codigo, permisos, resultados);
        if (codigo == 17) comprobarAvisos();
    }

    private void actualizar() {
        Torneo torneo = (Torneo) torneos.getSelectedItem();
        if (torneo == null) return;
        int seleccion1 = primero.getSelectedItemPosition();
        int seleccion2 = segundo.getSelectedItemPosition();
        boolean mismoTorneo = opcionesPara == torneo;
        opcionesPara = null;
        primero.setAdapter(null);
        segundo.setAdapter(null);
        programar.setEnabled(false);
        encuentros.removeAllViews();
        texto(encuentros, "Cargando partidos…");
        ejecutar(() -> {
            List<Competidor> inscritos = torneoController.inscritos(torneo);
            List<Resumen> partidos = new ArrayList<>();
            for (var partido : partidoController.listarPorTorneo(torneo.getId())) {
                String estado = partido.finalizado() ? partido.marcador1 + "–" + partido.marcador2 : partido.getEstado();
                partidos.add(new Resumen(partido.getId(), partidoController.encuentro(partido)
                        + "\n" + partido.getFecha() + " " + partido.getHora() + " · " + estado));
            }
            return new Datos(inscritos, partidos);
        }, datos -> {
            if (torneos.getSelectedItem() != torneo) return;
            opcionesPara = torneo;
            opciones(primero, datos.inscritos);
            opciones(segundo, datos.inscritos);
            if (datos.inscritos.size() > 1) {
                primero.setSelection(mismoTorneo && seleccion1 >= 0 ? seleccion1 : 0);
                segundo.setSelection(mismoTorneo && seleccion2 >= 0 ? seleccion2 : 1);
            }
            programar.setEnabled(!guardando && torneo.admiteCompetencia() && datos.inscritos.size() >= 2);
            encuentros.removeAllViews();
            if (!torneo.admiteCompetencia()) texto(encuentros, "El formato de este torneo aún no admite nuevos cruces");
            else if (datos.inscritos.size() < 2) texto(encuentros, "Inscribe al menos dos participantes para programar");
            if (datos.partidos.isEmpty()) texto(encuentros, "Todavía no hay partidos");
            for (Resumen partido : datos.partidos) {
                boton(encuentros, partido.texto, () -> startActivity(new Intent(this, DetallePartidoActivity.class)
                        .putExtra(DetallePartidoActivity.EXTRA_PARTIDO, partido.id)));
            }
        }, () -> {
            encuentros.removeAllViews();
            texto(encuentros, "No se pudieron cargar los partidos");
        });
    }

    private void guardar() {
        Torneo torneo = (Torneo) torneos.getSelectedItem();
        Competidor a = (Competidor) primero.getSelectedItem();
        Competidor b = (Competidor) segundo.getSelectedItem();
        if (torneo == null || torneo != opcionesPara || guardando || a == null || b == null) return;
        LocalDate dia = fecha;
        LocalTime momento = hora;
        guardando = true;
        programar.setEnabled(false);
        ejecutar(() -> partidoController.programar(torneo.getId(), a.id, b.id, dia, momento), error -> {
            guardando = false;
            mensaje(error == null ? "Partido programado" : error);
            actualizar();
        }, () -> {
            guardando = false;
            actualizar();
        });
    }

    private static class Datos {
        final List<Competidor> inscritos;
        final List<Resumen> partidos;

        Datos(List<Competidor> inscritos, List<Resumen> partidos) {
            this.inscritos = inscritos;
            this.partidos = partidos;
        }
    }

    private static class Resumen {
        final int id;
        final String texto;

        Resumen(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }
    }
}
