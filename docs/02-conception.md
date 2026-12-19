# Dossier de conception

1. [Cas d'utilisation](#1-cas-dutilisation)
2. [Règles de gestion](#2-règles-de-gestion)
3. [Calcul de la priorité](#3-calcul-de-la-priorité)
4. [Diagramme de classes](#4-diagramme-de-classes)
5. [Cycle de vie d'un ticket](#5-cycle-de-vie-dun-ticket)
6. [Diagrammes de séquence](#6-diagrammes-de-séquence)
7. [Modèle de données](#7-modèle-de-données)
8. [Maquettes](#8-maquettes)

Les diagrammes sont aussi disponibles en PNG dans [diagrammes/](diagrammes/), pour le rapport.

## 1. Cas d'utilisation

```mermaid
%% nom: 01-cas-utilisation
flowchart LR
    E["👤 Employé"]
    T["👤 Technicien"]
    M["👤 Manager"]
    IA["⚙️ API d'IA"]
    subgraph S["Assistant de support client"]
        U1(["Discuter avec l'assistant"])
        U2(["Chercher dans la base de connaissances"])
        U3(["Créer un ticket"])
        U4(["Suivre ses tickets"])
        U5(["Confirmer ou refuser la résolution"])
        U6(["Discuter en temps réel sur un ticket"])
        U7(["Traiter un ticket"])
        U8(["Gérer les articles"])
        U9(["Valider la priorité et affecter"])
        U10(["Consulter le tableau de bord"])
        U11(["Exporter les tickets"])
        U12(["Gérer les comptes et catégories"])
    end
    E --- U1
    E --- U4
    E --- U5
    E --- U6
    T --- U6
    T --- U7
    T --- U8
    M --- U8
    M --- U9
    M --- U10
    M --- U11
    M --- U12
    U1 --- IA
    U1 -. "«include»" .-> U2
    U3 -. "«extend»" .-> U1
```

Tous les cas d'utilisation exigent une connexion. « Créer un ticket » **étend** « Discuter avec l'assistant » : le ticket n'est possible qu'à partir d'une conversation.

### Scénario détaillé : signaler un problème

| | |
|---|---|
| **Acteur** | Employé |
| **Précondition** | L'employé est connecté |
| **Scénario principal** | 1. L'employé décrit son problème. 2. Le système cherche les articles proches. 3. L'assistant propose une solution et cite les articles. 4. L'employé indique que le problème est résolu. 5. La conversation passe à `RESOLUE`. |
| **Variante A : pas résolu** | 4a. L'employé demande un ticket. 4b. L'assistant propose un titre, une description, une catégorie et un impact. 4c. L'employé corrige et valide. 4d. Le système calcule la priorité et crée le ticket. 4e. La conversation passe à `ESCALADEE`. |
| **Variante B : IA indisponible** | 3a. Le système affiche directement les articles trouvés. 3b. L'employé peut créer un ticket avec un formulaire vide. |

## 2. Règles de gestion

| Code | Règle |
|---|---|
| RG-01 | Un compte a un seul rôle : `EMPLOYE`, `TECHNICIEN` ou `MANAGER`. Un compte inactif ne peut pas se connecter. |
| RG-02 | Un ticket est toujours créé depuis une conversation de son demandeur, après au moins une réponse de l'assistant. |
| RG-03 | Une conversation donne au plus un ticket. |
| RG-04 | Si l'API d'IA ne répond pas, la réponse de secours compte comme une réponse. L'employé n'est jamais bloqué. |
| RG-05 | La priorité proposée est calculée à partir de l'impact et de l'urgence (section 3). |
| RG-06 | Seul le manager fixe la priorité finale. Il peut modifier la priorité proposée. |
| RG-07 | Seul le manager affecte un ticket, à un technicien actif. L'affectation exige une priorité finale. |
| RG-08 | Un technicien ne modifie que les tickets qui lui sont affectés. |
| RG-09 | Un employé ne voit que ses propres tickets et conversations. |
| RG-10 | Pour passer un ticket à `RESOLU`, le technicien doit saisir une solution. |
| RG-11 | Seul le demandeur confirme la résolution (`CLOTURE`) ou la refuse (retour à `EN_COURS`). |
| RG-12 | Un ticket ne peut être annulé que s'il est `NOUVEAU`, par son demandeur ou le manager. |
| RG-13 | L'échéance vaut la date de création plus le délai de la priorité finale. |
| RG-14 | Toute création, affectation ou modification de statut ou de priorité ajoute une ligne à l'historique. L'historique ne se modifie pas. |
| RG-15 | L'assistant n'utilise que les articles `PUBLIE`. |
| RG-16 | Un compte, une catégorie ou un ticket n'est jamais supprimé : il est désactivé, annulé ou clôturé. |

## 3. Calcul de la priorité

La méthode vient des bonnes pratiques ITIL : **priorité = impact × urgence**.

- **Impact** : qui est touché ? L'employé répond dans le formulaire.
- **Urgence** : à quelle vitesse faut-il agir ? Elle vient de la catégorie. Si l'employé coche « Je ne peux plus travailler », elle passe à `HAUTE`.

| Impact \ Urgence | HAUTE | MOYENNE | BASSE |
|---|---|---|---|
| **ENTREPRISE** | CRITIQUE | HAUTE | MOYENNE |
| **SERVICE** | HAUTE | MOYENNE | BASSE |
| **INDIVIDUEL** | MOYENNE | BASSE | BASSE |

| Priorité | Délai de résolution | Exemple |
|---|---|---|
| CRITIQUE | 4 h | Plus d'Internet dans toute l'entreprise |
| HAUTE | 8 h | Plus d'Internet dans un service |
| MOYENNE | 48 h | Un ordinateur ne démarre plus |
| BASSE | 120 h | Demande d'installation d'un logiciel |

Urgence par défaut de chaque catégorie :

| Catégorie | Urgence |
|---|---|
| Sécurité | HAUTE |
| Matériel : poste | HAUTE |
| Réseau et Internet | HAUTE |
| Compte et mot de passe | MOYENNE |
| Messagerie | MOYENNE |
| Logiciel : anomalie | MOYENNE |
| Périphérique | MOYENNE |
| Installation | BASSE |
| Question | BASSE |

ITIL n'impose pas de délais : ceux-ci sont un choix de l'équipe. Ils sont comptés en heures réelles, week-ends compris, pour rester simples.

Sources : [InvGate, ITIL Priority Matrix](https://blog.invgate.com/itil-priority-matrix), [GLPI, matrice de priorité](https://help.glpi-project.org/documentation/fr/modules/assistance/prioritymatrix).

## 4. Diagramme de classes

```mermaid
%% nom: 02-classes
classDiagram
    direction LR
    class Utilisateur {
        -Long id
        -String nom
        -String prenom
        -String email
        -String motDePasseHash
        -Role role
        -String service
        -boolean actif
        -LocalDateTime dateCreation
        +nomComplet() String
    }
    class Categorie {
        -Long id
        -String libelle
        -String description
        -Urgence urgenceDefaut
        -boolean active
    }
    class Article {
        -Long id
        -String titre
        -String probleme
        -String solution
        -String motsCles
        -StatutArticle statut
        -int nbUtile
        -int nbInutile
        -LocalDateTime dateCreation
        -LocalDateTime dateModification
        +publier() void
    }
    class Conversation {
        -Long id
        -StatutConversation statut
        -LocalDateTime dateDebut
        -LocalDateTime dateFin
        +aUneReponse() boolean
        +terminer(StatutConversation) void
    }
    class MessageChat {
        -Long id
        -Emetteur emetteur
        -String contenu
        -LocalDateTime dateEnvoi
    }
    class Ticket {
        -Long id
        -String titre
        -String description
        -StatutTicket statut
        -Impact impact
        -Urgence urgence
        -Priorite prioriteProposee
        -Priorite priorite
        -String solution
        -LocalDateTime dateCreation
        -LocalDateTime dateAssignation
        -LocalDateTime dateEcheance
        -LocalDateTime dateResolution
        -LocalDateTime dateCloture
        -int version
        +affecter(Utilisateur, Priorite) void
        +changerStatut(StatutTicket) void
        +resoudre(String) void
        +estEnRetard() boolean
    }
    class MessageTicket {
        -Long id
        -String contenu
        -LocalDateTime dateEnvoi
    }
    class HistoriqueTicket {
        -Long id
        -ActionTicket action
        -String ancienneValeur
        -String nouvelleValeur
        -LocalDateTime dateAction
    }
    Utilisateur "1" <-- "0..*" Conversation : ouvre
    Conversation "1" *-- "0..*" MessageChat : contient
    MessageChat "0..*" --> "0..*" Article : cite
    Conversation "1" <-- "0..1" Ticket : génère
    Categorie "1" <-- "0..*" Article : classe
    Categorie "1" <-- "0..*" Ticket : classe
    Utilisateur "1" <-- "0..*" Article : rédige
    Utilisateur "1" <-- "0..*" Ticket : demande
    Utilisateur "0..1" <-- "0..*" Ticket : traite
    Ticket "1" *-- "0..*" MessageTicket : contient
    Ticket "1" *-- "1..*" HistoriqueTicket : trace
    Utilisateur "1" <-- "0..*" MessageTicket : écrit
    Utilisateur "1" <-- "0..*" HistoriqueTicket : effectue
```

| Énumération | Valeurs |
|---|---|
| `Role` | EMPLOYE, TECHNICIEN, MANAGER |
| `Impact` | ENTREPRISE, SERVICE, INDIVIDUEL |
| `Urgence` | HAUTE, MOYENNE, BASSE |
| `Priorite` | CRITIQUE, HAUTE, MOYENNE, BASSE |
| `StatutTicket` | NOUVEAU, ASSIGNE, EN_COURS, EN_ATTENTE, RESOLU, CLOTURE, ANNULE |
| `StatutConversation` | OUVERTE, RESOLUE, ESCALADEE, ABANDONNEE |
| `StatutArticle` | BROUILLON, PUBLIE |
| `Emetteur` | EMPLOYE, ASSISTANT |
| `ActionTicket` | CREATION, ASSIGNATION, REASSIGNATION, CHANGEMENT_STATUT, CHANGEMENT_PRIORITE |

## 5. Cycle de vie d'un ticket

```mermaid
%% nom: 03-etats-ticket
stateDiagram-v2
    [*] --> NOUVEAU : l'employé crée le ticket
    NOUVEAU --> ASSIGNE : le manager affecte
    NOUVEAU --> ANNULE : annulation
    ASSIGNE --> EN_COURS : le technicien commence
    EN_COURS --> EN_ATTENTE : question à l'employé
    EN_ATTENTE --> EN_COURS : reprise
    EN_COURS --> RESOLU : solution saisie
    RESOLU --> EN_COURS : l'employé refuse
    RESOLU --> CLOTURE : l'employé confirme
    CLOTURE --> [*]
    ANNULE --> [*]
```

Le manager peut aussi réaffecter un ticket `ASSIGNE`, `EN_COURS` ou `EN_ATTENTE` : il revient alors à `ASSIGNE`. Toute autre transition est refusée.

## 6. Diagrammes de séquence

### De la question au ticket

```mermaid
%% nom: 04-sequence-assistant
sequenceDiagram
    actor E as Employé
    participant W as AssistantEndpoint
    participant A as AssistantService
    participant B as RechercheArticles
    participant C as ClientIA
    participant R as BrouillonService
    participant T as TicketService
    E->>W: décrit son problème
    W->>A: repondre(conversationId, texte, utilisateur)
    A->>B: rechercher(texte, 3)
    B-->>A: articles proches
    A->>C: generer(consigne avec articles, messages)
    alt l'IA répond
        C-->>A: réponse
    else erreur ou délai dépassé
        C-->>A: IAException
        A->>A: réponse de secours avec les articles
    end
    A-->>W: réponse et articles cités
    W-->>E: affiche la réponse
    alt problème résolu
        E->>A: marquerResolue(conversationId, utilisateur)
    else problème non résolu
        E->>R: proposerBrouillon(conversationId, utilisateur)
        R-->>E: formulaire prérempli
        E->>T: creer(demande, utilisateur)
        T->>T: vérifie RG-02 et RG-03, calcule la priorité
        T-->>E: ticket NOUVEAU, conversation ESCALADEE
    end
```

### De l'affectation à la résolution

```mermaid
%% nom: 05-sequence-affectation
sequenceDiagram
    actor M as Manager
    actor T as Technicien
    actor E as Employé
    participant S as TicketService
    participant D as Base de données
    participant W as TicketEndpoint
    M->>S: affecter(ticketId, technicienId, priorite, manager)
    S->>D: ticket ASSIGNE et historique
    S->>W: évènement ASSIGNATION
    W-->>T: notification
    W-->>E: nouveau statut
    T->>S: changerStatut(EN_COURS)
    S->>D: statut et historique
    T->>W: message à l'employé
    W->>D: enregistre le message
    W-->>E: affiche le message
    T->>S: resoudre(ticketId, solution)
    S->>D: statut RESOLU et historique
    S->>W: évènement CHANGEMENT_STATUT
    W-->>E: demande de confirmation
    E->>S: confirmer(ticketId)
    S->>D: statut CLOTURE et historique
```

## 7. Modèle de données

### MCD

Les entités sont en rectangle, les associations en ovale.

```mermaid
%% nom: 06-mcd
flowchart LR
    U["UTILISATEUR<br/>id, nom, prénom, email, hash,<br/>rôle, service, actif"]
    CA["CATEGORIE<br/>id, libellé, urgence par défaut"]
    AR["ARTICLE<br/>id, titre, problème, solution,<br/>mots-clés, statut, votes"]
    CO["CONVERSATION<br/>id, statut, dates"]
    MC["MESSAGE_CHAT<br/>id, émetteur, contenu, date"]
    TI["TICKET<br/>id, titre, description, statut,<br/>impact, urgence, priorités, dates"]
    MT["MESSAGE_TICKET<br/>id, contenu, date"]
    HI["HISTORIQUE<br/>id, action, valeurs, date"]
    ouvrir([OUVRIR])
    contenir([CONTENIR])
    citer([CITER])
    generer([GENERER])
    rediger([REDIGER])
    classerA([CLASSER_ARTICLE])
    classerT([CLASSER_TICKET])
    demander([DEMANDER])
    traiter([TRAITER])
    discuter([DISCUTER])
    ecrire([ECRIRE])
    tracer([TRACER])
    effectuer([EFFECTUER])
    U ---|"0,n"| ouvrir ---|"1,1"| CO
    CO ---|"0,n"| contenir ---|"1,1"| MC
    MC ---|"0,n"| citer ---|"0,n"| AR
    CO ---|"0,1"| generer ---|"1,1"| TI
    U ---|"0,n"| rediger ---|"1,1"| AR
    CA ---|"0,n"| classerA ---|"1,1"| AR
    CA ---|"0,n"| classerT ---|"1,1"| TI
    U ---|"0,n"| demander ---|"1,1"| TI
    U ---|"0,n"| traiter ---|"0,1"| TI
    TI ---|"0,n"| discuter ---|"1,1"| MT
    U ---|"0,n"| ecrire ---|"1,1"| MT
    TI ---|"1,n"| tracer ---|"1,1"| HI
    U ---|"0,n"| effectuer ---|"1,1"| HI
```

### MLD

Clé primaire en **gras**, clé étrangère précédée de `#`.

- utilisateur (**id**, nom, prenom, email, mot_de_passe_hash, role, service, actif, date_creation)
- categorie (**id**, libelle, description, urgence_defaut, active)
- article (**id**, titre, probleme, solution, mots_cles, statut, nb_utile, nb_inutile, #categorie_id, #auteur_id, date_creation, date_modification)
- conversation (**id**, #utilisateur_id, statut, date_debut, date_fin)
- message_chat (**id**, #conversation_id, emetteur, contenu, date_envoi)
- message_article (**#message_id, #article_id**)
- ticket (**id**, titre, description, statut, impact, urgence, priorite_proposee, priorite, solution, #conversation_id, #categorie_id, #demandeur_id, #technicien_id, date_creation, date_assignation, date_echeance, date_resolution, date_cloture, version)
- message_ticket (**id**, #ticket_id, #auteur_id, contenu, date_envoi)
- historique_ticket (**id**, #ticket_id, #auteur_id, action, ancienne_valeur, nouvelle_valeur, date_action)

`email`, `libelle` et `ticket.conversation_id` sont uniques. `priorite` et `technicien_id` restent vides jusqu'à l'affectation.

`ticket.demandeur_id` répète l'utilisateur de la conversation. C'est une redondance voulue, qui évite une jointure à chaque liste de tickets. `TicketService` garantit que les deux valeurs sont égales.

Scripts : [01-schema.sql](../sql/01-schema.sql) et [02-donnees.sql](../sql/02-donnees.sql).

## 8. Maquettes

Source : [maquettes.html](maquettes/maquettes.html).

| Écran | Acteur |
|---|---|
| ![Assistant](maquettes/1-assistant.png) | Employé : discuter avec l'assistant |
| ![Création du ticket](maquettes/2-creation-ticket.png) | Employé : créer un ticket prérempli |
| ![Affectation](maquettes/3-affectation.png) | Manager : valider la priorité et affecter |
| ![Traitement](maquettes/4-traitement.png) | Technicien : traiter et discuter |
| ![Tableau de bord](maquettes/5-tableau-de-bord.png) | Manager : suivre l'activité |
