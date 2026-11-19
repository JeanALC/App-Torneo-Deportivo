package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "inscripciones")
public class Inscripcion {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int torneoId;
    private int jugadorId;

    public Inscripcion(int torneoId, int jugadorId) {
        this.torneoId = torneoId;
        this.jugadorId = jugadorId;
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

    public int getJugadorId() {
        return jugadorId;
    }
}