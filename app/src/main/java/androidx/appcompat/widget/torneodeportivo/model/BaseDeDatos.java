package androidx.appcompat.widget.torneodeportivo.model;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {Jugador.class, Torneo.class, Inscripcion.class, Partido.class},
        version = 5,
        exportSchema = false
)

public abstract class BaseDeDatos extends RoomDatabase {
    private static BaseDeDatos INSTANCE;
    public abstract JugadorDao jugadorDao();
    public abstract TorneoDao torneoDao();
    public abstract InscripcionDao inscripcionDao();
    public abstract PartidoDao partidoDao();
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

    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS partidos (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "torneoId INTEGER NOT NULL, " +
                    "jugador1Id INTEGER NOT NULL, " +
                    "jugador2Id INTEGER NOT NULL, " +
                    "fecha TEXT, " +
                    "hora TEXT, " +
                    "estado TEXT)");
        }
    };

    private static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("UPDATE partidos SET fecha = printf('%04d-%02d-%02d', " +
                    "substr(fecha, length(fecha) - 3), " +
                    "substr(fecha, instr(fecha, '/') + 1, length(fecha) - instr(fecha, '/') - 5), " +
                    "substr(fecha, 1, instr(fecha, '/') - 1)) WHERE instr(fecha, '/') > 0");
        }
    };

    public static synchronized BaseDeDatos getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            BaseDeDatos.class,
                            "torneo.db"
                    ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build();
        }

        return INSTANCE;
    }
}