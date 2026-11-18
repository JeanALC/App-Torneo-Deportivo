
package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.util.Patterns;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.content.Intent;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JugadorActivity extends AppCompatActivity {

    private EditText etNombre, etCorreo;
    private Spinner spPosicion;
    private CheckBox cbCapitan;
    private RadioGroup rgDisponibilidad;
    private Button btnGuardar;

    private BaseDeDatos db;

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final String[] posiciones = {
            "Seleccione una posición",
            "Portero",
            "Defensa",
            "Mediocampista",
            "Delantero"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jugador);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });

        Toolbar toolbar = findViewById(R.id.mitoolbar);
        toolbar.setTitle("");
        setSupportActionBar(toolbar);
        db = BaseDeDatos.getInstance(this);

        etNombre = findViewById(R.id.et_NombreJugador);
        etCorreo = findViewById(R.id.et_CorreoJugador);
        spPosicion = findViewById(R.id.sp_PosicionJugador);
        cbCapitan = findViewById(R.id.cb_Capitan);
        rgDisponibilidad = findViewById(R.id.rg_Disponibilidad);
        btnGuardar = findViewById(R.id.btn_guardarJugador);

        spPosicion.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                posiciones
        ));
        btnGuardar.setOnClickListener(v -> guardarJugador());
    }

    private void guardarJugador() {

        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombre.setError("Ingresa el nombre del jugador");
            etNombre.requestFocus();
            return;
        }

        if (correo.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Ingresa un correo válido");
            etCorreo.requestFocus();
            return;
        }

        if (spPosicion.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecciona una posición", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgDisponibilidad.getCheckedRadioButtonId();

        if (checkedId == -1) {
            Toast.makeText(this, "Indica la disponibilidad", Toast.LENGTH_SHORT).show();
            return;
        }

        String posicion = spPosicion.getSelectedItem().toString();
        boolean capitan = cbCapitan.isChecked();
        boolean disponible = (checkedId == R.id.rb_disponible);

        Jugador jugador = new Jugador(
                nombre,
                correo,
                posicion,
                capitan,
                disponible
        );
        btnGuardar.setEnabled(false);

        io.execute(() -> {

            try {
                db.jugadorDao().insertar(jugador);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Jugador registrado correctamente", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    btnGuardar.setEnabled(true);
                    startActivity(new Intent(this, ListaJugadoresActivity.class
                    ));

                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnGuardar.setEnabled(true);
                    Toast.makeText(this, "Error al registrar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void limpiarFormulario() {
        etNombre.setText("");
        etCorreo.setText("");
        spPosicion.setSelection(0);
        cbCapitan.setChecked(false);
        rgDisponibilidad.clearCheck();
        etNombre.requestFocus();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu1, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_setiing) {
            Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_exit) {
            finishAffinity();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    public void nuevoMensaje(View view) {
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}
