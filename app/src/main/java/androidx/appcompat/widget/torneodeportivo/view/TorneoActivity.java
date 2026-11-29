
package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.TextView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TorneoActivity extends AppCompatActivity {
    public static final String EXTRA_TORNEO_ID = "id_torneo";
    private static final String ESTADO_DEPORTE = "torneo_deporte";

    private int torneoId;
    private boolean torneoCargado;

    private EditText etNombreTorneo, etMaxParticipantes;
    private Spinner spDeporte, spModalidad, spFormato;
    private DatePicker dpFechaInicio;
    private Button btnGuardarTorneo;
    private TorneoController torneoController;
    private ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_torneo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        torneoController = new TorneoController(this);
        etNombreTorneo = findViewById(R.id.et_nombreTorneo);
        etMaxParticipantes = findViewById(R.id.et_maxParticipantes);
        spDeporte = findViewById(R.id.sp_deporte);
        spModalidad = findViewById(R.id.sp_modalidad);
        spFormato = findViewById(R.id.sp_formato);
        dpFechaInicio = findViewById(R.id.dp_fechaInicio);
        btnGuardarTorneo = findViewById(R.id.btn_guardarTorneo);

        configurarSpinners(null, null);
        spModalidad.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                ((TextView) findViewById(R.id.lbl_maxParticipantes)).setText(
                        "Equipos".equals(parent.getItemAtPosition(position)) ? R.string.cupo_equipos : R.string.cupo_participantes);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnGuardarTorneo.setOnClickListener(v -> guardarTorneo());
        torneoId = getIntent().getIntExtra(EXTRA_TORNEO_ID, 0);
        if (getIntent().hasExtra(EXTRA_TORNEO_ID)) {
            cargarTorneo(savedInstanceState == null ? null : savedInstanceState.getString(ESTADO_DEPORTE));
        }
    }

    private void configurarSpinners(Torneo torneo, String deporteRestaurado) {
        List<String> deportes = new ArrayList<>(Arrays.asList("Fútbol", "Básquetbol", "Vóley", "Otro"));
        String deporte = torneo == null ? deportes.get(0) : torneo.getDeporte();
        if (deporte != null && !deportes.contains(deporte)) {
            deportes.add(deporte);
        }
        String[] modalidades = torneo == null ? new String[]{"Individual", "Equipos"}
                : new String[]{torneo.getModalidad()};
        String[] formatos = {torneo == null ? "Todos contra todos" : torneo.getFormato()};
        ArrayAdapter<String> adapterDeporte = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deportes);
        ArrayAdapter<String> adapterModalidad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modalidades);
        ArrayAdapter<String> adapterFormato = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, formatos);
        adapterDeporte.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adapterModalidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adapterFormato.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDeporte.setAdapter(adapterDeporte);
        spModalidad.setAdapter(adapterModalidad);
        spFormato.setAdapter(adapterFormato);
        int posicion = deportes.indexOf(deporteRestaurado == null ? deporte : deporteRestaurado);
        spDeporte.setSelection(Math.max(posicion, 0));
    }

    private void cargarTorneo(String deporteRestaurado) {
        ((TextView) findViewById(R.id.tv_tituloTorneo)).setText(R.string.editar_torneo);
        btnGuardarTorneo.setText(R.string.guardar_cambios);
        btnGuardarTorneo.setEnabled(false);
        io.execute(() -> {
            try {
                Torneo torneo = torneoController.buscarPorId(torneoId);
                LocalDate fecha = torneo == null ? null : LocalDate.parse(torneo.getFechaInicio());
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (torneo == null) {
                        Toast.makeText(this, "El torneo ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    configurarSpinners(torneo, deporteRestaurado);
                    ((TextView) findViewById(R.id.lbl_maxParticipantes)).setText(
                            "Equipos".equals(torneo.getModalidad()) ? R.string.cupo_equipos : R.string.cupo_participantes);
                    if (deporteRestaurado == null) {
                        etNombreTorneo.setText(torneo.getNombre());
                        etMaxParticipantes.setText(Integer.toString(torneo.getMaxParticipantes()));
                        dpFechaInicio.updateDate(fecha.getYear(), fecha.getMonthValue() - 1, fecha.getDayOfMonth());
                    }
                    torneoCargado = true;
                    btnGuardarTorneo.setEnabled(true);
                });
            } catch (RuntimeException e) {
                android.util.Log.e("TorneoActivity", "Error al cargar el torneo", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "No se pudo cargar el torneo", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (torneoCargado) {
            outState.putString(ESTADO_DEPORTE, spDeporte.getSelectedItem().toString());
        }
    }

    private void guardarTorneo() {
        String nombre = etNombreTorneo.getText().toString().trim();
        String maximo = etMaxParticipantes.getText().toString().trim();
        String error = torneoController.validarTorneo(nombre, maximo);

        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }

        String deporte = spDeporte.getSelectedItem().toString();
        String modalidad = spModalidad.getSelectedItem().toString();
        String formato = spFormato.getSelectedItem().toString();
        int dia = dpFechaInicio.getDayOfMonth();
        int mes = dpFechaInicio.getMonth() + 1;
        int anio = dpFechaInicio.getYear();
        String fecha = String.format(Locale.ROOT, "%04d-%02d-%02d", anio, mes, dia);
        int cantidad = Integer.parseInt(maximo);
        boolean editando = torneoCargado;
        btnGuardarTorneo.setEnabled(false);

        io.execute(() -> {
            try {
                String errorGuardado = null;
                if (editando) {
                    errorGuardado = torneoController.actualizar(torneoId, nombre, deporte, fecha, cantidad);
                } else {
                    torneoController.insertar(new Torneo(nombre, deporte, modalidad, formato, fecha, cantidad));
                }
                String resultado = errorGuardado;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (resultado != null) {
                        Toast.makeText(this, resultado, Toast.LENGTH_LONG).show();
                    } else if (editando) {
                        Toast.makeText(this, "Torneo actualizado", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Torneo registrado correctamente", Toast.LENGTH_SHORT).show();
                        limpiarFormulario();
                    }
                    btnGuardarTorneo.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        btnGuardarTorneo.setEnabled(true);
                        Toast.makeText(this, "No se pudo guardar el torneo", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void limpiarFormulario() {
        etNombreTorneo.setText("");
        etMaxParticipantes.setText("");
        spDeporte.setSelection(0);
        spModalidad.setSelection(0);
        spFormato.setSelection(0);
        Calendar calendario = Calendar.getInstance();
        dpFechaInicio.updateDate(calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}
