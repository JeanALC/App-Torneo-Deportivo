package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PartidoDao {
    @Query("SELECT EXISTS(SELECT 1 FROM partidos WHERE jugador1Id = :jugadorId OR jugador2Id = :jugadorId)")
    boolean tieneJugador(int jugadorId);

    @Insert
    void insertar(Partido partido);
    @Query("SELECT * FROM partidos ORDER BY fecha ASC, hora ASC")
    List<Partido> listar();
    @Query("SELECT * FROM partidos WHERE torneoId = :torneoId ORDER BY fecha ASC, hora ASC")
    List<Partido> listarPorTorneo(int torneoId);
    @Query("SELECT * FROM partidos WHERE id = :id")
    Partido buscarPorId(int id);
    @Update
    void actualizar(Partido partido);
    @Delete
    void eliminar(Partido partido);
}