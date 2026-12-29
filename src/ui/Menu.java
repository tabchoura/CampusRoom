package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Menu extends JFrame implements ActionListener {

    private JMenuItem miSalles;
    private JMenuItem miEnseignants;
    private JMenuItem miReservations;
    private JMenuItem miTableauBord;
    private JMenuItem miPlanning;
    private JMenuItem miQuitter;
    private CalendrierJournalier calendrier;

    public Menu() {

        super("CampusRoom");

        setSize(1250, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Menu principal
        JMenuBar mb = new JMenuBar();

        JMenu mGestion = new JMenu("Gestion");
        JMenu mAffichage = new JMenu("Affichage");
        JMenu mFichier = new JMenu("Fichier");

        miSalles = new JMenuItem("Salles");
        miEnseignants = new JMenuItem("Enseignants");
        miReservations = new JMenuItem("Réservations");
        miTableauBord = new JMenuItem("Tableau de bord");
        miPlanning = new JMenuItem("Planning et statistiques");
        miQuitter = new JMenuItem("Quitter");

        mGestion.add(miSalles);
        mGestion.add(miEnseignants);
        mGestion.add(miReservations);

        mAffichage.add(miTableauBord);
        mAffichage.add(miPlanning);

        mFichier.add(miQuitter);

        mb.add(mFichier);
        mb.add(mGestion);
        mb.add(mAffichage);

        setJMenuBar(mb);

        // Actions des menus
        miSalles.addActionListener(this);
        miEnseignants.addActionListener(this);
        miReservations.addActionListener(this);
        miTableauBord.addActionListener(this);
        miPlanning.addActionListener(this);
        miQuitter.addActionListener(this);

        // Page d'accueil
        JPanel accueil = new JPanel(new BorderLayout(10, 10));
        accueil.setBackground(new Color(249, 246, 252));

        JLabel bienvenue = new JLabel(
                "Bienvenue dans CampusRoom",
                SwingConstants.CENTER
        );

        bienvenue.setFont(
                new Font("Arial", Font.BOLD, 26)
        );
        bienvenue.setOpaque(true);
        bienvenue.setBackground(new Color(239, 231, 248));
        bienvenue.setForeground(new Color(75, 65, 88));

        bienvenue.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 10, 5)
        );

        accueil.add(bienvenue, BorderLayout.NORTH);

        // Calendrier journalier
        calendrier = new CalendrierJournalier();

        accueil.add(calendrier, BorderLayout.CENTER);

        add(accueil, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == miSalles) {
            new GestionSalles();

        } else if (e.getSource() == miEnseignants) {
            new GestionEnseignants();

        } else if (e.getSource() == miReservations) {
            new GestionReservations(calendrier::actualiser);

        } else if (e.getSource() == miTableauBord) {
            new TableauBord();

        } else if (e.getSource() == miPlanning) {
            new Planning();

        } else if (e.getSource() == miQuitter) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new Menu());
    }
}