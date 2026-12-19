package ma.emsi.neo.modele;

/** Ordre de traitement d'un ticket, avec son délai de résolution. */
public enum Priorite {
    CRITIQUE("Critique", 4),
    HAUTE("Haute", 8),
    MOYENNE("Moyenne", 48),
    BASSE("Basse", 120);

    private final String libelle;
    private final int delaiHeures;

    Priorite(String libelle, int delaiHeures) {
        this.libelle = libelle;
        this.delaiHeures = delaiHeures;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getDelaiHeures() {
        return delaiHeures;
    }
}
