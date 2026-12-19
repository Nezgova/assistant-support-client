package ma.emsi.neo.modele;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketTest {

    @Test
    void unTicketOuvertApresSonEcheanceEstEnRetard() {
        Ticket ticket = new Ticket();
        ticket.setDateEcheance(LocalDateTime.now().minusHours(1));
        assertTrue(ticket.isEnRetard());
    }

    @Test
    void unTicketResoluNEstJamaisEnRetard() {
        Ticket ticket = new Ticket();
        ticket.setDateEcheance(LocalDateTime.now().minusHours(1));
        ticket.setStatut(StatutTicket.RESOLU);
        assertFalse(ticket.isEnRetard());
    }

    @Test
    void unTicketSansEcheanceNEstPasEnRetard() {
        assertFalse(new Ticket().isEnRetard());
    }
}
