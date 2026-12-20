package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Urgence;
import ma.emsi.neo.ticket.Pages;

import java.io.IOException;

@WebServlet("/categories/edition")
public class CategorieEditionServlet extends HttpServlet {

    private CategorieDao dao = new CategorieDao();
    private CategorieService service = new CategorieService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        if (requete.getParameter("id") != null) {
            Long id = Pages.nombre(requete, "id");
            Categorie categorie = id == null ? null : dao.trouver(id);
            if (categorie == null) {
                reponse.sendError(404);
                return;
            }
            requete.setAttribute("categorie", categorie);
        }
        requete.getRequestDispatcher("/WEB-INF/vues/categorie-edition.jsp").forward(requete, reponse);
    }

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
                    requete.getParameter("libelle"),
                    requete.getParameter("description"),
                    Urgence.valueOf(requete.getParameter("urgence")),
                    requete.getParameter("icone"));
            reponse.sendRedirect(requete.getContextPath() + "/categories");
        } catch (RegleMetierException e) {
            requete.setAttribute("erreur", e.getMessage());
            if (id != null) {
                requete.setAttribute("categorie", dao.trouver(id));
            }
            requete.getRequestDispatcher("/WEB-INF/vues/categorie-edition.jsp").forward(requete, reponse);
        }
    }
}