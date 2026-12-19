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
        if(chemin.startsWith("/comptes") || chemin.startsWith("/categories") || chemin.startsWith("/tableau-de-bord")){
            if(utilisateur.getRole() != Role.MANAGER){
                response.sendError(403);
                return;
            }
        }
        chaine.doFilter(requete, response);
    }
}
