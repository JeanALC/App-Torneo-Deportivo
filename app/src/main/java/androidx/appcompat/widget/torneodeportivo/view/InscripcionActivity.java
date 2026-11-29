package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InscripcionActivity extends AppCompatActivity {
    private Spinner spTorneo, spJugador;
    private TextView tvCupos, tvListaInscritos;
    private Button btnInscribir;
    private TorneoController controller;
    private List<Torneo> torneos = new ArrayList<>();
    private List<Jugador> jugadores = new ArrayList<>();
    private boolean guardando;
    private ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_inscripcion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spTorneo = findViewById(R.id.spTorneoInscripcion);
        spJugador = findViewById(R.id.spJugadorInscripcion);
        tvCupos = findViewById(R.id.tvCuposInscripcion);
        tvListaInscritos = findViewById(R.id.tvListaInscritos);
        btnInscribir = findViewById(R.id.btnInscribirJugador);

        controller = new TorneoController(this);

        btnInscribir.setEnabled(false);
        cargarDatos();

        spTorneo.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (!torneos.isEmpty()) {
                    actualizarInscritos();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnInscribir.setOnClickListener(v -> inscribir());
    }

    private void cargarDatos() {
        io.execute(() -> {
            List<Torneo> torneosCargados = controller.listar();
            List<Jugador> jugadoresCargados = controller.listarJugadores();

            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    return;
                }
                torneos = torneosCargados;
                jugadores = jugadoresCargados;
                if (torneos.isEmpty()) {
                    Toast.makeText(this, "Primero debes crear un torneo", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                if (jugadores.isEmpty()) {
                    Toast.makeText(this, "Primero debes registrar jugadores", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                List<String> nombresTorneos = new ArrayList<>();
                for (Torneo torneo : torneos) {
                    nombresTorneos.add(torneo.getNombre());
                }

                List<String> nombresJugadores = new ArrayList<>();
                for (Jugador jugador : jugadores) {
                    nombresJugadores.add(jugador.getNombre());
                }

                ArrayAdapter<String> adapterTorneos = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombresTorneos);
                ArrayAdapter<String> adapterJugadores = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombresJugadores);

                adapterTorneos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                adapterJugadores.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                spTorneo.setAdapter(adapterTorneos);
                spJugador.setAdapter(adapterJugadores);

                actualizarInscritos();
            });
        });
    }

    private void inscribir() {
        Torneo torneo = torneoSeleccionado();
        int posicionJugador = spJugador.getSelectedItemPosition();
        if (guardando || torneo == null || !torneo.admiteCrucesIndividuales()
                || posicionJugador < 0 || posicionJugador >= jugadores.size()) {
            return;
        }
        Jugador jugador = jugadores.get(posicionJugador);

        guardando = true;
        btnInscribir.setEnabled(false);

        io.execute(() -> {
            try {
                String error = controller.inscribirJugador(torneo.getId(), jugador.getId());

                runOnUiThread(() -> {
                    if (error == null) {
                        Toast.makeText(this, "Jugador inscrito correctamente", Toast.LENGTH_SHORT).show();
                        actualizarInscritos();
                    } else {
                        Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                    }
                    guardando = false;
                    actualizarBotonInscribir();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    guardando = false;
                    actualizarBotonInscribir();
                });
            }
        });
    }

    private Torneo torneoSeleccionado() {
        int posicion = spTorneo.getSelectedItemPosition();
        return posicion >= 0 && posicion < torneos.size() ? torneos.get(posicion) : null;
    }

    private void actualizarBotonInscribir() {
        Torneo torneo = torneoSeleccionado();
        btnInscribir.setEnabled(!guardando && torneo != null && torneo.admiteCrucesIndividuales());
    }

    private void actualizarInscritos() {
        if (isDestroyed() || isFinishing()) {
            return;
        }
        Torneo torneo = torneoSeleccionado();
        actualizarBotonInscribir();
        if (torneo == null) {
            return;
        }
        if (!torneo.admiteCrucesIndividuales()) {
            tvCupos.setText("Modalidad o formato aún no disponible");
            tvListaInscritos.setText("");
            return;
        }
        io.execute(() -> {
            List<Jugador> inscritos = controller.listarInscritos(torneo.getId());
            int cantidad = controller.contarInscritos(torneo.getId());

            runOnUiThread(() -> {
                if (isDestroyed() || torneoSeleccionado() != torneo) {
                    return;
                }
                tvCupos.setText("Inscritos: " + cantidad + " / " + torneo.getMaxParticipantes());

                if (inscritos.isEmpty()) {
                    tvListaInscritos.setText("No hay jugadores inscritos");
                } else {
                    String texto = "";
                    for (int i = 0; i < inscritos.size(); i++) {
                        texto += (i + 1) + ". " + inscritos.get(i).getNombre() + "\n";
                    }
                    tvListaInscritos.setText(texto);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}