package ma.emsi.neo.tempsreel;

import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.MessageTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.TicketService;

import java.util.List;

public class DiscussionService {

    private final MessageTicketDao dao = new MessageTicketDao();
    private final TicketService ticketService = new TicketService();

    // Les anciens messages. consulter refuse si l'utilisateur n'a pas accès au ticket.
    public List<MessageTicket> messages(Long ticketId, Utilisateur utilisateur) {
        ticketService.consulter(ticketId, utilisateur);
        return dao.duTicket(ticketId);
    }

    // Enregistre un nouveau message et le renvoie
    public MessageTicket envoyer(Long ticketId, String texte, Utilisateur utilisateur) {
        Ticket ticket = ticketService.consulter(ticketId, utilisateur);
        if (texte == null || texte.trim().isEmpty()) {
            throw new RegleMetierException("Le message est vide");
        }
        MessageTicket message = new MessageTicket();
        message.setTicket(ticket);
        message.setAuteur(utilisateur);
        message.setContenu(texte.trim());
        return dao.enregistrer(message);
    }
}