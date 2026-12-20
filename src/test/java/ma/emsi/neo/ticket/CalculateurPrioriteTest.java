package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.Impact;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Urgence;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Les 9 cases de la matrice de la conception, section 3. */
class CalculateurPrioriteTest {

    @ParameterizedTest(name = "{0} × {1} = {2}")
    @CsvSource({
            "ENTREPRISE, HAUTE,   CRITIQUE",
            "ENTREPRISE, MOYENNE, HAUTE",
            "ENTREPRISE, BASSE,   MOYENNE",
            "SERVICE,    HAUTE,   HAUTE",
            "SERVICE,    MOYENNE, MOYENNE",
            "SERVICE,    BASSE,   BASSE",
            "INDIVIDUEL, HAUTE,   MOYENNE",
            "INDIVIDUEL, MOYENNE, BASSE",
            "INDIVIDUEL, BASSE,   BASSE"
    })
    void suitLaMatrice(Impact impact, Urgence urgence, Priorite attendue) {
        assertEquals(attendue, CalculateurPriorite.calculer(impact, urgence));
    }
}
