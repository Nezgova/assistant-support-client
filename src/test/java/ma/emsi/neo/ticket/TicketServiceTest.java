package ma.emsi.neo.ticket;

import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.ActionTicket;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.HistoriqueTicket;
import ma.emsi.neo.modele.Impact;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutConversation;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Urgence;
import ma.emsi.neo.modele.Utilisateur;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Les règles du service, testées sans base de données. */
class TicketServiceTest {

    private final Utilisateur employe = utilisateur("Salma", Role.EMPLOYE);
    private final Utilisateur autreEmploye = utilisateur("Omar", Role.EMPLOYE);
    private final Utilisateur manager = utilisateur("Karim", Role.MANAGER);
    private final Utilisateur technicien = utilisateur("Youssef", Role.TECHNICIEN);
    private final Utilisateur autreTechnicien = utilisateur("Nadia", Role.TECHNICIEN);

    // ---------- Création ----------

    @Test
    void creationCalculeLaPrioriteProposee() {
        Ticket ticket = preparer(formulaire(Impact.SERVICE), false);
        assertEquals(Urgence.MOYENNE, ticket.getUrgence());
        assertEquals(Priorite.MOYENNE, ticket.getPrioriteProposee());
        assertEquals(StatutTicket.NOUVEAU, ticket.getStatut());
        assertNull(ticket.getPriorite());
    }

    @Test
    void travailBloquePasseLUrgenceAHaute() {
        Ticket ticket = preparer(formulaire(Impact.SERVICE), true);
        assertEquals(Urgence.HAUTE, ticket.getUrgence());
        assertEquals(Priorite.HAUTE, ticket.getPrioriteProposee());
    }

    @Test
    void leDemandeurEstCeluiDeLaConversation() {
        Ticket formulaire = formulaire(Impact.INDIVIDUEL);
        formulaire.setDemandeur(autreEmploye);
        assertEquals(employe, preparer(formulaire, false).getDemandeur());
    }

    @Test
    void refuseLaConversationDUnAutreEmploye() {
        assertThrows(AccesRefuseException.class, () -> TicketService.preparer(formulaire(Impact.SERVICE),
                conversation(StatutConversation.OUVERTE), categorie(), false, true, false, autreEmploye));
    }

    @Test
    void refuseSansReponseDeLAssistant() {
        assertThrows(RegleMetierException.class, () -> TicketService.preparer(formulaire(Impact.SERVICE),
                conversation(StatutConversation.OUVERTE), categorie(), false, false, false, employe));
    }

    @Test
    void refuseUnDeuxiemeTicketPourLaMemeConversation() {
        assertThrows(RegleMetierException.class, () -> TicketService.preparer(formulaire(Impact.SERVICE),
                conversation(StatutConversation.OUVERTE), categorie(), false, true, true, employe));
        assertThrows(RegleMetierException.class, () -> TicketService.preparer(formulaire(Impact.SERVICE),
                conversation(StatutConversation.ESCALADEE), categorie(), false, true, false, employe));
    }

    // ---------- Affectation ----------

    @Test
    void affectationFixePrioriteTechnicienEtEcheance() {
        Ticket ticket = ticket(StatutTicket.NOUVEAU);
        List<HistoriqueTicket> lignes = TicketService.appliquerAffectation(ticket, technicien, Priorite.HAUTE, manager);

        assertEquals(StatutTicket.ASSIGNE, ticket.getStatut());
        assertEquals(technicien, ticket.getTechnicien());
        assertEquals(Priorite.HAUTE, ticket.getPriorite());
        assertEquals(ticket.getDateCreation().plusHours(8), ticket.getDateEcheance());
        // Priorité proposée MOYENNE, changée en HAUTE : deux lignes.
        assertEquals(List.of(ActionTicket.ASSIGNATION, ActionTicket.CHANGEMENT_PRIORITE), actions(lignes));
    }

