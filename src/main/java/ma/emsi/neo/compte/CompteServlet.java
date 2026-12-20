package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;
import java.util.List;

@WebServlet("/comptes")
public class CompteServlet extends HttpServlet{
    private UtilisateurDao dao = new UtilisateurDao();
    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse response)
            throws ServletException, IOException{
        List<Utilisateur> comptes = dao.trouverTous();
        requete.setAttribute("comptes", comptes);
        requete.getRequestDispatcher("/WEB-INF/vues/comptes.jsp").forward(requete, response);
    }
}
