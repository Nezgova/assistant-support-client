# Journal du projet

Ce fichier sert de base au rapport final. Chacun y ajoute ses décisions et ses problèmes **le jour même**, en bas de chaque section. N'écrivez que ce qui s'est vraiment passé.

## 1. Décisions

| N° | Date | Décision | Autre option | Raison |
|---|---|---|---|---|
| D-01 | 19/12/2026 | L'employé passe par l'assistant avant de créer un ticket | Ticket direct | Réduire les tickets sur des problèmes déjà connus |
| D-02 | 19/12/2026 | Priorité calculée, puis validée par le manager | Priorité choisie par l'employé | Chacun jugerait son problème urgent |
| D-03 | 19/12/2026 | Méthode impact × urgence (ITIL) | Priorité fixe par type de panne | Une même panne est plus grave si elle touche tout un service |
| D-04 | 19/12/2026 | JPA avec Hibernate | JDBC | Neuf tables reliées : moins de code répétitif |
| D-05 | 19/12/2026 | Servlets et JSP | JSF, JAX-RS | Déjà vu en cours, simple à intégrer avec WebSocket |
| D-06 | 19/12/2026 | Une seule application en couches | Microservices | Taille du projet et de l'équipe |
| D-07 | 19/12/2026 | API d'IA derrière l'interface `ClientIA` | Appel direct dans le service | Changer de fournisseur et tester sans réseau |
| D-08 | 19/12/2026 | Recherche d'articles avec `FULLTEXT` | Base vectorielle | Suffisant pour quelques dizaines d'articles, rien à installer |
| D-09 | 19/12/2026 | API Gemini | Autres API d'IA | Offre gratuite, et déjà utilisée par un membre |
| D-10 | 19/12/2026 | Flyway pour partager la base | Envoyer un fichier SQL à la main | Chaque poste se met à jour au démarrage, sans oubli |
| D-11 | 19/12/2026 | Travail direct sur `main` | Pull Requests | Trois personnes, deux jours, et des packages séparés |
| D-12 | 19/12/2026 | Tomcat lancé par Maven | Tomcat installé sur chaque poste | Une seule commande, et la même version pour tous |
| D-13 | 19/12/2026 | Thème bleu marine et beige, icônes Lucide copiées dans le projet | Bibliothèque comme Bootstrap | Interface professionnelle et personnelle, en un seul fichier CSS |

## 2. Problèmes et solutions

### P-01 : Tomcat de XAMPP incompatible

- **Date :** 19/12/2026
- **Problème :** XAMPP fournit Tomcat 8.5, qui utilise `javax.*`. Jakarta EE 10 utilise `jakarta.*`.
- **Solution :** Maven télécharge et lance Tomcat 10.1. XAMPP sert seulement pour la base.
- **Leçon :** vérifier la version du serveur avant de choisir les bibliothèques.

### P-02 : MariaDB au lieu de MySQL

- **Date :** 19/12/2026
- **Problème :** la base de XAMPP est MariaDB 10.4. Elle ne connaît pas la collation par défaut de MySQL 8, `utf8mb4_0900_ai_ci`.
- **Solution :** utiliser `utf8mb4_unicode_ci`, disponible dans les deux. Script testé sur MariaDB 10.4.32 ; il reste à le tester sur MySQL 8.
- **Leçon :** tester le script sur la base réellement utilisée.

### P-03 : articles sans rapport dans la recherche

- **Date :** 19/12/2026
- **Problème :** « mon imprimante ne marche pas » renvoie le bon article (score 1,56), mais aussi ceux sur le Wi-Fi et le VPN (score 0,14). Les mots « ne » et « pas » sont pris en compte.
- **Solution :** retirer les mots vides français et garder seulement les scores proches du meilleur.
- **Leçon :** tester la recherche avec de vraies phrases.

### P-04 : Hibernate refuse les énumérations

