package androidx.appcompat.widget.torneodeportivo.model;


import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {Jugador.class},
        version = 1,
        exportSchema = false
)
public abstract class BaseDeDatos extends RoomDatabase {
    public abstract JugadorDao jugadorDao();
}
