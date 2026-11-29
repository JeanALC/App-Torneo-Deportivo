package androidx.appcompat.widget.torneodeportivo.model;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {Jugador.class, Torneo.class, Inscripcion.class, Partido.class,
                Equipo.class, Integrante.class, InscripcionEquipo.class},
        version = 6,
        exportSchema = false
)

public abstract class BaseDeDatos extends RoomDatabase {
    private static BaseDeDatos INSTANCE;
    public abstract JugadorDao jugadorDao();
    public abstract TorneoDao torneoDao();
    public abstract InscripcionDao inscripcionDao();
    public abstract PartidoDao partidoDao();
    public abstract EquipoDao equipoDao();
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

    private static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE equipos (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT)");
            database.execSQL("CREATE TABLE integrantes (equipoId INTEGER NOT NULL, jugadorId INTEGER NOT NULL, "
                    + "PRIMARY KEY(equipoId, jugadorId), FOREIGN KEY(equipoId) REFERENCES equipos(id), "
                    + "FOREIGN KEY(jugadorId) REFERENCES jugadores(id))");
            database.execSQL("CREATE INDEX index_integrantes_jugadorId ON integrantes(jugadorId)");
            database.execSQL("CREATE TABLE inscripciones_equipos (torneoId INTEGER NOT NULL, equipoId INTEGER NOT NULL, "
                    + "PRIMARY KEY(torneoId, equipoId), FOREIGN KEY(torneoId) REFERENCES torneos(id), "
                    + "FOREIGN KEY(equipoId) REFERENCES equipos(id))");
            database.execSQL("CREATE INDEX index_inscripciones_equipos_equipoId ON inscripciones_equipos(equipoId)");
            database.execSQL("ALTER TABLE partidos ADD COLUMN equipo1Id INTEGER");
            database.execSQL("ALTER TABLE partidos ADD COLUMN equipo2Id INTEGER");
            database.execSQL("ALTER TABLE partidos ADD COLUMN marcador1 INTEGER");
            database.execSQL("ALTER TABLE partidos ADD COLUMN marcador2 INTEGER");
            database.execSQL("ALTER TABLE partidos ADD COLUMN avisoEnviado INTEGER");
        }
    };

    public static synchronized BaseDeDatos getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            BaseDeDatos.class,
                            "torneo.db"
                    ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6).build();
        }

        return INSTANCE;
    }
}