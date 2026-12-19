package ma.emsi.neo.commun;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.flywaydb.core.Flyway;

/** Tomcat appelle cette classe au démarrage et à l'arrêt de l'application. */
@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent evenement) {
        mettreLaBaseAJour();
        JpaUtil.demarrer();
    }

    @Override
    public void contextDestroyed(ServletContextEvent evenement) {
        JpaUtil.arreter();
    }

    /**
     * Exécute les nouveaux scripts de resources/db/migration.
     * Flyway note dans la base les scripts déjà exécutés : chacun ne l'est qu'une fois.
     */
    private void mettreLaBaseAJour() {
        Flyway.configure()
                .dataSource(Config.get("db.url"), Config.get("db.utilisateur"), Config.get("db.mot_de_passe"))
                // Accepte un script plus ancien reçu après coup avec un git pull.
                .outOfOrder(true)
                .load()
                .migrate();
    }
}
