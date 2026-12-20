package ma.emsi.neo.connaissance;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.StatutArticle;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.Pages;

import java.io.IOException;

/**
 * Écriture d'un article : formulaire en GET (/articles/edition pour un nouveau, ?id=3 pour modifier),
 * enregistrement et publication en POST. ArticleService refuse tout aux employés (page 403).
 */
@WebServlet("/articles/edition")
public class ArticleEditionServlet extends HttpServlet {

    private final ArticleService service = new ArticleService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        ArticleService.exigerRedacteur(utilisateur);
        Long id = Pages.nombre(requete, "id");
        Article article;
        try {
            article = id == null ? new Article() : service.lire(id, utilisateur);
        } catch (RegleMetierException e) {
            reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        afficher(requete, reponse, utilisateur, id, article,
                article.getCategorie() == null ? null : article.getCategorie().getId());
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        Utilisateur utilisateur = Pages.utilisateur(requete);
        Long id = Pages.nombre(requete, "id");
        String action = requete.getParameter("action");

        // Boutons de la page de lecture : publier ou repasser en brouillon, sans le formulaire.
        if ("publier-seul".equals(action) || "retirer".equals(action)) {
            StatutArticle statut = "retirer".equals(action) ? StatutArticle.BROUILLON : StatutArticle.PUBLIE;
            try {
                service.changerStatut(id, statut, utilisateur);
                Pages.annoncer(requete, statut == StatutArticle.PUBLIE
                        ? "Article publié. L'assistant peut maintenant le proposer."
                        : "Article repassé en brouillon. Les employés et l'assistant ne le voient plus.");
            } catch (RegleMetierException e) {
                Pages.signalerErreur(requete, e.getMessage());
            }
            reponse.sendRedirect(requete.getContextPath() + "/articles?id=" + id);
            return;
        }

        Article formulaire = new Article();
        formulaire.setTitre(requete.getParameter("titre"));
        formulaire.setProbleme(requete.getParameter("probleme"));
        formulaire.setSolution(requete.getParameter("solution"));
        formulaire.setMotsCles(requete.getParameter("motsCles"));
        boolean publier = "publier".equals(action);
        try {
            Article article = service.enregistrer(id, formulaire, Pages.nombre(requete, "categorie"), publier, utilisateur);
            Pages.annoncer(requete, article.getStatut() == StatutArticle.PUBLIE
                    ? "Article enregistré et publié." : "Brouillon enregistré. Publiez-le quand il est prêt.");
            reponse.sendRedirect(requete.getContextPath() + "/articles?id=" + article.getId());
        } catch (RegleMetierException e) {
            // On réaffiche le formulaire avec ce qui a été saisi.
            requete.setAttribute("erreur", e.getMessage());
            afficher(requete, reponse, utilisateur, id, formulaire, Pages.nombre(requete, "categorie"));
        }
    }

    private void afficher(HttpServletRequest requete, HttpServletResponse reponse, Utilisateur utilisateur,
                          Long id, Article article, Long categorieId) throws ServletException, IOException {
        requete.setAttribute("id", id);
        requete.setAttribute("article", article);
        requete.setAttribute("categorieId", categorieId);
        requete.setAttribute("categories", service.categories(categorieId, utilisateur));
        requete.getRequestDispatcher("/WEB-INF/vues/article-edition.jsp").forward(requete, reponse);
    }
}
