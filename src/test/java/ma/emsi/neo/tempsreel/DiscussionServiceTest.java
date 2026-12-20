package ma.emsi.neo.tempsreel;

import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscussionServiceTest {

    /** On peut écrire jusqu'à la clôture : un ticket résolu attend encore la réponse de l'employé. */
    @Test
    void discussionFermeeSeulementQuandLeTicketEstTermine() {
        for (StatutTicket statut : StatutTicket.values()) {
            Ticket ticket = new Ticket();
            ticket.setStatut(statut);
            boolean attendu = statut != StatutTicket.CLOTURE && statut != StatutTicket.ANNULE;
            assertEquals(attendu, DiscussionService.discussionOuverte(ticket), statut.name());
        }
    }
}
