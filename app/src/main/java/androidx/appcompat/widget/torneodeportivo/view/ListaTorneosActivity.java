package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.adapter.TorneoAdapter;
import androidx.appcompat.widget.torneodeportivo.controller.TorneoController;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListaTorneosActivity extends AppCompatActivity {
    private RecyclerView rvTorneos;
    private TextView tvVacio;
    private TorneoController torneoController;
    private ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_lista_torneos);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvTorneos = findViewById(R.id.rvTorneos);
        tvVacio = findViewById(R.id.tvVacioTorneos);
        torneoController = new TorneoController(this);
        rvTorneos.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTorneos();
    }

    private void cargarTorneos() {
        io.execute(() -> {
            try {
                List<Torneo> lista = torneoController.listar();
                runOnUiThread(() -> {
                    if (lista.isEmpty()) {
                        tvVacio.setText("No hay torneos registrados");
                        tvVacio.setVisibility(View.VISIBLE);
                        rvTorneos.setVisibility(View.GONE);
                    } else {
                        tvVacio.setVisibility(View.GONE);
                        rvTorneos.setVisibility(View.VISIBLE);
                        rvTorneos.setAdapter(new TorneoAdapter(lista, this::editarTorneo, this::confirmarEliminar));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    tvVacio.setText("Error al cargar: " + e.getMessage());
                    tvVacio.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void editarTorneo(Torneo torneo) {
        Intent intent = new Intent(this, TorneoActivity.class);
        intent.putExtra(TorneoActivity.EXTRA_TORNEO_ID, torneo.getId());
        startActivity(intent);
    }

    private void confirmarEliminar(Torneo torneo) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar torneo")
                .setMessage("¿Eliminar «" + torneo.getNombre() + "»?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> io.execute(() -> {
                    String resultado;
                    try {
                        resultado = torneoController.eliminar(torneo.getId());
                    } catch (RuntimeException e) {
                        android.util.Log.e("ListaTorneos", "Error al eliminar el torneo", e);
                        resultado = "No se pudo eliminar el torneo";
                    }
                    String error = resultado;
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        Toast.makeText(this, error == null ? "Torneo eliminado" : error, Toast.LENGTH_SHORT).show();
                        if (error == null) {
                            cargarTorneos();
                        }
                    });
                }))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}