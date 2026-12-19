package ma.emsi.neo.modele;

/** Type de ligne dans l'historique d'un ticket. */
public enum ActionTicket {
    CREATION,
    ASSIGNATION,
    REASSIGNATION,
    CHANGEMENT_STATUT,
    CHANGEMENT_PRIORITE
}
