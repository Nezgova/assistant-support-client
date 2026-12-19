package ma.emsi.neo.assistant;

import ma.emsi.neo.commun.Config;
import ma.emsi.neo.modele.MessageChat;

import java.util.List;

/**
 * Ce que l'application attend d'une IA.
 * Grâce à cette interface, le reste du code ne change pas,
 * que la réponse vienne de Gemini ou de la version simulée.
 */
public interface ClientIA {

    /**
     * @param consigne ce que l'IA doit faire, avec les articles trouvés
     * @param messages la conversation, du plus ancien au plus récent
     * @throws IAException si l'IA ne répond pas
     */
    String generer(String consigne, List<MessageChat> messages) throws IAException;

    /** Choisit la version indiquée par ia.mode dans la configuration. */
    static ClientIA creer() {
        return "gemini".equals(Config.get("ia.mode")) ? new ClientIAGemini() : new ClientIASimule();
    }
}
