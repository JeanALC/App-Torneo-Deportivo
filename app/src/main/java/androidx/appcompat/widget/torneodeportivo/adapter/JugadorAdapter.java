package androidx.appcompat.widget.torneodeportivo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.Jugador;
import java.util.List;

public class JugadorAdapter extends RecyclerView.Adapter<JugadorAdapter.ViewHolder> {

    private List<Jugador> lista;
    private final OnClickJugador listenerEditar;
    private final OnClickJugador listenerEliminar;

    public interface OnClickJugador {
        void onClick(Jugador jugador);
    }

    public JugadorAdapter(List<Jugador> lista, OnClickJugador listenerEditar, OnClickJugador listenerEliminar) {
        this.lista = lista;
        this.listenerEditar = listenerEditar;
        this.listenerEliminar = listenerEliminar;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jugador, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Jugador jugador = lista.get(position);

        holder.tvNombre.setText(jugador.getNombre());
        holder.tvCorreo.setText(jugador.getCorreo());
        holder.tvCorreo.setVisibility(jugador.getCorreo() == null || jugador.getCorreo().isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvPosicion.setText("Posición: " + jugador.getPosicion());
        holder.tvPosicion.setVisibility(jugador.getPosicion() == null || jugador.getPosicion().isEmpty() ? View.GONE : View.VISIBLE);
        holder.tvCapitan.setText(
                jugador.isCapitan() ? "Capitán: Sí" : "Capitán: No"
        );

        holder.tvDisponibilidad.setText(
                jugador.isDisponible() ? "Disponible" : "No disponible"
        );

        holder.btnEditar.setOnClickListener(v -> listenerEditar.onClick(jugador));
        holder.btnEliminar.setOnClickListener(v -> listenerEliminar.onClick(jugador));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvCorreo;
        TextView tvPosicion;
        TextView tvCapitan;
        TextView tvDisponibilidad;
        Button btnEditar, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvCorreo = itemView.findViewById(R.id.tv_correo);
            tvPosicion = itemView.findViewById(R.id.tv_posicion);
            tvCapitan = itemView.findViewById(R.id.tv_capitan);
            tvDisponibilidad = itemView.findViewById(R.id.tv_disponibilidad);
            btnEditar = itemView.findViewById(R.id.btnEditarJugador);
            btnEliminar = itemView.findViewById(R.id.btnEliminarJugador);
        }
    }
}