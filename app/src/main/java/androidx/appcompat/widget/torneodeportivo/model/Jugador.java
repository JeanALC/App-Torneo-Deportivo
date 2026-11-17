package androidx.appcompat.widget.torneodeportivo.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "jugadores")
public class Jugador {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nombre;
    private String correo;
    private String posicion;
    private boolean capitan;
    private boolean disponible;

    public Jugador(String nombre, String correo, String posicion, boolean capitan, boolean disponible) {
        this.nombre = nombre;
        this.correo = correo;
        this.posicion = posicion;
        this.capitan = capitan;
        this.disponible = disponible;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPosicion() {
        return posicion;
    }

    public void setPosicion(String posicion) {
        this.posicion = posicion;
    }

    public boolean isCapitan() {
        return capitan;
    }

    public void setCapitan(boolean capitan) {
        this.capitan = capitan;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
