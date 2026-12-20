package ma.emsi.neo.tempsreel;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.MessageTicket;

import java.util.List;

public class MessageTicketDao extends GenericDao<MessageTicket> {

    public MessageTicketDao() {
        super(MessageTicket.class);
    }

    // Tous les messages d'un ticket, du plus ancien au plus récent
    public List<MessageTicket> duTicket(Long ticketId) {
        return JpaUtil.lire(em ->
                em.createQuery("select m from MessageTicket m where m.ticket.id = :id order by m.dateEnvoi, m.id", MessageTicket.class)
                        .setParameter("id", ticketId)
                        .getResultList());
    }
}