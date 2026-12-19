# Abdelouafi : tickets et articles

**ER-RAQUI Abdelouafi** · Packages : `ticket`, `connaissance`

**À lire d'abord :** [règles de travail](../../CONTRIBUTING.md), [architecture](../03-architecture.md) (sections 2 à 5), [conception](../02-conception.md) (sections 2 à 5).

## Tâche 3 : règles des tickets

- [ ] `CalculateurPriorite.calculer(Impact, Urgence)` : le tableau de la section 3 de la conception
- [ ] `TicketDao`, qui hérite de `GenericDao<Ticket>`
- [ ] `TicketService` : les méthodes de la section 4 de l'architecture
- [ ] Vérifier les règles RG-02, RG-03 et RG-05 à RG-14
- [ ] À chaque action, ajouter une ligne `HistoriqueTicket` dans le **même** `JpaUtil.ecrire`
- [ ] `creer` passe la conversation à `ESCALADEE`

**Terminé quand** les tests passent pour les 9 cas de la priorité, et que le service refuse un changement de statut interdit.

## Tâche 6 : pages des tickets

- [ ] Employé : créer un ticket (maquette 3), voir ses tickets, confirmer ou refuser la solution
- [ ] Manager : tickets à affecter (maquette 4), priorité modifiable, choix du technicien
- [ ] Technicien : ses tickets, changement de statut, solution (maquette 5)
- [ ] Détail du ticket avec l'historique

Sur la maquette 5, la discussion appartient à Soufiane. Laissez sa place dans `ticket-detail.jsp` : `<div id="discussion"></div>`.

**Terminé quand** un ticket passe de « Nouveau » à « Clôturé » dans le navigateur, avec les trois rôles.

## Tâche 9 : articles

- [ ] `ArticleDao` et `ArticleService`
- [ ] Pages : liste, lecture, édition, publication
- [ ] Un script SQL avec une dizaine de nouveaux articles

**Terminé quand** un technicien publie un article, et qu'un employé peut le lire mais pas le modifier.

## Tâche 13 : recherche et filtres

- [ ] Filtrer par texte, statut et priorité
- [ ] Afficher l'étiquette « En retard » avec `ticket.enRetard`

## Attention

- La base refuse un ticket affecté sans priorité **et** technicien : fixez les deux en même temps.
- Le demandeur est toujours l'utilisateur en session, jamais une valeur du formulaire.
- Si deux managers modifient le même ticket, Hibernate lance `OptimisticLockException`. Affichez « Ce ticket vient d'être modifié. Rechargez la page. »
- En attendant `BrouillonService`, affichez un formulaire vide. Les conversations 1 à 3 de la démonstration ont déjà un ticket : créez-en une nouvelle pour vos essais.
