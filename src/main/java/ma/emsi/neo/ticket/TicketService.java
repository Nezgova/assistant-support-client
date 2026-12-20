package ma.emsi.neo.ticket;

import jakarta.persistence.EntityManager;
import jakarta.persistence.OptimisticLockException;
import ma.emsi.neo.assistant.ConversationDao;
import ma.emsi.neo.commun.AccesRefuseException;
import ma.emsi.neo.commun.JpaUtil;
import ma.emsi.neo.commun.RegleMetierException;
import ma.emsi.neo.modele.ActionTicket;
import ma.emsi.neo.modele.Categorie;
import ma.emsi.neo.modele.Conversation;
import ma.emsi.neo.modele.Emetteur;
import ma.emsi.neo.modele.HistoriqueTicket;
import ma.emsi.neo.modele.MessageChat;
import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutConversation;
import ma.emsi.neo.modele.StatutTicket;
import ma.emsi.neo.modele.Ticket;
import ma.emsi.neo.modele.Urgence;
import ma.emsi.neo.modele.Utilisateur;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Règles de gestion des tickets (RG-02, RG-03, RG-05 à RG-14).
 *
 * Chaque action publique charge le ticket, appelle une méthode « appliquer... » qui vérifie les droits
 * et les règles puis modifie le ticket, et enregistre le tout avec l'historique dans un seul
 * JpaUtil.ecrire. Les méthodes « appliquer... » n'utilisent pas la base : les tests les appellent directement.
 */
public class TicketService {

    private static final int TITRE_MAXIMUM = 150;

    /** Le cycle de vie de la section 5 de la conception. Toute autre transition est refusée. */
    private static final Map<StatutTicket, Set<StatutTicket>> TRANSITIONS = new EnumMap<>(StatutTicket.class);

    static {
        TRANSITIONS.put(StatutTicket.NOUVEAU, EnumSet.of(StatutTicket.ASSIGNE, StatutTicket.ANNULE));
        // ASSIGNE vers ASSIGNE : le manager réaffecte le ticket à un autre technicien.
        TRANSITIONS.put(StatutTicket.ASSIGNE, EnumSet.of(StatutTicket.ASSIGNE, StatutTicket.EN_COURS));
        TRANSITIONS.put(StatutTicket.EN_COURS,
                EnumSet.of(StatutTicket.ASSIGNE, StatutTicket.EN_ATTENTE, StatutTicket.RESOLU));
        TRANSITIONS.put(StatutTicket.EN_ATTENTE, EnumSet.of(StatutTicket.ASSIGNE, StatutTicket.EN_COURS));
        TRANSITIONS.put(StatutTicket.RESOLU, EnumSet.of(StatutTicket.EN_COURS, StatutTicket.CLOTURE));
        TRANSITIONS.put(StatutTicket.CLOTURE, EnumSet.noneOf(StatutTicket.class));
        TRANSITIONS.put(StatutTicket.ANNULE, EnumSet.noneOf(StatutTicket.class));
    }

    /** Ce que le technicien peut faire avec changerStatut. RESOLU passe par resoudre (RG-10). */
    private static final Set<StatutTicket> STATUTS_DU_TECHNICIEN = EnumSet.of(StatutTicket.EN_COURS, StatutTicket.EN_ATTENTE);

    private final TicketDao tickets = new TicketDao();
    private final ConversationDao conversations = new ConversationDao();

    // ---------- Création ----------

    /**
     * Crée le ticket depuis une conversation de l'employé (RG-02, RG-03) et calcule la priorité proposée (RG-05).
     * Seuls le titre, la description, l'impact, la catégorie et la conversation du formulaire sont repris.
     */
    public Ticket creer(Ticket t, boolean travailBloque, Utilisateur u) {
        if (u.getRole() != Role.EMPLOYE) {
            throw new AccesRefuseException();
        }
        if (t.getConversation() == null || t.getConversation().getId() == null) {
            throw new RegleMetierException("Un ticket se crée depuis une conversation avec l'assistant.");
        }
        Long conversationId = t.getConversation().getId();
        boolean assistantARepondu = conversations.messages(conversationId).stream()
                .anyMatch(message -> message.getEmetteur() == Emetteur.ASSISTANT);
        boolean ticketExistant = tickets.existePourConversation(conversationId);

        return JpaUtil.ecrire(em -> {
            Conversation conversation = em.find(Conversation.class, conversationId);
            Categorie categorie = t.getCategorie() == null || t.getCategorie().getId() == null
                    ? null : em.find(Categorie.class, t.getCategorie().getId());
            Ticket ticket = preparer(t, conversation, categorie, travailBloque, assistantARepondu, ticketExistant, u);
            em.persist(ticket);
            em.persist(ligne(ticket, u, ActionTicket.CREATION, null, StatutTicket.NOUVEAU.name()));
            conversation.setStatut(StatutConversation.ESCALADEE);
            conversation.setDateFin(LocalDateTime.now());
            return ticket;
        });
    }

