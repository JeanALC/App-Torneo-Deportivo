package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface JugadorDao {
    @Query("SELECT id, nombre FROM jugadores ORDER BY nombre, id")
    List<Competidor> competidores();
    @Insert
    void insertar(Jugador jugador);
    @Query("SELECT * FROM jugadores")
    List<Jugador> listar();
    @Query("SELECT * FROM jugadores WHERE id = :id")
    Jugador buscarPorId(int id);

    @Update
    int actualizar(Jugador jugador);
    @Delete
    void eliminar(Jugador jugador);
}
