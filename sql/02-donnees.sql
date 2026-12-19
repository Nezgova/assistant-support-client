-- Données de démonstration (personnes fictives).
-- Mot de passe de tous les comptes : Demo2026!
-- Format du hash : iterations:sel(base64):hash(base64), PBKDF2WithHmacSHA256, 256 bits
USE support_client;
SET NAMES utf8mb4;
SET @mdp = '210000:O0k6+fzZuZGC9fVCKZnYRg==:obT6Ie2gTe9kKPYlSoHFOpF5u81absxhY6uVrzlSLgE=';

INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe_hash, role, service) VALUES
(1, 'Alaoui',  'Salma',  'manager@demo.test',     @mdp, 'MANAGER',    'Informatique'),
(2, 'Bennani', 'Youssef','technicien1@demo.test', @mdp, 'TECHNICIEN', 'Informatique'),
(3, 'Idrissi', 'Nadia',  'technicien2@demo.test', @mdp, 'TECHNICIEN', 'Informatique'),
(4, 'Tazi',    'Karim',  'employe1@demo.test',    @mdp, 'EMPLOYE',    'Comptabilité'),
(5, 'Fassi',   'Leila',  'employe2@demo.test',    @mdp, 'EMPLOYE',    'Ressources humaines');

INSERT INTO categorie (id, libelle, description, urgence_defaut) VALUES
(1, 'Sécurité',               'Hameçonnage, virus, compte compromis',            'HAUTE'),
(2, 'Matériel : poste',       'Ordinateur qui ne démarre plus, écran noir',      'HAUTE'),
(3, 'Réseau et Internet',     'Wi-Fi, VPN, accès aux serveurs',                  'HAUTE'),
(4, 'Compte et mot de passe', 'Compte bloqué, mot de passe oublié',              'MOYENNE'),
(5, 'Messagerie',             'Envoi, réception, boîte pleine',                  'MOYENNE'),
(6, 'Logiciel : anomalie',    'Application qui plante ou affiche une erreur',    'MOYENNE'),
(7, 'Périphérique',           'Imprimante, souris, clavier, casque',             'MOYENNE'),
(8, 'Installation',           'Demande d''installation ou de mise à jour',       'BASSE'),
(9, 'Question',               'Demande d''information, aide à l''utilisation',   'BASSE');

INSERT INTO article (id, titre, probleme, solution, mots_cles, statut, categorie_id, auteur_id) VALUES
(1, 'Imprimante qui n''imprime pas', 'Le document reste bloqué dans la file d''attente.',
 '1. Vérifier que l''imprimante est allumée.\n2. Ouvrir la file d''attente et annuler les documents bloqués.\n3. Redémarrer l''imprimante, puis relancer l''impression.',
 'imprimante impression papier file attente bloquée', 'PUBLIE', 7, 2),
(2, 'Mot de passe oublié', 'Impossible d''ouvrir la session Windows.',
 '1. Vérifier la touche Verr. Maj.\n2. Utiliser le lien « Mot de passe oublié » de l''écran de connexion.\n3. Après 5 essais, attendre 15 minutes avant de recommencer.',
 'mot de passe oublié session compte bloqué connexion', 'PUBLIE', 4, 2),
(3, 'Wi-Fi connecté mais pas d''Internet', 'Le Wi-Fi est connecté mais aucune page ne s''ouvre.',
 '1. Couper puis réactiver le Wi-Fi.\n2. Oublier le réseau et s''y reconnecter.\n3. Tester avec un câble réseau.',
 'wifi internet réseau connexion lente', 'PUBLIE', 3, 3),
(4, 'VPN qui ne se connecte pas', 'La connexion VPN échoue depuis la maison.',
 '1. Vérifier l''accès à Internet.\n2. Vérifier la date et l''heure du poste.\n3. Redémarrer le client VPN.',
 'vpn télétravail distance connexion', 'PUBLIE', 3, 3),
(5, 'E-mail suspect reçu', 'Un message demande un mot de passe ou un paiement.',
 '1. Ne cliquer sur aucun lien.\n2. Ne pas répondre.\n3. Si un lien a été ouvert, créer un ticket Sécurité immédiatement.',
 'phishing hameçonnage email suspect virus lien', 'PUBLIE', 1, 3),
(6, 'Boîte mail pleine', 'Impossible d''envoyer ou de recevoir des e-mails.',
 '1. Vider la corbeille et les courriers indésirables.\n2. Supprimer les messages avec de grosses pièces jointes.',
 'email messagerie boîte pleine quota outlook', 'PUBLIE', 5, 2),
