package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.torneodeportivo.controller.EquipoController;
import androidx.appcompat.widget.torneodeportivo.controller.JugadorController;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class EquiposActivity extends PantallaCompetencia {
    private final Set<Integer> seleccionados = new HashSet<>();
    private EquipoController controller;
    private EditText nombre;
    private TextView resumen;
    private Button guardar, seleccionar;
    private LinearLayout equipos;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        controller = new EquipoController(this);
        LinearLayout contenido = iniciar("Equipos");
        nombre = new EditText(this);
        nombre.setSingleLine();
        nombre.setHint("Nombre del equipo");
        contenido.addView(nombre);
        seleccionar = boton(contenido, "Seleccionar integrantes", this::elegir);
        resumen = texto(contenido, "");
        guardar = boton(contenido, "Crear equipo", this::crear);
        texto(contenido, "Equipos registrados");
        equipos = new LinearLayout(this);
        equipos.setOrientation(LinearLayout.VERTICAL);
        contenido.addView(equipos);
        if (state != null) {
            nombre.setText(state.getString("nombre", ""));
            var ids = state.getIntegerArrayList("integrantes");
            if (ids != null) seleccionados.addAll(ids);
        }
        actualizarSeleccion();
        cargar();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("nombre", nombre.getText().toString());
        outState.putIntegerArrayList("integrantes", new java.util.ArrayList<>(seleccionados));
    }

    private void elegir() {
        seleccionar.setEnabled(false);
        ejecutar(() -> new JugadorController(this).listar(), jugadores -> {
            seleccionar.setEnabled(true);
            if (jugadores.isEmpty()) {
                mensaje("Primero registra jugadores");
                return;
            }
            String[] nombres = jugadores.stream().map(Jugador::getNombre).toArray(String[]::new);
            boolean[] marcas = new boolean[jugadores.size()];
            for (int i = 0; i < marcas.length; i++) marcas[i] = seleccionados.contains(jugadores.get(i).getId());
            new AlertDialog.Builder(this)
                    .setTitle("Integrantes del equipo")
                    .setMultiChoiceItems(nombres, marcas, (dialogo, posicion, marcado) -> marcas[posicion] = marcado)
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Aceptar", (dialogo, opcion) -> {
                        seleccionados.clear();
                        for (int i = 0; i < marcas.length; i++) {
                            if (marcas[i]) seleccionados.add(jugadores.get(i).getId());
                        }
                        actualizarSeleccion();
                    }).show();
        }, () -> seleccionar.setEnabled(true));
    }

    private void actualizarSeleccion() {
        resumen.setText("Integrantes seleccionados: " + seleccionados.size());
    }

    private void crear() {
        String valor = nombre.getText().toString().trim();
        Set<Integer> ids = new HashSet<>(seleccionados);
        guardar.setEnabled(false);
        ejecutar(() -> controller.crear(valor, ids), error -> {
            guardar.setEnabled(true);
            if (error != null) {
                mensaje(error);
                return;
            }
            nombre.setText("");
            seleccionados.clear();
            actualizarSeleccion();
            mensaje("Equipo creado");
            cargar();
        }, () -> guardar.setEnabled(true));
    }

    private void cargar() {
        ejecutar(controller::listar, lista -> {
            equipos.removeAllViews();
            if (lista.isEmpty()) texto(equipos, "Todavía no hay equipos");
            for (var equipo : lista) {
                boton(equipos, equipo.nombre, () -> ejecutar(() -> controller.integrantes(equipo.id), jugadores ->
                        new AlertDialog.Builder(this).setTitle(equipo.nombre)
                                .setMessage(jugadores.stream().map(Jugador::getNombre).collect(Collectors.joining("\n")))
                                .setPositiveButton("Cerrar", null).show()));
            }
        });
    }
}
