package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface EquipoDao {
    @Insert
    long insertar(Equipo equipo);

    @Insert
    void insertar(Integrante integrante);

    @Insert
    void inscribir(InscripcionEquipo inscripcion);

    @Query("SELECT id, nombre FROM equipos ORDER BY nombre, id")
    List<Competidor> listar();

    @Query("SELECT nombre FROM equipos WHERE id = :id")
    String nombre(int id);

    @Query("SELECT jugadores.* FROM jugadores JOIN integrantes ON jugadores.id = integrantes.jugadorId "
            + "WHERE equipoId = :equipoId ORDER BY nombre, id")
    List<Jugador> integrantes(int equipoId);

    @Query("SELECT EXISTS(SELECT 1 FROM integrantes WHERE equipoId = :equipoId AND jugadorId = :jugadorId)")
    boolean esIntegrante(int equipoId, int jugadorId);

    @Query("SELECT EXISTS(SELECT 1 FROM integrantes WHERE jugadorId = :jugadorId)")
    boolean contieneJugador(int jugadorId);

    @Query("SELECT EXISTS(SELECT 1 FROM integrantes nuevos JOIN integrantes inscritos "
            + "ON nuevos.jugadorId = inscritos.jugadorId JOIN inscripciones_equipos i "
            + "ON inscritos.equipoId = i.equipoId WHERE nuevos.equipoId = :equipoId AND i.torneoId = :torneoId)")
    boolean comparteIntegrantes(int torneoId, int equipoId);

    @Query("SELECT id, nombre FROM equipos JOIN inscripciones_equipos ON equipos.id = equipoId "
            + "WHERE torneoId = :torneoId ORDER BY nombre, id")
    List<Competidor> inscritos(int torneoId);

    @Query("SELECT COUNT(*) FROM inscripciones_equipos WHERE torneoId = :torneoId")
    int contarInscritos(int torneoId);

    @Query("SELECT EXISTS(SELECT 1 FROM inscripciones_equipos WHERE torneoId = :torneoId AND equipoId = :equipoId)")
    boolean estaInscrito(int torneoId, int equipoId);
}
