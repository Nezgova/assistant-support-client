package ma.emsi.neo.tempsreel;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import ma.emsi.neo.assistant.AssistantEndpoint;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.MessageTicket;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.Dates;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// On réutilise LectureSession de Mohamed pour savoir qui est connecté
@ServerEndpoint(value = "/ws/tickets/{ticketId}", configurator = AssistantEndpoint.LectureSession.class)
public class TicketEndpoint {

    // Pour chaque ticket : les pages ouvertes sur ce ticket
    private static final Map<Long, Set<Session>> salles = new ConcurrentHashMap<>();

    private final DiscussionService service = new DiscussionService();
    private final ObjectMapper json = new ObjectMapper();

    @OnOpen
    public void ouvrir(Session session, @PathParam("ticketId") Long ticketId) throws IOException {
        Utilisateur utilisateur = (Utilisateur) session.getUserProperties().get("utilisateur");
        try {
            if (utilisateur == null) {
                throw new RegleMetierException("Non connecté");
            }
            // Vérifie l'accès et envoie les anciens messages
            List<MessageTicket> anciens = service.messages(ticketId, utilisateur);
            for (MessageTicket m : anciens) {
                envoyer(session, enJson(m));
            }
            // Ajoute cette page dans la salle du ticket
            salles.computeIfAbsent(ticketId, id -> ConcurrentHashMap.newKeySet()).add(session);
        } catch (RuntimeException e) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Accès refusé"));
        }
    }

    @OnMessage
    public void recevoir(String texte, Session session, @PathParam("ticketId") Long ticketId) throws IOException {
        Utilisateur utilisateur = (Utilisateur) session.getUserProperties().get("utilisateur");
        try {
            MessageTicket message = service.envoyer(ticketId, texte, utilisateur);
            String messageJson = enJson(message);
            // Envoie le message à toutes les pages ouvertes sur ce ticket
            for (Session autre : salles.get(ticketId)) {
                if (autre.isOpen()) {
                    envoyer(autre, messageJson);
                }
            }
        } catch (RegleMetierException e) {
            envoyer(session, json.createObjectNode().put("erreur", e.getMessage()).toString());
        }
    }

    @OnClose
    public void fermer(Session session, @PathParam("ticketId") Long ticketId) {
        Set<Session> salle = salles.get(ticketId);
        if (salle != null) {
            salle.remove(session);
        }
    }

    // Transforme un message en texte JSON pour le navigateur
    private String enJson(MessageTicket m) {
        return json.createObjectNode()
                .put("auteurId", m.getAuteur().getId())
                .put("auteur", m.getAuteur().getNomComplet())
                .put("initiales", m.getAuteur().getInitiales())
                .put("contenu", m.getContenu())
                .put("date", Dates.texte(m.getDateEnvoi()))
                .toString();
    }

    // synchronized : deux messages ne doivent pas partir en même temps sur la même page
    private void envoyer(Session session, String texte) throws IOException {
        synchronized (session) {
            session.getBasicRemote().sendText(texte);
        }
    }
}