    @Test
    void seulLeManagerAffecte() {
        assertThrows(AccesRefuseException.class, () -> TicketService.appliquerAffectation(
                ticket(StatutTicket.NOUVEAU), technicien, Priorite.HAUTE, technicien));
    }

    @Test
    void affectationExigeUnePrioriteEtUnTechnicienActif() {
        assertThrows(RegleMetierException.class, () -> TicketService.appliquerAffectation(
                ticket(StatutTicket.NOUVEAU), technicien, null, manager));
        technicien.setActif(false);
        assertThrows(RegleMetierException.class, () -> TicketService.appliquerAffectation(
                ticket(StatutTicket.NOUVEAU), technicien, Priorite.HAUTE, manager));
        assertThrows(RegleMetierException.class, () -> TicketService.appliquerAffectation(
                ticket(StatutTicket.NOUVEAU), employe, Priorite.HAUTE, manager));
    }

    @Test
    void reaffecterUnTicketEnCoursLeRameneAAssigne() {
        Ticket ticket = ticket(StatutTicket.EN_COURS);
        List<HistoriqueTicket> lignes = TicketService.appliquerAffectation(ticket, autreTechnicien, Priorite.MOYENNE, manager);
        assertEquals(StatutTicket.ASSIGNE, ticket.getStatut());
        assertEquals(List.of(ActionTicket.REASSIGNATION, ActionTicket.CHANGEMENT_STATUT), actions(lignes));
    }

    @Test
    void refuseDAffecterUnTicketResolu() {
        assertThrows(RegleMetierException.class, () -> TicketService.appliquerAffectation(
                ticket(StatutTicket.RESOLU), autreTechnicien, Priorite.MOYENNE, manager));
    }

    // ---------- Changements de statut ----------

    @Test
    void leTechnicienCommencePuisMetEnAttente() {
        Ticket ticket = ticket(StatutTicket.ASSIGNE);
        TicketService.appliquerStatut(ticket, StatutTicket.EN_COURS, technicien);
        List<HistoriqueTicket> lignes = TicketService.appliquerStatut(ticket, StatutTicket.EN_ATTENTE, technicien);
        assertEquals(StatutTicket.EN_ATTENTE, ticket.getStatut());
        assertEquals("EN_COURS", lignes.get(0).getAncienneValeur());
        assertEquals("EN_ATTENTE", lignes.get(0).getNouvelleValeur());
    }

