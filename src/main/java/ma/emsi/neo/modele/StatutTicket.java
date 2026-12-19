package ma.emsi.neo.modele;

/** Étapes de la vie d'un ticket. */
public enum StatutTicket {
    NOUVEAU("Nouveau"),
    ASSIGNE("Assigné"),
    EN_COURS("En cours"),
    EN_ATTENTE("En attente"),
    RESOLU("Résolu"),
    CLOTURE("Clôturé"),
    ANNULE("Annulé");

    private final String libelle;

    StatutTicket(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Vrai si le technicien n'a plus rien à faire. */
    public boolean isTermine() {
        return this == RESOLU || this == CLOTURE || this == ANNULE;
    }
}
