package androidx.appcompat.widget.torneodeportivo.model;

import java.util.Comparator;

public enum ReglasCompetencia {
    FUTBOL, BASQUET, VOLEY, GENERAL;

    public static ReglasCompetencia para(String deporte) {
        if ("Fútbol".equals(deporte)) return FUTBOL;
        if ("Básquetbol".equals(deporte)) return BASQUET;
        if ("Vóley".equals(deporte)) return VOLEY;
        return GENERAL;
    }

    public String validar(int a, int b) {
        if (a < 0 || b < 0 || a > 999 || b > 999) {
            return "Ingresa dos marcadores entre 0 y 999";
        }
        if (this == BASQUET && a == b) {
            return "En básquet el marcador final debe tener un ganador";
        }
        if (this == VOLEY && (Math.max(a, b) != 3 || Math.min(a, b) >= 3)) {
            return "Ingresa un resultado en sets de 3–0, 3–1 o 3–2";
        }
        return null;
    }

    public int puntos(int favor, int contra) {
        switch (this) {
            case BASQUET:
                return favor > contra ? 2 : 1;
            case VOLEY:
                return favor == 3 ? (contra == 2 ? 2 : 3) : (favor == 2 ? 1 : 0);
            default:
                return favor > contra ? 3 : (favor == contra ? 1 : 0);
        }
    }

    public Comparator<FilaPosiciones> orden() {
        Comparator<FilaPosiciones> puntos = Comparator.comparingInt(f -> f.puntos);
        if (this == VOLEY) {
            // Liga local: primero victorias, luego puntos y diferencia de sets.
            return Comparator.comparingInt((FilaPosiciones f) -> f.ganados)
                    .thenComparing(puntos).thenComparingInt(FilaPosiciones::diferencia)
                    .thenComparingInt(f -> f.favor).reversed();
        }
        return puntos.thenComparingInt(FilaPosiciones::diferencia)
                .thenComparingInt(f -> f.favor).reversed();
    }

    public String descripcion() {
        switch (this) {
            case BASQUET:
                return "2 puntos por victoria y 1 por derrota. Desempates por diferencia y tantos a favor.";
            case VOLEY:
                return "Al mejor de 5 sets. Orden por victorias, puntos, diferencia de sets y sets a favor. "
                        + "3 puntos al ganador por 3–0 o 3–1, y 2 y 1 en un 3–2.";
            default:
                return "3 puntos por victoria, 1 por empate y 0 por derrota. "
                        + "Desempates por diferencia y tantos a favor.";
        }
    }
}
