package ma.emsi.neo.commun;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Lit la configuration de l'application. */
public class Config {

    private static final Properties VALEURS = new Properties();

    static {
        charger("config.properties");
        // Le fichier local est lu en second : ses valeurs remplacent les valeurs communes.
        charger("config-local.properties");
    }

    private Config() {
    }

    public static String get(String cle) {
        return VALEURS.getProperty(cle, "").trim();
    }

    private static void charger(String fichier) {
        try (InputStream flux = Config.class.getClassLoader().getResourceAsStream(fichier)) {
            if (flux != null) { // config-local.properties est facultatif
                VALEURS.load(flux);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible : " + fichier, e);
        }
    }
}
