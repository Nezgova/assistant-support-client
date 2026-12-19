package ma.emsi.neo.assistant;

import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Article;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Trouve les articles publiés qui ressemblent au problème décrit. */
public class RechercheArticles {

    private static final int MAXIMUM = 3;

    /** Mots trop courants : sans ce filtre, « ne marche pas » trouverait presque tous les articles. */
    private static final Set<String> MOTS_VIDES = Set.of(
            "mon", "mes", "son", "ses", "notre", "nos", "votre", "vos", "leur", "les", "des", "une", "aux", "cette", "ces",
            "est", "sont", "suis", "ont", "avez", "avons", "fait", "faire", "peux", "peut", "veux", "dois", "marche", "marchent",
            "fonctionne", "fonctionnent", "reste", "arrive", "pas", "plus", "rien", "tout", "toute", "tous", "toujours", "encore", "aussi", "bien", "très",
            "que", "qui", "quoi", "quel", "quelle", "comment", "pourquoi", "quand", "avec", "sans", "pour", "par", "sur",
            "dans", "depuis", "chez", "mais", "donc", "car", "elle", "nous", "vous", "ils", "elles", "cela",
            "bonjour", "merci", "aide", "aider", "besoin", "problème", "svp", "oui", "non");

    /** Renvoie au plus 3 articles, du plus proche au moins proche. */
    public List<Article> rechercher(String texte) {
        String mots = motsUtiles(texte);
        if (mots.isEmpty()) {
            return List.of();
        }
        return JpaUtil.lire(em -> {
            // Requête native : MATCH ... AGAINST utilise l'index FULLTEXT et n'existe pas en JPQL.
            @SuppressWarnings("unchecked")
            List<Object[]> lignes = em.createNativeQuery("""
                            SELECT id, MATCH (titre, probleme, mots_cles) AGAINST (:mots IN BOOLEAN MODE) AS score
                            FROM article
                            WHERE statut = 'PUBLIE'
                              AND MATCH (titre, probleme, mots_cles) AGAINST (:mots IN BOOLEAN MODE)
                            ORDER BY score DESC""")
                    .setParameter("mots", mots)
                    .setMaxResults(MAXIMUM)
                    .getResultList();

            List<Article> articles = new ArrayList<>();
            for (Object[] ligne : lignes) {
                double score = ((Number) ligne[1]).doubleValue();
                double meilleurScore = ((Number) lignes.get(0)[1]).doubleValue();
                // Un article deux fois moins proche que le premier parle en général d'autre chose.
                if (score >= meilleurScore / 2) {
                    articles.add(em.find(Article.class, ((Number) ligne[0]).longValue()));
                }
            }
            return articles;
        });
    }

    /** « Mes imprimantes ne marchent pas » donne « imprimante* ». L'étoile accepte les autres fins de mot. */
    static String motsUtiles(String texte) {
        // « Wi-Fi » et « e-mail » deviennent « wifi » et « email », comme dans les mots-clés des articles.
        String simplifie = texte.toLowerCase().replace("-", "");
        List<String> mots = new ArrayList<>();
        for (String mot : simplifie.split("[^\\p{L}\\p{N}]+")) {
            // La base n'indexe pas les mots de moins de 3 lettres.
            if (mot.length() >= 3 && !MOTS_VIDES.contains(mot)) {
                String singulier = mot.replaceAll("s$", "");
                // Pas d'étoile sur un mot court : « dis* » trouverait « distance ».
                mots.add(singulier.length() >= 5 ? singulier + "*" : singulier);
            }
        }
        return String.join(" ", mots);
    }
}