- **Date :** 19/12/2026
- **Problème :** Neo ne démarrait pas. Message : `wrong column type encountered in column [statut] in table [article]; found [varchar], but expecting [enum]`.
- **Cause :** avec MySQL, Hibernate 6.4 enregistre les énumérations Java dans le type `ENUM` de la base. Nos colonnes sont en `VARCHAR`.
- **Solution :** passer à Hibernate 6.6 et régler `hibernate.type.prefer_native_enum_types` sur `false`.
- **Leçon :** le mode `validate` signale l'erreur dès le démarrage, et non pendant l'utilisation.

### P-05 : Maven ne trouve pas Java

- **Date :** 19/12/2026
- **Membre :** Mohamed
- **Problème :** `The JAVA_HOME environment variable is not defined correctly`, alors que Java fonctionne.
- **Cause :** `JAVA_HOME` pointait vers un JDK désinstallé.
- **Solution :** faire pointer `JAVA_HOME` vers le JDK installé.

### P-06 : réponses de Gemini trop lentes

- **Date :** 19/12/2026
- **Membre :** Mohamed
- **Problème :** `gemini-3.8-flash` répondait en 50 à 87 secondes, ou par l'erreur 503 `This model is currently experiencing high demand`.
- **Cause :** les serveurs de ce modèle étaient surchargés.
- **Solution :** utiliser `gemini-3.5-flash-lite`, qui répond en moins d'une seconde.
- **Leçon :** mesurer le temps de réponse avant de choisir un modèle.

### P-07 : mauvais article affiché comme source

- **Date :** 19/12/2026
- **Membre :** Mohamed
- **Problème :** « mon écran reste noir » affichait l'article sur l'imprimante.
- **Cause :** les deux textes contiennent le mot « reste ». La recherche compare des mots, pas le sens.
- **Solution :** Gemini indique les numéros des articles utilisés, et Neo n'affiche que ceux-là.
- **Leçon :** tester aussi les questions qui n'ont pas de réponse.

### P-08 : accents cassés dans un fichier inclus

- **Date :** 19/12/2026
- **Membre :** Abdelouafi
- **Problème :** dans le formulaire d'affectation, « Priorité finale » s'affichait « PrioritÃ© finale ».
- **Cause :** un fichier `.jspf` inclus avec `<%@ include %>` est lu en ISO-8859-1 par défaut, même si la page qui l'inclut est en UTF-8.
- **Solution :** ajouter `<%@ page pageEncoding="UTF-8" %>` en haut du `.jspf`.
- **Leçon :** vérifier les accents de chaque page dans le navigateur.

### P-09 : ticket prérempli sans l'IA

- **Problème :** le formulaire reprenait le premier message comme titre et laissait la catégorie vide, comme si Gemini ne répondait pas.
- **Cause :** Gemini refuse (erreur 400) une conversation qui finit par sa propre réponse. C'est toujours le cas quand l'employé clique sur « Créer un ticket ». L'erreur était cachée par la version de secours.
- **Solution :** `ClientIAGemini` ajoute une dernière consigne côté utilisateur, et `BrouillonService` écrit l'erreur dans les logs.

### P-10 : compte désactivé encore connecté

- **Problème :** un compte désactivé par le manager pouvait continuer à utiliser le site jusqu'à sa déconnexion.
- **Cause :** l'utilisateur était lu une seule fois, à la connexion, puis gardé dans la session.
- **Solution :** `ConnexionFiltre` relit le compte dans la base à chaque page. Le changement de rôle est aussi pris en compte tout de suite.

### P-11 : erreurs 500 sur des saisies refusées par la base

- **Problème :** une catégorie en double, un nom trop long ou une adresse comme `?id=abc` affichaient une erreur 500.
- **Cause :** ces cas n'étaient pas vérifiés avant d'arriver à la base.
- **Solution :** les services vérifient les doublons et les longueurs et renvoient un message clair. Un identifiant faux donne une page 404 ou 403.

### P-12 : discussion d'un ticket après sa fin

- **Problème :** on pouvait encore écrire dans la discussion d'un ticket clôturé ou annulé. Un message très long coupait aussi la connexion.
- **Cause :** `DiscussionService` ne vérifiait que le message vide. La limite de 2000 caractères n'existait que dans la page.
- **Solution :** le service refuse les messages sur un ticket clôturé ou annulé et ceux de plus de 2000 caractères. La page remplace alors le champ de saisie par une phrase. Un ticket résolu reste ouvert : l'employé peut répondre avant de confirmer.

