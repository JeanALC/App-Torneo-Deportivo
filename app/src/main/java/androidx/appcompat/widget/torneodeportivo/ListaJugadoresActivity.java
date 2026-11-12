
package androidx.appcompat.widget.torneodeportivo;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;

public class ListaJugadoresActivity extends AppCompatActivity {

    public static ArrayList<Jugador> listaJugadores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_jugadores);
        RecyclerView rv = findViewById(R.id.rvJugadores);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new JugadorAdapter(listaJugadores));
    }
}
