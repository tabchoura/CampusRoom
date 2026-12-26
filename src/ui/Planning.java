package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.DayOfWeek;
import model.*;
import dao.*;

public class Planning extends JFrame implements ActionListener {
    private JTextField txtDate;
    private JComboBox<String> cmbPeriode;
    private JComboBox<String> cmbSalle;
    private JComboBox<String> cmbEnseignant;
    private JButton btnAfficher;
    private JLabel lblPeriode;
    private DefaultTableModel modelePlanning, modeleStats;

    public Planning() {
        setTitle("Planning et statistiques");
        setSize(1000, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JPanel haut = new JPanel(new GridLayout(2, 1));
        JPanel recherche = new JPanel(new FlowLayout());
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        cmbPeriode = new JComboBox<>(new String[]{"Jour", "Semaine"});
        cmbSalle = new JComboBox<>();
        cmbEnseignant = new JComboBox<>();
        btnAfficher = new JButton("Afficher");
        recherche.add(new JLabel("Date :")); recherche.add(txtDate);
        recherche.add(cmbPeriode);
        recherche.add(new JLabel("Salle :")); recherche.add(cmbSalle);
        recherche.add(new JLabel("Enseignant :")); recherche.add(cmbEnseignant);
        recherche.add(btnAfficher);
        haut.add(recherche);
        lblPeriode = new JLabel(" ");
        haut.add(lblPeriode);
        add(haut, BorderLayout.NORTH);

        JPanel listes = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel pPlanning = new JPanel(new BorderLayout());
        pPlanning.add(new JLabel("Réservations"), BorderLayout.NORTH);
        modelePlanning = new DefaultTableModel(new String[]{"Date", "Début", "Fin", "Salle", "Enseignant"}, 0);
        JTable tPlanning = new JTable(modelePlanning);
        tPlanning.setDefaultEditor(Object.class, null);
        pPlanning.add(new JScrollPane(tPlanning), BorderLayout.CENTER);
        listes.add(pPlanning);
        JPanel pStats = new JPanel(new BorderLayout());
        pStats.add(new JLabel("Statistiques par salle"), BorderLayout.NORTH);
        modeleStats = new DefaultTableModel(new String[]{"Salle", "Bâtiment", "Nombre de réservations", "Heures d'occupation"}, 0);
        JTable tStats = new JTable(modeleStats);
        tStats.setDefaultEditor(Object.class, null);
        pStats.add(new JScrollPane(tStats), BorderLayout.CENTER);
        listes.add(pStats);
        add(listes, BorderLayout.CENTER);

        btnAfficher.addActionListener(this);
        try {
            cmbSalle.addItem("Toutes");
            cmbEnseignant.addItem("Tous");
            for (Salle s : new SalleDAO().trouverTous()) cmbSalle.addItem(s.getCode());
            for (Enseignant en : new EnseignantDAO().trouverTous()) cmbEnseignant.addItem(en.getMatricule());
            actualiser();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        setVisible(true);
    }

    private void actualiser() {
        try {
            LocalDate jour = LocalDate.parse(txtDate.getText().trim());
            LocalDate fin = jour;
            if (cmbPeriode.getSelectedIndex() == 1) {
                jour = jour.with(DayOfWeek.MONDAY);
                fin = jour.plusDays(6);
            }
            Date dateDebut = Date.valueOf(jour);
            Date dateFin = Date.valueOf(fin);

            // Une chaîne vide signifie : pas de filtre dans la requête SQL.
            String code = "";
            String matricule = "";
            if (cmbSalle.getSelectedIndex() > 0) code = (String) cmbSalle.getSelectedItem();
            if (cmbEnseignant.getSelectedIndex() > 0) matricule = (String) cmbEnseignant.getSelectedItem();

            lblPeriode.setText("Du " + dateDebut + " au " + dateFin);
            modelePlanning.setRowCount(0);
            for (Reservation r : new ReservationDAO().rechercher(dateDebut, dateFin, code, matricule))
                modelePlanning.addRow(new Object[]{r.getDate(), r.getHeureDebut(), r.getHeureFin(),
                        r.getSalle().getCode(), r.getEnseignant().getNom()});

            modeleStats.setRowCount(0);
            for (Object[] ligne : new StatistiqueDAO().occupation(dateDebut, dateFin, code, matricule))
                modeleStats.addRow(ligne);
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAfficher) actualiser();
    }
}