    /** Vérifie le formulaire et construit un ticket neuf. */
    static Ticket preparer(Ticket formulaire, Conversation conversation, Categorie categorie, boolean travailBloque,
                           boolean assistantARepondu, boolean ticketExistant, Utilisateur u) {
        // RG-09 : la conversation doit appartenir à l'employé connecté.
        if (conversation == null || !memePersonne(conversation.getUtilisateur(), u)) {
            throw new AccesRefuseException();
        }
        if (ticketExistant || conversation.getStatut() == StatutConversation.ESCALADEE) {
            throw new RegleMetierException("Cette conversation a déjà donné un ticket.");
        }
        if (conversation.getStatut() != StatutConversation.OUVERTE) {
            throw new RegleMetierException("Cette conversation est terminée. Commencez-en une nouvelle.");
        }
        if (!assistantARepondu) {
            throw new RegleMetierException("Décrivez d'abord votre problème à l'assistant.");
        }
        String titre = texte(formulaire.getTitre(), "Donnez un titre au ticket.");
        if (titre.length() > TITRE_MAXIMUM) {
            throw new RegleMetierException("Le titre est trop long : " + TITRE_MAXIMUM + " caractères au maximum.");
        }
        if (categorie == null || !categorie.isActive()) {
            throw new RegleMetierException("Choisissez une catégorie.");
        }
        if (formulaire.getImpact() == null) {
            throw new RegleMetierException("Indiquez qui est touché par le problème.");
        }

        Ticket ticket = new Ticket();
        ticket.setTitre(titre);
        ticket.setDescription(texte(formulaire.getDescription(), "Décrivez le problème."));
        ticket.setImpact(formulaire.getImpact());
        ticket.setCategorie(categorie);
        ticket.setConversation(conversation);
        // RG-02 : le demandeur est toujours l'utilisateur de la conversation, jamais une valeur du formulaire.
        ticket.setDemandeur(conversation.getUtilisateur());
        ticket.setUrgence(travailBloque ? Urgence.HAUTE : categorie.getUrgenceDefaut());
        ticket.setPrioriteProposee(CalculateurPriorite.calculer(ticket.getImpact(), ticket.getUrgence()));
        return ticket;
    }

    // ---------- Actions sur un ticket existant ----------

    /** RG-06, RG-07 : le manager fixe la priorité finale et affecte (ou réaffecte) à un technicien actif. */
    public void affecter(Long id, Long technicienId, Priorite p, Utilisateur u) {
        enregistrer(em -> {
            Ticket ticket = charger(em.find(Ticket.class, id));
            Utilisateur technicien = technicienId == null ? null : em.find(Utilisateur.class, technicienId);
            appliquerAffectation(ticket, technicien, p, u).forEach(em::persist);
            return null;
        });
    }

    public void changerStatut(Long id, StatutTicket s, Utilisateur u) {
        modifier(id, ticket -> appliquerStatut(ticket, s, u));
    }

    public void resoudre(Long id, String solution, Utilisateur u) {
        modifier(id, ticket -> appliquerResolution(ticket, solution, u));
    }

    public void confirmer(Long id, Utilisateur u) {
        modifier(id, ticket -> appliquerConfirmation(ticket, u));
    }

    public void refuser(Long id, Utilisateur u) {
        modifier(id, ticket -> appliquerRefus(ticket, u));
    }

    public void annuler(Long id, Utilisateur u) {
        modifier(id, ticket -> appliquerAnnulation(ticket, u));
    }

