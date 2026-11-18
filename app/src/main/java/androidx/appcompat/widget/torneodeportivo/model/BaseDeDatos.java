package androidx.appcompat.widget.torneodeportivo.model;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {Jugador.class},
        version = 1,
        exportSchema = false
)
public abstract class BaseDeDatos extends RoomDatabase {
    public abstract JugadorDao jugadorDao();
    private static volatile BaseDeDatos INSTANCE;
    public static BaseDeDatos getInstance(Context context) {

        if (INSTANCE == null) {
            synchronized (BaseDeDatos.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            BaseDeDatos.class,
                            "torneo.db"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}