    @Test
    void refuseUnChangementDeStatutInterdit() {
        Ticket ticket = ticket(StatutTicket.ASSIGNE);
        // ASSIGNE ne peut pas passer directement à EN_ATTENTE.
        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerStatut(ticket, StatutTicket.EN_ATTENTE, technicien));
        // Le technicien ne clôture pas et n'annule pas.
        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerStatut(ticket, StatutTicket.CLOTURE, technicien));
        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerStatut(ticket, StatutTicket.ANNULE, technicien));
        assertEquals(StatutTicket.ASSIGNE, ticket.getStatut());
    }

    @Test
    void unTicketClotureNeChangePlus() {
        Ticket ticket = ticket(StatutTicket.CLOTURE);
        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerStatut(ticket, StatutTicket.EN_COURS, technicien));
    }

    @Test
    void unTechnicienNeModifiePasLesTicketsDesAutres() {
        assertThrows(AccesRefuseException.class,
                () -> TicketService.appliquerStatut(ticket(StatutTicket.ASSIGNE), StatutTicket.EN_COURS, autreTechnicien));
    }

    // ---------- Résolution, confirmation, refus ----------

    @Test
    void resoudreExigeUneSolution() {
        Ticket ticket = ticket(StatutTicket.EN_COURS);
        assertThrows(RegleMetierException.class, () -> TicketService.appliquerResolution(ticket, "  ", technicien));
        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerStatut(ticket, StatutTicket.RESOLU, technicien));

        TicketService.appliquerResolution(ticket, "Redémarrer le routeur.", technicien);
        assertEquals(StatutTicket.RESOLU, ticket.getStatut());
        assertEquals("Redémarrer le routeur.", ticket.getSolution());
    }

    @Test
    void seulLeDemandeurConfirmeOuRefuse() {
        assertThrows(AccesRefuseException.class,
                () -> TicketService.appliquerConfirmation(ticket(StatutTicket.RESOLU), manager));
        assertThrows(AccesRefuseException.class,
                () -> TicketService.appliquerRefus(ticket(StatutTicket.RESOLU), autreEmploye));

        Ticket confirme = ticket(StatutTicket.RESOLU);
        TicketService.appliquerConfirmation(confirme, employe);
        assertEquals(StatutTicket.CLOTURE, confirme.getStatut());

        Ticket refuse = ticket(StatutTicket.RESOLU);
        TicketService.appliquerRefus(refuse, employe);
        assertEquals(StatutTicket.EN_COURS, refuse.getStatut());
    }

    // ---------- Annulation ----------

    @Test
    void annulationSeulementSiNouveau() {
        Ticket ticket = ticket(StatutTicket.NOUVEAU);
        TicketService.appliquerAnnulation(ticket, employe);
        assertEquals(StatutTicket.ANNULE, ticket.getStatut());

        assertThrows(RegleMetierException.class,
                () -> TicketService.appliquerAnnulation(ticket(StatutTicket.ASSIGNE), manager));
        assertThrows(AccesRefuseException.class,
                () -> TicketService.appliquerAnnulation(ticket(StatutTicket.NOUVEAU), technicien));
    }

    // ---------- Lecture ----------

    @Test
    void chacunNeVoitQueSesTickets() {
        Ticket ticket = ticket(StatutTicket.EN_COURS);
        TicketService.verifierLecture(ticket, employe);
        TicketService.verifierLecture(ticket, technicien);
        TicketService.verifierLecture(ticket, manager);
        assertThrows(AccesRefuseException.class, () -> TicketService.verifierLecture(ticket, autreEmploye));
        assertThrows(AccesRefuseException.class, () -> TicketService.verifierLecture(ticket, autreTechnicien));
    }

    // ---------- Données de test ----------

    private static Utilisateur utilisateur(String prenom, Role role) {
        Utilisateur u = new Utilisateur();
        u.setPrenom(prenom);
        u.setNom("Test");
        u.setRole(role);
        return u;
    }

    private Conversation conversation(StatutConversation statut) {
        Conversation conversation = new Conversation();
        conversation.setUtilisateur(employe);
        conversation.setStatut(statut);
        return conversation;
    }

    private static Categorie categorie() {
        Categorie categorie = new Categorie();
        categorie.setLibelle("Messagerie");
        categorie.setUrgenceDefaut(Urgence.MOYENNE);
        return categorie;
    }

    private static Ticket formulaire(Impact impact) {
        Ticket formulaire = new Ticket();
        formulaire.setTitre("Outlook ne s'ouvre plus");
        formulaire.setDescription("Le message d'erreur s'affiche au démarrage.");
        formulaire.setImpact(impact);
        return formulaire;
    }

    private Ticket preparer(Ticket formulaire, boolean travailBloque) {
        return TicketService.preparer(formulaire, conversation(StatutConversation.OUVERTE), categorie(),
                travailBloque, true, false, employe);
    }

    /** Un ticket de l'employé, déjà affecté au technicien sauf s'il est NOUVEAU. */
    private Ticket ticket(StatutTicket statut) {
        Ticket ticket = preparer(formulaire(Impact.SERVICE), false);
        if (statut != StatutTicket.NOUVEAU) {
            ticket.setTechnicien(technicien);
            ticket.setPriorite(Priorite.MOYENNE);
        }
        ticket.setStatut(statut);
        return ticket;
    }

    private static List<ActionTicket> actions(List<HistoriqueTicket> lignes) {
        return lignes.stream().map(HistoriqueTicket::getAction).toList();
    }
}
