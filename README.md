# Assistant de support client

Application de support informatique pour une entreprise. Un assistant aide d'abord l'employé à résoudre son problème. S'il n'y arrive pas, il l'aide à créer un ticket, que le manager confie à un technicien.

Projet Java, sujet n° 28. **État : conception terminée, code à commencer.**

## Documentation

| Document | Contenu |
|---|---|
| [Fiche projet](docs/01-fiche-projet.md) | Sujet, acteurs, fonctionnalités |
| [Conception](docs/02-conception.md) | Cas d'utilisation, règles, UML, MCD/MLD, maquettes |
| [Architecture](docs/03-architecture.md) | Choix techniques, couches, contrats, sécurité |
| [Répartition](docs/04-repartition.md) | Qui fait quoi, et quand |
| [Journal](docs/journal.md) | Décisions, problèmes et solutions pour le rapport |
| [Règles de travail](CONTRIBUTING.md) | Git, code, définition de « terminé » |

## Tâches par membre

- [Mohamed (chef de projet) : socle, chatbot et API d'IA](docs/taches/mohamed-assistant.md)
- [Abdelouafi : tickets et connaissances](docs/taches/abdelouafi-tickets.md)
- [Soufiane : comptes, temps réel et pilotage](docs/taches/soufiane-temps-reel.md)

## Installer la base

1. Démarrer **MySQL** dans XAMPP.
2. Ouvrir phpMyAdmin, onglet **Importer**.
3. Importer `sql/01-schema.sql`, puis `sql/02-donnees.sql`.

Le premier script supprime et recrée la base `support_client`.

Comptes de démonstration, mot de passe `Demo2026!` :

| E-mail | Rôle |
|---|---|
| `manager@demo.test` | Manager |
| `technicien1@demo.test`, `technicien2@demo.test` | Technicien |
| `employe1@demo.test`, `employe2@demo.test` | Employé |
