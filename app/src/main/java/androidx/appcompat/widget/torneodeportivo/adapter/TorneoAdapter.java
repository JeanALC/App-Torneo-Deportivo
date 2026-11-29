package androidx.appcompat.widget.torneodeportivo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import java.util.function.Consumer;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TorneoAdapter extends RecyclerView.Adapter<TorneoAdapter.TorneoViewHolder> {
    private final List<Torneo> listaTorneos;
    private final Consumer<Torneo> editar;
    private final Consumer<Torneo> eliminar;

    public TorneoAdapter(List<Torneo> listaTorneos, Consumer<Torneo> editar, Consumer<Torneo> eliminar) {
        this.listaTorneos = listaTorneos;
        this.editar = editar;
        this.eliminar = eliminar;
    }

    @NonNull
    @Override
    public TorneoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_torneo, parent, false);
        return new TorneoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull TorneoViewHolder holder, int position) {
        Torneo torneo = listaTorneos.get(position);
        holder.tvNombre.setText(torneo.getNombre());
        holder.tvDeporte.setText("Deporte: " + torneo.getDeporte());
        holder.tvModalidad.setText("Modalidad: " + torneo.getModalidad());
        holder.tvFormato.setText("Formato: " + torneo.getFormato());
        holder.tvFecha.setText("Fecha de inicio: " + torneo.getFechaInicio());
        String cantidad = "Equipos".equals(torneo.getModalidad()) ? "Máximo de equipos: " : "Máximo de participantes: ";
        holder.tvCantidad.setText(cantidad + torneo.getMaxParticipantes());
        holder.btnEditar.setOnClickListener(v -> editar.accept(torneo));
        holder.btnEliminar.setOnClickListener(v -> eliminar.accept(torneo));
    }

    @Override
    public int getItemCount() {
        return listaTorneos.size();
    }

    public static class TorneoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDeporte, tvModalidad, tvFormato, tvFecha, tvCantidad;
        Button btnEditar, btnEliminar;

        public TorneoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreTorneo);
            tvDeporte = itemView.findViewById(R.id.tvDeporteTorneo);
            tvModalidad = itemView.findViewById(R.id.tvModalidadTorneo);
            tvFormato = itemView.findViewById(R.id.tvFormatoTorneo);
            tvFecha = itemView.findViewById(R.id.tvFechaTorneo);
            btnEditar = itemView.findViewById(R.id.btnEditarTorneo);
            btnEliminar = itemView.findViewById(R.id.btnEliminarTorneo);
            tvCantidad = itemView.findViewById(R.id.tvCantidadTorneo);
        }
    }
}