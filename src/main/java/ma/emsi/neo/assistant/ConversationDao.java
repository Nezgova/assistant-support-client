package ma.emsi.neo.assistant;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.StatutConversation;

import java.time.LocalDateTime;
import java.util.List;

public class ConversationDao extends GenericDao<Conversation> {

    public ConversationDao() {
        super(Conversation.class);
    }

    /** Messages d'une conversation, du plus ancien au plus récent. */
    public List<MessageChat> messages(Long conversationId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select m from MessageChat m where m.conversation.id = :id order by m.id", MessageChat.class)
                .setParameter("id", conversationId)
                .getResultList());
    }

    /** Renvoie null si l'employé n'a pas de conversation en cours. */
    public Conversation trouverOuverte(Long utilisateurId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select c from Conversation c where c.utilisateur.id = :id and c.statut = :statut order by c.id desc",
                        Conversation.class)
                .setParameter("id", utilisateurId)
                .setParameter("statut", StatutConversation.OUVERTE)
                .setMaxResults(1)
                .getResultStream().findFirst().orElse(null));
    }

    /** Les 8 dernières conversations, chacune représentée par son premier message, qui sert de titre. */
    public List<MessageChat> historique(Long utilisateurId) {
        return JpaUtil.lire(em -> em.createQuery("""
                        select m from MessageChat m
                        where m.conversation.utilisateur.id = :id
                          and m.id = (select min(premier.id) from MessageChat premier
                                      where premier.conversation = m.conversation)
                        order by m.conversation.id desc""", MessageChat.class)
                .setParameter("id", utilisateurId)
                .setMaxResults(8)
                .getResultList());
    }

    /** Ajoute une conversation et ferme celle qui était en cours : un employé n'en a qu'une ouverte à la fois. */
    public Conversation remplacerOuverte(Conversation nouvelle) {
        return JpaUtil.ecrire(em -> {
            em.createQuery("""
                            update Conversation c set c.statut = :abandonnee, c.dateFin = :maintenant
                            where c.utilisateur.id = :id and c.statut = :ouverte""")
                    .setParameter("abandonnee", StatutConversation.ABANDONNEE)
                    .setParameter("ouverte", StatutConversation.OUVERTE)
                    .setParameter("maintenant", LocalDateTime.now())
                    .setParameter("id", nouvelle.getUtilisateur().getId())
                    .executeUpdate();
            return em.merge(nouvelle);
        });
    }
}
