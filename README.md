# CampusRoom

Application de bureau Java Swing pour gérer les salles et les réservations
d'un campus. Les données sont stockées dans MySQL ou MariaDB et l'accès à la
base utilise JDBC.

## Prérequis

- Un JDK installé.
- MySQL ou MariaDB démarré (par exemple avec XAMPP).
- Le pilote MySQL Connector/J, déjà placé dans `lib/mysql-connector-j-26.10.0.jar`.
- Visual Studio Code avec l'extension **Extension Pack for Java**, ou un terminal.

## Configuration de la connexion JDBC

La configuration par défaut, adaptée à une installation XAMPP locale, se
trouve dans `src/util/DatabaseManager.java` :

| Paramètre | Valeur par défaut |
|---|---|
| URL JDBC | `jdbc:mysql://localhost:3306/campusroom` |
| Pilote | `com.mysql.cj.jdbc.Driver` |
| Utilisateur | `root` |
| Mot de passe | vide |



### Créer et initialiser la base

1. Démarrez le serveur MySQL/MariaDB.
2. Importez `campusroom.sql` dans phpMyAdmin (onglet **Importer**) ou exécutez
   ce script avec votre client MySQL.
3. Le script crée la base `campusroom`, les tables et des données fictives de
   démonstration. Il ajoute les réservations de démonstration uniquement si
   la table des réservations est vide.

## Lancement de l’application

### Avec Visual Studio Code

1. Ouvrez le dossier racine du projet `CampusRoom` dans VS Code, et non le
   dossier `src` seul.
2. Vérifiez que MySQL/MariaDB est démarré et que les paramètres JDBC sont
   corrects.
3. Ouvrez `src/util/TestConnexion.java` et lancez **Run Java**. Le message
   « Connexion à campusroom réussie ! » confirme la connexion.
4. Ouvrez `src/ui/Menu.java` et lancez **Run Java** pour afficher l’application.



## Fonctionnalités

- **Calendrier journalier** : vue des salles et de leurs réservations par
  créneaux de 30 minutes, de 08:00 à 18:00.
- **Gestion des salles** : ajout, modification et suppression ; recherche par
  code, capacité minimale, bâtiment ou type de salle.
- **Gestion des enseignants** : ajout, modification et suppression ; recherche
  par nom et département.
- **Gestion des réservations** : création, modification, affichage et annulation
  (suppression) d’une réservation pour une salle, un enseignant, une date et un
  horaire.
- **Contrôle des conflits** : une réservation est refusée si le créneau chevauche
  une réservation existante pour la même salle et le même jour. Deux créneaux
  qui se suivent sont autorisés. Le contrôle est effectué dans une transaction
  JDBC avec verrouillage de la salle.
- **Tableau de bord** : nombre de salles, nombre de réservations du jour,
  disponibilité des salles pour un créneau choisi et liste des prochaines
  réservations.
- **Planning et statistiques** : consultation par jour ou par semaine, filtres
  par salle et enseignant, nombre de réservations et heures d’occupation par
  salle.

Les réservations utilisent le format de date `AAAA-MM-JJ` et le format d’heure
`HH:MM`. Les clés étrangères empêchent la suppression d’une salle ou d’un
enseignant encore utilisé dans une réservation : supprimez ou annulez d’abord
les réservations concernées.

## Organisation du projet

- `src/model/` : modèles `Batiment`, `TypeSalle`, `Salle`, `Enseignant` et `Reservation`.
- `src/dao/` : accès JDBC aux données et requêtes métier/statistiques.
- `src/ui/` : fenêtres Swing, menus, calendrier, tableau de bord et planning.
- `src/util/` : `DatabaseManager` et `TestConnexion`.
- `campusroom.sql` : création du schéma et jeu de données de démonstration.
- `lib/` : pilote JDBC MySQL Connector/J.
