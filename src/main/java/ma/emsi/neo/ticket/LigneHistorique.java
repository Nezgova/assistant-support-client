package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.HistoriqueTicket;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.StatutTicket;

import java.time.LocalDateTime;

/**
 * Une ligne de l'historique, écrite en phrase pour la page du ticket.
 * La base garde les noms des valeurs (EN_COURS, MOYENNE) : on les traduit ici en libellés.
 */
public class LigneHistorique {

    private final String auteur;
    private final String texte;
    private final LocalDateTime date;

    public LigneHistorique(HistoriqueTicket h) {
        this.auteur = h.getAuteur().getNomComplet();
        this.texte = decrire(h);
        this.date = h.getDateAction();
    }

    static String decrire(HistoriqueTicket h) {
        String nouvelle = h.getNouvelleValeur();
        return switch (h.getAction()) {
            case CREATION -> "a créé le ticket";
            case ASSIGNATION -> "a affecté le ticket à " + nouvelle;
            case REASSIGNATION -> "a réaffecté le ticket de " + h.getAncienneValeur() + " à " + nouvelle;
            case CHANGEMENT_PRIORITE -> "a fixé la priorité à « " + Priorite.valueOf(nouvelle).getLibelle() + " »"
                    + (h.getAncienneValeur() == null ? ""
                    : " (avant : " + Priorite.valueOf(h.getAncienneValeur()).getLibelle() + ")");
            case CHANGEMENT_STATUT -> "a passé le ticket à « " + StatutTicket.valueOf(nouvelle).getLibelle() + " »";
        };
    }

    public String getAuteur() {
        return auteur;
    }

    public String getTexte() {
        return texte;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
