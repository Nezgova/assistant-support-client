package ma.emsi.neo.modele;

/** Qui est touché par le problème. */
public enum Impact {
    ENTREPRISE("Toute l'entreprise"),
    SERVICE("Mon service"),
    INDIVIDUEL("Moi seulement");

    private final String libelle;

    Impact(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
