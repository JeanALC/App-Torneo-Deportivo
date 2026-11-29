package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.widget.torneodeportivo.controller.PartidoController;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Partido;
import androidx.appcompat.widget.torneodeportivo.model.ReglasCompetencia;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.Callable;

public class DetallePartidoActivity extends PantallaCompetencia {
    public static final String EXTRA_PARTIDO = "id_partido";

    private PartidoController controller;
    private LinearLayout contenido, opcionesFecha;
    private TextView estado, calendario, regla;
    private EditText primero, segundo;
    private Button guardar, reprogramar;
    private int id;
    private LocalDate fecha;
    private LocalTime hora;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getIntExtra(EXTRA_PARTIDO, 0);
        controller = new PartidoController(this);
        contenido = iniciar("Detalle del partido");
        estado = texto(contenido, "Cargando partido…");
        calendario = texto(contenido, "");
        regla = texto(contenido, "");
        primero = campo();
        segundo = campo();
        guardar = boton(contenido, "Guardar resultado", this::guardar);
        opcionesFecha = new LinearLayout(this);
        opcionesFecha.setOrientation(LinearLayout.VERTICAL);
        contenido.addView(opcionesFecha);
        boton(opcionesFecha, "Cambiar fecha", () -> seleccionarFecha(fecha, dia -> {
            fecha = dia;
            mostrarHorario();
        }));
        boton(opcionesFecha, "Cambiar hora", () -> seleccionarHora(hora, momento -> {
            hora = momento;
            mostrarHorario();
        }));
        reprogramar = boton(opcionesFecha, "Guardar nuevo horario", () -> {
            LocalDate dia = fecha;
            LocalTime momento = hora;
            aplicar(() -> controller.reprogramar(id, dia, momento), "Partido reprogramado");
        });
        opcionesFecha.setVisibility(View.GONE);
        habilitar(false);
        cargar();
    }

    private EditText campo() {
        EditText campo = new EditText(this);
        campo.setInputType(InputType.TYPE_CLASS_NUMBER);
        campo.setSingleLine();
        contenido.addView(campo);
        return campo;
    }

    private void cargar() {
        ejecutar(() -> {
            Partido partido = controller.buscarPorId(id);
            if (partido == null) return null;
            var torneo = new TorneoController(this).buscarPorId(partido.getTorneoId());
            String deporte = torneo == null ? "" : torneo.getDeporte();
            return new Detalle(partido, controller.nombre(partido, true), controller.nombre(partido, false), deporte);
        }, detalle -> {
            if (detalle == null) {
                estado.setText("El partido ya no existe");
                return;
            }
            Partido partido = detalle.partido;
            estado.setText(detalle.primero + " vs. " + detalle.segundo + "\n" + partido.getEstado());
            fecha = LocalDate.parse(partido.getFecha());
            hora = LocalTime.parse(partido.getHora());
            mostrarHorario();
            regla.setText(ReglasCompetencia.para(detalle.deporte) == ReglasCompetencia.VOLEY
                    ? "Marcador en sets, al mejor de cinco" : "Marcador final");
            primero.setHint(detalle.primero);
            primero.setContentDescription("Marcador de " + detalle.primero);
            segundo.setHint(detalle.segundo);
            segundo.setContentDescription("Marcador de " + detalle.segundo);
            primero.setText(partido.finalizado() ? String.valueOf(partido.marcador1) : "");
            segundo.setText(partido.finalizado() ? String.valueOf(partido.marcador2) : "");
            guardar.setText(partido.finalizado() ? "Corregir resultado" : "Guardar resultado");
            opcionesFecha.setVisibility(partido.finalizado() ? View.GONE : View.VISIBLE);
            habilitar(true);
        }, () -> estado.setText("No se pudo cargar el partido"));
    }

    private void mostrarHorario() {
        calendario.setText(fecha + " · " + hora);
    }

    private void guardar() {
        try {
            int a = Integer.parseInt(primero.getText().toString().trim());
            int b = Integer.parseInt(segundo.getText().toString().trim());
            aplicar(() -> controller.guardarResultado(id, a, b), "Resultado guardado");
        } catch (NumberFormatException e) {
            mensaje("Ingresa los dos marcadores");
        }
    }

    private void aplicar(Callable<String> tarea, String exito) {
        habilitar(false);
        ejecutar(tarea, error -> {
            if (error == null) {
                mensaje(exito);
                cargar();
            } else {
                mensaje(error);
                habilitar(true);
            }
        }, () -> habilitar(true));
    }

    private void habilitar(boolean activo) {
        primero.setEnabled(activo);
        segundo.setEnabled(activo);
        guardar.setEnabled(activo);
        reprogramar.setEnabled(activo);
    }

    private static class Detalle {
        final Partido partido;
        final String primero, segundo, deporte;

        Detalle(Partido partido, String primero, String segundo, String deporte) {
            this.partido = partido;
            this.primero = primero;
            this.segundo = segundo;
            this.deporte = deporte;
        }
    }
}
