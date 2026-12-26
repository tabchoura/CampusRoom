-- CampusRoom — script MySQL / MariaDB (XAMPP).
-- Exécutable dans phpMyAdmin > Importer. Ne supprime pas de tables existantes.
CREATE DATABASE IF NOT EXISTS campusroom CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campusroom;

CREATE TABLE IF NOT EXISTS Batiment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(80) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS TypeSalle (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Salle (
    code VARCHAR(20) PRIMARY KEY,
    batiment_id INT NOT NULL,
    capacite INT NOT NULL CHECK (capacite > 0),
    type_id INT NOT NULL,
    FOREIGN KEY (batiment_id) REFERENCES Batiment(id),
    FOREIGN KEY (type_id) REFERENCES TypeSalle(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Enseignant (
    matricule VARCHAR(20) PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    departement VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Reservation (
    id INT PRIMARY KEY AUTO_INCREMENT,
    salle_code VARCHAR(20) NOT NULL,
    enseignant_matricule VARCHAR(20) NOT NULL,
    date_reservation DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    CHECK (heure_fin > heure_debut AND heure_debut >= '00:00:00' AND heure_fin < '24:00:00'),
    FOREIGN KEY (salle_code) REFERENCES Salle(code),
    FOREIGN KEY (enseignant_matricule) REFERENCES Enseignant(matricule),
    INDEX idx_creneau (salle_code, date_reservation, heure_debut, heure_fin),
    INDEX idx_date (date_reservation)
) ENGINE=InnoDB;

-- Jeu de démonstration fictif, dates relatives au jour d'importation.
INSERT IGNORE INTO Batiment (id,nom) VALUES (1,'Bâtiment A'),(2,'Bâtiment B'),(3,'Bâtiment C');
INSERT IGNORE INTO TypeSalle (id,nom) VALUES (1,'Salle TD'),(2,'Salle TP'),(3,'Amphithéâtre');
INSERT IGNORE INTO Salle (code,batiment_id,capacite,type_id) VALUES
('A101',1,30,1),('A102',1,24,2),('B201',2,50,1),('B202',2,25,2),('C001',3,120,3),('C002',3,60,1);
INSERT IGNORE INTO Enseignant VALUES
('ENS001','Amira Ben Salem','Informatique','amira@example.org'),
('ENS002','Youssef Mansour','Mathématiques','youssef@example.org'),
('ENS003','Sonia Trabelsi','Physique','sonia@example.org');

-- Démo à lancer sur une base sans réservations (aucun doublon à la réimportation).
INSERT INTO Reservation (salle_code,enseignant_matricule,date_reservation,heure_debut,heure_fin)
SELECT d.salle_code,d.enseignant_matricule,d.date_reservation,d.heure_debut,d.heure_fin
FROM (
 SELECT 'A101' AS salle_code,'ENS001' AS enseignant_matricule,CURDATE() AS date_reservation,'10:00:00' AS heure_debut,'12:00:00' AS heure_fin
 UNION ALL SELECT 'B201','ENS002',CURDATE(),'14:00:00','16:00:00'
 UNION ALL SELECT 'A102','ENS003',DATE_ADD(CURDATE(),INTERVAL 1 DAY),'09:00:00','11:00:00'
 UNION ALL SELECT 'C001','ENS001',DATE_ADD(CURDATE(),INTERVAL 2 DAY),'13:00:00','15:30:00'
) AS d
WHERE NOT EXISTS (SELECT 1 FROM Reservation);
