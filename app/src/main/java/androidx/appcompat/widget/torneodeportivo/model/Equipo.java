package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "equipos")
public class Equipo {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String nombre;

    public Equipo(String nombre) {
        this.nombre = nombre;
    }
}
