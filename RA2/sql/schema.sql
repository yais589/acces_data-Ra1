-- ATENCIÓ: aquest script esborra les taules i totes les dades existents.

CREATE DATABASE IF NOT EXISTS botiga
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE botiga;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS Descomptes;
DROP TABLE IF EXISTS LiniesComanda;
DROP TABLE IF EXISTS Comandes;
DROP TABLE IF EXISTS Productes;
DROP TABLE IF EXISTS Clients;

CREATE TABLE Clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    correu VARCHAR(100) UNIQUE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE Productes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    preu DECIMAL(10,2) NOT NULL,
    estoc INT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE Comandes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_id INT NOT NULL,
    data TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) DEFAULT 0,
    FOREIGN KEY (client_id) REFERENCES Clients(id)
) ENGINE=InnoDB;

CREATE TABLE LiniesComanda (
    id INT AUTO_INCREMENT PRIMARY KEY,
    comanda_id INT NOT NULL,
    producte_id INT NOT NULL,
    quantitat INT NOT NULL,
    preuUnitari DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES Comandes(id),
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
) ENGINE=InnoDB;

CREATE TABLE Descomptes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    producte_id INT NOT NULL,
    tipus ENUM('%','€') NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (producte_id) REFERENCES Productes(id)
) ENGINE=InnoDB;

INSERT INTO Clients (nom, correu) VALUES
('Anna', 'anna@example.com'),
('Pere', 'pere@example.com');

INSERT INTO Productes (nom, preu, estoc) VALUES
('Ratolí', 19.99, 20),
('Teclat', 29.99, 15),
('Pantalla', 120.00, 10);

INSERT INTO Descomptes (producte_id, tipus, valor) VALUES
(1, '%', 10),
(3, '€', 20);
