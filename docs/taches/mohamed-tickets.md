# Mohamed : socle et tickets

**Nom :** NEZHARI Mohamed · **Packages :** `commun`, `modele`, `ticket`

## À lire avant de commencer (vous ou votre agent)

1. [CONTRIBUTING.md](../../CONTRIBUTING.md) : règles communes
2. [Conception](../02-conception.md) : sections 2 à 5 et 7
3. [Architecture](../03-architecture.md) : sections 3 à 5 et 8

Ne modifiez pas les packages des autres membres. Pour changer un contrat, demandez d'abord leur accord.

## Tâches

### 1. Socle (branche `feature/socle`), à fusionner en premier

- [ ] Projet Maven `war`, Java 17, dépendances de la section 1 de l'architecture
- [ ] Démarrage sur Tomcat 10.1, procédure ajoutée au README
- [ ] `JpaUtil` et `persistence.xml`, avec `DB_URL`, `DB_USER` et `DB_PASSWORD` lus dans l'environnement
- [ ] Hibernate en mode `validate` : c'est `sql/01-schema.sql` qui crée les tables
- [ ] Les 8 entités et les énumérations
- [ ] Les interfaces et records de la section 4, les exceptions de la section 8

**Terminé quand** l'application démarre et qu'une page affiche le nombre de tickets de la base.

### 2. Logique métier (branche `feature/ticket-service`)

- [ ] `CalculateurPriorite` : matrice et délais
- [ ] `TicketDao` : recherche, filtres, pagination
- [ ] `TicketServiceImpl` : toutes les méthodes du contrat
- [ ] Vérification des règles RG-02 à RG-14, sauf RG-04
- [ ] Historique écrit dans la même transaction
- [ ] Appel des `EcouteurTicket` après le commit

**Terminé quand** les tests passent : les 9 cas de la matrice, chaque transition autorisée, les transitions interdites et les accès refusés.

### 3. Pages (branche `feature/ticket-pages`)

- [ ] Employé : création à partir du brouillon, liste de ses tickets, confirmation ou refus
- [ ] Technicien : ses tickets, changement de statut, solution
- [ ] Manager : file des tickets `NOUVEAU`, priorité proposée modifiable, choix du technicien avec sa charge actuelle
- [ ] Détail du ticket avec historique et conversation d'origine
- [ ] Recherche, filtres et tickets en retard mis en évidence

**Terminé quand** un ticket passe de `NOUVEAU` à `CLOTURE` dans le navigateur, avec les trois rôles.

## Points d'attention

- Priorité finale et technicien sont fixés **ensemble** : la base refuse un ticket `ASSIGNE` sans les deux.
- Deux managers peuvent affecter le même ticket. `@Version` provoque une erreur, à transformer en message clair.
- Le demandeur du ticket est l'utilisateur en session, jamais un identifiant reçu du formulaire.
