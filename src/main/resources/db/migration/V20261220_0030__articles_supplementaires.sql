-- Dix nouveaux articles pour la base de connaissances (tâche 9).
-- Pas d'id : les catégories et les auteurs sont retrouvés par leur nom (voir CONTRIBUTING.md).
-- Le dernier reste un brouillon, pour montrer la publication dans la démonstration.

INSERT INTO article (titre, probleme, solution, mots_cles, statut, categorie_id, auteur_id) VALUES
('Ordinateur très lent', 'Le poste met plusieurs minutes à démarrer et les applications répondent mal.',
 '1. Fermer les applications et les onglets inutiles.\n2. Redémarrer le poste, et pas seulement le mettre en veille.\n3. Vérifier qu''il reste au moins 10 Go libres sur le disque C.\n4. Si la lenteur continue, créer un ticket.',
 'ordinateur pc lent lenteur ralenti démarrage bloqué',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Matériel : poste'), (SELECT id FROM utilisateur WHERE email = 'technicien1@demo.test')),

('Ordinateur qui ne démarre plus', 'Rien ne s''affiche quand on appuie sur le bouton d''allumage.',
 '1. Vérifier que le câble d''alimentation est bien branché, ainsi que la prise.\n2. Pour un portable : brancher le chargeur et attendre 10 minutes.\n3. Maintenir le bouton d''allumage 15 secondes, puis rallumer.\n4. Si rien ne change, créer un ticket : ne pas ouvrir l''ordinateur.',
 'ordinateur pc démarre allume plus écran noir alimentation portable',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Matériel : poste'), (SELECT id FROM utilisateur WHERE email = 'technicien2@demo.test')),

('Compte bloqué après plusieurs essais', 'Le message « Votre compte est verrouillé » s''affiche à la connexion.',
 '1. Attendre 15 minutes : le compte se débloque tout seul.\n2. Vérifier la touche Verr. Maj et la langue du clavier.\n3. Si le compte reste bloqué, créer un ticket depuis le poste d''un collègue.',
 'compte bloqué verrouillé connexion mot de passe session',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Compte et mot de passe'), (SELECT id FROM utilisateur WHERE email = 'technicien1@demo.test')),

('Changer son mot de passe', 'Windows demande de changer le mot de passe qui a expiré.',
 '1. Appuyer sur Ctrl + Alt + Suppr, puis choisir « Modifier un mot de passe ».\n2. Choisir au moins 12 caractères, avec des chiffres et des lettres.\n3. Ne jamais communiquer son mot de passe, même au support informatique.',
 'mot de passe changer modifier expiré nouveau sécurité',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Compte et mot de passe'), (SELECT id FROM utilisateur WHERE email = 'technicien2@demo.test')),

('Pièce jointe trop volumineuse', 'Le message ne part pas car la pièce jointe dépasse la taille autorisée.',
 '1. Compresser le fichier : clic droit, « Envoyer vers », « Dossier compressé ».\n2. Au-delà de 20 Mo, déposer le fichier sur le dossier partagé et envoyer le lien.\n3. Ne pas utiliser de site de partage public pour des documents internes.',
 'email messagerie pièce jointe volumineuse taille fichier envoi outlook',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Messagerie'), (SELECT id FROM utilisateur WHERE email = 'technicien1@demo.test')),

('Excel se ferme tout seul', 'Excel se ferme ou affiche « Excel ne répond pas » à l''ouverture d''un fichier.',
 '1. Enregistrer les autres fichiers ouverts, puis redémarrer le poste.\n2. Ouvrir Excel en mode sans échec : maintenir Ctrl en cliquant sur Excel.\n3. Si le problème ne vient que d''un fichier, l''envoyer en pièce jointe dans un ticket.',
 'excel office plante ferme répond erreur tableur logiciel',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Logiciel : anomalie'), (SELECT id FROM utilisateur WHERE email = 'technicien2@demo.test')),

('Dossier partagé inaccessible', 'Le lecteur réseau (P:) a une croix rouge et les fichiers ne s''ouvrent pas.',
 '1. Vérifier que le poste est connecté au réseau de l''entreprise, ou au VPN depuis la maison.\n2. Double-cliquer sur le lecteur pour le reconnecter.\n3. Redémarrer le poste. Si la croix reste, créer un ticket.',
 'dossier partagé lecteur réseau serveur fichiers accès croix rouge',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Réseau et Internet'), (SELECT id FROM utilisateur WHERE email = 'technicien2@demo.test')),

('Souris ou clavier sans fil ne répond plus', 'Le pointeur ne bouge plus, ou les touches ne font rien.',
 '1. Changer les piles ou recharger l''appareil.\n2. Débrancher le petit récepteur USB et le rebrancher sur un autre port.\n3. Éteindre puis rallumer l''appareil avec son interrupteur.',
 'souris clavier sans fil bluetooth piles usb répond bouge',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Périphérique'), (SELECT id FROM utilisateur WHERE email = 'technicien1@demo.test')),

('Pas de son dans le casque en visioconférence', 'Les autres participants n''entendent pas, ou le son ne sort pas du casque.',
 '1. Vérifier que le casque est choisi dans les réglages audio de l''application de visioconférence.\n2. Vérifier que le micro n''est pas coupé sur le casque.\n3. Débrancher le casque, le rebrancher, puis rejoindre à nouveau la réunion.',
 'casque son audio micro visioconférence teams réunion haut-parleur',
 'PUBLIE', (SELECT id FROM categorie WHERE libelle = 'Périphérique'), (SELECT id FROM utilisateur WHERE email = 'technicien2@demo.test')),

('Demander l''installation d''un logiciel', 'Un logiciel est nécessaire pour le travail, mais l''installation demande un mot de passe administrateur.',
 '1. Vérifier si le logiciel est déjà proposé dans le « Centre logiciel » de l''entreprise.\n2. Sinon, créer un ticket avec le nom du logiciel et la raison du besoin.\n3. Ne pas installer de logiciel téléchargé sur Internet.',
 'installer installation logiciel application administrateur droits demande',
 'BROUILLON', (SELECT id FROM categorie WHERE libelle = 'Installation'), (SELECT id FROM utilisateur WHERE email = 'technicien1@demo.test'));
