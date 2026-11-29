package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "inscripciones_equipos", primaryKeys = {"torneoId", "equipoId"},
        foreignKeys = {
                @ForeignKey(entity = Torneo.class, parentColumns = "id", childColumns = "torneoId"),
                @ForeignKey(entity = Equipo.class, parentColumns = "id", childColumns = "equipoId")
        }, indices = @Index("equipoId"))
public class InscripcionEquipo {
    public int torneoId;
    public int equipoId;

    public InscripcionEquipo(int torneoId, int equipoId) {
        this.torneoId = torneoId;
        this.equipoId = equipoId;
    }
}
