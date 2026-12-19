-- Chaque catégorie a une icône, choisie parmi celles de webapp/ressources/icones.svg
ALTER TABLE categorie ADD COLUMN icone VARCHAR(40) NOT NULL DEFAULT 'circle-help';

UPDATE categorie SET icone = 'shield-alert'        WHERE libelle = 'Sécurité';
UPDATE categorie SET icone = 'monitor'             WHERE libelle = 'Matériel : poste';
UPDATE categorie SET icone = 'wifi'                WHERE libelle = 'Réseau et Internet';
UPDATE categorie SET icone = 'key-round'           WHERE libelle = 'Compte et mot de passe';
UPDATE categorie SET icone = 'mail'                WHERE libelle = 'Messagerie';
UPDATE categorie SET icone = 'app-window'          WHERE libelle = 'Logiciel : anomalie';
UPDATE categorie SET icone = 'printer'             WHERE libelle = 'Périphérique';
UPDATE categorie SET icone = 'hard-drive-download' WHERE libelle = 'Installation';