    /** RG-08, RG-09 : renvoie le ticket seulement si l'utilisateur a le droit de le voir. */
    public Ticket consulter(Long id, Utilisateur u) {
        Ticket ticket = charger(tickets.trouver(id));
        verifierLecture(ticket, u);
        return ticket;
    }

    public List<HistoriqueTicket> historique(Long id, Utilisateur u) {
        consulter(id, u);
        return tickets.historique(id);
    }

    /** L'historique écrit en phrases, pour la page du ticket. */
    public List<LigneHistorique> historiqueLisible(Long id, Utilisateur u) {
        return historique(id, u).stream().map(LigneHistorique::new).toList();
    }

    /** La conversation avec l'assistant qui a donné le ticket, pour le manager et le technicien. */
    public List<MessageChat> echange(Long id, Utilisateur u) {
        Ticket ticket = consulter(id, u);
        return ticket.getConversation() == null ? List.of() : conversations.messages(ticket.getConversation().getId());
    }

    // ---------- Listes pour les pages ----------

    /** Employé : ses tickets. Technicien : ceux qui lui sont affectés. Manager : tous, sauf ceux à affecter. */
    public List<Ticket> mesTickets(Utilisateur u) {
        return switch (u.getRole()) {
            case EMPLOYE -> tickets.duDemandeur(u.getId());
            case TECHNICIEN -> tickets.duTechnicien(u.getId());
            case MANAGER -> tickets.saufStatut(StatutTicket.NOUVEAU);
        };
    }

    /** La même liste que mesTickets, réduite par les filtres de la page (tâche 13). */
    public List<Ticket> mesTickets(Utilisateur u, FiltreTickets filtre) {
        return filtre.isVide() ? mesTickets(u) : tickets.rechercher(u, filtre);
    }

    /** Statuts proposés dans le filtre. Le manager ne voit pas les NOUVEAU dans cette liste : ils sont en haut, à affecter. */
    public static List<StatutTicket> statutsFiltrables(Utilisateur u) {
        return Arrays.stream(StatutTicket.values())
                .filter(s -> u.getRole() != Role.MANAGER || s != StatutTicket.NOUVEAU)
                .toList();
    }

    /** Manager : les tickets NOUVEAU, les plus prioritaires d'abord, puis les plus anciens. */
    public List<Ticket> aAffecter(Utilisateur u) {
        exigerRole(u, Role.MANAGER);
        List<Ticket> liste = new ArrayList<>(tickets.parStatut(StatutTicket.NOUVEAU));
        liste.sort(ORDRE_A_AFFECTER);
        return liste;
    }

    /** L'ordre de l'enum Priorite va de CRITIQUE à BASSE. */
    static final Comparator<Ticket> ORDRE_A_AFFECTER = Comparator
            .comparing(Ticket::getPrioriteProposee)
            .thenComparing(Ticket::getDateCreation);

    /** Manager : les techniciens actifs et leur charge actuelle. */
    public List<ChargeTechnicien> techniciens(Utilisateur u) {
        exigerRole(u, Role.MANAGER);
        return tickets.techniciensActifs().stream()
                .map(t -> new ChargeTechnicien(t, tickets.enCours(t.getId())))
                .toList();
    }

    /** Employé : catégories proposées dans le formulaire de création. */
    public List<Categorie> categories(Utilisateur u) {
        exigerRole(u, Role.EMPLOYE);
        return tickets.categoriesActives();
    }

    /**
     * Prépare un formulaire vide relié à la conversation et à la catégorie choisies.
     * Les entités n'ont pas de setId : on les charge. creer vérifie ensuite tous les droits et toutes les règles.
     */
    public Ticket formulaire(Long conversationId, Long categorieId) {
        Ticket t = new Ticket();
        if (conversationId != null) {
            t.setConversation(conversations.trouver(conversationId));
        }
        if (categorieId != null) {
            t.setCategorie(tickets.categorie(categorieId));
        }
        return t;
    }

    // ---------- Règles, sans base de données ----------

