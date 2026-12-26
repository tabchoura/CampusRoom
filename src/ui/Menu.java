package ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// Menu principal : JMenuBar, JMenu, JMenuItem et ActionListener, comme le TP.
public class Menu extends JFrame implements ActionListener {
    private JMenuItem miSalles, miEnseignants, miReservations, miTableauBord, miPlanning, miQuitter;

    public Menu() {
        super("CampusRoom");
        setSize(650, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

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
        setJMenuBar(mb);fi

        miSalles.addActionListener(this);
        miEnseignants.addActionListener(this);
        miReservations.addActionListener(this);
        miTableauBord.addActionListener(this);
        miPlanning.addActionListener(this);
        miQuitter.addActionListener(this);

        JLabel bienvenue = new JLabel("Bienvenue dans CampusRoom", SwingConstants.CENTER);
        add(bienvenue, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == miSalles) new GestionSalles();
        else if (e.getSource() == miEnseignants) new GestionEnseignants();
        else if (e.getSource() == miReservations) new GestionReservations();
        else if (e.getSource() == miTableauBord) new TableauBord();
        else if (e.getSource() == miPlanning) new Planning();
        else if (e.getSource() == miQuitter) System.exit(0);
    }

    public static void main(String[] args) {
        new Menu();
    }
}
