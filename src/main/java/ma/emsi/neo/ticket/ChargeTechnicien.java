package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.Utilisateur;

/** Un technicien et le nombre de tickets qu'il traite déjà, pour aider le manager à choisir. */
public class ChargeTechnicien {

    private final Utilisateur technicien;
    private final long enCours;

    public ChargeTechnicien(Utilisateur technicien, long enCours) {
        this.technicien = technicien;
        this.enCours = enCours;
    }

    public Utilisateur getTechnicien() {
        return technicien;
    }

    public long getEnCours() {
        return enCours;
    }
}
