# Soufiane : connexion, discussion et tableau de bord

**AIT OUCHN Soufiane** · Packages : `compte`, `brouillon`, `tempsreel`, `pilotage`

**À lire d'abord :** [règles de travail](../../CONTRIBUTING.md), [architecture](../03-architecture.md) (sections 2 à 5 et 7), [conception](../02-conception.md) (sections 1, 2 et 8).

## Tâche 2 : connexion et rôles

- [ ] `UtilisateurDao.trouverParEmail` et `UtilisateurService.connecter(email, motDePasse)`
- [ ] Hachage PBKDF2 : le format est expliqué en haut de `V2__donnees_demo.sql`
- [ ] `ConnexionServlet` sur `/connexion`, avec le formulaire de la maquette 1. Gardez le logo et la présentation à droite, déjà dans `accueil.jsp`
- [ ] Mettre l'`Utilisateur` en session sous le nom `"utilisateur"`
- [ ] `ConnexionFiltre` : renvoyer vers `/connexion` si personne n'est connecté, et refuser les pages d'un autre rôle
- [ ] Supprimer `ConnexionProvisoireServlet` et son formulaire dans `accueil.jsp`

**Terminé quand** les 5 comptes de démonstration se connectent, et qu'un employé voit « Accès refusé » sur `/comptes`.

## Tâche 7 : comptes et catégories

- [ ] Comptes : liste, ajout, modification, désactivation
- [ ] Catégories : liste, ajout, modification, désactivation, choix de l'icône

## Tâche 10 : ticket prérempli

- [ ] `BrouillonService.proposer` : lire la conversation, et vérifier qu'elle appartient à l'employé
- [ ] Demander à `ClientIA` un JSON avec le titre, la description, la catégorie et l'impact
- [ ] Lire le JSON avec Jackson
- [ ] Si l'IA échoue ou si le JSON est faux, utiliser le premier message comme titre et tous les messages de l'employé comme description

**Terminé quand** le formulaire est prérempli, même sans Internet.

## Tâche 11 : discussion en temps réel

- [ ] `TicketEndpoint` sur `/ws/tickets/{ticketId}` : vérifier l'accès avec `TicketService.consulter`
- [ ] Enregistrer chaque message, puis l'envoyer à toutes les personnes connectées à ce ticket
- [ ] Afficher les anciens messages à l'ouverture, dans `<div id="discussion">` de `ticket-detail.jsp`

**Terminé quand** un employé et un technicien discutent dans deux navigateurs différents.

## Tâche 12 : tableau de bord et export

- [ ] Nombre de tickets ouverts, à affecter et en retard
- [ ] Part des conversations résolues sans ticket
- [ ] Tickets par catégorie et par technicien (maquette 6)
- [ ] Export CSV de la liste des tickets

**Terminé quand** les chiffres correspondent à ceux de la base.

## Attention

- Commencez par la tâche 2 : elle sert aux deux autres.
- Message de connexion unique : « E-mail ou mot de passe incorrect ».
- Plusieurs personnes utilisent la discussion en même temps : gardez les sessions dans une `ConcurrentHashMap`.
- CSV : séparateur `;` et UTF-8 avec BOM, pour qu'Excel affiche bien les accents.
