package ma.emsi.neo.connaissance;

import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.Article;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutArticle;
import ma.emsi.neo.modele.Utilisateur;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Les règles des articles, testées sans base de données. */
class ArticleServiceTest {

    private final Utilisateur employe = utilisateur(Role.EMPLOYE);
    private final Utilisateur technicien = utilisateur(Role.TECHNICIEN);
    private final Utilisateur manager = utilisateur(Role.MANAGER);

    @Test
    void seulsTechnicienEtManagerEcrivent() {
        assertFalse(ArticleService.peutEcrire(employe));
        assertTrue(ArticleService.peutEcrire(technicien));
        assertTrue(ArticleService.peutEcrire(manager));
    }

    @Test
    void unEmployeLitUnArticlePublie() {
        assertDoesNotThrow(() -> ArticleService.verifierLecture(article(StatutArticle.PUBLIE), employe));
    }

    @Test
    void unEmployeNeLitPasUnBrouillon() {
        assertThrows(AccesRefuseException.class,
                () -> ArticleService.verifierLecture(article(StatutArticle.BROUILLON), employe));
        assertDoesNotThrow(() -> ArticleService.verifierLecture(article(StatutArticle.BROUILLON), technicien));
    }

    @Test
    void unEmployeNePeutNiModifierNiPublier() {
        assertThrows(AccesRefuseException.class, () -> ArticleService.exigerRedacteur(employe));
        assertThrows(AccesRefuseException.class,
                () -> ArticleService.appliquerStatut(article(StatutArticle.BROUILLON), StatutArticle.PUBLIE, employe));
    }

    @Test
    void unNouvelArticleEstUnBrouillonDeSonAuteur() {
        Article article = ArticleService.nouveau(technicien);
        assertEquals(StatutArticle.BROUILLON, article.getStatut());
        assertSame(technicien, article.getAuteur());
    }

    @Test
    void leTechnicienPublieUnBrouillon() {
        Article article = article(StatutArticle.BROUILLON);
        ArticleService.appliquerStatut(article, StatutArticle.PUBLIE, technicien);
        assertEquals(StatutArticle.PUBLIE, article.getStatut());
    }

    @Test
    void publierDeuxFoisEstRefuse() {
        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerStatut(article(StatutArticle.PUBLIE), StatutArticle.PUBLIE, manager));
    }

    @Test
    void leFormulaireEstCopieSansEspacesInutiles() {
        Article article = ArticleService.nouveau(technicien);
        Article formulaire = formulaire();
        formulaire.setTitre("  VPN qui coupe  ");
        ArticleService.appliquerFormulaire(article, formulaire, categorie(true));
        assertEquals("VPN qui coupe", article.getTitre());
        assertEquals("vpn coupure", article.getMotsCles());
        assertEquals(StatutArticle.BROUILLON, article.getStatut());
    }

    @Test
    void leTitreLaSolutionEtLaCategorieSontObligatoires() {
        Article sansTitre = formulaire();
        sansTitre.setTitre(" ");
        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerFormulaire(new Article(), sansTitre, categorie(true)));

        Article sansSolution = formulaire();
        sansSolution.setSolution(null);
        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerFormulaire(new Article(), sansSolution, categorie(true)));

        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerFormulaire(new Article(), formulaire(), null));
    }

    @Test
    void unTitreTropLongEstRefuse() {
        Article formulaire = formulaire();
        formulaire.setTitre("a".repeat(151));
        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerFormulaire(new Article(), formulaire, categorie(true)));
    }

    @Test
    void uneCategorieDesactiveeEstRefuseePourUnNouvelArticle() {
        assertThrows(RegleMetierException.class,
                () -> ArticleService.appliquerFormulaire(new Article(), formulaire(), categorie(false)));
    }

    private static Utilisateur utilisateur(Role role) {
        Utilisateur u = new Utilisateur();
        u.setPrenom("Test");
        u.setNom(role.name());
        u.setRole(role);
        return u;
    }

    private static Article article(StatutArticle statut) {
        Article article = new Article();
        article.setStatut(statut);
        return article;
    }

    private static Article formulaire() {
        Article formulaire = new Article();
        formulaire.setTitre("VPN qui coupe");
        formulaire.setProbleme("Le VPN se déconnecte toutes les 10 minutes.");
        formulaire.setSolution("1. Brancher le câble réseau.\n2. Redémarrer le client VPN.");
        formulaire.setMotsCles(" vpn coupure ");
        return formulaire;
    }

    private static Categorie categorie(boolean active) {
        Categorie categorie = new Categorie();
        categorie.setLibelle("Réseau et Internet");
        categorie.setActive(active);
        return categorie;
    }
}
