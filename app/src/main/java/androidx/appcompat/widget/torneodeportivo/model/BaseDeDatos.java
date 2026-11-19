package androidx.appcompat.widget.torneodeportivo.model;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {Jugador.class, Torneo.class, Inscripcion.class},
        version = 3,
        exportSchema = false
)
public abstract class BaseDeDatos extends RoomDatabase {
    private static BaseDeDatos INSTANCE;
    public abstract JugadorDao jugadorDao();
    public abstract TorneoDao torneoDao();
    public abstract InscripcionDao inscripcionDao();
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

    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS inscripciones (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "torneoId INTEGER NOT NULL, " +
                    "jugadorId INTEGER NOT NULL)");
        }
    };

    public static BaseDeDatos getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            BaseDeDatos.class,
                            "torneo.db"
                    ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build();
        }

        return INSTANCE;
    }
}