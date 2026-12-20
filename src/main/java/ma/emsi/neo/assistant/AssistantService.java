package ma.emsi.neo.assistant;

import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.Emetteur;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutConversation;
import ma.emsi.neo.modele.Utilisateur;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Règles du chatbot : qui peut parler, quoi répondre, et quand la conversation se termine. */
public class AssistantService {

    private static final System.Logger JOURNAL = System.getLogger(AssistantService.class.getName());
    private static final int LONGUEUR_MAXIMALE = 2000;

    private static final String CONSIGNE = """
            Tu es l'assistant du support informatique d'une entreprise. Tu parles à un employé qui n'est pas technicien.
            - Réponds en français, avec « vous », en phrases courtes. Maximum 5 étapes numérotées.
            - Écris du texte simple, sans Markdown ni astérisques.
            - Utilise uniquement les articles ci-dessous. N'invente jamais de solution.
            - Tiens compte de ce que l'employé a déjà fait.
            - Si aucun article ne convient, ou si l'employé a déjà essayé les étapes, dis-le simplement \
            et propose-lui d'utiliser le bouton « Créer un ticket ». Ne dis jamais que tu as créé un ticket.
            - Si un article convient, donne tout de suite toutes ses étapes, sans poser de question avant.
            - Pose une question seulement si tu ne comprends pas de quel problème il s'agit.
            - Ne demande jamais de mot de passe.
            - Refuse poliment les sujets qui ne concernent pas l'informatique de l'entreprise.
            - Termine toujours par une ligne avec les numéros des articles utilisés dans ta réponse, \
            par exemple « ARTICLES: 4 », ou « ARTICLES: aucun ». L'employé ne voit pas cette ligne.

            ARTICLES :
            """;

    /** La dernière ligne demandée à l'IA dans la consigne. */
    private static final Pattern LIGNE_ARTICLES = Pattern.compile("\\s*ARTICLES\\s*:(.*)\\s*$");

    private final ClientIA ia;
    private final ConversationDao conversations = new ConversationDao();
    private final GenericDao<MessageChat> messages = new GenericDao<>(MessageChat.class);
    private final RechercheArticles recherche = new RechercheArticles();

    public AssistantService() {
        this(ClientIA.creer());
    }

    /** Permet de choisir l'IA, par exemple la version simulée. */
    public AssistantService(ClientIA ia) {
        this.ia = ia;
    }

    public Conversation demarrer(Utilisateur u) {
        if (u.getRole() != Role.EMPLOYE) {
            throw new AccesRefuseException();
        }
        Conversation conversation = new Conversation();
        conversation.setUtilisateur(u);
        return conversations.remplacerOuverte(conversation);
    }

    /** La conversation en cours de l'employé, ou une nouvelle. */
    public Conversation reprendre(Utilisateur u) {
        Conversation ouverte = conversations.trouverOuverte(u.getId());
        return ouverte != null ? ouverte : demarrer(u);
    }

    /** RG-09 : un employé ne voit que ses propres conversations. */
    public Conversation consulter(Long conversationId, Utilisateur u) {
        Conversation conversation = conversationId == null ? null : conversations.trouver(conversationId);
        if (conversation == null || !conversation.getUtilisateur().getId().equals(u.getId())) {
            throw new AccesRefuseException();
        }
        return conversation;
    }

