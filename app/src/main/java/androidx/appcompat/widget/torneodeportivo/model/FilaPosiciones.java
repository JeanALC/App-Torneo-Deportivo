package androidx.appcompat.widget.torneodeportivo.model;

public class FilaPosiciones {
    public final Competidor competidor;
    public int ganados, empatados, perdidos, favor, contra, puntos;

    public FilaPosiciones(Competidor competidor) {
        this.competidor = competidor;
    }

    public void sumar(int a, int b, ReglasCompetencia reglas) {
        favor += a;
        contra += b;
        puntos += reglas.puntos(a, b);
        if (a > b) {
            ganados++;
        } else if (a == b) {
            empatados++;
        } else {
            perdidos++;
        }
    }

    public int jugados() {
        return ganados + empatados + perdidos;
    }

    public int diferencia() {
        return favor - contra;
    }
}
