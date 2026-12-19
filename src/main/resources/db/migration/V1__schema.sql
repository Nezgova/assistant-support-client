-- Neo : création des tables. Exécuté automatiquement par Flyway.
-- Compatible MariaDB 10.4+ (XAMPP) et MySQL 8.0.16+


CREATE TABLE utilisateur (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    nom               VARCHAR(80)  NOT NULL,
    prenom            VARCHAR(80)  NOT NULL,
    email             VARCHAR(150) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role              VARCHAR(20)  NOT NULL,
    service           VARCHAR(80)  NOT NULL,
    actif             BOOLEAN      NOT NULL DEFAULT TRUE,
    date_creation     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_utilisateur PRIMARY KEY (id),
    CONSTRAINT uk_utilisateur_email UNIQUE (email),
    CONSTRAINT ck_utilisateur_role CHECK (role IN ('EMPLOYE', 'TECHNICIEN', 'MANAGER'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE categorie (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    libelle        VARCHAR(80)  NOT NULL,
    description    VARCHAR(255),
    urgence_defaut VARCHAR(20)  NOT NULL,
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_categorie PRIMARY KEY (id),
    CONSTRAINT uk_categorie_libelle UNIQUE (libelle),
    CONSTRAINT ck_categorie_urgence CHECK (urgence_defaut IN ('HAUTE', 'MOYENNE', 'BASSE'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE article (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    titre             VARCHAR(150) NOT NULL,
    probleme          TEXT         NOT NULL,
    solution          TEXT         NOT NULL,
    mots_cles         VARCHAR(255) NOT NULL DEFAULT '',
    statut            VARCHAR(20)  NOT NULL DEFAULT 'BROUILLON',
    categorie_id      BIGINT       NOT NULL,
    auteur_id         BIGINT       NOT NULL,
    date_creation     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification DATETIME     NULL,
    CONSTRAINT pk_article PRIMARY KEY (id),
    CONSTRAINT fk_article_categorie FOREIGN KEY (categorie_id) REFERENCES categorie (id),
    CONSTRAINT fk_article_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_article_statut CHECK (statut IN ('BROUILLON', 'PUBLIE')),
    FULLTEXT INDEX ft_article (titre, probleme, mots_cles)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE conversation (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    utilisateur_id BIGINT      NOT NULL,
    statut         VARCHAR(20) NOT NULL DEFAULT 'OUVERTE',
    date_debut     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_fin       DATETIME    NULL,
    CONSTRAINT pk_conversation PRIMARY KEY (id),
    CONSTRAINT fk_conversation_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_conversation_statut CHECK (statut IN ('OUVERTE', 'RESOLUE', 'ESCALADEE', 'ABANDONNEE'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE message_chat (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    conversation_id BIGINT      NOT NULL,
    emetteur        VARCHAR(20) NOT NULL,
    contenu         TEXT        NOT NULL,
    date_envoi      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_message_chat PRIMARY KEY (id),
    CONSTRAINT fk_message_chat_conversation FOREIGN KEY (conversation_id) REFERENCES conversation (id) ON DELETE CASCADE,
    CONSTRAINT ck_message_chat_emetteur CHECK (emetteur IN ('EMPLOYE', 'ASSISTANT'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Articles cités par une réponse de l'assistant
CREATE TABLE message_article (
    message_id BIGINT NOT NULL,
    article_id BIGINT NOT NULL,
    CONSTRAINT pk_message_article PRIMARY KEY (message_id, article_id),
    CONSTRAINT fk_message_article_message FOREIGN KEY (message_id) REFERENCES message_chat (id) ON DELETE CASCADE,
    CONSTRAINT fk_message_article_article FOREIGN KEY (article_id) REFERENCES article (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE ticket (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    titre             VARCHAR(150) NOT NULL,
    description       TEXT         NOT NULL,
    statut            VARCHAR(20)  NOT NULL DEFAULT 'NOUVEAU',
    impact            VARCHAR(20)  NOT NULL,
    urgence           VARCHAR(20)  NOT NULL,
    priorite_proposee VARCHAR(20)  NOT NULL,
    priorite          VARCHAR(20)  NULL,
    solution          TEXT         NULL,
    conversation_id   BIGINT       NOT NULL,
    categorie_id      BIGINT       NOT NULL,
    demandeur_id      BIGINT       NOT NULL,
    technicien_id     BIGINT       NULL,
    date_creation     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_assignation  DATETIME     NULL,
    date_echeance     DATETIME     NULL,
    date_resolution   DATETIME     NULL,
    date_cloture      DATETIME     NULL,
    version           INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_ticket PRIMARY KEY (id),
    CONSTRAINT uk_ticket_conversation UNIQUE (conversation_id),
    CONSTRAINT fk_ticket_conversation FOREIGN KEY (conversation_id) REFERENCES conversation (id),
    CONSTRAINT fk_ticket_categorie FOREIGN KEY (categorie_id) REFERENCES categorie (id),
    CONSTRAINT fk_ticket_demandeur FOREIGN KEY (demandeur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_ticket_technicien FOREIGN KEY (technicien_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_ticket_statut CHECK (statut IN
        ('NOUVEAU', 'ASSIGNE', 'EN_COURS', 'EN_ATTENTE', 'RESOLU', 'CLOTURE', 'ANNULE')),
    CONSTRAINT ck_ticket_impact CHECK (impact IN ('ENTREPRISE', 'SERVICE', 'INDIVIDUEL')),
    CONSTRAINT ck_ticket_urgence CHECK (urgence IN ('HAUTE', 'MOYENNE', 'BASSE')),
    CONSTRAINT ck_ticket_priorite_proposee CHECK (priorite_proposee IN ('CRITIQUE', 'HAUTE', 'MOYENNE', 'BASSE')),
    CONSTRAINT ck_ticket_priorite CHECK (priorite IS NULL OR priorite IN ('CRITIQUE', 'HAUTE', 'MOYENNE', 'BASSE')),
    -- Un ticket pris en charge a toujours un technicien et une priorité validée (RG-07)
    CONSTRAINT ck_ticket_prise_en_charge CHECK (statut IN ('NOUVEAU', 'ANNULE')
        OR (technicien_id IS NOT NULL AND priorite IS NOT NULL)),
    -- Un ticket résolu a toujours une solution (RG-10)
    CONSTRAINT ck_ticket_solution CHECK (statut NOT IN ('RESOLU', 'CLOTURE') OR solution IS NOT NULL),
    INDEX ix_ticket_statut_priorite (statut, priorite),
    INDEX ix_ticket_date_creation (date_creation)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- Discussion en temps réel entre l'employé et le technicien
CREATE TABLE message_ticket (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    ticket_id  BIGINT   NOT NULL,
    auteur_id  BIGINT   NOT NULL,
    contenu    TEXT     NOT NULL,
    date_envoi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_message_ticket PRIMARY KEY (id),
    CONSTRAINT fk_message_ticket_ticket FOREIGN KEY (ticket_id) REFERENCES ticket (id),
    CONSTRAINT fk_message_ticket_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateur (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE historique_ticket (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    ticket_id       BIGINT       NOT NULL,
    auteur_id       BIGINT       NOT NULL,
    action          VARCHAR(30)  NOT NULL,
    ancienne_valeur VARCHAR(255) NULL,
    nouvelle_valeur VARCHAR(255) NULL,
    date_action     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_historique_ticket PRIMARY KEY (id),
    CONSTRAINT fk_historique_ticket_ticket FOREIGN KEY (ticket_id) REFERENCES ticket (id),
    CONSTRAINT fk_historique_ticket_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateur (id),
    CONSTRAINT ck_historique_action CHECK (action IN
        ('CREATION', 'ASSIGNATION', 'REASSIGNATION', 'CHANGEMENT_STATUT', 'CHANGEMENT_PRIORITE'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
