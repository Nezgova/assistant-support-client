# Architecture et logique métier

## 1. Choix techniques

| Besoin | Choix | Raison |
|---|---|---|
| Langage | Java 17 | Version déjà utilisée en cours |
| Web | Servlets, JSP et JSTL (Jakarta EE 10) | Demandé par le sujet, et vu en cours |
| Temps réel | Jakarta WebSocket 2.1 | Demandé par le sujet |
| Serveur | Tomcat 10.1 | Léger, gère les packages `jakarta.*` |
| Données | JPA avec Hibernate 6.4 | Moins de code que JDBC, vu en cours |
| Base | MariaDB de XAMPP, ou MySQL 8 | Facile à installer pour les trois membres |
| Appel à l'IA | `java.net.http.HttpClient` | Imposé par le sujet |
| JSON | Jackson | Lecture des réponses de l'API |
| Mots de passe | PBKDF2, fourni par le JDK | Aucune bibliothèque à ajouter |
| Tests | JUnit 5 | Standard en Java |
| Construction | Maven, packaging `war` | Même projet sur tous les postes |

**Attention : le Tomcat 8.5 fourni par XAMPP ne convient pas.** Il utilise `javax.*` et non `jakarta.*`. On utilise XAMPP pour la base seulement.

## 2. Architecture en couches

```mermaid
%% nom: 07-architecture
flowchart TB
    N["Navigateur"]
    subgraph TOMCAT["Tomcat 10.1"]
        F["Filtre d'authentification"]
        P["Présentation<br/>Servlets, JSP, WebSocket"]
        S["Service<br/>Règles de gestion, transactions"]
        D["DAO<br/>JPA / Hibernate"]
        I["ClientIA<br/>java.net.http"]
    end
    B[("MariaDB / MySQL")]
    X["API d'IA"]
    N -->|"HTTP, WebSocket"| F --> P --> S
    S --> D --> B
    S --> I -->|"HTTPS"| X
```

- La **présentation** lit la requête, appelle un service et affiche le résultat. Elle ne contient aucune règle de gestion.
- Le **service** vérifie les droits et les règles, et gère la transaction.
- Le **DAO** lit et écrit en base. Il ne prend aucune décision.

C'est une seule application (un monolithe). Des microservices seraient inutiles pour cette taille et pour trois personnes.

## 3. Packages

Chaque package a un seul responsable, pour limiter les conflits Git.

| Package `ma.emsi.support.…` | Contenu | Responsable |
|---|---|---|
| `commun` | `JpaUtil`, configuration, exceptions | Mohamed |
| `modele` | Toutes les entités et énumérations | Mohamed |
| `ticket` | `TicketDao`, `TicketService`, `CalculateurPriorite`, servlets | Abdelouafi |
| `connaissance` | `ArticleDao`, `ArticleService`, servlets | Abdelouafi |
| `assistant` | `AssistantService`, `RechercheArticles`, `ClientIA`, `ConversationDao`, `AssistantEndpoint` | Mohamed |
| `compte` | Connexion, filtre, `UtilisateurService`, catégories | Soufiane |
| `tempsreel` | `TicketEndpoint`, `MessageTicketService` | Soufiane |
| `pilotage` | Tableau de bord, export | Soufiane |
| `brouillon` | `BrouillonService` : ticket prérempli | Soufiane |

## 4. Contrats entre les membres

Ces signatures permettent à chacun d'avancer sans attendre les autres. Mohamed les ajoute au projet dès le départ. **Toute modification se décide à trois.**

```java
// Placé en session sous la clé "utilisateur" par la connexion (Soufiane)
public record UtilisateurConnecte(Long id, String nomComplet, Role role) {}

// Fourni par Abdelouafi
public interface TicketService {
    Ticket creer(DemandeTicket demande, UtilisateurConnecte u);
    Ticket affecter(Long ticketId, Long technicienId, Priorite priorite, UtilisateurConnecte u);
    Ticket changerStatut(Long ticketId, StatutTicket statut, UtilisateurConnecte u);
    Ticket resoudre(Long ticketId, String solution, UtilisateurConnecte u);
    Ticket confirmer(Long ticketId, UtilisateurConnecte u);
    Ticket refuser(Long ticketId, UtilisateurConnecte u);
    Ticket annuler(Long ticketId, UtilisateurConnecte u);
    Ticket consulter(Long ticketId, UtilisateurConnecte u);          // vérifie le droit d'accès
    List<Ticket> rechercher(FiltreTicket filtre, UtilisateurConnecte u);
}
public record DemandeTicket(Long conversationId, String titre, String description,
                            Long categorieId, Impact impact, boolean travailBloque) {}
public record FiltreTicket(String texte, StatutTicket statut, Priorite priorite,
                           Long categorieId, Long technicienId) {}   // null = pas de filtre

// Fourni par Mohamed
public interface AssistantService {
    Conversation demarrer(UtilisateurConnecte u);
    ReponseAssistant repondre(Long conversationId, String texte, UtilisateurConnecte u);
    void marquerResolue(Long conversationId, UtilisateurConnecte u);
}
public record ReponseAssistant(String texte, List<Article> articles, boolean secours) {}
public interface ClientIA {
    String generer(String consigne, List<MessageChat> messages) throws IAException;
}

// Fourni par Soufiane, appelé par Abdelouafi pour afficher le formulaire
public interface BrouillonService {
    BrouillonTicket proposerBrouillon(Long conversationId, UtilisateurConnecte u);
}
public record BrouillonTicket(String titre, String description, Long categorieId, Impact impact) {}

// Déclaré par Mohamed, appelé par Abdelouafi, implémenté par Soufiane
public interface EcouteurTicket {
    void surEvenement(EvenementTicket evenement);                    // appelé après le commit
}
public record EvenementTicket(Long ticketId, ActionTicket action, String nouvelleValeur,
                              Long demandeurId, Long technicienId) {}
```

