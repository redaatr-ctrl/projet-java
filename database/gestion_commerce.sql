CREATE DATABASE IF NOT EXISTS gestion_commerce
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_commerce;

CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    designation VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(120) NOT NULL,
    telephone VARCHAR(30),
    email VARCHAR(150)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    designation VARCHAR(150) NOT NULL,
    prix_unitaire DECIMAL(12,2) NOT NULL,
    quantite_stock INT NOT NULL DEFAULT 0,
    categorie_id INT NOT NULL,
    CONSTRAINT fk_produit_categorie FOREIGN KEY (categorie_id)
      REFERENCES categories(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_prix_positif CHECK (prix_unitaire >= 0),
    CONSTRAINT chk_stock_positif CHECK (quantite_stock >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(60) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYE'
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ventes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_vente DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    client_id INT NOT NULL,
    montant_total DECIMAL(12,2) NOT NULL DEFAULT 0,
    CONSTRAINT fk_vente_client FOREIGN KEY (client_id)
      REFERENCES clients(id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lignes_vente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vente_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_ligne_vente FOREIGN KEY (vente_id)
      REFERENCES ventes(id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ligne_produit FOREIGN KEY (produit_id)
      REFERENCES produits(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_quantite_positive CHECK (quantite > 0)
) ENGINE=InnoDB;

-- Catégories de démonstration (le script peut être relancé sans dupliquer ces lignes)
INSERT IGNORE INTO categories(designation, description) VALUES
('Informatique', 'Ordinateurs et accessoires'),
('Bureautique', 'Fournitures et matériel de bureau'),
('Téléphonie', 'Téléphones et accessoires');

-- Client de démonstration
INSERT INTO clients(nom, telephone, email)
SELECT 'Client Démo', '0600000000', 'demo@example.com'
WHERE NOT EXISTS (SELECT 1 FROM clients WHERE email = 'demo@example.com');

-- Compte administrateur : login admin / mot de passe admin123
INSERT IGNORE INTO utilisateurs(login, password_hash, role)
VALUES ('admin', SHA2('admin123', 256), 'ADMIN_SUP');
