# Neo

Neo est un support informatique pour une entreprise. L'employé décrit son problème à un assistant, qui cherche une solution connue. S'il n'en trouve pas, l'assistant aide à créer un ticket. Le manager fixe la priorité et confie le ticket à un technicien.

Projet Java, sujet n° 28 : assistant de support client.

**Équipe :** NEZHARI Mohamed (chef de projet), ER-RAQUI Abdelouafi, AIT OUCHN Soufiane

![Écran de l'assistant](docs/maquettes/2-assistant.png)

*Maquette de l'écran principal.*

## Lancer Neo

**Il faut :** un JDK 17 ou plus récent, et XAMPP.

1. Dans XAMPP, démarrer **MySQL**. Ne pas démarrer Tomcat : sa version ne convient pas.
2. Dans le dossier du projet, sous PowerShell :
   ```powershell
   .\mvnw package cargo:run
   ```
3. Ouvrir <http://localhost:8080/neo>.

La première fois, Maven télécharge les bibliothèques et Tomcat. La base `neo` se crée toute seule. `Ctrl + C` arrête l'application.

| Problème | Solution |
|---|---|
| `JAVA_HOME is not defined correctly` | Faire pointer la variable Windows `JAVA_HOME` vers votre JDK |
| `Communications link failure` | Démarrer MySQL dans XAMPP |
| Port 8080 déjà utilisé | Fermer l'autre application, souvent un autre Tomcat |
| Mot de passe ou port MySQL différent | Copier `config-local.example.properties` en `config-local.properties` et y mettre vos valeurs |

Comptes de démonstration, mot de passe `Demo2026!` :

| E-mail | Rôle |
|---|---|
| `manager@demo.test` | Manager |
| `technicien1@demo.test`, `technicien2@demo.test` | Technicien |
| `employe1@demo.test`, `employe2@demo.test` | Employé |

Tant que la connexion n'est pas développée, la page d'accueil permet de choisir un compte sans mot de passe.

## Documentation

| Document | Contenu |
|---|---|
| [Kanban](KANBAN.md) | Avancement des tâches |
| [Plan](docs/04-plan.md) | Qui fait quoi, dans quel ordre, et les dossiers |
| [Règles de travail](CONTRIBUTING.md) | Git, base de données, code |
| [Fiche projet](docs/01-fiche-projet.md) | Sujet, acteurs, fonctionnalités |
| [Conception](docs/02-conception.md) | Règles de gestion, UML, MCD/MLD, maquettes |
| [Architecture](docs/03-architecture.md) | Choix techniques, couches, méthodes communes |
| [Journal](docs/journal.md) | Décisions et problèmes, pour le rapport |
