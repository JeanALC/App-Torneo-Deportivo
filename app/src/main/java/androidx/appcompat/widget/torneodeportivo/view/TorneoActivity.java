
package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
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

    private EditText etNombreTorneo, etMaxParticipantes;
    private Spinner spDeporte, spModalidad, spFormato;
    private DatePicker dpFechaInicio;
    private TextView lblMaxParticipantes;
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
        lblMaxParticipantes = findViewById(R.id.lbl_maxParticipantes);
        btnGuardarTorneo = findViewById(R.id.btn_guardarTorneo);

        configurarSpinners();

        spModalidad.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    lblMaxParticipantes.setText("Cantidad máxima de participantes");
                } else {
                    lblMaxParticipantes.setText("Cantidad máxima de equipos");
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        btnGuardarTorneo.setOnClickListener(v -> guardarTorneo());
    }

    private void configurarSpinners() {
        String[] deportes = {"Fútbol", "Básquetbol", "Vóley", "Otro"};
        String[] modalidades = {"Individual", "Equipos"};
        String[] formatos = {"Todos contra todos", "Eliminación directa"};
        ArrayAdapter<String> adapterDeporte = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, deportes);
        ArrayAdapter<String> adapterModalidad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modalidades);
        ArrayAdapter<String> adapterFormato = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, formatos);
        adapterDeporte.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adapterModalidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adapterFormato.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDeporte.setAdapter(adapterDeporte);
        spModalidad.setAdapter(adapterModalidad);
        spFormato.setAdapter(adapterFormato);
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
        String fecha = String.format(Locale.getDefault(), "%04d-%02d-%02d", anio, mes, dia);
        int cantidad = Integer.parseInt(maximo);
        Torneo torneo = new Torneo(nombre, deporte, modalidad, formato, fecha, cantidad);
        btnGuardarTorneo.setEnabled(false);

        io.execute(() -> {
            try {
                torneoController.insertar(torneo);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Torneo registrado correctamente", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    btnGuardarTorneo.setEnabled(true);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnGuardarTorneo.setEnabled(true);
                    Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
