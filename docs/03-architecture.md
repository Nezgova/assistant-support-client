# Architecture

## 1. Choix techniques

| Besoin | Choix | Raison |
|---|---|---|
| Pages et serveur | Jakarta EE : servlets, JSP, WebSocket | Demandé par le sujet |
| Serveur | Tomcat 10.1, lancé par Maven | Rien à installer |
| Données | Hibernate (JPA) | Moins de code que JDBC, vu en cours |
| Base | MariaDB de XAMPP | Déjà installée |
| Mise à jour de la base | Flyway | La même base pour les trois membres |
| IA | API Gemini, avec `java.net.http` | Offre gratuite, module Java imposé par le sujet |
| JSON | Jackson | Lit les réponses de Gemini |

**Jakarta EE** n'est pas une interface graphique. C'est un ensemble d'outils Java pour créer une application web : le code Java s'exécute sur le serveur, et l'utilisateur voit des pages HTML dans son navigateur.

## 2. Les couches

![Architecture](diagrammes/07-architecture.png)

| Couche | Rôle | Exemple |
|---|---|---|
| **Présentation** | Lit la requête, appelle un service, affiche une page | `TicketServlet`, `tickets.jsp` |
| **Service** | Vérifie les droits et les règles de gestion | `TicketService` |
| **DAO** | Lit et écrit dans la base | `TicketDao` |

Une couche n'appelle que celle du dessous. Une servlet n'utilise donc jamais Hibernate directement.

## 3. Les classes principales

![Classes de service](diagrammes/08-classes-service.png)

Notions de programmation objet utilisées :

- **Héritage et généricité :** chaque DAO hérite de `GenericDao<T>`, qui contient les opérations communes.
- **Interface et polymorphisme :** `ClientIA` a deux versions, Gemini et simulée. Le reste du code ne voit pas la différence.
- **Encapsulation :** les champs des entités sont privés.

## 4. Méthodes communes

Respectez ces signatures : les autres membres les appellent. **Changez-les seulement après en avoir parlé.**

| Classe | Méthode | Par | Utilisée par |
|---|---|---|---|
| `AssistantService` | `Conversation demarrer(Utilisateur u)` | Mohamed | Mohamed |
| | `MessageChat repondre(Long conversationId, String texte, Utilisateur u)` | | |
| | `void marquerResolue(Long conversationId, Utilisateur u)` | | |
| `ConversationDao` | `List<MessageChat> messages(Long conversationId)` | Mohamed | Soufiane, Abdelouafi |
| `BrouillonService` | `Ticket proposer(Long conversationId, Utilisateur u)`, sans l'enregistrer | Soufiane | Abdelouafi |
| `TicketService` | `Ticket creer(Ticket t, boolean travailBloque, Utilisateur u)` | Abdelouafi | Abdelouafi |
| | `void affecter(Long id, Long technicienId, Priorite p, Utilisateur u)` | | |
| | `void changerStatut(Long id, StatutTicket s, Utilisateur u)` | | |
| | `void resoudre(Long id, String solution, Utilisateur u)` | | |
| | `void confirmer(Long id, Utilisateur u)`, `refuser`, `annuler` | | |
| | `Ticket consulter(Long id, Utilisateur u)`, vérifie le droit d'accès | Abdelouafi | Soufiane |

L'utilisateur connecté est en session : `(Utilisateur) requete.getSession().getAttribute("utilisateur")`.

**En cas d'erreur**, un service lance :

- `RegleMetierException` : la servlet affiche le message dans la page ;
- `AccesRefuseException` : la page 403 s'affiche toute seule.

**Hibernate** s'utilise avec `JpaUtil.lire(...)` et `JpaUtil.ecrire(...)`. Si une action modifie plusieurs tables, par exemple un ticket et son historique, faites tout dans **un seul** `ecrire` : en cas d'erreur, rien n'est enregistré.

## 5. Adresses

| Adresse | Accès | Par |
|---|---|---|
| `/connexion`, `/deconnexion` | Tous | Soufiane |
| `/assistant`, `/ws/assistant/{conversationId}` | Employé | Mohamed |
| `/tickets`, `/tickets/detail` | Connecté, selon RG-08 et RG-09 | Abdelouafi |
| `/tickets/nouveau` | Employé | Abdelouafi |
| `/tickets/action` | Selon l'action | Abdelouafi |
| `/articles`, `/articles/edition` | Lecture : tous. Écriture : technicien, manager | Abdelouafi |
| `/ws/tickets/{ticketId}` | Demandeur, technicien affecté, manager | Soufiane |
| `/comptes`, `/categories` | Manager | Soufiane |
| `/tableau-de-bord`, `/tickets/export` | Manager | Soufiane |

## 6. Le chatbot

Quand un employé envoie un message :

1. Neo enregistre le message.
2. `RechercheArticles` cherche au maximum 3 articles publiés, avec l'index `FULLTEXT` de la base.
3. Neo envoie à Gemini une consigne, ces articles et la conversation.
4. Gemini rédige une réponse et indique les numéros des articles utilisés. Neo n'affiche que ceux-là : la recherche compare des mots, pas le sens, et peut trouver un article sans rapport.
5. Neo enregistre la réponse et l'affiche par WebSocket.

**Consigne :** répondre en français, en étapes courtes, uniquement avec les articles fournis. Si aucun ne convient, le dire et proposer un ticket. Ne jamais demander de mot de passe.

Un employé a une seule conversation ouverte. En commencer une autre passe l'ancienne à `ABANDONNEE`.

**Si Gemini ne répond pas** (pas d'Internet, quota atteint, plus de 20 secondes), Neo affiche directement les articles trouvés. L'employé peut toujours créer un ticket.

**Gemini est déjà activé :** la clé de l'équipe est dans `config.properties`. `ClientIA.creer()` choisit la version selon `ia.mode`. Pour travailler avec l'assistant simulé, suivez `config-local.example.properties`.

- Modèle par défaut : `gemini-3.5-flash-lite`, gratuit selon la page de tarifs consultée le 19/12/2026. Le quota est partagé par l'équipe. S'il est atteint, changez `ia.modele`.
- Dans l'offre gratuite, Google peut utiliser les textes envoyés pour améliorer ses produits. N'envoyez que des données fictives, et jamais le nom ni l'e-mail de l'employé.

## 7. Sécurité

| Risque | Protection |
|---|---|
| Mot de passe volé | Enregistré haché avec sel (PBKDF2, fourni par Java) |
| Page interdite | Filtre sur les pages, et vérification dans le service |
| Injection SQL | Requêtes Hibernate avec paramètres |
| Script dans un message | `<c:out>` dans les JSP, `textContent` en JavaScript |
| Formulaire envoyé par un autre site | Cookie de session `SameSite=Lax`, et actions uniquement en `POST` |
| Clé d'API publiée | Dépôt privé, clé lue par le serveur et jamais envoyée au navigateur |
| Deux managers sur le même ticket | `@Version` : la seconde modification est refusée |
