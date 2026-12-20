package ma.emsi.neo.ticket;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

/**
 * Toutes les actions sur un ticket, en POST uniquement.
 * Le service vérifie le rôle et le statut : un bouton caché ne suffit pas à protéger une action.
 */
@WebServlet("/tickets/action")
public class TicketActionServlet extends HttpServlet {

    private final TicketService service = new TicketService();

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        Long id = Pages.nombre(requete, "id");
        if (id == null) {
            reponse.sendRedirect(requete.getContextPath() + "/");
            return;
        }
        try {
            Pages.annoncer(requete, executer(requete.getParameter("action"), id, requete, utilisateur));
        } catch (RegleMetierException e) {
            Pages.signalerErreur(requete, e.getMessage());
        }
        reponse.sendRedirect(retour(requete, id));
    }

    /** Appelle le service et renvoie le message de confirmation. */
    private String executer(String action, Long id, HttpServletRequest requete, Utilisateur u) {
        switch (action == null ? "" : action) {
            case "affecter" -> {
                service.affecter(id, Pages.nombre(requete, "technicien"), priorite(requete.getParameter("priorite")), u);
                return "Ticket affecté.";
            }
            case "commencer" -> {
                service.changerStatut(id, StatutTicket.EN_COURS, u);
                return "Ticket en cours de traitement.";
            }
            case "attente" -> {
                service.changerStatut(id, StatutTicket.EN_ATTENTE, u);
                return "Ticket mis en attente.";
            }
            case "resoudre" -> {
                service.resoudre(id, requete.getParameter("solution"), u);
                return "Ticket résolu. Le demandeur doit maintenant confirmer la solution.";
            }
            case "confirmer" -> {
                service.confirmer(id, u);
                return "Merci ! Le ticket est clôturé.";
            }
            case "refuser" -> {
                service.refuser(id, u);
                return "Le ticket retourne au technicien.";
            }
            case "annuler" -> {
                service.annuler(id, u);
                return "Ticket annulé.";
            }
            default -> throw new RegleMetierException("Action inconnue.");
        }
    }

    /** Depuis la liste du manager, on y revient ; sinon on revient au détail du ticket. */
    private String retour(HttpServletRequest requete, Long id) {
        String racine = requete.getContextPath();
        return "liste".equals(requete.getParameter("retour")) ? racine + "/tickets" : racine + "/tickets/detail?id=" + id;
    }

    private static Priorite priorite(String valeur) {
        try {
            return valeur == null || valeur.isBlank() ? null : Priorite.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
