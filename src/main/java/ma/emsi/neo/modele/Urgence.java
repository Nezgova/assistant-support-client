package ma.emsi.neo.modele;

/** À quelle vitesse il faut agir. */
public enum Urgence {
    HAUTE("Haute"),
    MOYENNE("Moyenne"),
    BASSE("Basse");

    private final String libelle;

    Urgence(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
