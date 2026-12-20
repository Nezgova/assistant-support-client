package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.ActionTicket;
import ma.emsi.neo.modele.HistoriqueTicket;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Les phrases de l'historique et les dates lisibles, sans base de données. */
class LigneHistoriqueTest {

    @Test
    void traduitLeStatutEnLibelle() {
        assertEquals("a passé le ticket à « En cours »",
                LigneHistorique.decrire(ligne(ActionTicket.CHANGEMENT_STATUT, "ASSIGNE", "EN_COURS")));
    }

    @Test
    void indiqueLAnciennePriorite() {
        assertEquals("a fixé la priorité à « Haute » (avant : Moyenne)",
                LigneHistorique.decrire(ligne(ActionTicket.CHANGEMENT_PRIORITE, "MOYENNE", "HAUTE")));
    }

    @Test
    void nommeLesTechniciensDUneReaffectation() {
        assertEquals("a réaffecté le ticket de Youssef Bennani à Nadia Idrissi",
                LigneHistorique.decrire(ligne(ActionTicket.REASSIGNATION, "Youssef Bennani", "Nadia Idrissi")));
    }

    @Test
    void ecritLeTempsEcoule() {
        LocalDateTime maintenant = LocalDateTime.of(2026, 12, 20, 12, 0);
        assertEquals("à l'instant", Dates.depuis(maintenant, maintenant));
        assertEquals("il y a 10 min", Dates.depuis(maintenant.minusMinutes(10), maintenant));
        assertEquals("il y a 3 h", Dates.depuis(maintenant.minusHours(3), maintenant));
        assertEquals("il y a 2 j", Dates.depuis(maintenant.minusDays(2), maintenant));
    }

    private static HistoriqueTicket ligne(ActionTicket action, String ancienne, String nouvelle) {
        HistoriqueTicket h = new HistoriqueTicket();
        h.setAction(action);
        h.setAncienneValeur(ancienne);
        h.setNouvelleValeur(nouvelle);
        return h;
    }
}
