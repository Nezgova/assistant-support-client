package ma.emsi.neo.assistant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.Utilisateur;
import ma.emsi.neo.ticket.Pages;

import java.io.IOException;

/** Affiche le chatbot. Les messages passent ensuite par AssistantEndpoint, en temps réel. */
@WebServlet("/assistant")
public class AssistantServlet extends HttpServlet {

    private final AssistantService service = new AssistantService();
    private final ConversationDao conversations = new ConversationDao();

    /** Sans paramètre : la conversation en cours. Avec ?conversation=12 : une ancienne conversation. */
    @Override
    protected void doGet(HttpServletRequest requete, HttpServletResponse reponse)
            throws ServletException, IOException {
        HttpSession session = requete.getSession();
        Utilisateur utilisateur = (Utilisateur) session.getAttribute("utilisateur");
        if (utilisateur == null) {
            reponse.sendRedirect(requete.getContextPath() + "/");
            return;
        }
        String id = requete.getParameter("conversation");
        Conversation conversation = id == null
                ? service.reprendre(utilisateur)
                : service.consulter(Pages.nombre(requete, "conversation"), utilisateur);

        requete.setAttribute("conversation", conversation);
        requete.setAttribute("messages", conversations.messages(conversation.getId()));
        requete.setAttribute("historique", conversations.historique(utilisateur.getId()));
        // Lu une seule fois : recharger la page n'envoie pas la question de nouveau.
        requete.setAttribute("premierMessage", session.getAttribute("premierMessage"));
        session.removeAttribute("premierMessage");
        requete.getRequestDispatcher("/WEB-INF/vues/assistant.jsp").forward(requete, reponse);
    }

    /** Deux actions : marquer une conversation comme résolue, ou en commencer une nouvelle. */
    @Override
    protected void doPost(HttpServletRequest requete, HttpServletResponse reponse) throws IOException {
        Utilisateur utilisateur = (Utilisateur) requete.getSession().getAttribute("utilisateur");
        String page = requete.getContextPath() + "/assistant";

        if (utilisateur == null) {
            page = requete.getContextPath() + "/";
        } else if (requete.getParameter("resolue") != null) {
            Long id = Long.valueOf(requete.getParameter("resolue"));
            try {
                service.marquerResolue(id, utilisateur);
            } catch (RegleMetierException e) {
                // Double clic ou ancien onglet : la page affiche déjà que la conversation est terminée.
            }
            page += "?conversation=" + id;
        } else {
            service.demarrer(utilisateur);
            // Question écrite sur la page d'accueil : la page du chatbot l'enverra dès son ouverture.
            requete.getSession().setAttribute("premierMessage", requete.getParameter("message"));
        }
        reponse.sendRedirect(page);
    }
}
