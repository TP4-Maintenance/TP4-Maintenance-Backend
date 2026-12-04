package ca.cegep.incidents.utils;

public class CalculerDelai {
    private static final int PLAFONDS_HAUTE = 4;
    private static final int PLAFONDS_MOYENNE = 24;
    private static final int PLAFONDS_BASSE = 72;

    public int haute(int delai) {
        return delai > PLAFONDS_HAUTE ? PLAFONDS_HAUTE : delai;
    }

    public int moyenne(int delai) {
        return delai > PLAFONDS_MOYENNE ? PLAFONDS_MOYENNE : delai;
    }

    public int basse(int delai) {
        return delai > PLAFONDS_BASSE ? PLAFONDS_BASSE : delai;
    }
}
