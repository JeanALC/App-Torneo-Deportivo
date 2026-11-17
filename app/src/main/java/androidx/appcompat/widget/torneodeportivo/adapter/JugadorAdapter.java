
package androidx.appcompat.widget.torneodeportivo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class JugadorAdapter extends RecyclerView.Adapter<JugadorAdapter.ViewHolder> {
    private final ArrayList<Jugador> lista;
    public JugadorAdapter(ArrayList<Jugador> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jugador, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Jugador j = lista.get(position);

        h.nombre.setText(j.getNombre());
        h.correo.setText(j.getCorreo());
        h.posicion.setText("Posición: " + j.getPosicion());
        h.capitan.setText("Capitán: " + (j.isCapitan() ? "Sí" : "No"));
        h.disponible.setText("Disponible: " + (j.isDisponible() ? "Sí" : "No"));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, correo, posicion, capitan, disponible;

        ViewHolder(View v) {
            super(v);
            nombre = v.findViewById(R.id.tv_nombre);
            correo = v.findViewById(R.id.tv_correo);
            posicion = v.findViewById(R.id.tv_posicion);
            capitan = v.findViewById(R.id.tv_capitan);
            disponible = v.findViewById(R.id.tv_disponibilidad);
        }
    }
}
