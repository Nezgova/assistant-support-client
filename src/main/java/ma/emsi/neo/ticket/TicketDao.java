package ma.emsi.neo.ticket;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.HistoriqueTicket;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;

import java.util.List;

public class TicketDao extends GenericDao<Ticket> {

    public TicketDao() {
        super(Ticket.class);
    }

    /** RG-03 : vrai si la conversation a déjà donné un ticket. */
    public boolean existePourConversation(Long conversationId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select count(t) from Ticket t where t.conversation.id = :id", Long.class)
                .setParameter("id", conversationId)
                .getSingleResult()) > 0;
    }

    /** Historique d'un ticket, du plus ancien au plus récent. */
    public List<HistoriqueTicket> historique(Long ticketId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select h from HistoriqueTicket h where h.ticket.id = :id order by h.id", HistoriqueTicket.class)
                .setParameter("id", ticketId)
                .getResultList());
    }

    /** Tickets demandés par cet employé, du plus récent au plus ancien. */
    public List<Ticket> duDemandeur(Long utilisateurId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select t from Ticket t where t.demandeur.id = :id order by t.id desc", Ticket.class)
                .setParameter("id", utilisateurId)
                .getResultList());
    }

    /** Tickets affectés à ce technicien, du plus récent au plus ancien. */
    public List<Ticket> duTechnicien(Long utilisateurId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select t from Ticket t where t.technicien.id = :id order by t.id desc", Ticket.class)
                .setParameter("id", utilisateurId)
                .getResultList());
    }

    public List<Ticket> parStatut(StatutTicket statut) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select t from Ticket t where t.statut = :statut order by t.id", Ticket.class)
                .setParameter("statut", statut)
                .getResultList());
    }

    public List<Ticket> saufStatut(StatutTicket statut) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select t from Ticket t where t.statut <> :statut order by t.id desc", Ticket.class)
                .setParameter("statut", statut)
                .getResultList());
    }

    /** Techniciens actifs, par nom. */
    public List<Utilisateur> techniciensActifs() {
        return JpaUtil.lire(em -> em.createQuery(
                        "select u from Utilisateur u where u.role = :role and u.actif = true order by u.prenom, u.nom",
                        Utilisateur.class)
                .setParameter("role", Role.TECHNICIEN)
                .getResultList());
    }

    /** Nombre de tickets en cours de traitement pour un technicien : assignés, en cours ou en attente. */
    public long enCours(Long technicienId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select count(t) from Ticket t where t.technicien.id = :id and t.statut in :statuts", Long.class)
                .setParameter("id", technicienId)
                .setParameter("statuts", List.of(StatutTicket.ASSIGNE, StatutTicket.EN_COURS, StatutTicket.EN_ATTENTE))
                .getSingleResult());
    }

    /** Catégories proposées dans le formulaire de création. */
    public List<Categorie> categoriesActives() {
        return JpaUtil.lire(em -> em.createQuery(
                        "select c from Categorie c where c.active = true order by c.libelle", Categorie.class)
                .getResultList());
    }

    public Categorie categorie(Long id) {
        return JpaUtil.lire(em -> em.find(Categorie.class, id));
    }
}
