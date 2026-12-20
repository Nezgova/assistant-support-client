package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/categories")
public class CategorieServlet extends HttpServlet {

    private CategorieDao dao = new CategorieDao();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.setAttribute("categories", dao.trouverTous());
        requete.getRequestDispatcher("/WEB-INF/vues/categories.jsp").forward(requete, reponse);
    }
}