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

    @Query("SELECT MIN(fecha) FROM partidos WHERE torneoId = :torneoId")
    String primeraFecha(int torneoId);

    @Query("SELECT EXISTS(SELECT 1 FROM partidos WHERE torneoId = :torneoId)")
    boolean tienePartidos(int torneoId);

    @Insert
    long insertar(Partido partido);

    @Query("SELECT * FROM partidos WHERE estado = 'Programado' AND (avisoEnviado IS NULL OR avisoEnviado = 0)")
    List<Partido> pendientesDeAviso();
    @Query("SELECT * FROM partidos ORDER BY fecha ASC, hora ASC")
    List<Partido> listar();
    @Query("SELECT * FROM partidos WHERE torneoId = :torneoId ORDER BY fecha ASC, hora ASC")
    List<Partido> listarPorTorneo(int torneoId);
    @Query("SELECT * FROM partidos WHERE id = :id")
    Partido buscarPorId(int id);
    @Query("SELECT * FROM partidos WHERE estado = 'Finalizado' AND marcador1 IS NOT NULL AND marcador2 IS NOT NULL "
            + "AND (jugador1Id = :jugadorId OR jugador2Id = :jugadorId OR EXISTS "
            + "(SELECT 1 FROM integrantes WHERE jugadorId = :jugadorId AND equipoId IN (equipo1Id, equipo2Id))) "
            + "ORDER BY fecha DESC, hora DESC, id DESC")
    List<Partido> historial(int jugadorId);

    @Update
    void actualizar(Partido partido);
    @Delete
    void eliminar(Partido partido);
}