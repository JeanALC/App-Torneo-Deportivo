package androidx.appcompat.widget.torneodeportivo.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.controller.PartidoController;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.appcompat.widget.torneodeportivo.model.Partido;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProgramarPartidoActivity extends AppCompatActivity {
    private Spinner spTorneo, spJugador1, spJugador2;
    private Button btnFecha, btnHora, btnProgramar;
    private TextView tvFecha, tvHora, tvListaPartidos;
    private TorneoController torneoController;
    private PartidoController partidoController;
    private List<Torneo> torneos = new ArrayList<>();
    private List<Jugador> jugadores = new ArrayList<>();
    private List<Partido> partidos = new ArrayList<>();
    private String fechaSeleccionada = "";
    private String horaSeleccionada = "";
    private ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_programar_partido);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        spTorneo = findViewById(R.id.spTorneoPartido);
        spJugador1 = findViewById(R.id.spJugador1Partido);
        spJugador2 = findViewById(R.id.spJugador2Partido);
        btnFecha = findViewById(R.id.btnFechaPartido);
        btnHora = findViewById(R.id.btnHoraPartido);
        btnProgramar = findViewById(R.id.btnProgramarPartido);
        tvFecha = findViewById(R.id.tvFechaPartido);
        tvHora = findViewById(R.id.tvHoraPartido);
        tvListaPartidos = findViewById(R.id.tvListaPartidos);
        torneoController = new TorneoController(this);
        partidoController = new PartidoController(this);
        cargarTorneos();
        btnFecha.setOnClickListener(v -> seleccionarFecha());
        btnHora.setOnClickListener(v -> seleccionarHora());
        btnProgramar.setOnClickListener(v -> programarPartido());

        spTorneo.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (!torneos.isEmpty()) {
                    cargarJugadoresInscritos();
                    cargarPartidos();
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void cargarTorneos() {
        io.execute(() -> {
            torneos = torneoController.listar();
            runOnUiThread(() -> {

                if (torneos.isEmpty()) {
                    Toast.makeText(this, "Primero debes crear un torneo", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                List<String> nombres = new ArrayList<>();

                for (Torneo torneo : torneos) {
                    nombres.add(torneo.getNombre());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spTorneo.setAdapter(adapter);
            });
        });
    }

    private void cargarJugadoresInscritos() {

        if (torneos.isEmpty()) {
            return;
        }
        Torneo torneo = torneos.get(spTorneo.getSelectedItemPosition());
        io.execute(() -> {
            jugadores = torneoController.listarInscritos(torneo.getId());
            runOnUiThread(() -> {

                List<String> nombres = new ArrayList<>();
                for (Jugador jugador : jugadores) {
                    nombres.add(jugador.getNombre());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spJugador1.setAdapter(adapter);
                spJugador2.setAdapter(adapter);
                if (jugadores.size() < 2) { btnProgramar.setEnabled(false);
                    Toast.makeText(this, "Se necesitan al menos 2 jugadores inscritos", Toast.LENGTH_LONG).show();
                } else {
                    btnProgramar.setEnabled(true);
                }
            });
        });
    }

    private void seleccionarFecha() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    fechaSeleccionada = day + "/" + (month + 1) + "/" + year;
                    tvFecha.setText("Fecha: " + fechaSeleccionada);
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void seleccionarHora() {
        Calendar calendario = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    String h = String.valueOf(hour);
                    String m = String.valueOf(minute);
                    if (hour < 10) {
                        h = "0" + hour;
                    }
                    if (minute < 10) {
                        m = "0" + minute;
                    }
                    horaSeleccionada = h + ":" + m;
                    tvHora.setText("Hora: " + horaSeleccionada);
                },
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void programarPartido() {
        if (torneos.isEmpty() || jugadores.size() < 2) {
            Toast.makeText(this, "No hay suficientes jugadores", Toast.LENGTH_SHORT).show();
            return;
        }

        Torneo torneo = torneos.get(spTorneo.getSelectedItemPosition());
        Jugador jugador1 = jugadores.get(spJugador1.getSelectedItemPosition());
        Jugador jugador2 = jugadores.get(spJugador2.getSelectedItemPosition());
        String error = partidoController.validarPartido(
                torneo.getId(),
                jugador1.getId(),
                jugador2.getId(),
                fechaSeleccionada,
                horaSeleccionada
        );

        if (error != null) {
            Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            return;
        }

        btnProgramar.setEnabled(false);
        io.execute(() -> {
            Partido partido = new Partido(
                    torneo.getId(),
                    jugador1.getId(),
                    jugador2.getId(),
                    fechaSeleccionada,
                    horaSeleccionada,
                    "Programado"
            );

            partidoController.insertar(partido);
            runOnUiThread(() -> {Toast.makeText(this, "Partido programado correctamente", Toast.LENGTH_SHORT).show();
                btnProgramar.setEnabled(true);
                cargarPartidos();
            });
        });
    }

    private void cargarPartidos() {
        if (torneos.isEmpty()) {
            return;
        }
        Torneo torneo = torneos.get(spTorneo.getSelectedItemPosition());
        io.execute(() -> {
            partidos = partidoController.listarPorTorneo(torneo.getId());
            List<Jugador> todosJugadores = torneoController.listarJugadores();
            runOnUiThread(() -> {
                if (partidos.isEmpty()) {
                    tvListaPartidos.setText("No hay partidos programados");
                    return;
                }
                String texto = "";
                for (int i = 0; i < partidos.size(); i++) {
                    Partido partido = partidos.get(i);
                    String nombre1 = obtenerNombre(
                            todosJugadores, partido.getJugador1Id()
                    );

                    String nombre2 = obtenerNombre(
                            todosJugadores, partido.getJugador2Id()
                    );

                    texto += (i + 1) + ". " + nombre1 + " vs " + nombre2
                            + "\nFecha: " + partido.getFecha()
                            + "\nHora: " + partido.getHora()
                            + "\nEstado: " + partido.getEstado()
                            + "\n\n";
                }
                tvListaPartidos.setText(texto);
            });
        });
    }

    private String obtenerNombre(List<Jugador> jugadores, int id) {

        for (Jugador jugador : jugadores) {
            if (jugador.getId() == id) {
                return jugador.getNombre();
            }
        }
        return "Jugador desconocido";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}