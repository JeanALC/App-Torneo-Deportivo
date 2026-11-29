
package androidx.appcompat.widget.torneodeportivo.view;

import android.widget.Toast;
import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.adapter.JugadorAdapter;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.appcompat.widget.torneodeportivo.controller.JugadorController;

public class ListaJugadoresActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private RecyclerView rv;
    private TextView tvVacio;
    private JugadorController jugadorController;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_lista_jugadores);
        jugadorController = new JugadorController(this);
        rv = findViewById(R.id.rvJugadores);
        tvVacio = findViewById(R.id.tvVacio);
        rv.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargar();
    }
    private void cargar() {
        io.execute(() -> {
            List<Jugador> lista = jugadorController.listar();
            runOnUiThread(() -> {
                tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new JugadorAdapter(lista, this::editarJugador, this::confirmarEliminar));
            });
        });
    }
    private void editarJugador(Jugador jugador) {
        Intent intent = new Intent(this, JugadorActivity.class);
        intent.putExtra(JugadorActivity.EXTRA_JUGADOR_ID, jugador.getId());
        startActivity(intent);
    }

    private void confirmarEliminar(Jugador j) {
        new AlertDialog.Builder(this).setTitle("Eliminar jugador").setMessage("¿Eliminar a " + j.getNombre() + "?").setPositiveButton("Eliminar", (d, w) -> io.execute(() -> {
                    boolean eliminado = jugadorController.eliminar(j);
                    runOnUiThread(() -> {
                        if (isDestroyed() || isFinishing()) {
                            return;
                        }
                        if (eliminado) {
                            cargar();
                        } else {
                            Toast.makeText(this, "El jugador tiene inscripciones, partidos o equipos asociados", Toast.LENGTH_LONG).show();
                        }
                    });
                })).setNegativeButton("Cancelar", null).show();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        io.shutdown();
    }
}
