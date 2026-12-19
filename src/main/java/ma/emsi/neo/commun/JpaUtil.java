package ma.emsi.neo.commun;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.Map;
import java.util.function.Function;

/**
 * Point d'accès unique à Hibernate.
 * Il ouvre et ferme l'EntityManager à notre place, pour ne pas répéter ce code dans chaque DAO.
 */
public class JpaUtil {

    // Coûteuse à créer : une seule pour toute l'application.
    private static EntityManagerFactory fabrique;

    private JpaUtil() {
    }

    public static void demarrer() {
        fabrique = Persistence.createEntityManagerFactory("neo", Map.of(
                "jakarta.persistence.jdbc.url", Config.get("db.url"),
                "jakarta.persistence.jdbc.user", Config.get("db.utilisateur"),
                "jakarta.persistence.jdbc.password", Config.get("db.mot_de_passe")));
    }

    public static void arreter() {
        if (fabrique != null) {
            fabrique.close();
        }
    }

    /** Pour les lectures. Exemple : JpaUtil.lire(em -> em.find(Ticket.class, 1L)) */
    public static <T> T lire(Function<EntityManager, T> action) {
        try (EntityManager em = fabrique.createEntityManager()) {
            return action.apply(em);
        }
    }

    /** Pour les écritures. Si une erreur arrive, rien n'est enregistré (rollback). */
    public static <T> T ecrire(Function<EntityManager, T> action) {
        try (EntityManager em = fabrique.createEntityManager()) {
            em.getTransaction().begin();
            try {
                T resultat = action.apply(em);
                em.getTransaction().commit();
                return resultat;
            } catch (RuntimeException e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                throw e;
            }
        }
    }
}
