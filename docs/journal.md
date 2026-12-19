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

**À décider :** fournisseur de l'API d'IA (Abdelouafi).

## 2. Problèmes et solutions

### P-01 : Tomcat de XAMPP incompatible

- **Date :** 19/12/2026
- **Problème :** XAMPP fournit Tomcat 8.5, qui utilise `javax.*`. Jakarta EE 10 utilise `jakarta.*`.
- **Solution :** installer Tomcat 10.1 à part. XAMPP sert seulement pour la base.
- **Leçon :** vérifier la version du serveur avant de choisir les bibliothèques.

### P-02 : MariaDB au lieu de MySQL

- **Date :** 19/12/2026
- **Problème :** la base de XAMPP est MariaDB 10.4. Elle ne connaît pas la collation par défaut de MySQL 8, `utf8mb4_0900_ai_ci`.
- **Solution :** utiliser `utf8mb4_unicode_ci`, disponible dans les deux. Script testé sur MariaDB 10.4.32 ; il reste à le tester sur MySQL 8.
- **Leçon :** tester le script sur la base réellement utilisée.

### P-03 : articles sans rapport dans la recherche

- **Date :** 19/12/2026
- **Problème :** « mon imprimante ne marche pas » renvoie le bon article (score 1,56), mais aussi ceux sur le Wi-Fi et le VPN (score 0,14). Les mots « ne » et « pas » sont pris en compte.
- **Solution prévue :** retirer les mots vides français et ignorer les scores faibles (Abdelouafi).
- **Leçon :** tester la recherche avec de vraies phrases.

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

## 4. Plan du rapport

| Partie du rapport | Source |
|---|---|
| 1. Introduction et contexte | [Fiche projet](01-fiche-projet.md) |
| 2. Analyse des besoins | [Conception](02-conception.md), sections 1 à 3 |
| 3. Conception | [Conception](02-conception.md), sections 4 à 8, et [PNG](diagrammes/) |
| 4. Architecture et choix techniques | [Architecture](03-architecture.md) et décisions ci-dessus |
| 5. Réalisation | Captures d'écran, à ajouter |
| 6. Tests | Résultats, à ajouter |
| 7. Organisation de l'équipe | [Répartition](04-repartition.md) |
| 8. Problèmes rencontrés | Section 2 ci-dessus |
| 9. Conclusion et améliorations | À rédiger |
