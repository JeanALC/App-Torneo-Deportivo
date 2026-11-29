package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "integrantes", primaryKeys = {"equipoId", "jugadorId"},
        foreignKeys = {
                @ForeignKey(entity = Equipo.class, parentColumns = "id", childColumns = "equipoId"),
                @ForeignKey(entity = Jugador.class, parentColumns = "id", childColumns = "jugadorId")
        }, indices = @Index("jugadorId"))
public class Integrante {
    public int equipoId;
    public int jugadorId;

    public Integrante(int equipoId, int jugadorId) {
        this.equipoId = equipoId;
        this.jugadorId = jugadorId;
    }
}
