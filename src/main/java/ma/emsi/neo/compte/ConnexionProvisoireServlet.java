package ma.emsi.neo.compte;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

/**
 * PROVISOIRE : choisit un compte de démonstration sans mot de passe,
 * pour que chacun puisse tester ses pages avant la vraie connexion.
 * Soufiane supprime cette classe quand /connexion fonctionne.
 */
@WebServlet("/demo")
public class ConnexionProvisoireServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws IOException {
        Long id = Long.valueOf(requete.getParameter("id"));
        Utilisateur utilisateur = new GenericDao<>(Utilisateur.class).trouver(id);

        // Toutes les pages lisent l'utilisateur connecté sous ce nom.
        requete.getSession().setAttribute("utilisateur", utilisateur);
        reponse.sendRedirect(requete.getContextPath() + "/");
    }
}
