package androidx.appcompat.widget.torneodeportivo.view;

import android.os.Bundle;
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
                        rvTorneos.setAdapter(new TorneoAdapter(lista));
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}