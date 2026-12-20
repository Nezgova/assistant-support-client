package ma.emsi.neo.compte;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

@WebServlet("/connexion")

public class ConnexionServlet extends HttpServlet{
    private UtilisateurService service = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse response)
        throws ServletException, IOException{
        requete.getRequestDispatcher("/WEB-INF/vues/connexion.jsp").forward(requete, response);
    }

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse response)
        throws ServletException, IOException{
        String email = requete.getParameter("email");
        String motDePasse = requete.getParameter("motDePasse");

        try{
            Utilisateur utilisateur = service.connecter(email, motDePasse);
            // Nouveau numéro de session : un numéro connu avant la connexion ne sert plus à rien.
            requete.getSession();
            requete.changeSessionId();
            requete.getSession().setAttribute("utilisateur", utilisateur);
            response.sendRedirect(requete.getContextPath() + "/");
        } catch (RegleMetierException e){
            requete.setAttribute("erreur", e.getMessage());
            requete.setAttribute("email", email);
            requete.getRequestDispatcher("/WEB-INF/vues/connexion.jsp").forward(requete, response);
        }
    }
}
