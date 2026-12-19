package ma.emsi.neo.assistant;

import ma.emsi.neo.modele.MessageChat;

import java.util.List;

/** Fausse IA : permet de développer, de tester et de présenter sans Internet ni clé. */
public class ClientIASimule implements ClientIA {

    @Override
    public String generer(String consigne, List<MessageChat> messages) {
        return "Essayez les étapes des articles proposés. "
                + "Si le problème continue, vous pouvez créer un ticket.";
    }
}