    /** Enregistre le message de l'employé, puis renvoie la réponse de l'assistant avec ses articles. */
    public MessageChat repondre(Long conversationId, String texte, Utilisateur u) {
        Conversation conversation = consulterOuverte(conversationId, u);
        if (texte == null || texte.isBlank()) {
            throw new RegleMetierException("Écrivez votre problème avant d'envoyer.");
        }
        if (texte.length() > LONGUEUR_MAXIMALE) {
            throw new RegleMetierException("Votre message est trop long : " + LONGUEUR_MAXIMALE + " caractères au maximum.");
        }
        enregistrer(conversation, Emetteur.EMPLOYE, texte.trim(), List.of());

        List<MessageChat> echanges = conversations.messages(conversationId);
        List<Article> trouves = recherche.rechercher(texte);
        try {
            // Hors de JpaUtil.ecrire : l'appel est lent, et la base resterait bloquée pendant l'attente.
            String reponse = ia.generer(CONSIGNE + decrire(trouves, echanges), echanges);
            return enregistrer(conversation, Emetteur.ASSISTANT,
                    LIGNE_ARTICLES.matcher(reponse).replaceFirst(""), garderUtilises(trouves, reponse));
        } catch (IAException e) {
            JOURNAL.log(System.Logger.Level.WARNING, "IA indisponible, réponse de secours", e);
            return enregistrer(conversation, Emetteur.ASSISTANT, reponseDeSecours(trouves), trouves);
        }
    }

    public void marquerResolue(Long conversationId, Utilisateur u) {
        Conversation conversation = consulterOuverte(conversationId, u);
        conversation.setStatut(StatutConversation.RESOLUE);
        conversation.setDateFin(LocalDateTime.now());
        conversations.enregistrer(conversation);
    }

    private Conversation consulterOuverte(Long conversationId, Utilisateur u) {
        Conversation conversation = consulter(conversationId, u);
        if (conversation.getStatut() != StatutConversation.OUVERTE) {
            throw new RegleMetierException("Cette conversation est terminée. Commencez-en une nouvelle.");
        }
        return conversation;
    }

    private MessageChat enregistrer(Conversation conversation, Emetteur emetteur, String contenu, List<Article> articles) {
        MessageChat message = new MessageChat();
        message.setConversation(conversation);
        message.setEmetteur(emetteur);
        message.setContenu(contenu);
        message.setArticles(articles);
        return messages.enregistrer(message);
    }

    /**
     * Texte des articles donné à l'IA. Il contient aussi ceux déjà cités :
     * « j'ai essayé, rien ne change » ne trouve aucun article, mais l'IA doit se souvenir du sujet.
     */
    private String decrire(List<Article> trouves, List<MessageChat> echanges) {
        Map<Long, Article> articles = new LinkedHashMap<>(); // l'identifiant évite les doublons
        trouves.forEach(article -> articles.put(article.getId(), article));
        for (MessageChat message : echanges) {
            message.getArticles().forEach(article -> articles.putIfAbsent(article.getId(), article));
        }
        if (articles.isEmpty()) {
            return "(aucun article trouvé)";
        }
        StringBuilder texte = new StringBuilder();
        for (Article article : articles.values()) {
            texte.append("Numéro : ").append(article.getId())
                    .append("\nTitre : ").append(article.getTitre())
                    .append("\nProblème : ").append(article.getProbleme())
                    .append("\nSolution :\n").append(article.getSolution()).append("\n\n");
        }
        return texte.toString();
    }

    /**
     * La recherche compare des mots, pas le sens : elle peut trouver un article sans rapport.
     * On n'affiche donc que ceux que l'IA dit avoir utilisés.
     */
    static List<Article> garderUtilises(List<Article> trouves, String reponse) {
        Matcher ligne = LIGNE_ARTICLES.matcher(reponse);
        if (!ligne.find()) {
            return trouves; // l'IA a oublié la ligne, ou c'est l'IA simulée
        }
        List<String> numeros = List.of(ligne.group(1).split("\\D+"));
        return trouves.stream().filter(article -> numeros.contains(String.valueOf(article.getId()))).toList();
    }

    /** RG-04 : sans IA, l'employé reçoit quand même les articles et peut créer un ticket. */
    static String reponseDeSecours(List<Article> articles) {
        if (articles.isEmpty()) {
            return "Je n'ai pas trouvé de solution. Vous pouvez créer un ticket : un technicien vous aidera.";
        }
        return "Je ne peux pas rédiger de réponse pour le moment, mais ces articles peuvent vous aider. "
                + "Si le problème continue, créez un ticket.";
    }
}
