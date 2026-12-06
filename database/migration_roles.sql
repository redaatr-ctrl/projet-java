USE gestion_commerce;

-- À exécuter UNE SEULE FOIS sur une base déjà créée.
-- Les comptes existants deviennent EMPLOYE par défaut.
ALTER TABLE utilisateurs
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYE';

-- Le compte admin initial devient le super-administrateur.
UPDATE utilisateurs
SET role = 'ADMIN_SUP'
WHERE login = 'admin';

-- Vérification des rôles attribués.
SELECT id, login, role FROM utilisateurs ORDER BY id;
