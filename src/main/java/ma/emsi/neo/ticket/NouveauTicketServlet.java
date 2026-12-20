package ma.emsi.neo.ticket;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Impact;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

/** Création d'un ticket par l'employé, depuis une conversation avec l'assistant (maquette 3). */
@WebServlet("/tickets/nouveau")
public class NouveauTicketServlet extends HttpServlet {

    private final TicketService service = new TicketService();

    /** Formulaire vide en attendant BrouillonService.proposer, qui le préremplira (tâche 10). */
    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        afficher(requete, reponse, utilisateur, new Ticket(), false);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        // Le demandeur n'est pas lu dans le formulaire : le service prend celui de la conversation (RG-02).
        Ticket formulaire = service.formulaire(Pages.nombre(requete, "conversation"), Pages.nombre(requete, "categorie"));
        formulaire.setTitre(requete.getParameter("titre"));
        formulaire.setDescription(requete.getParameter("description"));
        formulaire.setImpact(impact(requete.getParameter("impact")));
        boolean travailBloque = requete.getParameter("bloque") != null;
        try {
            Ticket ticket = service.creer(formulaire, travailBloque, utilisateur);
            Pages.annoncer(requete, "Ticket envoyé. Le manager va l'affecter à un technicien.");
            reponse.sendRedirect(requete.getContextPath() + "/tickets/detail?id=" + ticket.getId());
        } catch (RegleMetierException e) {
            // On réaffiche le formulaire avec ce que l'employé a saisi.
            requete.setAttribute("erreur", e.getMessage());
            afficher(requete, reponse, utilisateur, formulaire, travailBloque);
        }
    }

    private void afficher(HttpServletRequest requete, HttpServletResponse reponse, Utilisateur utilisateur,
                          Ticket formulaire, boolean travailBloque) throws ServletException, IOException {
        // categories vérifie aussi que l'utilisateur est un employé.
        requete.setAttribute("categories", service.categories(utilisateur));
        requete.setAttribute("impacts", Impact.values());
        requete.setAttribute("conversationId", Pages.nombre(requete, "conversation"));
        requete.setAttribute("formulaire", formulaire);
        requete.setAttribute("bloque", travailBloque);
        requete.getRequestDispatcher("/WEB-INF/vues/ticket-nouveau.jsp").forward(requete, reponse);
    }

    private static Impact impact(String valeur) {
        try {
            return valeur == null ? null : Impact.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
