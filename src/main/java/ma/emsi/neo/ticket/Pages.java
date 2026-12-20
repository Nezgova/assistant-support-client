package ma.emsi.neo.ticket;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import ma.emsi.neo.modele.Utilisateur;

/**
 * Petits outils communs aux servlets des tickets et des articles (package connaissance).
 *
 * Après une action en POST, la servlet redirige (pour qu'un rechargement ne refasse pas l'action).
 * Le message à afficher passe donc par la session, et n'est lu qu'une fois.
 */
public final class Pages {

    private Pages() {
    }

    /** ConnexionFiltre garantit qu'un utilisateur est connecté sur toutes les pages sauf /connexion. */
    public static Utilisateur utilisateur(HttpServletRequest requete) {
        return (Utilisateur) requete.getSession().getAttribute("utilisateur");
    }

    public static void annoncer(HttpServletRequest requete, String texte) {
        requete.getSession().setAttribute("ticketMessage", texte);
    }

    public static void signalerErreur(HttpServletRequest requete, String texte) {
        requete.getSession().setAttribute("ticketErreur", texte);
    }

    /** Copie le message en attente dans la requête, sous "message" et "erreur", puis l'efface de la session. */
    public static void lireMessages(HttpServletRequest requete) {
        HttpSession session = requete.getSession();
        requete.setAttribute("message", session.getAttribute("ticketMessage"));
        requete.setAttribute("erreur", session.getAttribute("ticketErreur"));
        session.removeAttribute("ticketMessage");
        session.removeAttribute("ticketErreur");
    }

    /** Renvoie null si le paramètre est absent ou n'est pas un nombre. */
    public static Long nombre(HttpServletRequest requete, String nom) {
        try {
            return Long.valueOf(requete.getParameter(nom));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
