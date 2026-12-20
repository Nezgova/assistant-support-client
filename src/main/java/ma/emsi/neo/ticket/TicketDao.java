package ma.emsi.neo.ticket;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.HistoriqueTicket;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;

import java.time.LocalDateTime;
import java.util.ArrayList;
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

    // ---------- Recherche et filtres (tâche 13) ----------

    /**
     * Les tickets que cet utilisateur voit dans sa liste (comme TicketService.mesTickets), réduits par les filtres.
     * Du plus récent au plus ancien.
     */
    public List<Ticket> rechercher(Utilisateur u, FiltreTickets filtre) {
        String jpql = requeteRecherche(u.getRole(), filtre);
        return JpaUtil.lire(em -> {
            var requete = em.createQuery(jpql, Ticket.class);
            if (u.getRole() != Role.MANAGER) {
                requete.setParameter("utilisateur", u.getId());
            } else {
                requete.setParameter("nouveau", StatutTicket.NOUVEAU);
            }
            if (filtre.texte() != null) {
                requete.setParameter("motif", filtre.motif());
            }
            if (filtre.numero() != null) {
                requete.setParameter("numero", filtre.numero());
            }
            if (filtre.statut() != null) {
                requete.setParameter("statut", filtre.statut());
            }
            if (filtre.priorite() != null) {
                requete.setParameter("priorite", filtre.priorite());
            }
            if (filtre.enRetard()) {
                requete.setParameter("maintenant", LocalDateTime.now());
                requete.setParameter("termines", List.of(StatutTicket.RESOLU, StatutTicket.CLOTURE, StatutTicket.ANNULE));
            }
            return requete.getResultList();
        });
    }

    /**
     * La requête JPQL de rechercher, construite selon le rôle et les filtres choisis.
     * Le texte est cherché dans le titre, la description, le nom du demandeur et celui du technicien, ou comme numéro de ticket.
     * Le technicien est en left join : un ticket sans technicien doit rester dans la liste.
     * « En retard » reprend la règle de Ticket.isEnRetard : échéance dépassée et ticket pas terminé.
     */
    static String requeteRecherche(Role role, FiltreTickets filtre) {
        List<String> conditions = new ArrayList<>();
        conditions.add(switch (role) {
            case EMPLOYE -> "t.demandeur.id = :utilisateur";
            case TECHNICIEN -> "t.technicien.id = :utilisateur";
            case MANAGER -> "t.statut <> :nouveau";
        });
        if (filtre.texte() != null) {
            String texte = "lower(t.titre) like :motif escape '!'"
                    + " or lower(t.description) like :motif escape '!'"
                    + " or lower(concat(d.prenom, ' ', d.nom)) like :motif escape '!'"
                    + " or lower(concat(tc.prenom, ' ', tc.nom)) like :motif escape '!'";
            if (filtre.numero() != null) {
                texte += " or t.id = :numero";
            }
            conditions.add("(" + texte + ")");
        }
        if (filtre.statut() != null) {
            conditions.add("t.statut = :statut");
        }
        if (filtre.priorite() != null) {
            conditions.add("t.priorite = :priorite");
        }
        if (filtre.enRetard()) {
            conditions.add("t.dateEcheance < :maintenant and t.statut not in :termines");
        }
        return "select t from Ticket t join t.demandeur d left join t.technicien tc where " + String.join(" and ", conditions) + " order by t.id desc";
    }
}
