package ma.emsi.neo.ticket;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;
import java.util.List;

/**
 * Liste des tickets. Employé : ses demandes. Technicien : ses tickets à traiter.
 * Manager : les tickets à affecter (maquette 4), puis tous les autres.
 * Filtres (tâche 13) : ?q= texte, ?statut=, ?priorite=, ?retard=1. Ils ne touchent pas la liste « à affecter ».
 */
@WebServlet("/tickets")
public class TicketServlet extends HttpServlet {

    private final TicketService service = new TicketService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        Pages.lireMessages(requete);
        FiltreTickets filtre = FiltreTickets.lire(requete.getParameter("q"), requete.getParameter("statut"),
                requete.getParameter("priorite"), requete.getParameter("retard"));
        requete.setAttribute("filtre", filtre);
        requete.setAttribute("statutsFiltre", TicketService.statutsFiltrables(utilisateur));
        requete.setAttribute("prioritesFiltre", Priorite.values());
        requete.setAttribute("tickets", service.mesTickets(utilisateur, filtre));

        if (utilisateur.getRole() != Role.MANAGER) {
            requete.getRequestDispatcher("/WEB-INF/vues/tickets.jsp").forward(requete, reponse);
            return;
        }
        List<Ticket> aAffecter = service.aAffecter(utilisateur);
        requete.setAttribute("aAffecter", aAffecter);
        requete.setAttribute("choisi", choisir(aAffecter, Pages.nombre(requete, "id")));
        requete.setAttribute("techniciens", service.techniciens(utilisateur));
        requete.setAttribute("priorites", Priorite.values());
        requete.getRequestDispatcher("/WEB-INF/vues/tickets-a-affecter.jsp").forward(requete, reponse);
    }

    /** Le ticket demandé avec ?id=, sinon le premier de la liste (le plus prioritaire). */
    private Ticket choisir(List<Ticket> aAffecter, Long id) {
        return aAffecter.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(aAffecter.isEmpty() ? null : aAffecter.get(0));
    }
}
