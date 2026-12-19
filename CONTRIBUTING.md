# Règles de travail

Ces règles valent pour les trois membres et pour leurs agents.

## Git : simple et direct

Tout le monde travaille sur `main`, sans Pull Request.

1. **Avant de commencer :** `git pull --rebase`
2. Travailler, puis vérifier que `mvnw package` réussit.
3. **Pour envoyer :**
   ```
   git add .
   git commit -m "Ajoute la page de connexion"
   git pull --rebase
   git push
   ```

Envoyez souvent, par petites étapes. N'envoyez jamais un code qui ne compile pas : il bloquerait les deux autres. N'utilisez jamais `git push --force`.

Les commits sont au nom du membre seul. Les agents n'ajoutent pas de ligne `Co-Authored-By`.

**Fichiers partagés** (`commun/`, `modele/`, `pom.xml`, `neo.css`, `page.tag`) : prévenez les autres avant de les modifier.

## Base de données : automatique

Chacun a sa propre base dans XAMPP. Au démarrage, Neo exécute les nouveaux scripts de `src/main/resources/db/migration`. Après un `git pull`, il suffit donc de relancer l'application.

**Pour ajouter une table, une colonne ou des données :**

1. Créez un **nouveau** fichier nommé avec la date et l'heure :
   `V20261220_1430__ajoute_articles_vpn.sql`
2. Écrivez vos `INSERT`, `ALTER TABLE` ou `CREATE TABLE`.
3. Relancez Neo pour tester, puis envoyez le fichier.

**À retenir :**

- Ne modifiez **jamais** un script déjà envoyé. Neo refuserait de démarrer. Créez un nouveau script.
- Les données saisies **dans l'application** restent sur votre poste. Pour les partager, écrivez-les dans un script.
- N'écrivez pas d'`id` dans vos `INSERT` : deux membres pourraient choisir le même. Retrouvez les liens par leur nom, par exemple `(SELECT id FROM categorie WHERE libelle = 'Messagerie')`.
- Si vous changez une table, changez aussi l'entité Java.
- Pour repartir de zéro : supprimez la base `neo` dans phpMyAdmin et relancez.

## Code : simple et lisible

- Préférez le code le plus simple qui fonctionne. Pas de nouvelle bibliothèque sans accord.
- Noms en français, sans accents : `Ticket`, `priorite`, `affecter`.
- Des méthodes courtes, qui font une seule chose.
- Les commentaires expliquent **pourquoi**, pas ce que la ligne fait déjà.
- Servlet → Service → DAO. Les règles de gestion et les droits sont **dans le service**.
- Pages : utilisez `<neo:page>` et les classes de `neo.css`. Le HTML des écrans est déjà dans [maquettes.html](docs/maquettes/maquettes.html).
- Icônes : `<neo:icone nom="ticket"/>`. Les noms possibles sont dans [icones.svg](src/main/webapp/ressources/icones.svg). Mettez-en une dans chaque bouton principal ; un bouton sans texte a besoin de `aria-label`.
- Affichez les textes saisis avec `<c:out>` dans les JSP et `textContent` en JavaScript.
- La clé Gemini de l'équipe est dans `config.properties`. Ne la copiez nulle part ailleurs, et ne rendez jamais le dépôt public sans la supprimer dans Google AI Studio.

## Pour les agents

1. Lisez ce fichier, puis le fichier de tâches de votre membre dans `docs/taches/`.
2. Ne modifiez que les packages de votre membre.
3. Au début d'une tâche, passez sa ligne du [Kanban](KANBAN.md) dans « En cours ». À la fin, dans « Terminé ».
4. Notez les vrais problèmes et les décisions dans le [journal](docs/journal.md).
5. Expliquez votre code au membre : il doit pouvoir le présenter.

**Une tâche est terminée** quand le code compile, que la page a été essayée dans le navigateur et que le tout est envoyé.
