# Plan du projet

**Chef de projet : NEZHARI Mohamed.** L'avancement se suit dans le [Kanban](../KANBAN.md).

## Qui fait quoi

| Membre | Partie | Fichier |
|---|---|---|
| **NEZHARI Mohamed** | Base du projet, chatbot, API Gemini | [mohamed-assistant.md](taches/mohamed-assistant.md) |
| **ER-RAQUI Abdelouafi** | Tickets, priorités, articles | [abdelouafi-tickets.md](taches/abdelouafi-tickets.md) |
| **AIT OUCHN Soufiane** | Connexion, comptes, ticket prérempli, discussion en direct, tableau de bord | [soufiane-temps-reel.md](taches/soufiane-temps-reel.md) |

Chacun écrit du Java, des requêtes Hibernate et des pages web.

## Dans quel ordre

| Moment | Mohamed | Abdelouafi | Soufiane |
|---|---|---|---|
| **Samedi 19** | 1. Base du projet ✅ | | |
| **Dimanche matin** | 4. Recherche et assistant simulé ✅ | 3. Règles des tickets | 2. Connexion et rôles |
| **Dimanche après-midi** | 5. Page du chatbot ✅ | 6. Pages des tickets | 7. Comptes et catégories |
| **Dimanche soir** | 8. Gemini ✅ | 9. Pages des articles | 10. Ticket prérempli |
| **Lundi matin** | 14. Vérification des pages ✅ | 13. Recherche et filtres | 11. Discussion en direct, 12. Tableau de bord |
| **Lundi après-midi** | 15 et 16, avec l'équipe | 15 et 16 | 15 et 16 |

Si le temps manque, abandonnez dans cet ordre : filtres (13), export CSV (12), catégories (7).

## Organisation des dossiers

```
neo/
├── KANBAN.md                 avancement
├── CONTRIBUTING.md           règles de travail
├── pom.xml                   bibliothèques
├── docs/                     conception, plan, journal, maquettes
└── src/
    ├── main/java/ma/emsi/neo/
    │   ├── commun/           Hibernate, configuration, erreurs      Mohamed
    │   ├── modele/           entités et énumérations                Mohamed
    │   ├── assistant/        chatbot et Gemini                      Mohamed
    │   ├── ticket/           tickets et priorité                    Abdelouafi
    │   ├── connaissance/     articles                               Abdelouafi
    │   ├── compte/           connexion, comptes, catégories         Soufiane
    │   ├── brouillon/        ticket prérempli                       Soufiane
    │   ├── tempsreel/        discussion sur un ticket               Soufiane
    │   └── pilotage/         tableau de bord, export                Soufiane
    ├── main/resources/
    │   ├── config.properties configuration commune
    │   └── db/migration/     scripts SQL                            tous
    ├── main/webapp/
    │   ├── ressources/       neo.css, logo, icônes, police          Mohamed
    │   └── WEB-INF/
    │       ├── tags/         page.tag, icone.tag, raccourci.tag     Mohamed
    │       └── vues/         pages JSP                              tous
    └── test/java/            tests
```
