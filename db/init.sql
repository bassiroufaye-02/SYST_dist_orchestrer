-- ============================================================
-- Fichier : init.sql
-- Description : Création du schéma et insertion des données de test
--               pour l'application de gestion d'étudiants et notes.
-- Ce fichier est exécuté automatiquement au premier démarrage
-- du conteneur MySQL (via /docker-entrypoint-initdb.d).
-- ============================================================

-- Création de la base de données (si elle n'existe pas déjà)
CREATE DATABASE IF NOT EXISTS gestion_etudiants
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_etudiants;

-- ============================================================
-- Table : etudiants
-- Stocke les informations personnelles de chaque étudiant.
-- ============================================================
CREATE TABLE IF NOT EXISTS etudiants (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100)  NOT NULL,
    prenom         VARCHAR(100)  NOT NULL,
    email          VARCHAR(150)  NOT NULL UNIQUE,
    date_naissance DATE          NOT NULL
);

-- ============================================================
-- Table : notes
-- Stocke les notes des étudiants par matière.
-- - etudiant_id : clé étrangère vers etudiants(id)
-- - ON DELETE CASCADE : si un étudiant est supprimé,
--   toutes ses notes le sont aussi automatiquement.
-- - CONSTRAINT chk_note : la note doit être comprise entre 0 et 20.
-- ============================================================
CREATE TABLE IF NOT EXISTS notes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    etudiant_id     INT            NOT NULL,
    matiere         VARCHAR(100)   NOT NULL,
    note            DECIMAL(4,2)   NOT NULL,
    date_evaluation DATE           NOT NULL,
    CONSTRAINT fk_etudiant
        FOREIGN KEY (etudiant_id) REFERENCES etudiants(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_note
        CHECK (note >= 0 AND note <= 20)
);

-- ============================================================
-- Données de test : 8 étudiants
-- ============================================================
INSERT INTO etudiants (nom, prenom, email, date_naissance) VALUES
('Diallo',   'Mamadou',   'mamadou.diallo@univ.sn',   '2002-03-15'),
('Ba',       'Fatou',     'fatou.ba@univ.sn',          '2001-07-22'),
('Ndiaye',   'Ibrahima',  'ibrahima.ndiaye@univ.sn',   '2003-01-08'),
('Sow',      'Aissatou',  'aissatou.sow@univ.sn',      '2002-11-30'),
('Fall',     'Omar',      'omar.fall@univ.sn',          '2001-05-17'),
('Kane',     'Mariama',   'mariama.kane@univ.sn',       '2003-09-04'),
('Cisse',    'Cheikh',    'cheikh.cisse@univ.sn',       '2002-06-28'),
('Gaye',     'Rokhaya',   'rokhaya.gaye@univ.sn',       '2001-12-11');

-- ============================================================
-- Données de test : 24 notes (3 par étudiant minimum)
-- ============================================================
INSERT INTO notes (etudiant_id, matiere, note, date_evaluation) VALUES
-- Mamadou Diallo (id=1)
(1, 'Mathématiques',        16.50, '2025-01-15'),
(1, 'Systèmes Distribués',  14.00, '2025-02-20'),
(1, 'Bases de Données',     17.50, '2025-03-10'),

-- Fatou Ba (id=2)
(2, 'Mathématiques',        12.00, '2025-01-15'),
(2, 'Systèmes Distribués',  18.00, '2025-02-20'),
(2, 'Algorithmique',        15.75, '2025-03-05'),

-- Ibrahima Ndiaye (id=3)
(3, 'Bases de Données',     11.00, '2025-03-10'),
(3, 'Réseaux',              13.50, '2025-02-28'),
(3, 'Programmation Web',    10.00, '2025-04-01'),

-- Aissatou Sow (id=4)
(4, 'Mathématiques',        19.00, '2025-01-15'),
(4, 'Systèmes Distribués',  17.00, '2025-02-20'),
(4, 'Réseaux',              16.00, '2025-02-28'),

-- Omar Fall (id=5)
(5, 'Algorithmique',         9.50, '2025-03-05'),
(5, 'Bases de Données',     14.00, '2025-03-10'),
(5, 'Programmation Web',    12.50, '2025-04-01'),

-- Mariama Kane (id=6)
(6, 'Mathématiques',        15.00, '2025-01-15'),
(6, 'Algorithmique',        13.00, '2025-03-05'),
(6, 'Systèmes Distribués',  16.50, '2025-02-20'),

-- Cheikh Cisse (id=7)
(7, 'Réseaux',              18.50, '2025-02-28'),
(7, 'Bases de Données',     20.00, '2025-03-10'),
(7, 'Programmation Web',    17.00, '2025-04-01'),

-- Rokhaya Gaye (id=8)
(8, 'Mathématiques',        11.50, '2025-01-15'),
(8, 'Algorithmique',        14.50, '2025-03-05'),
(8, 'Réseaux',              13.00, '2025-02-28');
