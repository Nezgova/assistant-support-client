package ma.emsi.neo.compte;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.Utilisateur;

import java.io.IOException;

@WebFilter("/*")
public class ConnexionFiltre extends HttpFilter{

    private UtilisateurDao comptes = new UtilisateurDao();
    @Override
    protected void doFilter(HttpServletRequest requete, HttpServletResponse response, FilterChain chaine)
    throws IOException, ServletException{
        String chemin = requete.getServletPath();
        if(chemin.equals("/connexion") || chemin.startsWith("/ressources/")){
            chaine.doFilter(requete, response);
            return;
        }
        Utilisateur utilisateur = (Utilisateur)
                requete.getSession().getAttribute("utilisateur");
        if(utilisateur == null){
            response.sendRedirect(requete.getContextPath() + "/connexion");
            return;
        }
        // Relu à chaque page : un compte désactivé ou un rôle modifié est pris en compte tout de suite.
        utilisateur = comptes.trouver(utilisateur.getId());
        if(utilisateur == null || !utilisateur.isActif()){
            requete.getSession().invalidate();
            response.sendRedirect(requete.getContextPath() + "/connexion");
            return;
        }
        requete.getSession().setAttribute("utilisateur", utilisateur);

        if(chemin.startsWith("/comptes") || chemin.startsWith("/categories") || chemin.startsWith("/tableau-de-bord")){
            if(utilisateur.getRole() != Role.MANAGER){
                response.sendError(403);
                return;
            }
        }
        chaine.doFilter(requete, response);
    }
}
