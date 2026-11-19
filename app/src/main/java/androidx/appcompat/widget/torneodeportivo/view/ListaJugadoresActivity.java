
package androidx.appcompat.widget.torneodeportivo.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.adapter.JugadorAdapter;
import androidx.appcompat.widget.torneodeportivo.model.BaseDeDatos;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListaJugadoresActivity extends AppCompatActivity {
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private RecyclerView rv;
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_lista_jugadores);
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
            List<Jugador> lista = BaseDeDatos.getInstance(this).jugadorDao().listar();
            runOnUiThread(() -> {
                tvVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
                rv.setAdapter(new JugadorAdapter(lista,
                        j -> {
                            Intent i = new Intent(this, JugadorActivity.class);
                            i.putExtra("id_jugador", j.getId());
                            startActivity(i);
                        },
                        j -> confirmarEliminar(j)));
            });
        });
    }
    private void confirmarEliminar(Jugador j) {
        new AlertDialog.Builder(this).setTitle("Eliminar jugador").setMessage("¿Eliminar a " + j.getNombre() + "?").setPositiveButton("Eliminar", (d, w) -> io.execute(() -> {
                    BaseDeDatos.getInstance(this).jugadorDao().eliminar(j);
                    runOnUiThread(this::cargar);
                })).setNegativeButton("Cancelar", null).show();
    }
}
