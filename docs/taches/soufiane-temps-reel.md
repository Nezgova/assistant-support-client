# Soufiane : comptes, temps réel et pilotage

**Nom :** AIT OUCHN Soufiane · **Packages :** `compte`, `tempsreel`, `pilotage`, `brouillon`

## À lire avant de commencer (vous ou votre agent)

1. [CONTRIBUTING.md](../../CONTRIBUTING.md) : règles communes
2. [Conception](../02-conception.md) : sections 1, 2, 6 et 8
3. [Architecture](../03-architecture.md) : sections 2 à 5 et 7

Ne modifiez pas les packages des autres membres. Pour changer un contrat, demandez d'abord leur accord.

## Tâches

### 1. Connexion et rôles (branche `feature/connexion`)

- [ ] Hash PBKDF2, au format décrit en tête de `sql/02-donnees.sql`
- [ ] Connexion, déconnexion, nouvel identifiant de session après connexion
- [ ] `UtilisateurConnecte` placé en session sous la clé `"utilisateur"`
- [ ] Filtre : pages protégées selon le tableau de la section 5
- [ ] Jeton CSRF utilisable par tous les formulaires
- [ ] Mise en page commune : en-tête, menu selon le rôle, CSS, pages 403, 404 et 500

**Terminé quand** les 5 comptes de démonstration se connectent et qu'un employé reçoit une erreur 403 sur `/comptes`.

### 2. Administration (branche `feature/administration`)

- [ ] Comptes : créer, modifier, désactiver, changer le rôle
- [ ] Catégories : créer, modifier, désactiver, urgence par défaut

### 3. Discussion en temps réel (branche `feature/temps-reel`)

- [ ] `TicketEndpoint` : WebSocket qui vérifie la session, l'origine et l'accès avec `TicketService.consulter`
- [ ] `MessageTicketService` : enregistrer, puis diffuser
- [ ] Implémentation d'`EcouteurTicket` : notification des changements
- [ ] Reconnexion automatique, et anciens messages chargés depuis la base

**Terminé quand** un employé et un technicien discutent dans deux navigateurs, et qu'un autre employé est refusé.

### 4. Pilotage (branche `feature/pilotage`)

- [ ] Nombre de tickets par statut, priorité et catégorie
- [ ] Temps moyen de résolution, tickets en retard, charge par technicien
- [ ] Part des conversations résolues sans ticket
- [ ] Export CSV, avec les mêmes filtres que la liste

**Terminé quand** les chiffres affichés correspondent à ceux calculés à la main sur les données de démonstration.

### 5. Ticket prérempli (branche `feature/brouillon`)

- [ ] `BrouillonServiceImpl` : lire la conversation, après avoir vérifié qu'elle appartient à l'employé
- [ ] Demander un JSON à `ClientIA` : titre, description, catégorie, impact
- [ ] Vérifier le JSON : champs présents, catégorie existante, impact valide
- [ ] Si l'IA échoue ou si le JSON est invalide, faire le brouillon avec les messages de l'employé

**Terminé quand** le formulaire de ticket est prérempli après une conversation, même sans Internet.

Mohamed fournit `ClientIA`. Commencez avec `ClientIASimule`, sans attendre la vraie API.

## Points d'attention

- Vos tâches 1 servent aux deux autres membres : commencez par là.
- Les sessions WebSocket sont utilisées par plusieurs threads : utilisez `ConcurrentHashMap`, et n'envoyez pas deux messages en même temps sur une même session.
- Message de connexion unique : « E-mail ou mot de passe incorrect ». Ne dites pas lequel est faux.
- CSV : UTF-8 avec BOM et séparateur `;` pour Excel en français. Ajoutez une apostrophe devant les cellules qui commencent par `=`, `+`, `-` ou `@`.
