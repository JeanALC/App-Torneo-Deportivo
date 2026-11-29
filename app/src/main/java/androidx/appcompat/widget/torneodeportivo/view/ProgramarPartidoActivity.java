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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("d/M/uuuu");
    private LocalDate fechaSeleccionada;
    private LocalTime horaSeleccionada;
    private int torneoJugadoresCargados;
    private boolean guardando;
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
        btnProgramar.setEnabled(false);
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
            List<Torneo> torneosCargados = torneoController.listar();
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    return;
                }
                torneos = torneosCargados;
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

        Torneo torneo = torneoSeleccionado();
        if (torneo == null) {
            return;
        }
        torneoJugadoresCargados = 0;
        jugadores = new ArrayList<>();
        spJugador1.setAdapter(null);
        spJugador2.setAdapter(null);
        btnProgramar.setEnabled(false);
        io.execute(() -> {
            List<Jugador> inscritos = torneoController.listarInscritos(torneo.getId());
            runOnUiThread(() -> {
                if (isDestroyed() || torneoSeleccionado() != torneo) {
                    return;
                }
                jugadores = inscritos;
                torneoJugadoresCargados = torneo.getId();
                List<String> nombres = new ArrayList<>();
                for (Jugador jugador : jugadores) {
                    nombres.add(jugador.getNombre());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombres);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spJugador1.setAdapter(adapter);
                spJugador2.setAdapter(adapter);
                actualizarBotonProgramar();
                if (!torneo.admiteCrucesIndividuales()) {
                    Toast.makeText(this, "La modalidad o el formato de este torneo aún no están disponibles",
                            Toast.LENGTH_LONG).show();
                } else if (jugadores.size() < 2) {
                    Toast.makeText(this, "Se necesitan al menos 2 jugadores inscritos", Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void seleccionarFecha() {
        Calendar calendario = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    fechaSeleccionada = LocalDate.of(year, month + 1, day);
                    tvFecha.setText("Fecha: " + fechaSeleccionada.format(FORMATO_FECHA));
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
                    horaSeleccionada = LocalTime.of(hour, minute);
                    tvHora.setText("Hora: " + horaSeleccionada);
                },
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private Torneo torneoSeleccionado() {
        int posicion = spTorneo.getSelectedItemPosition();
        return posicion >= 0 && posicion < torneos.size() ? torneos.get(posicion) : null;
    }

    private void actualizarBotonProgramar() {
        Torneo torneo = torneoSeleccionado();
        btnProgramar.setEnabled(!guardando && torneo != null && torneo.admiteCrucesIndividuales()
                && torneo.getId() == torneoJugadoresCargados && jugadores.size() >= 2);
    }

    private void programarPartido() {
        actualizarBotonProgramar();
        if (!btnProgramar.isEnabled()) {
            return;
        }

        Torneo torneo = torneoSeleccionado();
        int posicion1 = spJugador1.getSelectedItemPosition();
        int posicion2 = spJugador2.getSelectedItemPosition();
        if (posicion1 < 0 || posicion2 < 0 || posicion1 >= jugadores.size() || posicion2 >= jugadores.size()) {
            return;
        }
        int jugador1Id = jugadores.get(posicion1).getId();
        int jugador2Id = jugadores.get(posicion2).getId();
        LocalDate fecha = fechaSeleccionada;
        LocalTime hora = horaSeleccionada;

        guardando = true;
        actualizarBotonProgramar();
        io.execute(() -> {
            String mensaje;
            boolean programado;
            try {
                String error = partidoController.programar(torneo.getId(), jugador1Id, jugador2Id, fecha, hora);
                programado = error == null;
                mensaje = programado ? "Partido programado correctamente" : error;
            } catch (RuntimeException e) {
                programado = false;
                mensaje = "No se pudo guardar el partido";
                android.util.Log.e("ProgramarPartido", mensaje, e);
            }
            String mensajeFinal = mensaje;
            boolean recargar = programado;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    return;
                }
                guardando = false;
                actualizarBotonProgramar();
                Toast.makeText(this, mensajeFinal, Toast.LENGTH_SHORT).show();
                if (recargar && torneoSeleccionado() == torneo) {
                    cargarPartidos();
                }
            });
        });
    }

    private void cargarPartidos() {
        Torneo torneo = torneoSeleccionado();
        if (torneo == null) {
            return;
        }
        io.execute(() -> {
            List<Partido> partidos = partidoController.listarPorTorneo(torneo.getId());
            List<Jugador> todosJugadores = torneoController.listarJugadores();
            runOnUiThread(() -> {
                if (isDestroyed() || torneoSeleccionado() != torneo) {
                    return;
                }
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
                            + "\nFecha: " + LocalDate.parse(partido.getFecha()).format(FORMATO_FECHA)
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