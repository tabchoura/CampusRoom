# CampusRoom — version simple (TP Java 2)

Cette version reprend la méthode du cours Bibliothèque :
- **model** : classes avec attributs privés, constructeur, getters et setters.
- **dao** : méthodes CRUD avec Connection, PreparedStatement, ResultSet et try/catch.
- **util** : DatabaseManager et TestConnexion, comme le TP.
- **ui** : Menu.java et des JFrame indépendantes avec ActionListener, JPanel,
  GridLayout, FlowLayout, JLabel, JTextField, JComboBox, JButton, JTable et JOptionPane.
- Aucun framework, aucune interface graphique personnalisée, aucun BaseDAO,
  aucune classe auxiliaire de présentation.

Pour limiter le nombre de classes, les opérations ajouter, modifier,
supprimer et rechercher sont regroupées dans une fenêtre par entité.
Les valeurs sont saisies dans les champs du formulaire, comme dans les
fenêtres AjoutLivre / ModifierLivre / SupprimerLivre du TP.

## Lancement (si la base campusroom existe déjà)

1. Décompresser l'archive.
2. Copier le fichier mysql-connector-j-xxx.jar de l'ancien projet vers lib/.
3. Dans VS Code : File > Open Folder, choisir le dossier CampusRoomSimple qui
   contient directement .vscode, lib et src.
4. Laisser MySQL démarré dans XAMPP. Ne pas réimporter campusroom.sql si la
   base campusroom a déjà été créée.
5. Ouvrir src/util/TestConnexion.java et cliquer sur Run.
6. Ouvrir src/ui/Menu.java et cliquer sur Run.

Si le PC n'a pas encore la base, importer campusroom.sql dans phpMyAdmin.
Le script est identique à celui de la première version, avec les données
de démonstration. Les paramètres (port 3306, utilisateur root et mot de passe
vide pour XAMPP) se trouvent dans DatabaseManager.java.

## Arborescence

CampusRoomSimple/
- .vscode/settings.json
- bin/ (classes compilées automatiquement)
- lib/ (placer le JAR MySQL ici)
- src/model : Batiment, TypeSalle, Salle, Enseignant, Reservation
- src/dao : ReferenceDAO, SalleDAO, EnseignantDAO, ReservationDAO, StatistiqueDAO
- src/ui : Menu, GestionSalles, GestionEnseignants, GestionReservations, TableauBord, Planning
- src/util : DatabaseManager, TestConnexion
- campusroom.sql
- README.md

## Démonstration

Dans la barre de menus :
- Gestion > Salles : saisir les champs puis Ajouter. Pour Modifier, saisir le
  code de la salle existante et les nouvelles valeurs. Pour Supprimer, saisir
  le code existant puis confirmer. Rechercher par code, capacité minimale,
  bâtiment ou type.
- Gestion > Enseignants : mêmes opérations avec le matricule comme identifiant.
  Rechercher par nom ou département.
- Gestion > Réservations : choisir salle et enseignant, saisir date AAAA-MM-JJ
  et heures HH:MM. Cliquer sur Ajouter. Pour modifier ou annuler, saisir le
  numéro de la réservation dans le champ N°, en plus des nouvelles valeurs
  si modification. Les réservations annulées sont supprimées définitivement.
- Affichage > Tableau de bord : trois compteurs, créneau choisi, salles libres
  et prochaines réservations.
- Affichage > Planning et statistiques : choisir jour ou semaine (lundi au
  dimanche), filtrer par salle et matricule de l'enseignant.

Pour tester un conflit sur les données initiales, essayer aujourd'hui
(le jour de l'import initial) A101 de 11h à 13h. Une réservation 10h–12h
existe déjà. Le créneau doit être refusé. A101 de 12h à 14h est permis
si aucune autre réservation n'a été créée à ce créneau.

Si une salle ou un enseignant est utilisé dans une réservation, supprimer
la réservation avant de supprimer l'entité (contrainte de clé étrangère).

## La règle métier obligatoire

ReservationDAO vérifie le chevauchement avec cette condition SQL, pour la
même salle et la même date :

    heure_debut < nouvelle_heure_fin
    AND heure_fin > nouvelle_heure_debut

Le seul mécanisme un peu plus avancé est la transaction JDBC avec commit,
rollback et le verrouillage de salle : il est exigé par le cahier des charges,
afin d'éviter deux réservations concurrentes.

## Vérifications

Les 18 fichiers Java compilent. Cette version n'a pas pu être exécutée
avec une véritable base XAMPP et un affichage graphique dans l'environnement
de préparation. La connexion et les fonctionnalités doivent être retestées
localement. Le fichier JDBC n'est pas inclus.
