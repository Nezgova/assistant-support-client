package ma.emsi.neo.connaissance;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.Pages;

import java.io.IOException;

/** Liste des articles (/articles), ou lecture d'un article (/articles?id=3). Ouvert à tous les connectés. */
@WebServlet("/articles")
public class ArticleServlet extends HttpServlet {

    private final ArticleService service = new ArticleService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        Pages.lireMessages(requete);
        requete.setAttribute("redacteur", ArticleService.peutEcrire(utilisateur));

        Long id = Pages.nombre(requete, "id");
        if (id == null) {
            String recherche = requete.getParameter("q");
            requete.setAttribute("recherche", recherche);
            requete.setAttribute("articles", service.lister(recherche, utilisateur));
            requete.getRequestDispatcher("/WEB-INF/vues/articles.jsp").forward(requete, reponse);
            return;
        }
        try {
            // lire lance AccesRefuseException si un employé demande un brouillon.
            requete.setAttribute("article", service.lire(id, utilisateur));
        } catch (RegleMetierException e) {
            reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        requete.getRequestDispatcher("/WEB-INF/vues/article.jsp").forward(requete, reponse);
    }
}
