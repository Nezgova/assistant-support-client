# Mohamed : chef de projet, socle, chatbot et API d'IA

**Nom :** NEZHARI Mohamed · **Packages :** `commun`, `modele`, `assistant`

## À lire avant de commencer (vous ou votre agent)

1. [CONTRIBUTING.md](../../CONTRIBUTING.md) : règles communes
2. [Conception](../02-conception.md) : en entier
3. [Architecture](../03-architecture.md) : en entier

Ne modifiez pas les packages des autres membres. Pour changer un contrat, demandez d'abord leur accord.

## Rôle de chef de projet

- [ ] Inviter les membres sur GitHub
- [ ] Suivre l'avancement et le calendrier
- [ ] Fusionner les Pull Requests relues, et vérifier que `main` fonctionne toujours
- [ ] Trancher en cas de désaccord, et noter la décision dans le [journal](../journal.md)
- [ ] Assembler le rapport et organiser la présentation

## Tâches de code

### 1. Socle (branche `feature/socle`), à fusionner en premier

- [ ] Projet Maven `war`, Java 17, dépendances de la section 1 de l'architecture
- [ ] Démarrage sur Tomcat 10.1, procédure ajoutée au README
- [ ] `JpaUtil` et `persistence.xml`, avec `DB_URL`, `DB_USER` et `DB_PASSWORD` lus dans l'environnement
- [ ] Hibernate en mode `validate` : c'est `sql/01-schema.sql` qui crée les tables
- [ ] Les 8 entités et les énumérations
- [ ] Les interfaces et records de la section 4, les exceptions de la section 8

**Terminé quand** l'application démarre et qu'une page affiche le nombre de tickets de la base.

### 2. Chatbot sans réseau (branche `feature/assistant`)

- [ ] `RechercheArticles` : recherche `FULLTEXT` en requête native avec paramètre, sans les mots vides français, avec un seuil de score
- [ ] `ConversationDao` et `AssistantServiceImpl`
- [ ] `ClientIASimule`
- [ ] `AssistantEndpoint` : WebSocket qui vérifie la session, l'origine et le propriétaire de la conversation
- [ ] Page de discussion : messages, articles cités, boutons « Problème résolu » et « Créer un ticket »
- [ ] Réponse de secours si `ClientIA` lève une `IAException`

**Terminé quand** toute la discussion fonctionne avec `IA_MODE=simule`, et que « mon imprimante ne marche pas » trouve l'article sur l'imprimante, mais pas celui sur le VPN.

### 3. API d'IA et brouillon de ticket (branche `feature/api-ia`)

- [ ] Choisir l'API avec l'équipe et noter la raison dans le journal
- [ ] `ClientIAHttp` avec `java.net.http.HttpClient` et un délai de 20 secondes
- [ ] Clé lue dans `IA_API_KEY`
- [ ] `proposerBrouillon` : demander un JSON (titre, description, catégorie, impact), puis le vérifier
- [ ] Si le JSON est invalide, brouillon fait avec les messages de l'employé

**Terminé quand** l'assistant répond avec la vraie API, et que couper Internet ne bloque pas l'employé.

## Points d'attention

- Le ticket vient **en dernier recours** : le bouton n'apparaît qu'après une réponse de l'assistant (RG-02).
- Ne gardez aucune transaction ouverte pendant l'appel à l'API.
- N'envoyez à l'API ni le nom ni l'e-mail de l'employé.
- Affichez la réponse de l'IA avec `textContent`, jamais `innerHTML`.
- La création du ticket appartient à Abdelouafi. Vous fournissez seulement le brouillon.
- Les tests utilisent `ClientIASimule`, jamais la vraie API.
