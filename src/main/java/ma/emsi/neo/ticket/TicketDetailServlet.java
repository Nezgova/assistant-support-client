package ma.emsi.neo.ticket;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

/** Détail d'un ticket (maquette 5) : avancement, actions selon le rôle, historique. */
@WebServlet("/tickets/detail")
public class TicketDetailServlet extends HttpServlet {

    private final TicketService service = new TicketService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        Long id = Pages.nombre(requete, "id");
        if (id == null) {
            reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Pages.lireMessages(requete);
        // consulter lance AccesRefuseException si l'utilisateur n'a pas le droit de voir ce ticket (RG-08, RG-09).
        requete.setAttribute("ticket", service.consulter(id, utilisateur));
        requete.setAttribute("historique", service.historiqueLisible(id, utilisateur));
        requete.setAttribute("echange", service.echange(id, utilisateur));
        if (utilisateur.getRole() == Role.MANAGER) {
            requete.setAttribute("techniciens", service.techniciens(utilisateur));
            requete.setAttribute("priorites", Priorite.values());
        }
        requete.getRequestDispatcher("/WEB-INF/vues/ticket-detail.jsp").forward(requete, reponse);
    }
}
