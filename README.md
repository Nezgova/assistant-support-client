# Neo : assistant de support informatique interne

**Une solution d'abord, un ticket si besoin.**

Neo est une application web de support informatique pour une entreprise. L'employé décrit son problème à un **assistant** qui cherche une solution dans la base de connaissances et la reformule grâce à l'API Gemini. Si la solution ne suffit pas, l'assistant prépare un **ticket déjà rempli**. Le **manager** valide la priorité et confie le ticket à un **technicien**, qui échange avec l'employé **en temps réel** jusqu'à la résolution.

Projet Java réalisé à l'EMSI, sujet n° 28 : *Assistant de support client* (Jakarta EE, WebSocket, API d'IA).

| | |
|---|---|
| **Réalisé par** | NEZHARI Mohamed, ER-RAQUI Abdelouafi, AIT OUCHN Soufiane |
| **Encadré par** | Mme Hanae SBAI |
| **Filière** | Ingénierie Informatique et Réseaux, année universitaire 2026-2027 |
| **Rapport** | [Rapport_Neo.pdf](docs/rapport/Rapport_Neo.pdf) ([version Word](docs/rapport/Rapport_Neo.docx)) |
| **Présentation** | [Presentation_Neo.pptx](docs/presentation/Presentation_Neo.pptx) ([version PDF](docs/presentation/Presentation_Neo.pdf)) |

---

## Sommaire

