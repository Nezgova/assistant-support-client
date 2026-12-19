# Règles de travail

Ces règles valent pour les membres de l'équipe et pour leurs agents d'IA.

## Git

1. Ne jamais travailler directement sur `main`, qui doit toujours fonctionner.
2. Créer une branche par tâche : `feature/connexion`, `fix/calcul-priorite`.
3. Récupérer `main` avant de commencer et avant d'ouvrir une Pull Request.
4. Faire relire chaque Pull Request par un autre membre. Le chef de projet la fusionne ensuite.
5. Écrire des commits courts, en français : `feat: ajoute l'affectation d'un ticket`. Préfixes : `feat`, `fix`, `docs`, `test`, `refactor`.

## Code

- Noms métier en français, comme dans la conception, sans accents : `Ticket`, `priorite`, `affecter`.
- Aucune règle de gestion dans une servlet ou une JSP.
- Les droits sont vérifiés dans le service, même si le bouton est caché.
- Ne modifier que ses propres packages.
- Une modification de la base se fait dans `sql/01-schema.sql` **et** dans l'entité, après accord des trois membres.
- Ne jamais versionner une clé d'API ou un vrai mot de passe.

## Une tâche est terminée quand

- [ ] le code compile et les tests passent ;
- [ ] le résultat a été essayé dans le navigateur ;
- [ ] la case est cochée dans le fichier de tâches ;
- [ ] les décisions et problèmes importants sont dans le [journal](docs/journal.md) ;
- [ ] la Pull Request a été relue.

Un membre doit pouvoir expliquer tout le code qu'il propose, même s'il a été écrit avec un agent.
