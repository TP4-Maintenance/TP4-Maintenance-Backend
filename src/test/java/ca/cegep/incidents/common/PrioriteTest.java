package ca.cegep.incidents.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Test du bogue 8 : dépassement d'int dans le calcul du délai cible. */
class PrioriteTest {

    @ParameterizedTest
    @ValueSource(ints = {1_100_000_000, 1_500_000_000, Integer.MAX_VALUE})
    void haute_tresGrandNombreDHeures_resteAuPlafondDe4(int heures) {
        assertEquals(PlafondDelai.PLAFONDS_HAUTE, Priorite.HAUTE.delaiCible(heures));
    }

    @Test
    void integerMaxValue_atteintLePlafondPourChaquePriorite() {
        assertEquals(PlafondDelai.PLAFONDS_HAUTE, Priorite.HAUTE.delaiCible(Integer.MAX_VALUE));
        assertEquals(PlafondDelai.PLAFONDS_MOYENNE, Priorite.MOYENNE.delaiCible(Integer.MAX_VALUE));
        assertEquals(PlafondDelai.PLAFONDS_BASSE, Priorite.BASSE.delaiCible(Integer.MAX_VALUE));
    }

    @ParameterizedTest
    @CsvSource({
            "HAUTE, 1, 2",
            "HAUTE, 2, 4",
            "HAUTE, 3, 4",
            "MOYENNE, 10, 10",
            "MOYENNE, 30, 24",
            "BASSE, 10, 5",
            "BASSE, 200, 72"
    })
    void delaiCible_valeursNormales(Priorite priorite, int heures, int attendu) {
        assertEquals(attendu, priorite.delaiCible(heures));
    }

    @ParameterizedTest
    @EnumSource(Priorite.class)
    void delaiCible_heuresNulesOuNegatives_donne0(Priorite priorite) {
        assertEquals(0, priorite.delaiCible(0));
        assertEquals(0, priorite.delaiCible(-5));
    }
}