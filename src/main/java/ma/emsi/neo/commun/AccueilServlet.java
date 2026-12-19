package ma.emsi.neo.commun;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Page d'accueil. L'adresse "" correspond à la racine de l'application. */
@WebServlet("")
public class AccueilServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        requete.getRequestDispatcher("/WEB-INF/vues/accueil.jsp").forward(requete, reponse);
    }
}
