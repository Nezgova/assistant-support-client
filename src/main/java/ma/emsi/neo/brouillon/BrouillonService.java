package ma.emsi.neo.brouillon;

import ma.emsi.neo.assistant.ConversationDao;
import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.Emetteur;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.emsi.neo.assistant.ClientIA;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Impact;
import ma.emsi.neo.ticket.TicketDao;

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
        remplirAvecIA(ticket, messages);   // améliore le formulaire si l'IA répond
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
    // Demande à l'IA un titre, une description, une catégorie et un impact.
    // Si l'IA ne répond pas ou si son JSON est faux, on garde la version sans IA.
    private void remplirAvecIA(Ticket ticket, List<MessageChat> messages) {
        // Les catégories que l'IA a le droit de choisir
        List<Categorie> categories = new TicketDao().categoriesActives();
        String noms = "";
        for (Categorie categorie : categories) {
            noms = noms + categorie.getLibelle() + ", ";
        }

        String consigne = "Tu aides un employé à créer un ticket de support informatique. "
                + "Lis la conversation et réponds UNIQUEMENT avec un objet JSON, sans autre texte, de cette forme : "
                + "{\"titre\": \"...\", \"description\": \"...\", \"categorie\": \"...\", \"impact\": \"...\"}. "
                + "Le titre est court (moins de 100 caractères). "
                + "La description résume le problème et ce que l'employé a déjà essayé. "
                + "La catégorie est exactement une de celles-ci : " + noms
                + "L'impact est ENTREPRISE, SERVICE ou INDIVIDUEL.";

        try {
            String reponse = ClientIA.creer().generer(consigne, messages);

            // L'IA entoure parfois le JSON de texte : on garde ce qui est entre { et }
            int debut = reponse.indexOf("{");
            int fin = reponse.lastIndexOf("}");
            if (debut == -1 || fin == -1) {
                return; // pas de JSON : on garde la version sans IA
            }
            JsonNode json = new ObjectMapper().readTree(reponse.substring(debut, fin + 1));

            // Titre et description
            String titre = json.path("titre").asText("");
            String description = json.path("description").asText("");
            if (!titre.isBlank() && titre.length() <= 150) {
                ticket.setTitre(titre);
            }
            if (!description.isBlank()) {
                ticket.setDescription(description);
            }

            // Catégorie : on cherche celle qui a ce nom
            String nomCategorie = json.path("categorie").asText("");
            for (Categorie categorie : categories) {
                if (categorie.getLibelle().equals(nomCategorie)) {
                    ticket.setCategorie(categorie);
                }
            }

            // Impact : seulement si c'est une valeur connue
            String impact = json.path("impact").asText("");
            for (Impact valeur : Impact.values()) {
                if (valeur.name().equals(impact)) {
                    ticket.setImpact(valeur);
                }
            }
        } catch (Exception e) {
            // L'IA ne répond pas ou le JSON est faux : on garde la version sans IA
            System.getLogger(BrouillonService.class.getName())
                    .log(System.Logger.Level.WARNING, "Ticket prérempli sans IA", e);
        }
    }
}