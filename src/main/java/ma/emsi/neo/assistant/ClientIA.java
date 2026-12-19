package ma.emsi.neo.assistant;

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
}
