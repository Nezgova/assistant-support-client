# Mohamed : chatbot et API Gemini

**NEZHARI Mohamed, chef de projet** · Packages : `commun`, `modele`, `assistant`

**À lire d'abord :** [règles de travail](../../CONTRIBUTING.md), [architecture](../03-architecture.md) (sections 2 à 7), [conception](../02-conception.md) (sections 1, 2 et 6).

## Rôle de chef de projet

- [ ] Ajouter Abdelouafi et Soufiane au dépôt GitHub
- [ ] Suivre le [Kanban](../../KANBAN.md) et aider un membre bloqué
- [ ] Vérifier que `main` fonctionne toujours
- [ ] Assembler le rapport et la présentation

## Tâche 1 : base du projet ✅

Projet Maven, Hibernate, Flyway, entités, thème, menu commun et `ClientIASimule`.

## Tâche 4 : recherche et assistant simulé ✅

- [x] `RechercheArticles.rechercher(String texte)` : requête native `MATCH ... AGAINST` avec paramètre, articles publiés, 3 résultats au maximum
- [x] Retirer d'abord les mots vides (« mon », « ne », « pas », « le »…) et ignorer les scores trop faibles
- [x] `ConversationDao`, avec `messages(conversationId)` dans l'ordre d'envoi
- [x] `AssistantService` : `demarrer`, `repondre`, `marquerResolue`
- [x] Vérifier que la conversation appartient à l'utilisateur

**Terminé quand** un test montre que « mon imprimante ne marche pas » trouve l'article sur l'imprimante, mais pas celui sur le VPN.

## Tâche 5 : page du chatbot ✅

- [x] `AssistantServlet` et `assistant.jsp`, à partir de la maquette 2
- [x] Accepter la première question de la page d'accueil, envoyée en `POST` pour qu'un rechargement ne la répète pas
- [x] `AssistantEndpoint` : reçoit un message par WebSocket et renvoie la réponse en JSON
- [x] Refuser la connexion si la conversation appartient à quelqu'un d'autre
- [x] Boutons « Problème résolu » et « Créer un ticket », visibles après une réponse
- [x] « Créer un ticket » ouvre `/tickets/nouveau?conversation=…`

**Terminé quand** un employé discute avec l'assistant simulé dans le navigateur.

## Tâche 8 : Gemini ✅

- [x] `ClientIAGemini implements ClientIA`, avec `HttpClient` et un délai de 20 secondes
- [x] Lire `ia.modele` et `ia.cle` avec `Config`, et envoyer la clé dans l'en-tête `x-goog-api-key`
- [x] Choisir la version avec `ia.mode` : `ClientIA.creer()`
- [x] Toute erreur devient une `IAException`
- [x] N'afficher que les articles réellement utilisés par Gemini
- [x] Sans Gemini, `AssistantService` affiche les articles trouvés

**Terminé quand** Gemini répond, et que couper Internet n'empêche pas de créer un ticket.

## Tâche 14 : vérification ✅

- [x] Essayer chaque page avec un employé, un technicien et le manager
- [x] Vérifier l'affichage : même thème partout, pas de texte coupé

Le tableau de bord et la discussion (tâches 11 et 12) n'existaient pas encore : à vérifier pendant la tâche 15.

## Attention

- N'appelez pas Gemini à l'intérieur de `JpaUtil.ecrire` : la base resterait bloquée pendant l'attente.
- N'envoyez ni le nom ni l'e-mail de l'employé.
- Les tests utilisent `ClientIASimule`, pour ne pas consommer le quota.
