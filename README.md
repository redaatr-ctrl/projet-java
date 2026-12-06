# Gestion d'un centre de commerce — NetBeans Ant / Java Swing / JDBC / MySQL

Ce projet est configuré comme un **projet Java avec Ant** pour Apache NetBeans (ce n'est plus un projet Maven).
Il contient les écrans Swing, les classes métier, les DAO JDBC et le script MySQL.

## 1. Prérequis
- Apache NetBeans avec Java SE.
- JDK 17 ou supérieur.
- Apache Ant (NetBeans utilise Ant pour ce type de projet).
- MySQL Server et MySQL Workbench ou phpMyAdmin.
- MySQL Connector/J 8.4.0 (voir `lib/README.txt`).

## 2. Ouvrir le projet dans NetBeans
1. Décompressez le dossier `GestionCommerce`.
2. Dans NetBeans : **File > Open Project**.
3. Sélectionnez le dossier `GestionCommerce` (celui qui contient `build.xml` et `nbproject`).
4. Ajoutez `lib/mysql-connector-j-8.4.0.jar` aux bibliothèques du projet si nécessaire : clic droit > Properties > Libraries > Add JAR/Folder.
5. Exécutez `com.gestioncommerce.App` ou faites **Run Project**.

## 3. Configurer MySQL
1. Ouvrez MySQL Workbench ou phpMyAdmin.
2. Exécutez `database/gestion_commerce.sql`.
3. La base `gestion_commerce` et ses tables seront créées.
4. Compte de démonstration : login `admin`, mot de passe `admin123`.

## 4. Configurer JDBC
Dans `src/com/gestioncommerce/database/DBConnection.java`, adaptez `USER` et `PASSWORD` à votre installation MySQL. Par défaut, le projet utilise `root` avec un mot de passe vide.

## 5. Organisation du code
- `src/com/gestioncommerce/model` : classes métier (`Produit`, `Client`, `Vente`, etc.).
- `src/com/gestioncommerce/dao` : requêtes SQL préparées.
- `src/com/gestioncommerce/database` : connexion JDBC.
- `src/dta/frame` : toutes les interfaces Swing (`LoginFrame`, `MainFrame`, `ProduitPanel`, etc.).
- `database/gestion_commerce.sql` : script de création de la base et données de démonstration.

Le package d'interface a été renommé en **`dta.frame`**. L'application démarre toujours dans `com.gestioncommerce.App`, qui ouvre `dta.frame.LoginFrame`.

## 6. Commandes Ant
Depuis le dossier du projet :
- `ant clean` : supprime les fichiers compilés.
- `ant compile` : compile les classes Java.
- `ant jar` : crée `dist/GestionCommerce.jar`.
- `ant run` : lance l'application.

La compilation Java utilise uniquement les API standard. Pour utiliser les fonctions JDBC avec MySQL, le JAR Connector/J doit être présent dans `lib/` et ajouté au classpath.

## 7. Correction de l'affichage des boutons
Les boutons principaux et ceux du menu latéral utilisent maintenant un rendu Swing explicite (`BasicButtonUI`). Cela évite que certains Look & Feel Windows affichent un fond blanc avec un texte blanc invisible. Les boutons bleus affichent du texte blanc, et les boutons secondaires affichent du texte foncé sur fond clair.

Après avoir remplacé une ancienne version, faites **Clean and Build** dans NetBeans puis relancez le projet. Si l'ancienne fenêtre est encore ouverte, fermez-la avant de relancer.

## 8. Remarques
Une vente peut contenir plusieurs produits. La validation est effectuée dans une transaction JDBC : le stock est contrôlé puis décrémenté si la vente est valide.

## Rôles et permissions

Deux rôles sont disponibles :
- `ADMIN_SUP` : accès complet à toutes les pages et gestion des comptes.
- `EMPLOYE` : accès à l'accueil et à l'enregistrement des ventes uniquement.

Pour une base existante, exécuter une seule fois `database/migration_roles.sql` dans MySQL Workbench.
Pour une nouvelle base, utiliser le fichier `database/gestion_commerce.sql` qui inclut déjà la colonne `role`.

La suppression d'un compte `ADMIN_SUP` demande le mot de passe du super-administrateur connecté. L'application interdit également la suppression du compte connecté et du dernier super-administrateur.