(7, 'Écran externe non détecté', 'Le second écran reste noir.',
 '1. Vérifier le câble et l''alimentation.\n2. Appuyer sur Windows + P et choisir « Étendre ».',
 'écran moniteur noir affichage hdmi', 'BROUILLON', 7, 3);

INSERT INTO conversation (id, utilisateur_id, statut, date_debut, date_fin) VALUES
(1, 4, 'ESCALADEE', NOW() - INTERVAL 3 DAY,  NOW() - INTERVAL 3 DAY),
(2, 5, 'ESCALADEE', NOW() - INTERVAL 1 DAY,  NOW() - INTERVAL 1 DAY),
(3, 4, 'ESCALADEE', NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR),
(4, 5, 'RESOLUE',   NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 5 HOUR);

INSERT INTO message_chat (id, conversation_id, emetteur, contenu) VALUES
(1, 1, 'EMPLOYE',   'Mon imprimante ne répond plus.'),
(2, 1, 'ASSISTANT', 'Avez-vous vidé la file d''attente et redémarré l''imprimante ?'),
(3, 2, 'EMPLOYE',   'Tout le service RH n''a plus Internet.'),
(4, 2, 'ASSISTANT', 'Essayez de couper puis réactiver le Wi-Fi.'),
(5, 3, 'EMPLOYE',   'Mon ordinateur ne démarre plus du tout.'),
(6, 3, 'ASSISTANT', 'Je n''ai pas trouvé de solution. Je vous propose de créer un ticket.'),
(7, 4, 'EMPLOYE',   'Ma boîte mail est pleine.'),
(8, 4, 'ASSISTANT', 'Videz la corbeille et les courriers indésirables.');

INSERT INTO message_article (message_id, article_id) VALUES (2, 1), (4, 3), (8, 6);

INSERT INTO ticket (id, titre, description, statut, impact, urgence, priorite_proposee, priorite, solution,
                    conversation_id, categorie_id, demandeur_id, technicien_id,
                    date_creation, date_assignation, date_echeance, date_resolution, date_cloture) VALUES
(1, 'Imprimante du 2e étage en panne', 'File vidée et redémarrage effectué, sans effet.',
 'CLOTURE', 'INDIVIDUEL', 'MOYENNE', 'BASSE', 'BASSE', 'Câble réseau remplacé.', 1, 7, 4, 2,
 NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 70 HOUR, NOW() + INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 47 HOUR),
(2, 'Plus d''Internet au service RH', 'Aucun poste du service n''a accès à Internet.',
 'EN_COURS', 'SERVICE', 'HAUTE', 'HAUTE', 'HAUTE', NULL, 2, 3, 5, 3,
 NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 23 HOUR, NOW() - INTERVAL 16 HOUR, NULL, NULL),
(3, 'Ordinateur qui ne démarre plus', 'Écran noir depuis ce matin, voyant éteint.',
 'NOUVEAU', 'INDIVIDUEL', 'HAUTE', 'MOYENNE', NULL, NULL, 3, 2, 4, NULL,
 NOW() - INTERVAL 2 HOUR, NULL, NULL, NULL, NULL);

INSERT INTO message_ticket (ticket_id, auteur_id, contenu) VALUES
(2, 3, 'Bonjour, je vérifie le commutateur de votre étage.'),
(2, 5, 'Merci, toute l''équipe est bloquée.');

INSERT INTO historique_ticket (ticket_id, auteur_id, action, ancienne_valeur, nouvelle_valeur, date_action) VALUES
(1, 4, 'CREATION',          NULL,       'NOUVEAU',  NOW() - INTERVAL 3 DAY),
(1, 1, 'ASSIGNATION',       NULL,       'Youssef Bennani', NOW() - INTERVAL 70 HOUR),
(1, 2, 'CHANGEMENT_STATUT', 'ASSIGNE',  'EN_COURS', NOW() - INTERVAL 60 HOUR),
(1, 2, 'CHANGEMENT_STATUT', 'EN_COURS', 'RESOLU',   NOW() - INTERVAL 2 DAY),
(1, 4, 'CHANGEMENT_STATUT', 'RESOLU',   'CLOTURE',  NOW() - INTERVAL 47 HOUR),
(2, 5, 'CREATION',          NULL,       'NOUVEAU',  NOW() - INTERVAL 1 DAY),
(2, 1, 'ASSIGNATION',       NULL,       'Nadia Idrissi', NOW() - INTERVAL 23 HOUR),
(2, 3, 'CHANGEMENT_STATUT', 'ASSIGNE',  'EN_COURS', NOW() - INTERVAL 22 HOUR),
(3, 4, 'CREATION',          NULL,       'NOUVEAU',  NOW() - INTERVAL 2 HOUR);
