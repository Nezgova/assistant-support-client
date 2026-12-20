package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.Pages;

import java.io.IOException;

// Formulaire pour ajouter ou modifier un compte
@WebServlet("/comptes/edition")
public class CompteEditionServlet extends HttpServlet {

    private UtilisateurDao dao = new UtilisateurDao();
    private UtilisateurService service = new UtilisateurService();

    // Affiche le formulaire (vide, ou rempli si on modifie)
    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (requete.getParameter("id") != null) {
            Long id = Pages.nombre(requete, "id");
            Utilisateur compte = id == null ? null : dao.trouver(id);
            if (compte == null) {
                reponse.sendError(404);
                return;
            }
            requete.setAttribute("compte", compte);
        }
        requete.getRequestDispatcher("/WEB-INF/vues/compte-edition.jsp").forward(requete, reponse);
    }

    // Reçoit le formulaire
    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        String idTexte = requete.getParameter("id");
        Long id = null;
        if (idTexte != null && !idTexte.isEmpty()) {
            id = Long.valueOf(idTexte);
        }

        try {
            service.enregistrer(id,
                    requete.getParameter("nom"),
                    requete.getParameter("prenom"),
                    requete.getParameter("email"),
                    Role.valueOf(requete.getParameter("role")),
                    requete.getParameter("service"),
                    requete.getParameter("motDePasse"),
                    Pages.utilisateur(requete));
            reponse.sendRedirect(requete.getContextPath() + "/comptes");
        } catch (RegleMetierException e) {
            requete.setAttribute("erreur", e.getMessage());
            if (id != null) {
                requete.setAttribute("compte", dao.trouver(id));
            }
            requete.getRequestDispatcher("/WEB-INF/vues/compte-edition.jsp").forward(requete, reponse);
        }
    }
}