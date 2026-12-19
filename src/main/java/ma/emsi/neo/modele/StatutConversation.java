package ma.emsi.neo.modele;

/** ESCALADEE : la conversation a donné un ticket. ABANDONNEE : l'employé en a commencé une autre. */
public enum StatutConversation {
    OUVERTE("En cours"),
    RESOLUE("Résolue"),
    ESCALADEE("Ticket créé"),
    ABANDONNEE("Terminée");

    private final String libelle;

    StatutConversation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
