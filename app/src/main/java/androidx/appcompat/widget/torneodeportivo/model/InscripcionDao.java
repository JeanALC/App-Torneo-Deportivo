package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;
@Dao
public interface InscripcionDao {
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