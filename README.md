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

## 7. Remarques
Une vente peut contenir plusieurs produits. La validation est effectuée dans une transaction JDBC : le stock est contrôlé puis décrémenté si la vente est valide.
