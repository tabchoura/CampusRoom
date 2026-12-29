package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;
import java.util.ArrayList;

import dao.ReservationDAO;
import dao.SalleDAO;
import model.Reservation;
import model.Salle;

public class CalendrierJournalier extends JPanel {

    private JLabel lblDate;
    private JLabel lblErreur;
    private JPanel grille;

    private final int HEURE_DEBUT = 8;
    private final int NOMBRE_CRENEAUX = 20;

    public CalendrierJournalier() {

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(249, 246, 252));

        // DATE DU JOUR

        JPanel haut = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        haut.setBackground(new Color(239, 231, 248));

        lblDate = new JLabel();

        lblDate.setFont(
                new Font("Arial", Font.BOLD, 20)
        );
        lblDate.setForeground(new Color(75, 65, 88));

        haut.add(lblDate);

        add(haut, BorderLayout.NORTH);

        // GRILLE DU CALENDRIER

        grille = new JPanel(
                new GridLayout(0, 1, 2, 2)
        );

        grille.setBackground(new Color(249, 246, 252));

        JScrollPane scroll = new JScrollPane(grille);
        scroll.getViewport().setBackground(new Color(249, 246, 252));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 214, 228)));

        add(scroll, BorderLayout.CENTER);

        // MESSAGE D'ERREUR

        lblErreur = new JLabel(" ");

        lblErreur.setForeground(new Color(170, 75, 90));
        lblErreur.setBackground(new Color(250, 229, 235));
        lblErreur.setOpaque(true);

        add(lblErreur, BorderLayout.SOUTH);

        actualiser();
    }

    // CHARGEMENT DES DONNEES

    public void actualiser() {

        Date dateActuelle =
                new Date(System.currentTimeMillis());

        lblDate.setText(dateActuelle.toString());

        grille.removeAll();

        lblErreur.setText(" ");

        try {

            // Recuperation des salles

            SalleDAO salleDAO = new SalleDAO();

            List<Salle> salles = salleDAO.trouverTous();

            // Recuperation des reservations

            ReservationDAO reservationDAO =
                    new ReservationDAO();

            List<Reservation> reservations =
                    reservationDAO.rechercher(
                            dateActuelle,
                            dateActuelle,
                            "",
                            ""
                    );

            // Construction du calendrier

            construireGrille(salles, reservations);

        } catch (SQLException e) {

            lblErreur.setText(
                    "Erreur de chargement : " + e.getMessage()
            );
        }

        grille.revalidate();
        grille.repaint();
    }

    // CONSTRUCTION DE LA GRILLE

    private void construireGrille(
            List<Salle> salles,
            List<Reservation> reservations
    ) {

        grille.setLayout(
                new GridLayout(salles.size() + 1, 1, 2, 2)
        );
        grille.setBackground(new Color(249, 246, 252));

        // EN-TETE DES HORAIRES

        JPanel entete = new JPanel(
                new GridLayout(1, NOMBRE_CRENEAUX + 1, 2, 2)
        );

        entete.add(
                creerCellule("SALLE", new Color(225, 215, 239), true)
        );

        for (int i = 0; i < NOMBRE_CRENEAUX; i++) {

            int minutes = i * 30;

            int heure = HEURE_DEBUT + minutes / 60;

            int minute = minutes % 60;

            String texte = String.format(
                    "%02d:%02d", heure, minute
            );

            entete.add(
                    creerCellule(
                            texte,
                            new Color(225, 215, 239),
                            true
                    )
            );
        }

        grille.add(entete);

        // UNE LIGNE POUR CHAQUE SALLE

        for (Salle salle : salles) {

            JPanel ligne = new JPanel(
                    new GridLayout(1, NOMBRE_CRENEAUX + 1, 2, 2)
            );

            // Informations de la salle

            ligne.add(
                    creerCellule(
                            salle.getCode(),
                            new Color(239, 231, 248),
                            true
                    )
            );

            // Reservations de la salle actuelle

            List<Reservation> reservationsSalle =
                    new ArrayList<>();

            for (Reservation r : reservations) {

                if (r.getSalle().getCode().equals(
                        salle.getCode()
                )) {

                    reservationsSalle.add(r);
                }
            }

            // Remplissage des creneaux

            for (int slot = 0; slot < NOMBRE_CRENEAUX; slot++) {

                Reservation reservation =
                        trouverReservation(
                                reservationsSalle,
                                slot
                        );

                if (reservation != null) {

                    int debut = positionDebut(
                            reservation.getHeureDebut()
                    );

                    int fin = positionFin(
                            reservation.getHeureFin()
                    );

                    String texte = "";

                    // Afficher le nom complet au centre de la reservation

                    int milieu = (debut + fin - 1) / 2;

                    if (slot == milieu) {

                        texte = reservation.getEnseignant().getNom();
                    }

                    ligne.add(
                            creerCellule(
                                    texte,
                                    couleurType(
                                            salle.getType().getNom()
                                    ),
                                    false
                            )
                    );

                } else {

                    ligne.add(
                            creerCellule(
                                    "",
                                    new Color(255, 253, 255),
                                    false
                            )
                    );
                }
            }

            grille.add(ligne);
        }

        if (salles.isEmpty()) {

            grille.add(
                    new JLabel("Aucune salle enregistrée.")
            );
        }
    }

   

    private Reservation trouverReservation(
            List<Reservation> reservations,
            int slot
    ) {

        for (Reservation r : reservations) {

            int debut = positionDebut(
                    r.getHeureDebut()
            );

            int fin = positionFin(
                    r.getHeureFin()
            );

            if (debut <= slot && fin > slot) {

                return r;
            }
        }

        return null;
    }

    // POSITION DE DEBUT

    private int positionDebut(Time heure) {

        String valeur = heure.toString();

        int heures = Integer.parseInt(
                valeur.substring(0, 2)
        );

        int minutes = Integer.parseInt(
                valeur.substring(3, 5)
        );

        int total =
                (heures - HEURE_DEBUT) * 60 + minutes;

        return Math.max(
                0,
                Math.min(
                        NOMBRE_CRENEAUX,
                        total / 30
                )
        );
    }


    private int positionFin(Time heure) {

        String valeur = heure.toString();

        int heures = Integer.parseInt(
                valeur.substring(0, 2)
        );

        int minutes = Integer.parseInt(
                valeur.substring(3, 5)
        );

        int total =
                (heures - HEURE_DEBUT) * 60 + minutes;

        return Math.max(
                0,
                Math.min(
                        NOMBRE_CRENEAUX,
                        (total + 29) / 30
                )
        );
    }

  

    private Color couleurType(String type) {

        if (type.equalsIgnoreCase("TP")) {

            return new Color(226, 238, 250);
        }

        if (type.equalsIgnoreCase("TD")) {

            return new Color(226, 243, 234);
        }

        if (type.equalsIgnoreCase("Amphi")) {

            return new Color(252, 239, 224);
        }

        if (type.equalsIgnoreCase("Cours")) {

            return new Color(239, 231, 248);
        }

        return new Color(250, 239, 230);
    }

    // CREATION D'UNE CELLULE

  private JPanel creerCellule(
        String texte,
        Color couleur,
        boolean entete
) {

    JPanel cellule = new JPanel(new BorderLayout());

    cellule.setBackground(couleur);
        cellule.setBorder(BorderFactory.createLineBorder(new Color(230, 224, 236)));

    JLabel label = new JLabel(
            texte,
            SwingConstants.CENTER
    );
    label.setForeground(new Color(65, 60, 72));

    if (entete) {
        label.setFont(
                new Font("Arial", Font.BOLD, 12)
        );
    } else {
        label.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );
    }

    cellule.add(label, BorderLayout.CENTER);

    cellule.setPreferredSize(new Dimension(110, 60));

    return cellule;
}
}