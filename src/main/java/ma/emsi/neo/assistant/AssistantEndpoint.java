package ma.emsi.neo.assistant;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

/**
 * WebSocket du chatbot : le navigateur envoie un texte, le serveur renvoie la réponse en JSON.
 * Tomcat crée un objet par connexion, donc par page ouverte.
 */
@ServerEndpoint(value = "/ws/assistant/{conversationId}", configurator = AssistantEndpoint.LectureSession.class)
public class AssistantEndpoint {

    private static final System.Logger JOURNAL = System.getLogger(AssistantEndpoint.class.getName());

    private final AssistantService service = new AssistantService();
    private final ObjectMapper json = new ObjectMapper();

    @OnOpen
    public void ouvrir(Session session, @PathParam("conversationId") Long conversationId) throws IOException {
        Utilisateur utilisateur = (Utilisateur) session.getUserProperties().get("utilisateur");
        try {
            if (utilisateur == null) {
                throw new AccesRefuseException();
            }
            service.consulter(conversationId, utilisateur); // refuse la conversation d'un autre
        } catch (AccesRefuseException e) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Accès refusé"));
        }
    }

    /** La valeur renvoyée est envoyée au navigateur. */
    @OnMessage
    public String recevoir(String texte, Session session, @PathParam("conversationId") Long conversationId) {
        Utilisateur utilisateur = (Utilisateur) session.getUserProperties().get("utilisateur");
        try {
            return enJson(service.repondre(conversationId, texte, utilisateur));
        } catch (RegleMetierException | AccesRefuseException e) {
            return erreurEnJson(e.getMessage());
        } catch (RuntimeException e) {
            // Sans ce filet, la connexion se fermerait et l'employé ne verrait rien.
            JOURNAL.log(System.Logger.Level.ERROR, "Réponse impossible", e);
            return erreurEnJson("Le message n'a pas pu être traité. Réessayez dans un instant.");
        }
    }

    private String enJson(MessageChat message) {
        ObjectNode objet = json.createObjectNode().put("contenu", message.getContenu());
        ArrayNode articles = objet.putArray("articles");
        for (Article article : message.getArticles()) {
            articles.addObject().put("titre", article.getTitre()).put("solution", article.getSolution());
        }
        return objet.toString();
    }

    private String erreurEnJson(String message) {
        return json.createObjectNode().put("erreur", message).toString();
    }

    /** Un WebSocket n'a pas accès à la session web : on y copie l'utilisateur à l'ouverture. */
    public static class LectureSession extends ServerEndpointConfig.Configurator {

        @Override
        public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest requete, HandshakeResponse reponse) {
            HttpSession session = (HttpSession) requete.getHttpSession();
            if (session != null && session.getAttribute("utilisateur") != null) {
                config.getUserProperties().put("utilisateur", session.getAttribute("utilisateur"));
            }
        }
    }
}
