# Répartition des tâches

Chacun prend une partie complète, de la base à l'écran. Tout le monde pratique ainsi JPA, les services et les pages web.

| Membre | Partie | Contenu | Fichier |
|---|---|---|---|
| **NEZHARI Mohamed** | Socle et tickets | Projet Maven, entités JPA, priorité, cycle de vie du ticket, affectation | [mohamed-tickets.md](taches/mohamed-tickets.md) |
| **ER-RAQUI Abdelouafi** | Assistant et connaissances | Articles, recherche, appel à l'API d'IA, chatbot, brouillon de ticket | [abdelouafi-assistant.md](taches/abdelouafi-assistant.md) |
| **AIT OUCHN Soufiane** | Comptes, temps réel et pilotage | Connexion, rôles, mise en page, discussion en direct, tableau de bord, export | [soufiane-temps-reel.md](taches/soufiane-temps-reel.md) |

## Calendrier

Les semaines sont celles de la feuille de route officielle.

| Phase | Mohamed | Abdelouafi | Soufiane |
|---|---|---|---|
| **1. Cadrage** (4 au 8 nov.) | Relit la fiche projet | Choisit l'API d'IA | Relit la fiche projet |
| **2. Conception** (9 au 15 nov.) | Relit le modèle de données | Relit la séquence de l'assistant | Relit les maquettes |
| **3. Données et métier** (16 au 22 nov.) | Socle, entités, `TicketService` | `ArticleService`, recherche, `ClientIASimule` | `UtilisateurService`, hash, catégories |
| **4. Interface** (23 au 29 nov.) | Pages des tickets | Pages des articles et de l'assistant | Connexion, filtre, mise en page commune |
| **5. Avancé** (30 nov. au 6 déc.) | Recherche et filtres, historique | `ClientIAHttp`, brouillon de ticket | WebSocket des tickets, tableau de bord, export |
| **6. Finalisation** (7 au 13 déc.) | Tests de bout en bout, README | Articles de démonstration | Ergonomie, présentation |

## Ordre de départ

1. **Mohamed commence** : projet Maven, entités et interfaces. C'est la seule étape qui bloque les autres, elle doit donc être fusionnée en premier.
2. Les trois parties avancent ensuite en parallèle.
3. Avant que la connexion existe, Mohamed et Abdelouafi utilisent un utilisateur fictif en session.
4. Avant que l'assistant existe, Mohamed utilise les conversations de `02-donnees.sql`.

## Travail commun

- Chacun écrit ses tests et remplit le [journal](journal.md) au fur et à mesure.
- Chaque Pull Request est relue par un autre membre : Mohamed relit Abdelouafi, Abdelouafi relit Soufiane, Soufiane relit Mohamed.
- Chacun rédige dans le rapport la partie qu'il a réalisée, et doit savoir expliquer les deux autres à l'oral.