    static List<HistoriqueTicket> appliquerAffectation(Ticket ticket, Utilisateur technicien, Priorite p, Utilisateur u) {
        exigerRole(u, Role.MANAGER);
        if (p == null) {
            throw new RegleMetierException("Choisissez la priorité avant d'affecter le ticket.");
        }
        if (technicien == null || technicien.getRole() != Role.TECHNICIEN || !technicien.isActif()) {
            throw new RegleMetierException("Choisissez un technicien actif.");
        }
        verifierTransition(ticket, StatutTicket.ASSIGNE);

        List<HistoriqueTicket> lignes = new ArrayList<>();
        Utilisateur ancienTechnicien = ticket.getTechnicien();
        if (!memePersonne(ancienTechnicien, technicien)) {
            ActionTicket action = ancienTechnicien == null ? ActionTicket.ASSIGNATION : ActionTicket.REASSIGNATION;
            lignes.add(ligne(ticket, u, action,
                    ancienTechnicien == null ? null : ancienTechnicien.getNomComplet(), technicien.getNomComplet()));
        }
        // À la première affectation, on compare à la priorité proposée.
        Priorite anciennePriorite = ticket.getPriorite() != null ? ticket.getPriorite() : ticket.getPrioriteProposee();
        if (anciennePriorite != p) {
            lignes.add(ligne(ticket, u, ActionTicket.CHANGEMENT_PRIORITE, nom(anciennePriorite), p.name()));
        }
        // Une réaffectation d'un ticket EN_COURS ou EN_ATTENTE le ramène à ASSIGNE.
        if (ticket.getStatut() != StatutTicket.NOUVEAU && ticket.getStatut() != StatutTicket.ASSIGNE) {
            lignes.add(changement(ticket, StatutTicket.ASSIGNE, u));
        }
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Rien n'a changé : même technicien et même priorité.");
        }