### P-13 : export CSV sur une seule colonne

- **Problème :** ouvert dans Excel, le fichier `tickets.csv` mettait chaque ligne entière dans la première colonne.
- **Cause :** les champs étaient séparés par des « ; ». Excel utilise le séparateur des réglages de Windows : « ; » sur un PC réglé en français, mais « , » sur un PC réglé en anglais. Ajouter la ligne `sep=;` séparait bien les colonnes, mais cassait les accents.
- **Solution :** le fichier est écrit en UTF-16 avec des tabulations. Testé dans Excel : 10 colonnes et des accents corrects, quel que soit le réglage du PC.
- **Leçon :** tester un fichier exporté dans le logiciel où il sera ouvert, et sur un poste réglé autrement.

### Modèle à copier

```markdown
### P-XX : titre court

- **Date :**
- **Membre :**
- **Problème :** ce qui se passe, avec le message d'erreur
- **Cause :**
- **Solution :**
- **Leçon :**
```

## 3. Avancement

| Date | Membre | Travail réalisé |
|---|---|---|
| 19/12/2026 | Équipe, avec un agent d'IA | Fiche projet, conception, script SQL, architecture, maquettes et répartition |
| 19/12/2026 | Équipe, avec un agent d'IA | Base du projet : Maven, Hibernate, Flyway, entités, thème. Diagrammes refaits avec PlantUML |
| 19/12/2026 | Équipe, avec un agent d'IA | Nouveau logo, icônes, interface et maquettes refaites |
| 19/12/2026 | Mohamed, avec un agent d'IA | Chatbot : recherche d'articles, réponses de Gemini, page en temps réel et historique |
| 19/12/2026 | Abdelouafi, avec un agent d'IA | Règles des tickets : calcul de la priorité, `TicketDao`, `TicketService` avec l'historique, 28 tests |
| 19/12/2026 | Abdelouafi, avec un agent d'IA | Pages des tickets : création, listes, affectation par le manager, traitement par le technicien, confirmation, détail avec l'historique |
| 19/12/2026 | Abdelouafi, avec un agent d'IA | Articles : `ArticleDao`, `ArticleService`, liste avec recherche, lecture, édition et publication (brouillons cachés aux employés), 10 nouveaux articles en SQL, 11 tests |
| 20/12/2026 | Abdelouafi, avec un agent d'IA | Recherche et filtres des tickets : texte (titre, description, nom, numéro), statut, priorité et « En retard », requête JPQL selon le rôle, 9 tests |
| 20/12/2026 | Mohamed, avec un agent d'IA | Vérification de toutes les pages existantes avec les 3 rôles, sur ordinateur et téléphone. Scénario complet testé, problèmes P-09 à P-11 corrigés, pages des comptes et des catégories mises au thème |
| 20/12/2026 | Mohamed, avec un agent d'IA | Test du projet complet après les tâches 11 et 12. Tableau de bord lisible sur téléphone, discussion fermée sur les tickets terminés (P-12), 1 test |

## 4. Plan du rapport

| Partie du rapport | Source |
|---|---|
| 1. Introduction et contexte | [Fiche projet](01-fiche-projet.md) |
| 2. Analyse des besoins | [Conception](02-conception.md), sections 1 à 3 |
| 3. Conception | [Conception](02-conception.md), sections 4 à 8, et [PNG](diagrammes/) |
| 4. Architecture et choix techniques | [Architecture](03-architecture.md) et décisions ci-dessus |
| 5. Réalisation | Captures d'écran, à ajouter |
| 6. Tests | Résultats, à ajouter |
| 7. Organisation de l'équipe | [Plan](04-plan.md) et [Kanban](../KANBAN.md) |
| 8. Problèmes rencontrés | Section 2 ci-dessus |
| 9. Conclusion et améliorations | À rédiger |
