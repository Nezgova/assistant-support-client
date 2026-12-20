package ma.emsi.neo.pilotage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.TicketService;

import java.io.IOException;
import java.util.List;

// Réservé au manager : ConnexionFiltre bloque déjà /tableau-de-bord pour les autres
@WebServlet("/tableau-de-bord")
public class TableauDeBordServlet extends HttpServlet {

    private final TableauDeBordService service = new TableauDeBordService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = (Utilisateur) requete.getSession().getAttribute("utilisateur");
        List<Ticket> tickets = service.tousLesTickets();

        requete.setAttribute("ouverts", service.compterOuverts(tickets));
        requete.setAttribute("aAffecter", service.compterAAffecter(tickets));
        requete.setAttribute("enRetard", service.enRetard(tickets));
        requete.setAttribute("parCategorie", service.ouvertsParCategorie(tickets));
        requete.setAttribute("sansTicket", service.partResolusSansTicket());
        // Déjà écrit par Abdelouafi : chaque technicien et ses tickets en cours
        requete.setAttribute("techniciens", new TicketService().techniciens(utilisateur));

        requete.getRequestDispatcher("/WEB-INF/vues/tableau-de-bord.jsp").forward(requete, reponse);
    }
}