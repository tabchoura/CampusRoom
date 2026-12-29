package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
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

        Color fond = new Color(249, 246, 252);
        getContentPane().setBackground(fond);
        haut.setBackground(fond);
        recherche.setBackground(new Color(233, 243, 239));
        lblPeriode.setOpaque(true);
        lblPeriode.setBackground(new Color(239, 231, 248));
        lblPeriode.setForeground(new Color(65, 58, 73));
        pPlanning.setBackground(Color.WHITE);
        pStats.setBackground(Color.WHITE);
        styliserTitre((JLabel) pPlanning.getComponent(0));
        styliserTitre((JLabel) pStats.getComponent(0));
        styliserTableau(tPlanning);
        styliserTableau(tStats);
        styliserBouton(btnAfficher);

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

    private void styliserTitre(JLabel titre) {
        titre.setOpaque(true);
        titre.setBackground(new Color(239, 231, 248));
        titre.setForeground(new Color(75, 65, 88));
        titre.setFont(titre.getFont().deriveFont(Font.BOLD));
        titre.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    private void styliserTableau(JTable tableau) {
        tableau.setBackground(Color.WHITE);
        tableau.setGridColor(new Color(226, 220, 234));
        tableau.setSelectionBackground(new Color(220, 232, 247));
        tableau.setSelectionForeground(new Color(55, 58, 75));
        tableau.getTableHeader().setBackground(new Color(225, 215, 239));
        tableau.getTableHeader().setForeground(new Color(65, 55, 78));
        tableau.getTableHeader().setFont(tableau.getTableHeader().getFont().deriveFont(Font.BOLD));
        tableau.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component cellule = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    cellule.setBackground(row % 2 == 0 ? new Color(248, 245, 251) : Color.WHITE);
                    cellule.setForeground(new Color(65, 60, 72));
                }
                return cellule;
            }
        });
    }

    private void styliserBouton(JButton bouton) {
        bouton.setBackground(new Color(226, 238, 250));
        bouton.setForeground(new Color(65, 58, 73));
        bouton.setFocusPainted(false);
        bouton.setOpaque(true);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 228)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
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
