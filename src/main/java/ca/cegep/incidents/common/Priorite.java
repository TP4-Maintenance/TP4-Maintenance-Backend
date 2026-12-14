package ca.cegep.incidents.common;

import java.util.function.LongUnaryOperator;
import static ca.cegep.incidents.common.PlafondDelai.*;

public enum Priorite {
    HAUTE(heures -> heures * 2, PLAFONDS_HAUTE),
    MOYENNE(heures -> heures, PLAFONDS_MOYENNE),
    BASSE(heures -> heures / 2, PLAFONDS_BASSE);

    private final LongUnaryOperator facteur;
    private final int plafond;

    Priorite(LongUnaryOperator facteur, int plafond) {
        this.facteur = facteur;
        this.plafond = plafond;
    }

    /** Délai cible en heures : facteur appliqué, puis plafonné. */
    public int delaiCible(int heuresEcoulees) {
        if (heuresEcoulees <= 0) {
            return 0;
        }
        return (int) Math.min(facteur.applyAsLong(heuresEcoulees), plafond);
    }
}