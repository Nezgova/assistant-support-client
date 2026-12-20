package ma.emsi.neo.brouillon;

import ma.emsi.neo.assistant.ConversationDao;
import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.Emetteur;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;

import java.util.List;

// Prépare le formulaire du ticket à partir de la conversation avec l'assistant
public class BrouillonService {

    private ConversationDao conversations = new ConversationDao();

    public Ticket proposer(Long conversationId, Utilisateur employe) {
        Ticket ticket = new Ticket();

        // Pas de conversation : formulaire vide
        if (conversationId == null) {
            return ticket;
        }

        // La conversation doit appartenir à cet employé
        Conversation conversation = conversations.trouver(conversationId);
        if (conversation == null || !conversation.getUtilisateur().getId().equals(employe.getId())) {
            throw new AccesRefuseException();
        }
        ticket.setConversation(conversation);

        List<MessageChat> messages = conversations.messages(conversationId);
        remplirSansIA(ticket, messages);
        return ticket;
    }

    // Titre = premier message de l'employé, description = tous ses messages
    private void remplirSansIA(Ticket ticket, List<MessageChat> messages) {
        String titre = "";
        String description = "";

        for (MessageChat message : messages) {
            if (message.getEmetteur() == Emetteur.EMPLOYE) {
                if (titre.isEmpty()) {
                    titre = message.getContenu();
                }
                description = description + message.getContenu() + "\n";
            }
        }

        // Le titre fait 150 caractères au maximum dans la base
        if (titre.length() > 150) {
            titre = titre.substring(0, 150);
        }

        ticket.setTitre(titre);
        ticket.setDescription(description.trim());
    }
}