        // La base exige le technicien et la priorité en même temps (contrainte ck_ticket_prise_en_charge).
        ticket.setTechnicien(technicien);
        ticket.setPriorite(p);
        ticket.setStatut(StatutTicket.ASSIGNE);
        ticket.setDateAssignation(LocalDateTime.now());
        // RG-13 : délai compté depuis la création, en heures réelles.
        ticket.setDateEcheance(ticket.getDateCreation().plusHours(p.getDelaiHeures()));
        return lignes;
    }

    /** Le technicien commence, met en attente ou reprend un ticket. */
    static List<HistoriqueTicket> appliquerStatut(Ticket ticket, StatutTicket s, Utilisateur u) {
        exigerTechnicienAffecte(ticket, u);
        if (s == StatutTicket.RESOLU) {
            throw new RegleMetierException("Saisissez la solution pour résoudre le ticket.");
        }
        if (!STATUTS_DU_TECHNICIEN.contains(s)) {
            throw new RegleMetierException("Ce changement de statut n'est pas autorisé.");
        }
        verifierTransition(ticket, s);
        return passer(ticket, s, u);
    }

    /** RG-10 : pas de résolution sans solution. */
    static List<HistoriqueTicket> appliquerResolution(Ticket ticket, String solution, Utilisateur u) {
        exigerTechnicienAffecte(ticket, u);
        String texte = texte(solution, "Décrivez la solution avant de résoudre le ticket.");
        verifierTransition(ticket, StatutTicket.RESOLU);
        ticket.setSolution(texte);
        ticket.setDateResolution(LocalDateTime.now());
        return passer(ticket, StatutTicket.RESOLU, u);
    }

    /** RG-11 : seul le demandeur confirme la résolution. */
    static List<HistoriqueTicket> appliquerConfirmation(Ticket ticket, Utilisateur u) {
        exigerDemandeur(ticket, u);
        verifierTransition(ticket, StatutTicket.CLOTURE);
        ticket.setDateCloture(LocalDateTime.now());
        return passer(ticket, StatutTicket.CLOTURE, u);
    }

    /** RG-11 : le demandeur refuse la solution, le ticket retourne au technicien. */
    static List<HistoriqueTicket> appliquerRefus(Ticket ticket, Utilisateur u) {
        exigerDemandeur(ticket, u);
        if (ticket.getStatut() != StatutTicket.RESOLU) {
            throw new RegleMetierException("Seul un ticket résolu peut être refusé.");
        }
        ticket.setDateResolution(null);
        return passer(ticket, StatutTicket.EN_COURS, u);
    }

    /** RG-12 : annulation d'un ticket NOUVEAU, par son demandeur ou le manager. */
    static List<HistoriqueTicket> appliquerAnnulation(Ticket ticket, Utilisateur u) {
        if (u.getRole() != Role.MANAGER && !memePersonne(ticket.getDemandeur(), u)) {
            throw new AccesRefuseException();
        }
        if (ticket.getStatut() != StatutTicket.NOUVEAU) {
            throw new RegleMetierException("Un ticket ne peut être annulé que s'il n'a pas encore été affecté.");
        }
        return passer(ticket, StatutTicket.ANNULE, u);
    }

    static void verifierLecture(Ticket ticket, Utilisateur u) {
        boolean autorise = switch (u.getRole()) {
            case MANAGER -> true;
            case TECHNICIEN -> memePersonne(ticket.getTechnicien(), u);
            case EMPLOYE -> memePersonne(ticket.getDemandeur(), u);
        };
        if (!autorise) {
            throw new AccesRefuseException();
        }
    }

    static void verifierTransition(Ticket ticket, StatutTicket vers) {
        if (!TRANSITIONS.get(ticket.getStatut()).contains(vers)) {
            throw new RegleMetierException("Un ticket « " + ticket.getStatut().getLibelle()
                    + " » ne peut pas passer à « " + vers.getLibelle() + " ».");
        }
    }

    // ---------- Outils ----------

    /** Charge le ticket, applique l'action et ajoute l'historique dans la même transaction (RG-14). */
    private void modifier(Long id, Function<Ticket, List<HistoriqueTicket>> action) {
        enregistrer(em -> {
            Ticket ticket = charger(em.find(Ticket.class, id));
            action.apply(ticket).forEach(em::persist);
            return null;
        });
    }

    /**
     * JpaUtil.ecrire, avec un message clair si un autre utilisateur a modifié le ticket au même moment.
     * Hibernate compare alors la colonne version (@Version) et lance OptimisticLockException,
     * souvent enveloppée dans une autre exception au moment du commit.
     */
    private static <T> T enregistrer(Function<EntityManager, T> action) {
        try {
            return JpaUtil.ecrire(action);
        } catch (RuntimeException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof OptimisticLockException) {
                    throw new RegleMetierException("Ce ticket vient d'être modifié. Rechargez la page.");
                }
            }
            throw e;
        }
    }

    private static Ticket charger(Ticket ticket) {
        if (ticket == null) {
            throw new AccesRefuseException();
        }
        return ticket;
    }

    private static List<HistoriqueTicket> passer(Ticket ticket, StatutTicket s, Utilisateur u) {
        HistoriqueTicket ligne = changement(ticket, s, u);
        ticket.setStatut(s);
        return List.of(ligne);
    }

    private static HistoriqueTicket changement(Ticket ticket, StatutTicket s, Utilisateur u) {
        return ligne(ticket, u, ActionTicket.CHANGEMENT_STATUT, ticket.getStatut().name(), s.name());
    }

    private static HistoriqueTicket ligne(Ticket ticket, Utilisateur auteur, ActionTicket action,
                                          String ancienne, String nouvelle) {
        HistoriqueTicket ligne = new HistoriqueTicket();
        ligne.setTicket(ticket);
        ligne.setAuteur(auteur);
        ligne.setAction(action);
        ligne.setAncienneValeur(ancienne);
        ligne.setNouvelleValeur(nouvelle);
        return ligne;
    }

    private static void exigerRole(Utilisateur u, Role role) {
        if (u.getRole() != role) {
            throw new AccesRefuseException();
        }
    }

    /** RG-08 : un technicien ne modifie que ses tickets. */
    private static void exigerTechnicienAffecte(Ticket ticket, Utilisateur u) {
        exigerRole(u, Role.TECHNICIEN);
        if (!memePersonne(ticket.getTechnicien(), u)) {
            throw new AccesRefuseException();
        }
    }

    private static void exigerDemandeur(Ticket ticket, Utilisateur u) {
        if (!memePersonne(ticket.getDemandeur(), u)) {
            throw new AccesRefuseException();
        }
    }

    /** Compare par identifiant : l'objet en session n'est pas celui chargé par Hibernate. */
    static boolean memePersonne(Utilisateur a, Utilisateur b) {
        if (a == null || b == null) {
            return false;
        }
        return a == b || (a.getId() != null && a.getId().equals(b.getId()));
    }

    private static String texte(String valeur, String messageSiVide) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(messageSiVide);
        }
        return valeur.trim();
    }

    private static String nom(Priorite p) {
        return p == null ? null : p.name();
    }
}
