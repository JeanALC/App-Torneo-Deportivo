
package androidx.appcompat.widget.torneodeportivo.model;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {Jugador.class, Torneo.class},
        version = 2,
        exportSchema = false
)
public abstract class BaseDeDatos extends RoomDatabase {

    private static BaseDeDatos INSTANCE;

    public abstract JugadorDao jugadorDao();

    public abstract TorneoDao torneoDao();

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS torneos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "nombre TEXT, " +
                    "deporte TEXT, " +
                    "modalidad TEXT, " +
                    "formato TEXT, " +
                    "fechaInicio TEXT, " +
                    "maxParticipantes INTEGER NOT NULL)");
        }
    };

    public static BaseDeDatos getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(), BaseDeDatos.class, "torneo.db").addMigrations(MIGRATION_1_2).build();
        }
        return INSTANCE;
    }
}
