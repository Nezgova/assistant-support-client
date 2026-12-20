package ma.emsi.neo.connaissance;

import ma.emsi.neo.commun.GenericDao;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.StatutArticle;

import java.util.List;

public class ArticleDao extends GenericDao<Article> {

    public ArticleDao() {
        super(Article.class);
    }

    /**
     * Articles dont le titre, le problème ou les mots-clés contiennent le texte (tous si le texte est vide).
     * Avec seulementPublies, les brouillons sont exclus : c'est la liste vue par les employés.
     * Les brouillons viennent en premier, pour que les techniciens les voient tout de suite.
     */
    public List<Article> rechercher(String texte, boolean seulementPublies) {
        String motif = "%" + (texte == null ? "" : texte.trim().toLowerCase()) + "%";
        return JpaUtil.lire(em -> em.createQuery("""
                        select a from Article a
                        where (:tous = true or a.statut = :publie)
                          and (lower(a.titre) like :motif or lower(a.probleme) like :motif or lower(a.motsCles) like :motif)
                        order by case when a.statut = :publie then 1 else 0 end, a.titre""", Article.class)
                .setParameter("tous", !seulementPublies)
                .setParameter("publie", StatutArticle.PUBLIE)
                .setParameter("motif", motif)
                .getResultList());
    }

    /** Catégories du formulaire : les actives, plus celle de l'article si elle a été désactivée depuis. */
    public List<Categorie> categoriesPour(Long categorieActuelleId) {
        return JpaUtil.lire(em -> em.createQuery(
                        "select c from Categorie c where c.active = true or c.id = :id order by c.libelle", Categorie.class)
                .setParameter("id", categorieActuelleId == null ? -1L : categorieActuelleId)
                .getResultList());
    }

    public Categorie categorie(Long id) {
        return id == null ? null : JpaUtil.lire(em -> em.find(Categorie.class, id));
    }
}
