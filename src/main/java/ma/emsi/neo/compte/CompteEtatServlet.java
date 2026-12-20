package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

// Bouton "Désactiver" / "Réactiver" de la liste des comptes
@WebServlet("/comptes/etat")
public class CompteEtatServlet extends HttpServlet {

    private UtilisateurDao dao = new UtilisateurDao();
    private UtilisateurService service = new UtilisateurService();

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Long id = Long.valueOf(requete.getParameter("id"));
        Utilisateur connecte = (Utilisateur) requete.getSession().getAttribute("utilisateur");

        try {
            service.changerEtat(id, connecte);
            reponse.sendRedirect(requete.getContextPath() + "/comptes");
        } catch (RegleMetierException e) {
            // On réaffiche la liste avec le message d'erreur
            requete.setAttribute("erreur", e.getMessage());
            requete.setAttribute("comptes", dao.trouverTous());
            requete.getRequestDispatcher("/WEB-INF/vues/comptes.jsp").forward(requete, reponse);
        }
    }
}