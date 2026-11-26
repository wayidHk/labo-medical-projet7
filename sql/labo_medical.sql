-- ============================================================================
-- Script SQL MySQL 8 - Projet 7 : Gestion d'un laboratoire d'analyses medicales
-- Laboratoire d'Analyses Medicales de l'Estuaire (LAME) - Libreville, Gabon
-- ============================================================================

CREATE DATABASE IF NOT EXISTS labo_medical
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE labo_medical;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS journal_actions;
DROP TABLE IF EXISTS factures;
DROP TABLE IF EXISTS resultats;
DROP TABLE IF EXISTS demandes_analyse;
DROP TABLE IF EXISTS valeurs_reference;
DROP TABLE IF EXISTS analyses;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS utilisateurs;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Table des utilisateurs
CREATE TABLE utilisateurs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(60) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    nom_complet VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL,
    actif TINYINT(1) NOT NULL DEFAULT 1,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateurs_username (username),
    UNIQUE KEY uk_utilisateurs_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Table des patients
CREATE TABLE patients (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code_patient VARCHAR(20) NOT NULL,
    nom VARCHAR(80) NOT NULL,
    prenom VARCHAR(80) NOT NULL,
    date_naissance DATE NOT NULL,
    sexe VARCHAR(1) NOT NULL,
    telephone VARCHAR(30) NOT NULL,
    email VARCHAR(120) NULL,
    adresse VARCHAR(255) NULL,
    utilisateur_id BIGINT NULL,
    date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_patients_code (code_patient),
    UNIQUE KEY uk_patients_utilisateur (utilisateur_id),
    KEY idx_patients_nom (nom, prenom),
    CONSTRAINT fk_patients_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateurs (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Table du catalogue des analyses
CREATE TABLE analyses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    libelle VARCHAR(150) NOT NULL,
    categorie VARCHAR(80) NOT NULL,
    tarif DECIMAL(12, 2) NOT NULL,
    delai_heures INT NOT NULL DEFAULT 24,
    description VARCHAR(500) NULL,
    actif TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uk_analyses_code (code),
    KEY idx_analyses_categorie (categorie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Table des valeurs de reference
CREATE TABLE valeurs_reference (
    id BIGINT NOT NULL AUTO_INCREMENT,
    analyse_id BIGINT NOT NULL,
    parametre VARCHAR(120) NOT NULL,
    unite VARCHAR(30) NOT NULL,
    sexe_applicable VARCHAR(10) NOT NULL DEFAULT 'TOUS',
    age_min INT NOT NULL DEFAULT 0,
    age_max INT NOT NULL DEFAULT 120,
    borne_min DECIMAL(10, 3) NOT NULL,
    borne_max DECIMAL(10, 3) NOT NULL,
    commentaire VARCHAR(255) NULL,
    PRIMARY KEY (id),
    KEY idx_valref_analyse (analyse_id),
    CONSTRAINT fk_valref_analyse FOREIGN KEY (analyse_id) REFERENCES analyses (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Table des demandes d'analyses
CREATE TABLE demandes_analyse (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reference VARCHAR(25) NOT NULL,
    patient_id BIGINT NOT NULL,
    date_demande DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    medecin_prescripteur VARCHAR(120) NULL,
    observations VARCHAR(500) NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'RECU',
    cree_par VARCHAR(60) NOT NULL,
    date_validation DATETIME NULL,
    date_remise DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_demandes_reference (reference),
    KEY idx_demandes_patient (patient_id),
    KEY idx_demandes_statut (statut),
    CONSTRAINT fk_demandes_patient FOREIGN KEY (patient_id) REFERENCES patients (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Table des resultats
CREATE TABLE resultats (
    id BIGINT NOT NULL AUTO_INCREMENT,
    demande_analyse_id BIGINT NOT NULL,
    analyse_id BIGINT NOT NULL,
    valeur_reference_id BIGINT NULL,
    valeur_numerique DECIMAL(10, 3) NULL,
    valeur_texte VARCHAR(255) NULL,
    unite VARCHAR(30) NULL,
    borne_min_snapshot DECIMAL(10, 3) NULL,
    borne_max_snapshot DECIMAL(10, 3) NULL,
    anormal TINYINT(1) NOT NULL DEFAULT 0,
    niveau_alerte VARCHAR(15) NOT NULL DEFAULT 'NORMAL',
    valide TINYINT(1) NOT NULL DEFAULT 0,
    commentaire_technique VARCHAR(500) NULL,
    interpretation_biologiste VARCHAR(500) NULL,
    saisi_par VARCHAR(60) NULL,
    date_saisie DATETIME NULL,
    valide_par VARCHAR(60) NULL,
    date_validation DATETIME NULL,
    PRIMARY KEY (id),
    KEY idx_resultats_demande (demande_analyse_id),
    KEY idx_resultats_analyse (analyse_id),
    CONSTRAINT fk_resultats_demande FOREIGN KEY (demande_analyse_id) REFERENCES demandes_analyse (id) ON DELETE CASCADE,
    CONSTRAINT fk_resultats_analyse FOREIGN KEY (analyse_id) REFERENCES analyses (id),
    CONSTRAINT fk_resultats_valref FOREIGN KEY (valeur_reference_id) REFERENCES valeurs_reference (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Table des factures
CREATE TABLE factures (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero VARCHAR(25) NOT NULL,
    demande_analyse_id BIGINT NOT NULL,
    date_emission DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant_total DECIMAL(12, 2) NOT NULL,
    montant_paye DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    statut_paiement VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    mode_paiement VARCHAR(30) NULL,
    date_paiement DATETIME NULL,
    observations VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_factures_numero (numero),
    UNIQUE KEY uk_factures_demande (demande_analyse_id),
    CONSTRAINT fk_factures_demande FOREIGN KEY (demande_analyse_id) REFERENCES demandes_analyse (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Table de journalisation des actions (S8)
CREATE TABLE journal_actions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    utilisateur VARCHAR(80) NOT NULL,
    action VARCHAR(100) NOT NULL,
    entite VARCHAR(60) NOT NULL,
    entite_id BIGINT NULL,
    details VARCHAR(500) NULL,
    date_action DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_journal_date (date_action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Jeu de donnees de demonstration (hashes BCrypt uniquement)
-- ============================================================================

INSERT INTO utilisateurs (id, username, mot_de_passe, nom_complet, email, role, actif) VALUES
(1, 'admin',      '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'Dr. NGUEMA Patrick',  'admin@lame-gabon.ga',      'ADMIN',      1),
(2, 'accueil',    '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'MOUSSAVOU Nadege',    'accueil@lame-gabon.ga',    'ACCUEIL',    1),
(3, 'technicien', '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'BOUANGA Franck',      'technicien@lame-gabon.ga', 'TECHNICIEN', 1),
(4, 'biologiste', '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'Dr. ONDO Mireille',   'biologiste@lame-gabon.ga', 'BIOLOGISTE', 1),
(5, 'patient1',   '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'OBAME Jean-Luc',      'jeanluc.obame@mail.ga',    'PATIENT',    1),
(6, 'patient2',   '$2a$10$Mj9aCpn.Cis0.F0gsQ4WRuyGbt4ETvcpaePmfMcILIiO4W6FVaP2e', 'NDONG Sylvie',        'sylvie.ndong@mail.ga',     'PATIENT',    1);

INSERT INTO patients (id, code_patient, nom, prenom, date_naissance, sexe, telephone, email, adresse, utilisateur_id) VALUES
(1, 'PAT-2026-0001', 'OBAME',    'Jean-Luc',   '1985-04-12', 'M', '+241 07 45 12 30', 'jeanluc.obame@mail.ga',    'Quartier Louis, Libreville', 5),
(2, 'PAT-2026-0002', 'NDONG',    'Sylvie',     '1992-09-23', 'F', '+241 06 88 21 04', 'sylvie.ndong@mail.ga',     'Nzeng-Ayong, Libreville',    6),
(3, 'PAT-2026-0003', 'KOUMBA',   'Marc-Aurele','1978-01-18', 'M', '+241 07 11 90 45', 'marcaurele.koumba@mail.ga','Akanda, Libreville',         NULL),
(4, 'PAT-2026-0004', 'ELLA',     'Clarisse',   '1998-06-05', 'F', '+241 06 32 77 19', 'clarisse.ella@mail.ga',    'Owendo, Libreville',         NULL),
(5, 'PAT-2026-0005', 'MBADINGA', 'Thierry',    '1969-11-30', 'M', '+241 07 65 44 82', NULL,                       'Glass, Libreville',          NULL),
(6, 'PAT-2026-0006', 'MINTSA',   'Chantal',    '2001-02-14', 'F', '+241 06 54 10 98', 'chantal.mintsa@mail.ga',   'Lalala, Libreville',         NULL);

INSERT INTO analyses (id, code, libelle, categorie, tarif, delai_heures, description, actif) VALUES
(1,  'GLY',   'Glycemie a jeun',              'Biochimie',   3500.00,  6,  'Dosage du glucose sanguin a jeun', 1),
(2,  'HB',    'Hemoglobine',                  'Hematologie', 4000.00,  6,  'Dosage de l hemoglobine totale', 1),
(3,  'CREAT', 'Creatininemie',                'Biochimie',   4500.00, 12,  'Exploration de la fonction renale', 1),
(4,  'CRP',   'Proteine C-Reactive (CRP)',    'Immunologie', 6000.00, 12,  'Marqueur de l inflammation', 1),
(5,  'CHOL',  'Cholesterol total',            'Biochimie',   4500.00, 12,  'Bilan lipidique de base', 1),
(6,  'ALAT',  'Transaminases ALAT (TGP)',     'Biochimie',   5000.00, 12,  'Bilan hepatique', 1),
(7,  'UREE',  'Uree sanguine',                'Biochimie',   3500.00, 12,  'Bilan renal', 1),
(8,  'ACUR',  'Acide urique',                 'Biochimie',   4000.00, 12,  'Bilan metabolique', 1),
(9,  'PLQ',   'Numeration des plaquettes',    'Hematologie', 4000.00,  6,  'Controle de l hemostase primaire', 1),
(10, 'GB',    'Leucocytes (Globules blancs)', 'Hematologie', 4000.00,  6,  'Exploration infectieuse et immunitaire', 1);

INSERT INTO valeurs_reference (id, analyse_id, parametre, unite, sexe_applicable, age_min, age_max, borne_min, borne_max, commentaire) VALUES
(1,  1,  'Glucose serique',  'g/L',  'TOUS', 0,  120,  0.700,  1.100, 'Valeurs adultes a jeun'),
(2,  2,  'Hemoglobine',      'g/dL', 'M',    15, 120, 13.000, 17.500, 'Homme adulte'),
(3,  2,  'Hemoglobine',      'g/dL', 'F',    15, 120, 12.000, 16.000, 'Femme adulte'),
(4,  2,  'Hemoglobine',      'g/dL', 'TOUS', 0,  14,  11.000, 14.500, 'Enfant'),
(5,  3,  'Creatinine',       'mg/L', 'M',    0,  120,  7.000, 13.000, 'Homme'),
(6,  3,  'Creatinine',       'mg/L', 'F',    0,  120,  6.000, 11.000, 'Femme'),
(7,  4,  'CRP',              'mg/L', 'TOUS', 0,  120,  0.000,  5.000, 'Seuil normal inferieur a 5 mg/L'),
(8,  5,  'Cholesterol total','g/L',  'TOUS', 0,  120,  1.200,  2.000, 'Seuil souhaitable'),
(9,  6,  'ALAT',             'UI/L', 'TOUS', 0,  120,  5.000, 40.000, 'Enzymologie hepatique'),
(10, 7,  'Uree',             'g/L',  'TOUS', 0,  120,  0.150,  0.450, 'Valeurs usuelles'),
(11, 8,  'Uricemie',         'mg/L', 'TOUS', 0,  120, 35.000, 70.000, 'Valeurs usuelles'),
(12, 9,  'Plaquettes',       'G/L',  'TOUS', 0,  120,150.000,400.000, 'Numeration plaquettaire'),
(13, 10, 'Leucocytes',       'G/L',  'TOUS', 0,  120,  4.000, 10.000, 'Numeration leucocytaire');

INSERT INTO demandes_analyse (id, reference, patient_id, date_demande, medecin_prescripteur, statut, cree_par, date_validation, date_remise) VALUES
(1, 'DEM-2026-0001', 1, DATE_SUB(NOW(), INTERVAL 4 DAY),  'Dr. MBOUMBA Alain',  'REMIS',    'accueil', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 'DEM-2026-0002', 2, DATE_SUB(NOW(), INTERVAL 2 DAY),  'Dr. NZE Clarisse',   'VALIDE',   'accueil', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL),
(3, 'DEM-2026-0003', 1, DATE_SUB(NOW(), INTERVAL 1 DAY),  'Dr. MBOUMBA Alain',  'EN_COURS', 'accueil', NULL, NULL),
(4, 'DEM-2026-0004', 3, DATE_SUB(NOW(), INTERVAL 12 HOUR),'Dr. ASSOUMOU Paul',  'EN_COURS', 'accueil', NULL, NULL),
(5, 'DEM-2026-0005', 4, DATE_SUB(NOW(), INTERVAL 2 HOUR), 'Dr. NZE Clarisse',   'RECU',     'accueil', NULL, NULL);

INSERT INTO resultats (id, demande_analyse_id, analyse_id, valeur_reference_id, valeur_numerique, unite, borne_min_snapshot, borne_max_snapshot, anormal, niveau_alerte, valide, commentaire_technique, interpretation_biologiste, saisi_par, date_saisie, valide_par, date_validation) VALUES
(1, 1, 1, 1,  1.680, 'g/L',  0.700, 1.100,  1, 'ELEVE',  1, 'Controle effectue en double.', 'Hyperglycemie a jeun a confirmer par HbA1c.', 'technicien', DATE_SUB(NOW(), INTERVAL 3 DAY), 'biologiste', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 1, 3, 5, 10.200, 'mg/L', 7.000, 13.000, 0, 'NORMAL', 1, NULL, 'Fonction renale satisfaisante.', 'technicien', DATE_SUB(NOW(), INTERVAL 3 DAY), 'biologiste', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 2, 2, 3,  9.800, 'g/dL', 12.000,16.000, 1, 'BAS',    1, 'Prelevement conforme.', 'Anemie moderee a explorer.', 'technicien', DATE_SUB(NOW(), INTERVAL 1 DAY), 'biologiste', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 2, 4, 7, 24.500, 'mg/L', 0.000,  5.000, 1, 'ELEVE',  1, NULL, 'Syndrome inflammatoire biologique.', 'technicien', DATE_SUB(NOW(), INTERVAL 1 DAY), 'biologiste', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 3, 5, 8,  1.850, 'g/L',  1.200,  2.000, 0, 'NORMAL', 1, NULL, 'Bilan lipidique normal.', 'technicien', DATE_SUB(NOW(), INTERVAL 12 HOUR), 'biologiste', DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(6, 3, 6, 9, 58.000, 'UI/L', 5.000, 40.000, 1, 'ELEVE',  0, 'Valeur superieure a la normale, a valider.', NULL, 'technicien', DATE_SUB(NOW(), INTERVAL 12 HOUR), NULL, NULL),
(7, 4, 7, 10, 0.320, 'g/L',  0.150,  0.450, 0, 'NORMAL', 0, 'Analyse terminee.', NULL, 'technicien', DATE_SUB(NOW(), INTERVAL 4 HOUR), NULL, NULL),
(8, 4, 8, 11, NULL,  'mg/L', 35.000,70.000, 0, 'NORMAL', 0, NULL, NULL, NULL, NULL, NULL, NULL),
(9, 5, 9, 12, NULL,  'G/L', 150.000,400.000,0, 'NORMAL', 0, NULL, NULL, NULL, NULL, NULL, NULL),
(10,5, 10,13, NULL,  'G/L',  4.000, 10.000, 0, 'NORMAL', 0, NULL, NULL, NULL, NULL, NULL, NULL);

INSERT INTO factures (id, numero, demande_analyse_id, date_emission, montant_total, montant_paye, statut_paiement, mode_paiement, date_paiement) VALUES
(1, 'FAC-2026-0001', 1, DATE_SUB(NOW(), INTERVAL 4 DAY),  8000.00,  8000.00, 'PAYEE',      'AIRTEL_MONEY',     DATE_SUB(NOW(), INTERVAL 4 DAY)),
(2, 'FAC-2026-0002', 2, DATE_SUB(NOW(), INTERVAL 2 DAY), 10000.00, 10000.00, 'PAYEE',      'ESPECES',          DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'FAC-2026-0003', 3, DATE_SUB(NOW(), INTERVAL 1 DAY),  9500.00,  5000.00, 'PARTIELLE',  'MOOV_MONEY',       DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 'FAC-2026-0004', 4, DATE_SUB(NOW(), INTERVAL 12 HOUR),7500.00,     0.00, 'EN_ATTENTE', NULL,               NULL),
(5, 'FAC-2026-0005', 5, DATE_SUB(NOW(), INTERVAL 2 HOUR), 8000.00,  8000.00, 'PAYEE',      'ASSURANCE_CNAMGS', DATE_SUB(NOW(), INTERVAL 2 HOUR));

INSERT INTO journal_actions (utilisateur, action, entite, entite_id, details) VALUES
('admin',      'INITIALISATION_SQL',   'Systeme',        NULL, 'Creation et chargement initial de la base labo_medical'),
('biologiste', 'VALIDATION_RESULTAT',  'DemandeAnalyse', 2,    'Validation complete de la demande DEM-2026-0002'),
('accueil',    'REMISE_COMPTE_RENDU',  'DemandeAnalyse', 1,    'Remise officielle du compte rendu DEM-2026-0001');
