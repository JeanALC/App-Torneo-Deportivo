package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TorneoDao {
    @Insert
    void insertar(Torneo torneo);

    @Query("SELECT * FROM torneos ORDER BY id DESC")
    List<Torneo> listar();

    @Query("SELECT * FROM torneos WHERE id = :id")
    Torneo buscarPorId(int id);

    @Update
    void actualizar(Torneo torneo);

    @Delete
    void eliminar(Torneo torneo);
}
