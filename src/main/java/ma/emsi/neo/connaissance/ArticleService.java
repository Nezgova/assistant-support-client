package ma.emsi.neo.connaissance;

import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutArticle;
import ma.emsi.neo.modele.Utilisateur;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Base de connaissances. Lecture : tout le monde, mais un employé ne voit que les articles publiés.
 * Écriture et publication : technicien et manager (architecture, section 5).
 *
 * Comme dans TicketService, les règles sont dans des méthodes statiques « appliquer... » et « verifier... »
 * qui n'utilisent pas la base : ArticleServiceTest les appelle directement.
 */
public class ArticleService {

    private static final int TITRE_MAXIMUM = 150;
    private static final int MOTS_CLES_MAXIMUM = 255;

    private final ArticleDao articles = new ArticleDao();

    // ---------- Lecture ----------

    /** Liste des articles, filtrée par le texte recherché. Les brouillons ne sont montrés qu'aux rédacteurs. */
    public List<Article> lister(String recherche, Utilisateur u) {
        return articles.rechercher(recherche, !peutEcrire(u));
    }

    /** Un article, si l'utilisateur a le droit de le lire. */
    public Article lire(Long id, Utilisateur u) {
        Article article = charger(id);
        verifierLecture(article, u);
        return article;
    }

    /** Catégories proposées dans le formulaire d'édition, avec celle déjà choisie même si elle est désactivée. */
    public List<Categorie> categories(Long categorieChoisieId, Utilisateur u) {
        exigerRedacteur(u);
        return articles.categoriesPour(categorieChoisieId);
    }

    // ---------- Écriture ----------

    /**
     * Crée l'article (si id est null) ou modifie l'article existant.
     * Avec publier, il est aussi publié ; sinon, il garde son statut (un nouvel article est un brouillon).
     * Seuls le titre, le problème, la solution et les mots-clés du formulaire sont repris.
     */
    public Article enregistrer(Long id, Article formulaire, Long categorieId, boolean publier, Utilisateur u) {
        exigerRedacteur(u);
        Article article = id == null ? nouveau(u) : charger(id);
        Categorie categorie = articles.categorie(categorieId);
        appliquerFormulaire(article, formulaire, categorie);
        if (publier && article.getStatut() != StatutArticle.PUBLIE) {
            appliquerStatut(article, StatutArticle.PUBLIE, u);
        }
        return articles.enregistrer(article);
    }

    /** Publie un brouillon, ou repasse un article publié en brouillon pour le retirer de l'assistant (RG-15). */
    public void changerStatut(Long id, StatutArticle statut, Utilisateur u) {
        Article article = charger(id);
        appliquerStatut(article, statut, u);
        articles.enregistrer(article);
    }

    // ---------- Règles (sans base de données) ----------

    public static boolean peutEcrire(Utilisateur u) {
        return u != null && (u.getRole() == Role.TECHNICIEN || u.getRole() == Role.MANAGER);
    }

    /** Un employé ne lit que les articles publiés : un brouillon peut être faux ou incomplet. */
    static void verifierLecture(Article article, Utilisateur u) {
        if (article.getStatut() != StatutArticle.PUBLIE && !peutEcrire(u)) {
            throw new AccesRefuseException();
        }
    }

    static Article nouveau(Utilisateur auteur) {
        Article article = new Article();
        article.setAuteur(auteur);
        article.setStatut(StatutArticle.BROUILLON);
        return article;
    }

    /** Vérifie le formulaire et le copie dans l'article. L'auteur et le statut ne viennent jamais du formulaire. */
    static void appliquerFormulaire(Article article, Article formulaire, Categorie categorie) {
        String titre = texte(formulaire.getTitre(), "Le titre est obligatoire.");
        if (titre.length() > TITRE_MAXIMUM) {
            throw new RegleMetierException("Le titre ne doit pas dépasser " + TITRE_MAXIMUM + " caractères.");
        }
        String probleme = texte(formulaire.getProbleme(), "Décrivez le problème.");
        String solution = texte(formulaire.getSolution(), "Écrivez la solution.");
        String motsCles = formulaire.getMotsCles() == null ? "" : formulaire.getMotsCles().trim();
        if (motsCles.length() > MOTS_CLES_MAXIMUM) {
            throw new RegleMetierException("Les mots-clés ne doivent pas dépasser " + MOTS_CLES_MAXIMUM + " caractères.");
        }
        if (categorie == null) {
            throw new RegleMetierException("Choisissez une catégorie.");
        }
        boolean memeCategorie = article.getCategorie() != null && categorie.getId() != null
                && categorie.getId().equals(article.getCategorie().getId());
        if (!categorie.isActive() && !memeCategorie) {
            throw new RegleMetierException("Cette catégorie n'est plus utilisée.");
        }
        article.setTitre(titre);
        article.setProbleme(probleme);
        article.setSolution(solution);
        article.setMotsCles(motsCles);
        article.setCategorie(categorie);
        if (article.getId() != null) {
            article.setDateModification(LocalDateTime.now());
        }
    }

    static void appliquerStatut(Article article, StatutArticle statut, Utilisateur u) {
        exigerRedacteur(u);
        if (statut == null) {
            throw new RegleMetierException("Statut inconnu.");
        }
        if (article.getStatut() == statut) {
            throw new RegleMetierException(statut == StatutArticle.PUBLIE
                    ? "Cet article est déjà publié." : "Cet article est déjà un brouillon.");
        }
        article.setStatut(statut);
        if (article.getId() != null) {
            article.setDateModification(LocalDateTime.now());
        }
    }

    static void exigerRedacteur(Utilisateur u) {
        if (!peutEcrire(u)) {
            throw new AccesRefuseException();
        }
    }

    // ---------- Outils ----------

    private Article charger(Long id) {
        Article article = id == null ? null : articles.trouver(id);
        if (article == null) {
            throw new RegleMetierException("Cet article n'existe pas.");
        }
        return article;
    }

    private static String texte(String valeur, String messageSiVide) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(messageSiVide);
        }
        return valeur.trim();
    }
}
