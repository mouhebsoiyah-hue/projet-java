

DROP DATABASE IF EXISTS ecole_db;
CREATE DATABASE ecole_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecole_db;


CREATE TABLE utilisateurs (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,         
    role     ENUM('ADMIN','ENSEIGNANT','ETUDIANT') NOT NULL
);


CREATE TABLE admins (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    id_utilisateur INT NOT NULL UNIQUE,
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id) ON DELETE CASCADE
);


CREATE TABLE enseignants (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    id_utilisateur INT NOT NULL UNIQUE,
    prenom         VARCHAR(50),
    nom            VARCHAR(50),
    email          VARCHAR(100),
    telephone      VARCHAR(20),
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id) ON DELETE CASCADE
);


CREATE TABLE etudiants (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    id_utilisateur INT NOT NULL UNIQUE,
    prenom         VARCHAR(50),
    nom            VARCHAR(50),
    email          VARCHAR(100),
    telephone      VARCHAR(20),
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateurs(id) ON DELETE CASCADE
);


CREATE TABLE matieres (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    nom  VARCHAR(100) NOT NULL,
    code VARCHAR(20)  NOT NULL UNIQUE
);


CREATE TABLE enseignant_matieres (
    id_enseignant INT NOT NULL,
    id_matiere    INT NOT NULL,
    PRIMARY KEY (id_enseignant, id_matiere),
    FOREIGN KEY (id_enseignant) REFERENCES utilisateurs(id) ON DELETE CASCADE,
    FOREIGN KEY (id_matiere)    REFERENCES matieres(id)     ON DELETE CASCADE
);

CREATE TABLE etudiant_matieres (
    id_etudiant INT NOT NULL,
    id_matiere  INT NOT NULL,
    PRIMARY KEY (id_etudiant, id_matiere),
    FOREIGN KEY (id_etudiant) REFERENCES utilisateurs(id) ON DELETE CASCADE,
    FOREIGN KEY (id_matiere)  REFERENCES matieres(id)     ON DELETE CASCADE
);


CREATE TABLE notes (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_etudiant  INT    NOT NULL,
    id_matiere   INT    NOT NULL,
    id_enseignant INT   NOT NULL,
    valeur       DOUBLE NOT NULL CHECK (valeur >= 0 AND valeur <= 20),
    FOREIGN KEY (id_etudiant)   REFERENCES utilisateurs(id) ON DELETE CASCADE,
    FOREIGN KEY (id_matiere)    REFERENCES matieres(id)     ON DELETE CASCADE,
    FOREIGN KEY (id_enseignant) REFERENCES utilisateurs(id) ON DELETE CASCADE
);


INSERT INTO utilisateurs (username, password, role)
VALUES ('admin', SHA2('admin123', 256), 'ADMIN');

INSERT INTO admins (id_utilisateur)
VALUES (LAST_INSERT_ID());


INSERT INTO matieres (nom, code) VALUES
    ('Mathématiques',       'MATH01'),
    ('Informatique',        'INFO01'),
    ('Physique',            'PHYS01'),
    ('Anglais',             'ANG01'),
    ('Bases de Données',    'BDD01');


INSERT INTO utilisateurs (username, password, role)
VALUES ('prof1', SHA2('prof123', 256), 'ENSEIGNANT');

INSERT INTO enseignants (id_utilisateur, prenom, nom, email, telephone)
VALUES (LAST_INSERT_ID(), 'Ahmed', 'Bensalem', 'ahmed.bensalem@ecole.tn', '22 111 222');


INSERT INTO enseignant_matieres (id_enseignant, id_matiere)
SELECT u.id, m.id FROM utilisateurs u, matieres m
WHERE u.username = 'prof1' AND m.code IN ('INFO01', 'BDD01');


INSERT INTO utilisateurs (username, password, role)
VALUES ('etu1', SHA2('etu123', 256), 'ETUDIANT');

INSERT INTO etudiants (id_utilisateur, prenom, nom, email, telephone)
VALUES (LAST_INSERT_ID(), 'Mariem', 'Trabelsi', 'mariem.trabelsi@ecole.tn', '55 333 444');


INSERT INTO etudiant_matieres (id_etudiant, id_matiere)
SELECT u.id, m.id FROM utilisateurs u, matieres m
WHERE u.username = 'etu1' AND m.code IN ('INFO01', 'BDD01');


INSERT INTO notes (id_etudiant, id_matiere, id_enseignant, valeur)
SELECT
    (SELECT id FROM utilisateurs WHERE username='etu1'),
    (SELECT id FROM matieres WHERE code='INFO01'),
    (SELECT id FROM utilisateurs WHERE username='prof1'),
    15.5;


