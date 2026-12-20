package ma.emsi.neo.pilotage;

import ma.emsi.neo.assistant.ConversationDao;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.StatutConversation;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.ticket.TicketDao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TableauDeBordService {

    private final TicketDao ticketDao = new TicketDao();
    private final ConversationDao conversationDao = new ConversationDao();

    // On charge les tickets une seule fois, puis on compte en Java
    public List<Ticket> tousLesTickets() {
        return ticketDao.trouverTous();
    }

    // Ouvert = pas encore résolu, clôturé ou annulé
    public int compterOuverts(List<Ticket> tickets) {
        int nombre = 0;
        for (Ticket t : tickets) {
            if (!t.getStatut().isTermine()) {
                nombre++;
            }
        }
        return nombre;
    }

    // À affecter = NOUVEAU (pas encore de technicien)
    public int compterAAffecter(List<Ticket> tickets) {
        int nombre = 0;
        for (Ticket t : tickets) {
            if (t.getStatut() == StatutTicket.NOUVEAU) {
                nombre++;
            }
        }
        return nombre;
    }

    // isEnRetard existe déjà dans Ticket : échéance passée et pas terminé
    public List<Ticket> enRetard(List<Ticket> tickets) {
        List<Ticket> liste = new ArrayList<>();
        for (Ticket t : tickets) {
            if (t.isEnRetard()) {
                liste.add(t);
            }
        }
        return liste;
    }

    // Pour chaque catégorie : le nombre de tickets ouverts
    public Map<Categorie, Integer> ouvertsParCategorie(List<Ticket> tickets) {
        Map<Categorie, Integer> resultat = new LinkedHashMap<>();
        for (Ticket t : tickets) {
            if (!t.getStatut().isTermine()) {
                Categorie c = t.getCategorie();
                if (resultat.containsKey(c)) {
                    resultat.put(c, resultat.get(c) + 1);
                } else {
                    resultat.put(c, 1);
                }
            }
        }
        return resultat;
    }

    // Parmi les conversations terminées par une solution ou par un ticket :
    // le pourcentage résolu par l'assistant, sans ticket
    public int partResolusSansTicket() {
        int resolues = 0;
        int escaladees = 0;
        for (Conversation c : conversationDao.trouverTous()) {
            if (c.getStatut() == StatutConversation.RESOLUE) {
                resolues++;
            } else if (c.getStatut() == StatutConversation.ESCALADEE) {
                escaladees++;
            }
        }
        if (resolues + escaladees == 0) {
            return 0; // évite la division par zéro
        }
        return resolues * 100 / (resolues + escaladees);
    }
}