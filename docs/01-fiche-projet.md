# Fiche projet

| | |
|---|---|
| **Nom** | Neo |
| **Sujet** | N° 28, assistant de support client |
| **Contexte** | Support informatique interne d'une entreprise |
| **Technologies** | Jakarta EE, WebSocket, Hibernate, API Gemini appelée avec `java.net.http` |
| **Équipe** | NEZHARI Mohamed (chef de projet), ER-RAQUI Abdelouafi, AIT OUCHN Soufiane |

## Problème

Les employés contactent le support pour des pannes souvent déjà connues. Les techniciens répètent les mêmes réponses, et les demandes urgentes se perdent parmi les autres.

## Solution

L'employé décrit d'abord son problème à un assistant. Celui-ci cherche dans la base de connaissances et propose une solution. Si elle ne suffit pas, l'assistant aide l'employé à créer un ticket. Le manager valide la priorité et confie le ticket à un technicien, qui discute avec l'employé en temps réel.

## Acteurs

| Acteur | Rôle |
|---|---|
| **Employé** | Discute avec l'assistant, crée et suit ses tickets, confirme la résolution |
| **Technicien** | Traite les tickets qui lui sont confiés, rédige des articles |
| **Manager** (tech lead) | Valide la priorité, affecte les tickets, gère les comptes et suit l'activité |
| **API Gemini** | Système externe qui formule les réponses de l'assistant |

## Fonctionnalités

| Priorité | Fonctionnalités |
|---|---|
| **Indispensable** | Connexion et rôles, base de connaissances, assistant, création de ticket après l'assistant, formulaire prérempli, priorité proposée, affectation par le manager, traitement du ticket, historique |
| **Important** | Discussion en temps réel, tableau de bord, recherche et filtres, export CSV, gestion des comptes |
| **Si le temps le permet** | Article créé depuis un ticket résolu |

## Hors périmètre

Application mobile, envoi d'e-mails, pièces jointes, inventaire du matériel, plusieurs entreprises.
