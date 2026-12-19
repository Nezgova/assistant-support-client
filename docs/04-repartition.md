# Répartition des tâches

**Chef de projet : NEZHARI Mohamed.** Il suit l'avancement, fusionne les Pull Requests et assemble le rapport.

Chacun code une partie complète, de la base à l'écran. Tout le monde pratique ainsi JPA, les services et les pages web.

| Membre | Partie | Contenu | Fichier |
|---|---|---|---|
| **NEZHARI Mohamed** (chef de projet) | Socle, chatbot et API d'IA | Projet Maven, entités JPA, recherche d'articles, chatbot, appel à l'API d'IA | [mohamed-assistant.md](taches/mohamed-assistant.md) |
| **ER-RAQUI Abdelouafi** | Tickets et connaissances | Priorité, cycle de vie du ticket, affectation, filtres, gestion des articles | [abdelouafi-tickets.md](taches/abdelouafi-tickets.md) |
| **AIT OUCHN Soufiane** | Comptes, temps réel et pilotage | Connexion, rôles, mise en page, discussion en direct, tableau de bord, export, ticket prérempli | [soufiane-temps-reel.md](taches/soufiane-temps-reel.md) |

## Calendrier

Les semaines sont celles de la feuille de route officielle.

| Phase | Mohamed | Abdelouafi | Soufiane |
|---|---|---|---|
| **1. Cadrage** (4 au 8 nov.) | Dépôt Git, choix de l'API d'IA | Relit la fiche projet | Relit la fiche projet |
| **2. Conception** (9 au 15 nov.) | Relit la séquence de l'assistant | Relit le modèle de données | Relit les maquettes |
| **3. Données et métier** (16 au 22 nov.) | Socle, entités, `RechercheArticles`, `ClientIASimule` | `TicketService`, priorité, `ArticleService` | `UtilisateurService`, hash, catégories |
| **4. Interface** (23 au 29 nov.) | Page du chatbot | Pages des tickets et des articles | Connexion, filtre, mise en page commune |
| **5. Avancé** (30 nov. au 6 déc.) | `ClientIAHttp`, réglage des réponses | Recherche et filtres, historique | WebSocket des tickets, tableau de bord, export, ticket prérempli |
| **6. Finalisation** (7 au 13 déc.) | Assemblage, README, rapport | Tests de bout en bout, articles de démonstration | Ergonomie, support de présentation |

## Ordre de départ

1. **Mohamed commence** : projet Maven, entités et interfaces. C'est la seule étape qui bloque les autres, elle doit donc être fusionnée en premier.
2. Les trois parties avancent ensuite en parallèle.
3. Avant que la connexion existe, Mohamed et Abdelouafi utilisent un utilisateur fictif en session.
4. Avant que l'assistant existe, Abdelouafi utilise les conversations de `02-donnees.sql`.

## Travail commun

- Chacun écrit ses tests et remplit le [journal](journal.md) au fur et à mesure.
- Chaque Pull Request est relue par un autre membre : Mohamed relit Abdelouafi, Abdelouafi relit Soufiane, Soufiane relit Mohamed. Mohamed fusionne.
- Chacun rédige dans le rapport la partie qu'il a réalisée, et doit savoir expliquer les deux autres à l'oral.