1. [Le parcours](#le-parcours)
2. [Fonctionnalités](#fonctionnalités)
3. [Captures d'écran](#captures-décran)
4. [Lancer le projet](#lancer-le-projet)
5. [Tester le parcours complet](#tester-le-parcours-complet)
6. [Technologies et architecture](#technologies-et-architecture)
7. [Documentation](#documentation)

---

## Le parcours

1. **L'employé décrit son problème** à l'assistant, comme à un collègue.
2. **L'assistant propose une solution** à partir des articles écrits par les techniciens, et cite ses sources.
3. **Sinon, un ticket prérempli** : titre, description, catégorie et impact sont déjà remplis.
4. **Le manager valide la priorité** (méthode impact × urgence) et choisit le technicien.
5. **Le technicien traite le ticket** et discute avec l'employé en direct.
6. **L'employé confirme la solution** : le ticket est clôturé.

Si l'API Gemini ne répond pas, l'employé reçoit quand même les articles trouvés et peut créer un ticket : il n'est jamais bloqué.

## Fonctionnalités

| Rôle | Ce qu'il peut faire |
|---|---|
| **Employé** | Discuter avec l'assistant, créer un ticket prérempli, suivre ses tickets, discuter avec le technicien, confirmer ou refuser la solution |
| **Technicien** | Voir les tickets qui lui sont confiés, les traiter (en cours, en attente, résolu), discuter en direct, écrire et publier des articles |
| **Manager** | Valider la priorité et affecter les tickets, rechercher et filtrer les tickets, suivre le tableau de bord, exporter en CSV, gérer les comptes et les catégories |

Chaque action sur un ticket est enregistrée dans un historique. Les droits sont vérifiés côté serveur : une page ou une action interdite renvoie une page 403.

## Captures d'écran

| | |
|:-:|:-:|
| ![Connexion](docs/captures/connexion.png) | ![Assistant](docs/captures/assistant.png) |
| Page de connexion | L'assistant propose une solution et cite l'article utilisé |
| ![Ticket prérempli](docs/captures/ticket-prerempli.png) | ![Affectation](docs/captures/affectation.png) |
| Le ticket prérempli par l'assistant | Le manager valide la priorité et affecte |
| ![Traitement](docs/captures/traitement.png) | ![Tableau de bord](docs/captures/tableau-de-bord.png) |
| Le technicien traite le ticket et discute en direct | Le tableau de bord du manager |

---

## Lancer le projet

### 1. Ce qu'il faut installer

| Outil | Version | Pourquoi |
|---|---|---|
| **JDK** | 17 ou plus récent (testé avec le JDK 21) | Compiler et lancer l'application |
| **XAMPP** | Toute version récente | Fournit la base de données MySQL / MariaDB |
| **Git** | Toute version | Récupérer le projet |
| **Connexion Internet** | | Le premier lancement télécharge les bibliothèques et Tomcat ; l'assistant appelle l'API Gemini |

Maven et Tomcat **n'ont pas besoin d'être installés** : le projet contient Maven (`mvnw`), et Maven télécharge lui-même le bon Tomcat (10.1).

### 2. Récupérer le projet

```powershell
git clone https://github.com/Nezgova/assistant-support-client.git
cd assistant-support-client
```

### 3. Démarrer la base de données

Ouvrir le **XAMPP Control Panel** et cliquer sur **Start** en face de **MySQL**.

> Ne pas démarrer **Tomcat** dans XAMPP : sa version ne convient pas à Jakarta EE 10, et il occuperait le port 8080.

La base `neo`, ses tables et les données de démonstration **se créent toutes seules** au premier lancement (scripts Flyway). Il n'y a aucun script SQL à importer.

### 4. Lancer l'application

Dans le dossier du projet, ouvrir un terminal **PowerShell** (ou le terminal d'IntelliJ) et taper :

```powershell
.\mvnw package cargo:run
```

Le premier lancement prend quelques minutes. L'application est prête quand le terminal affiche **`Press Ctrl-C to stop the container...`**.

### 5. Ouvrir Neo

Ouvrir **<http://localhost:8080/neo>** dans un navigateur, puis se connecter avec un compte de démonstration. Tous ont le mot de passe **`Demo2026!`** :

| E-mail | Nom | Rôle |
|---|---|---|
| `employe1@demo.test` | Karim Tazi | Employé |
| `employe2@demo.test` | Leila Fassi | Employé |
| `technicien1@demo.test` | Youssef Bennani | Technicien |
| `technicien2@demo.test` | Nadia Idrissi | Technicien |
| `manager@demo.test` | Salma Alaoui | Manager |

### 6. Arrêter

`Ctrl + C` dans le terminal arrête l'application. Les données restent dans la base.

### Lancer les tests automatiques

```powershell
.\mvnw test
```

60 tests JUnit 5 vérifient les règles de gestion (statuts des tickets, droits de chaque rôle, calcul de la priorité, articles, recherche), sans base de données.

### Avec IntelliJ IDEA

1. **File > Open**, puis choisir le dossier `assistant-support-client` : IntelliJ reconnaît le projet Maven.
2. Vérifier le JDK dans **File > Project Structure > SDK** (17 ou plus).
3. Lancer `.\mvnw package cargo:run` dans l'onglet **Terminal** d'IntelliJ.

### En cas de problème

| Message ou symptôme | Solution |
|---|---|
| `JAVA_HOME is not defined correctly` | Créer la variable d'environnement Windows `JAVA_HOME` vers le dossier du JDK (par exemple `C:\Program Files\Eclipse Adoptium\jdk-21...`), puis rouvrir le terminal |
| `Communications link failure` | MySQL n'est pas démarré dans XAMPP |
| `Address already in use` ou port 8080 occupé | Une autre application utilise le port 8080, souvent le Tomcat de XAMPP : l'arrêter |
| MySQL avec un mot de passe ou un autre port | Copier `src/main/resources/config-local.example.properties` en `config-local.properties` dans le même dossier et y mettre vos valeurs |
| L'assistant répond seulement « ces articles peuvent vous aider » | L'API Gemini ne répond pas (pas d'Internet ou quota atteint) : c'est la réponse de secours prévue. Pour travailler sans Internet, mettre `ia.mode=simule` dans `config-local.properties` |

---

## Tester le parcours complet

Ouvrir deux navigateurs (ou une fenêtre normale et une fenêtre privée) pour voir la discussion en temps réel.

1. **Employé** (`employe1@demo.test`) : écrire *« Mon imprimante du 2e étage ne marche plus »*. L'assistant donne les étapes et cite l'article utilisé.
2. Répondre *« J'ai essayé, rien ne change »*, puis cliquer sur **Créer un ticket** : le formulaire est prérempli. Envoyer le ticket.
3. **Manager** (`manager@demo.test`) : **Tickets**, ouvrir le ticket, garder ou changer la priorité proposée, choisir *Nadia Idrissi*, puis **Affecter le ticket**.
4. **Technicien** (`technicien2@demo.test`) : **Mes tickets**, ouvrir le ticket, cliquer sur **Commencer**, écrire un message dans la discussion : il apparaît tout de suite chez l'employé. Saisir la solution et cliquer sur **Résoudre**.
5. **Employé** : ouvrir le ticket et cliquer sur **Oui, c'est réglé** : le ticket est clôturé.
6. **Manager** : ouvrir le **Tableau de bord** et cliquer sur **Exporter en CSV**.

Pour voir le refus des questions hors sujet, poser à l'assistant une question sans rapport avec l'informatique (par exemple une recette de cuisine).

---

## Technologies et architecture

| Besoin | Choix |
|---|---|
| Langage et web | Java 17, Jakarta EE 10 : servlets, JSP, JSTL |
| Temps réel | WebSocket (Jakarta) : l'assistant et la discussion d'un ticket |
| Données | Hibernate 6 (JPA), MariaDB de XAMPP, Flyway pour les scripts de la base |
| Intelligence artificielle | API Gemini (`gemini-3.5-flash-lite`), appelée avec `java.net.http.HttpClient` et Jackson |
| Serveur | Tomcat 10.1, téléchargé et lancé par Maven (plugin Cargo) |
| Tests | JUnit 5 |
| Conception | UML avec PlantUML, dans [`docs/diagrammes`](docs/diagrammes) |

L'application est organisée en **trois couches** : présentation (servlets, JSP, WebSocket), service (règles de gestion), accès aux données (DAO avec Hibernate). Une couche n'appelle que celle du dessous.

```
src/main/java/ma/emsi/neo/
├── commun/        Connexion à la base, configuration, DAO générique, exceptions
├── modele/        Entités JPA : Utilisateur, Ticket, Article, Conversation...
├── assistant/     Chatbot, recherche d'articles, client de l'API Gemini
├── brouillon/     Ticket prérempli à partir de la conversation
├── ticket/        Tickets, calcul de la priorité, historique, filtres
├── connaissance/  Articles de la base de connaissances
├── compte/        Connexion, rôles, comptes et catégories
├── tempsreel/     Discussion en direct sur un ticket
└── pilotage/      Tableau de bord et export CSV
```

## Documentation

| Document | Contenu |
|---|---|
| [Rapport](docs/rapport/Rapport_Neo.pdf) | Le rapport complet du projet |
| [Présentation](docs/presentation/Presentation_Neo.pptx) | Les diapositives de la soutenance |
| [Kanban](KANBAN.md) | Les 16 tâches, leur responsable et leur état |
| [Fiche projet](docs/01-fiche-projet.md) | Sujet, acteurs, fonctionnalités |
| [Conception](docs/02-conception.md) | Règles de gestion, diagrammes UML, MCD et MLD, maquettes |
| [Architecture](docs/03-architecture.md) | Choix techniques, couches, méthodes communes |
| [Plan](docs/04-plan.md) | Répartition du travail et ordre des tâches |
| [Journal](docs/journal.md) | Décisions prises et problèmes rencontrés, avec leur solution |
| [Règles de travail](CONTRIBUTING.md) | Git, base de données, style du code |
