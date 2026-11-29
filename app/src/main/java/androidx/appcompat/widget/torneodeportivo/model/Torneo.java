package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "torneos")
public class Torneo {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String nombre;
    private String deporte;
    private String modalidad;
    private String formato;
    private String fechaInicio;
    private int maxParticipantes;

    public Torneo(String nombre, String deporte, String modalidad, String formato, String fechaInicio, int maxParticipantes) {
        this.nombre = nombre;
        this.deporte = deporte;
        this.modalidad = modalidad;
        this.formato = formato;
        this.fechaInicio = fechaInicio;
        this.maxParticipantes = maxParticipantes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDeporte() {
        return deporte;
    }

    @Override
    public String toString() {
        return nombre;
    }

    public boolean esPorEquipos() {
        return "Equipos".equals(modalidad);
    }

    public boolean admiteCompetencia() {
        return "Todos contra todos".equals(formato) && ("Individual".equals(modalidad) || esPorEquipos());
    }

    public String getModalidad() {
        return modalidad;
    }

    public String getFormato() {
        return formato;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public int getMaxParticipantes() {
        return maxParticipantes;
    }
}
