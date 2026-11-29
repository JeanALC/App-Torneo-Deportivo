
package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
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
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.appcompat.widget.torneodeportivo.controller.JugadorController;

public class JugadorActivity extends AppCompatActivity {
    public static final String EXTRA_JUGADOR_ID = "id_jugador";
    private static final String ESTADO_CARGADO = "jugador_cargado";

    private int jugadorId;
    private boolean jugadorCargado;

    private EditText etNombre, etCorreo;
    private Spinner spPosicion;
    private CheckBox cbCapitan;
    private RadioGroup rgDisponibilidad;
    private Button btnGuardar;

    private JugadorController jugadorController;

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final String[] posiciones = {
            "Sin especificar",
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
        jugadorController = new JugadorController(this);

        etNombre = findViewById(R.id.et_NombreJugador);
        etCorreo = findViewById(R.id.et_CorreoJugador);
        spPosicion = findViewById(R.id.sp_PosicionJugador);
        cbCapitan = findViewById(R.id.cb_Capitan);
        rgDisponibilidad = findViewById(R.id.rg_Disponibilidad);
        btnGuardar = findViewById(R.id.btn_guardarJugador);
        spPosicion.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, posiciones));
        btnGuardar.setOnClickListener(v -> guardarJugador());
        jugadorId = getIntent().getIntExtra(EXTRA_JUGADOR_ID, 0);
        if (getIntent().hasExtra(EXTRA_JUGADOR_ID)) {
            cargarJugador(savedInstanceState != null && savedInstanceState.getBoolean(ESTADO_CARGADO));
        }
    }

    private void cargarJugador(boolean restaurandoFormulario) {
        ((android.widget.TextView) findViewById(R.id.tv_TituloFormulario)).setText(R.string.editar_jugador);
        btnGuardar.setText(R.string.guardar_cambios);
        btnGuardar.setEnabled(false);
        io.execute(() -> {
            try {
                Jugador jugador = jugadorController.buscarPorId(jugadorId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    if (jugador == null) {
                        Toast.makeText(this, "El jugador ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    if (!restaurandoFormulario) {
                        etNombre.setText(jugador.getNombre());
                        etCorreo.setText(jugador.getCorreo());
                        for (int i = 1; i < posiciones.length; i++) {
                            if (posiciones[i].equals(jugador.getPosicion())) {
                                spPosicion.setSelection(i);
                                break;
                            }
                        }
                        cbCapitan.setChecked(jugador.isCapitan());
                        rgDisponibilidad.check(jugador.isDisponible() ? R.id.rb_disponible : R.id.rb_NoDisponible);
                    }
                    jugadorCargado = true;
                    btnGuardar.setEnabled(true);
                });
            } catch (RuntimeException e) {
                android.util.Log.e("JugadorActivity", "Error al cargar el jugador", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "No se pudo cargar el jugador", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(ESTADO_CARGADO, jugadorCargado);
    }

    private void guardarJugador() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String posicion = spPosicion.getSelectedItemPosition() == 0 ? "" : spPosicion.getSelectedItem().toString();
        String error = jugadorController.validarJugador(nombre, correo);

        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgDisponibilidad.getCheckedRadioButtonId();

        boolean capitan = cbCapitan.isChecked();
        boolean disponible = checkedId != R.id.rb_NoDisponible;

        Jugador jugador = new Jugador(nombre, correo, posicion, capitan, disponible);
        boolean editando = jugadorCargado;
        if (editando) {
            jugador.setId(jugadorId);
        }
        btnGuardar.setEnabled(false);
        io.execute(() -> {

            try {
                if (editando) {
                    boolean actualizado = jugadorController.actualizar(jugador);
                    runOnUiThread(() -> {
                        if (!isFinishing() && !isDestroyed()) {
                            Toast.makeText(this, actualizado ? "Jugador actualizado" : "El jugador ya no existe",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
                    return;
                }

                jugadorController.insertar(jugador);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(this, "Jugador registrado correctamente", Toast.LENGTH_SHORT).show();
                    limpiarFormulario();
                    btnGuardar.setEnabled(true);

                    startActivity(new Intent(this, ListaJugadoresActivity.class));
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, "No se pudo guardar el jugador", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void limpiarFormulario() {
        etNombre.setText("");
        etCorreo.setText("");
        spPosicion.setSelection(0);
        cbCapitan.setChecked(false);
        rgDisponibilidad.check(R.id.rb_disponible);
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
        if (id == R.id.action_exit) {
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
