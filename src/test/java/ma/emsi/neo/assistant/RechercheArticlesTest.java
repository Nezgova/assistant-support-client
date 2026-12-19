package ma.emsi.neo.assistant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RechercheArticlesTest {

    @Test
    void gardeSeulementLesMotsUtiles() {
        assertEquals("imprimante*", RechercheArticles.motsUtiles("Bonjour, mon imprimante ne marche pas !"));
    }

    @Test
    void acceptePlurielEtTiret() {
        assertEquals("imprimante* wifi", RechercheArticles.motsUtiles("Les imprimantes sans Wi-Fi"));
    }

    @Test
    void neTrouveRienDansUnMessageSansSujet() {
        assertEquals("", RechercheArticles.motsUtiles("C'est fait, rien ne marche"));
    }

    /** Ces signes ont un sens spécial pour la recherche de la base : ils doivent disparaître. */
    @Test
    void retireLesSignesSpeciaux() {
        assertEquals("vpn bloqué*", RechercheArticles.motsUtiles("+vpn \"(bloqué*)\" @~<>"));
    }
}