`TicketService.creer` passe lui-même la conversation à `ESCALADEE`, dans la même transaction que la création du ticket.

## 5. Adresses

| Adresse | Méthodes | Rôles | Responsable |
|---|---|---|---|
| `/connexion`, `/deconnexion` | GET, POST | Public ; connecté | Soufiane |
| `/assistant` | GET | Employé | Mohamed |
| `/ws/assistant/{conversationId}` | WebSocket | Employé | Mohamed |
| `/articles`, `/articles/edition` | GET, POST | Tous en lecture ; technicien et manager en écriture | Abdelouafi |
| `/tickets`, `/tickets/detail` | GET | Tous, selon RG-08 et RG-09 | Abdelouafi |
| `/tickets/nouveau` | GET, POST | Employé | Abdelouafi |
| `/tickets/action` | POST | Selon l'action | Abdelouafi |
| `/ws/tickets/{ticketId}` | WebSocket | Demandeur, technicien affecté, manager | Soufiane |
| `/tableau-de-bord`, `/tickets/export` | GET | Manager | Soufiane |
| `/comptes`, `/categories` | GET, POST | Manager | Soufiane |

## 6. Fonctionnement de l'assistant

1. Enregistrer le message de l'employé.
2. Chercher les articles `PUBLIE` les plus proches (index `FULLTEXT`, 3 résultats au maximum). Ignorer les mots vides comme « ne », « pas », « mon », et les scores trop faibles.
3. Envoyer à l'API : la consigne, les articles et les 10 derniers messages.
4. Enregistrer la réponse et les articles cités, puis l'afficher.

**Consigne de l'assistant :** répondre en français, en étapes courtes, uniquement à partir des articles fournis. Si aucun article ne convient, le dire et proposer un ticket. Ne jamais demander de mot de passe.

**Si l'API échoue** (erreur, quota, plus de 20 secondes) : `AssistantService` affiche directement les articles trouvés et propose un ticket.

`ClientIA` a deux implémentations, choisies par `IA_MODE` :

- `ClientIAHttp` : le vrai appel avec `java.net.http` ;
- `ClientIASimule` : des réponses locales, pour les tests et une démonstration sans réseau.

Aucune transaction de base de données ne reste ouverte pendant l'appel à l'API, car il peut durer plusieurs secondes.

## 7. Sécurité

| Risque | Mesure |
|---|---|
| Mot de passe volé | Hash PBKDF2 avec sel, jamais de mot de passe en clair |
| Accès non autorisé | Filtre pour les pages, et vérification des droits **dans le service** |
| Injection SQL | Requêtes JPA avec paramètres |
| Script dans un message (XSS) | `<c:out>` dans les JSP, `textContent` en JavaScript. La réponse de l'IA est traitée comme une saisie utilisateur. |
| Requête forgée (CSRF) | Jeton dans les formulaires, cookie `SameSite=Lax`, vérification de l'origine WebSocket |
| Clé d'API exposée | Variable d'environnement, jamais dans Git ni dans le navigateur |
| Données envoyées à l'IA | Ni nom ni e-mail de l'employé. Un avertissement demande de ne pas saisir de mot de passe. |
| Consigne détournée par un utilisateur | L'assistant répond seulement du texte. Il ne peut rien modifier ; l'employé valide toujours le ticket. |
| Deux modifications simultanées | `@Version` sur `Ticket` |

## 8. Gestion des erreurs

| Exception | Cas | Résultat |
|---|---|---|
| `ValidationException` | Champ vide ou invalide | Formulaire réaffiché avec le message |
| `RegleMetierException` | Transition interdite, conversation déjà escaladée | Message clair |
| `AccesRefuseException` | Droits insuffisants | Page 403 |
| `IntrouvableException` | Identifiant inconnu | Page 404 |
| `IAException` | API indisponible | Réponse de secours |

Les erreurs sont journalisées avec `java.util.logging`, sans mot de passe ni clé.
