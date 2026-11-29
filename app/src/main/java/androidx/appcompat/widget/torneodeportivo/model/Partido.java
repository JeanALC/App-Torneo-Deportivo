package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "partidos")
public class Partido {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int torneoId;
    private int jugador1Id;
    private int jugador2Id;
    private String fecha;
    private String hora;
    private String estado;
    public Integer equipo1Id;
    public Integer equipo2Id;
    public Integer marcador1;
    public Integer marcador2;
    public Boolean avisoEnviado;

    public Partido(int torneoId, int jugador1Id, int jugador2Id,
                   String fecha, String hora, String estado) {
        this.torneoId = torneoId;
        this.jugador1Id = jugador1Id;
        this.jugador2Id = jugador2Id;
        this.fecha = fecha;
        this.hora = hora;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTorneoId() {
        return torneoId;
    }

    public int getJugador1Id() {
        return jugador1Id;
    }

    public int getJugador2Id() {
        return jugador2Id;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public String getEstado() {
        return estado;
    }

    public boolean esPorEquipos() {
        return equipo1Id != null && equipo2Id != null;
    }

    public boolean finalizado() {
        return "Finalizado".equals(estado) && marcador1 != null && marcador2 != null;
    }

    public int lado1() {
        return esPorEquipos() ? equipo1Id : jugador1Id;
    }

    public int lado2() {
        return esPorEquipos() ? equipo2Id : jugador2Id;
    }

    public void reprogramar(String nuevaFecha, String nuevaHora) {
        fecha = nuevaFecha;
        hora = nuevaHora;
        avisoEnviado = null;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}