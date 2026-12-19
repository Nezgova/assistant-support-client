# Dossier de conception

1. [Cas d'utilisation](#1-cas-dutilisation)
2. [Règles de gestion](#2-règles-de-gestion)
3. [Calcul de la priorité](#3-calcul-de-la-priorité)
4. [Diagramme de classes](#4-diagramme-de-classes)
5. [Cycle de vie d'un ticket](#5-cycle-de-vie-dun-ticket)
6. [Diagrammes de séquence](#6-diagrammes-de-séquence)
7. [Modèle de données](#7-modèle-de-données)
8. [Maquettes](#8-maquettes)

Les diagrammes sont faits avec PlantUML. Le dossier [diagrammes/](diagrammes/) contient les sources `.puml` et les images PNG pour le rapport.

## 1. Cas d'utilisation

![01-cas-utilisation](diagrammes/01-cas-utilisation.png)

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

![02-classes](diagrammes/02-classes.png)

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

![03-etats-ticket](diagrammes/03-etats-ticket.png)

Le manager peut aussi réaffecter un ticket `ASSIGNE`, `EN_COURS` ou `EN_ATTENTE` : il revient alors à `ASSIGNE`. Toute autre transition est refusée.

## 6. Diagrammes de séquence

### De la question au ticket

![04-sequence-assistant](diagrammes/04-sequence-assistant.png)

### De l'affectation à la résolution

![05-sequence-traitement](diagrammes/05-sequence-traitement.png)

## 7. Modèle de données

### MCD

Les entités sont en rectangle, les associations en ovale.

![06-mcd](diagrammes/06-mcd.png)

### MLD

Clé primaire en **gras**, clé étrangère précédée de `#`.

- utilisateur (**id**, nom, prenom, email, mot_de_passe_hash, role, service, actif, date_creation)
- categorie (**id**, libelle, description, urgence_defaut, active, icone)
- article (**id**, titre, probleme, solution, mots_cles, statut, #categorie_id, #auteur_id, date_creation, date_modification)
- conversation (**id**, #utilisateur_id, statut, date_debut, date_fin)
- message_chat (**id**, #conversation_id, emetteur, contenu, date_envoi)
- message_article (**#message_id, #article_id**)
- ticket (**id**, titre, description, statut, impact, urgence, priorite_proposee, priorite, solution, #conversation_id, #categorie_id, #demandeur_id, #technicien_id, date_creation, date_assignation, date_echeance, date_resolution, date_cloture, version)
- message_ticket (**id**, #ticket_id, #auteur_id, contenu, date_envoi)
- historique_ticket (**id**, #ticket_id, #auteur_id, action, ancienne_valeur, nouvelle_valeur, date_action)

`email`, `libelle` et `ticket.conversation_id` sont uniques. `priorite` et `technicien_id` restent vides jusqu'à l'affectation.

`ticket.demandeur_id` répète l'utilisateur de la conversation. C'est une redondance voulue, qui évite une jointure à chaque liste de tickets. `TicketService` garantit que les deux valeurs sont égales.

Scripts : [V1__schema.sql](../src/main/resources/db/migration/V1__schema.sql) et [V2__donnees_demo.sql](../src/main/resources/db/migration/V2__donnees_demo.sql). Flyway les exécute au démarrage.

## 8. Maquettes

Les maquettes utilisent le vrai thème de Neo. Le HTML de chaque écran se trouve dans [maquettes.html](maquettes/maquettes.html), prêt à copier dans une JSP.

**Couleurs :** bleu marine `#0d2340` et beige `#d7b88c`, celles du logo. **Icônes :** [Lucide](https://lucide.dev), une par action et par catégorie.

| Connexion | Assistant |
|---|---|
| ![Connexion](maquettes/1-connexion.png) | ![Assistant](maquettes/2-assistant.png) |
| **Créer un ticket (employé)** | **Affecter (manager)** |
| ![Créer un ticket](maquettes/3-creation-ticket.png) | ![Affecter](maquettes/4-affectation.png) |
| **Traiter (technicien)** | **Tableau de bord (manager)** |
| ![Traiter](maquettes/5-traitement.png) | ![Tableau de bord](maquettes/6-tableau-de-bord.png) |
