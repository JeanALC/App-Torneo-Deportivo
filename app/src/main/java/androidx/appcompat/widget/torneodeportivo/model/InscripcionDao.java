package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;
@Dao
public interface InscripcionDao {
    @Query("SELECT jugadores.id, jugadores.nombre FROM jugadores JOIN inscripciones "
            + "ON jugadores.id = inscripciones.jugadorId WHERE torneoId = :torneoId ORDER BY nombre, jugadores.id")
    List<Competidor> competidores(int torneoId);
    @Query("SELECT EXISTS(SELECT 1 FROM inscripciones WHERE jugadorId = :jugadorId)")
    boolean tieneJugador(int jugadorId);

    @Insert
    void insertar(Inscripcion inscripcion);
    @Query("SELECT * FROM inscripciones WHERE torneoId = :torneoId")
    List<Inscripcion> listarPorTorneo(int torneoId);
    @Query("SELECT COUNT(*) FROM inscripciones WHERE torneoId = :torneoId")
    int contarInscritos(int torneoId);
    @Query("SELECT COUNT(*) FROM inscripciones WHERE torneoId = :torneoId AND jugadorId = :jugadorId")
    int verificarInscripcion(int torneoId, int jugadorId);
    @Query("SELECT jugadores.* FROM jugadores INNER JOIN inscripciones ON jugadores.id = inscripciones.jugadorId WHERE inscripciones.torneoId = :torneoId")
    List<Jugador> listarJugadoresInscritos(int torneoId);
}