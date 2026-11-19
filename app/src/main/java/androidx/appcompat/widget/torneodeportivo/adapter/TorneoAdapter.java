package androidx.appcompat.widget.torneodeportivo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.torneodeportivo.R;
import androidx.appcompat.widget.torneodeportivo.model.Torneo;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TorneoAdapter extends RecyclerView.Adapter<TorneoAdapter.TorneoViewHolder> {
    private List<Torneo> listaTorneos;

    public TorneoAdapter(List<Torneo> listaTorneos) {
        this.listaTorneos = listaTorneos;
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
        String cantidad = torneo.getModalidad().equals("Equipos") ? "Máximo de equipos: " : "Máximo de participantes: ";
        holder.tvCantidad.setText(cantidad + torneo.getMaxParticipantes());
    }

    @Override
    public int getItemCount() {
        return listaTorneos.size();
    }

    public static class TorneoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDeporte, tvModalidad, tvFormato, tvFecha, tvCantidad;
        public TorneoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreTorneo);
            tvDeporte = itemView.findViewById(R.id.tvDeporteTorneo);
            tvModalidad = itemView.findViewById(R.id.tvModalidadTorneo);
            tvFormato = itemView.findViewById(R.id.tvFormatoTorneo);
            tvFecha = itemView.findViewById(R.id.tvFechaTorneo);
            tvCantidad = itemView.findViewById(R.id.tvCantidadTorneo);
        }
    }
}