package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.Impact;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Urgence;

/** RG-05 : priorité = impact × urgence, selon la matrice ITIL de la conception (section 3). */
public class CalculateurPriorite {

    private CalculateurPriorite() {
    }

    public static Priorite calculer(Impact impact, Urgence urgence) {
        if (impact == null || urgence == null) {
            throw new IllegalArgumentException("L'impact et l'urgence sont obligatoires.");
        }
        return switch (impact) {
            case ENTREPRISE -> switch (urgence) {
                case HAUTE -> Priorite.CRITIQUE;
                case MOYENNE -> Priorite.HAUTE;
                case BASSE -> Priorite.MOYENNE;
            };
            case SERVICE -> switch (urgence) {
                case HAUTE -> Priorite.HAUTE;
                case MOYENNE -> Priorite.MOYENNE;
                case BASSE -> Priorite.BASSE;
            };
            case INDIVIDUEL -> switch (urgence) {
                case HAUTE -> Priorite.MOYENNE;
                case MOYENNE, BASSE -> Priorite.BASSE;
            };
        };
    }
}
