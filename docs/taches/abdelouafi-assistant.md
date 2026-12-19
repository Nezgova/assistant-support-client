# Abdelouafi : assistant et base de connaissances

**Nom :** ER-RAQUI Abdelouafi · **Packages :** `connaissance`, `assistant`

## À lire avant de commencer (vous ou votre agent)

1. [CONTRIBUTING.md](../../CONTRIBUTING.md) : règles communes
2. [Conception](../02-conception.md) : sections 1, 2 et 6
3. [Architecture](../03-architecture.md) : sections 4 à 8

Ne modifiez pas les packages des autres membres. Pour changer un contrat, demandez d'abord leur accord.

## Tâches

### 1. Base de connaissances (branche `feature/articles`)

- [ ] `ArticleDao` : lecture, écriture, recherche `FULLTEXT` en requête native avec paramètre
- [ ] Retrait des mots vides français et seuil de score
- [ ] `ArticleService` : brouillon, publication, droits
- [ ] Pages : liste avec recherche, lecture, édition

**Terminé quand** « mon imprimante ne marche pas » renvoie l'article sur l'imprimante, et pas celui sur le VPN.

### 2. Assistant sans réseau (branche `feature/assistant`)

- [ ] `ConversationDao` et `AssistantServiceImpl`
- [ ] `ClientIASimule`
- [ ] `AssistantEndpoint` : WebSocket qui vérifie la session, l'origine et le propriétaire de la conversation
- [ ] Page de discussion : messages, articles cités, boutons « Problème résolu » et « Créer un ticket »
- [ ] Réponse de secours si `ClientIA` lève une `IAException`

**Terminé quand** toute la discussion fonctionne avec `IA_MODE=simule`.

### 3. Vraie API et brouillon (branche `feature/api-ia`)

- [ ] Choisir l'API avec l'équipe et noter la raison dans le journal
- [ ] `ClientIAHttp` avec `java.net.http.HttpClient` et un délai de 20 secondes
- [ ] Clé lue dans `IA_API_KEY`
- [ ] `proposerBrouillon` : demander un JSON (titre, description, catégorie, impact), puis le vérifier
- [ ] Si le JSON est invalide, brouillon fait avec les messages de l'employé
- [ ] Au moins 15 articles de démonstration dans `sql/02-donnees.sql`

**Terminé quand** l'assistant répond avec la vraie API, et que couper Internet ne bloque pas l'employé.

## Points d'attention

- Le ticket vient **en dernier recours** : le bouton n'apparaît qu'après une réponse de l'assistant (RG-02).
- Ne gardez aucune transaction ouverte pendant l'appel à l'API.
- N'envoyez à l'API ni le nom ni l'e-mail de l'employé.
- Affichez la réponse de l'IA avec `textContent`, jamais `innerHTML`.
- La création du ticket appartient à Mohamed. Vous fournissez seulement le brouillon.
- Les tests utilisent `ClientIASimule`, jamais la vraie API.
