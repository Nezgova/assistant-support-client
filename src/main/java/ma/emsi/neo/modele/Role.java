package ma.emsi.neo.modele;

/** Rôle d'un compte. Il décide des pages accessibles. */
public enum Role {
    EMPLOYE("Employé"),
    TECHNICIEN("Technicien"),
    MANAGER("Manager");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
