package ma.emsi.neo.commun;

import java.util.List;

/**
 * Opérations communes à toutes les entités.
 * Chaque DAO en hérite et ajoute seulement ses propres requêtes :
 * {@code public class ArticleDao extends GenericDao<Article>}
 */
public class GenericDao<T> {

    private final Class<T> classe;

    public GenericDao(Class<T> classe) {
        this.classe = classe;
    }

    /** Renvoie null si l'identifiant n'existe pas. */
    public T trouver(Long id) {
        return JpaUtil.lire(em -> em.find(classe, id));
    }

    public List<T> trouverTous() {
        return JpaUtil.lire(em ->
                em.createQuery("select e from " + classe.getSimpleName() + " e order by e.id", classe)
                        .getResultList());
    }

    /** Ajoute l'objet s'il est nouveau, sinon le met à jour. Utilisez l'objet renvoyé. */
    public T enregistrer(T objet) {
        return JpaUtil.ecrire(em -> em.merge(objet));
    }
}
