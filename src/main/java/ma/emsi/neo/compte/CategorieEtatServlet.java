package ma.emsi.neo.compte;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/categories/etat")
public class CategorieEtatServlet extends HttpServlet {

    private CategorieService service = new CategorieService();

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws IOException {
        service.changerEtat(Long.valueOf(requete.getParameter("id")));
        reponse.sendRedirect(requete.getContextPath() + "/categories");
    }
}