package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.StatutTicket;

/**
 * Filtres de la liste des tickets (tâche 13), lus dans l'adresse : /tickets?q=vpn&statut=EN_COURS&priorite=HAUTE&retard=1.
 * Chaque champ est null (ou false) quand il ne filtre pas.
 */
public record FiltreTickets(String texte, StatutTicket statut, Priorite priorite, boolean enRetard) {

    public static final FiltreTickets AUCUN = new FiltreTickets(null, null, null, false);

    /** Un texte vide devient null, comme une valeur inconnue (une adresse modifiée à la main ne doit pas planter). */
    public static FiltreTickets lire(String texte, String statut, String priorite, String retard) {
        String q = texte == null || texte.isBlank() ? null : texte.strip();
        return new FiltreTickets(q, valeur(StatutTicket.class, statut), valeur(Priorite.class, priorite),
                retard != null && !retard.isBlank());
    }

    // Getters pour les JSP : l'EL de Tomcat 10.1 (EL 5) ne lit pas les accesseurs d'un record (texte(), statut()...).

    public String getTexte() {
        return texte;
    }

    public StatutTicket getStatut() {
        return statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public boolean isEnRetard() {
        return enRetard;
    }

    /** Vrai si aucun filtre n'est choisi. */
    public boolean isVide() {
        return texte == null && statut == null && priorite == null && !enRetard;
    }

    /** Le numéro du ticket si le texte est un nombre (« 12 » ou « #12 »), sinon null. */
    public Long numero() {
        if (texte == null) {
            return null;
        }
        String chiffres = texte.startsWith("#") ? texte.substring(1) : texte;
        if (chiffres.isEmpty() || chiffres.length() > 18 || !chiffres.chars().allMatch(Character::isDigit)) {
            return null;
        }
        return Long.valueOf(chiffres);
    }

    /**
     * Le texte pour un LIKE : en minuscules, avec %, _ et ! protégés par ! (le caractère d'échappement).
     * Pas de \ : MariaDB le lit déjà comme échappement dans les chaînes SQL.
     */
    public String motif() {
        if (texte == null) {
            return null;
        }
        String protege = texte.toLowerCase()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return "%" + protege + "%";
    }

    private static <E extends Enum<E>> E valeur(Class<E> type, String nom) {
        if (nom == null || nom.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, nom);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
