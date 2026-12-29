package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.Time;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import model.*;
import dao.*;

public class TableauBord extends JFrame implements ActionListener {
    private JLabel lblSalles, lblReservations, lblDisponibles;
    private JTextField txtDate, txtDebut, txtFin;
    private JButton btnVerifier;
    private DefaultTableModel modeleSalles, modeleReservations;
    private StatistiqueDAO dao = new StatistiqueDAO();

    public TableauBord() {
        setTitle("Tableau de bord");
        setSize(800, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JPanel haut = new JPanel(new GridLayout(2, 1));
        JPanel compteurs = new JPanel(new FlowLayout());
        lblSalles = new JLabel("Salles : 0");
        lblReservations = new JLabel("Réservations du jour : 0");
        lblDisponibles = new JLabel("Salles disponibles : 0");
        compteurs.add(lblSalles); compteurs.add(lblReservations); compteurs.add(lblDisponibles);
        haut.add(compteurs);

        JPanel recherche = new JPanel(new FlowLayout());
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        txtDebut = new JTextField("09:00", 5);
        txtFin = new JTextField("10:00", 5);
        btnVerifier = new JButton("Vérifier disponibilité");
        recherche.add(new JLabel("Date :")); recherche.add(txtDate);
        recherche.add(new JLabel("Début :")); recherche.add(txtDebut);
        recherche.add(new JLabel("Fin :")); recherche.add(txtFin);
        recherche.add(btnVerifier);
        haut.add(recherche); add(haut, BorderLayout.NORTH);

        JPanel listes = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel pSalles = new JPanel(new BorderLayout());
        pSalles.add(new JLabel("Salles disponibles"), BorderLayout.NORTH);
        modeleSalles = new DefaultTableModel(new String[]{"Code", "Bâtiment", "Capacité", "Type"}, 0);
        JTable tSalles = new JTable(modeleSalles);
        tSalles.setDefaultEditor(Object.class, null);
        pSalles.add(new JScrollPane(tSalles), BorderLayout.CENTER);
        listes.add(pSalles);

        JPanel pRes = new JPanel(new BorderLayout());
        pRes.add(new JLabel("Prochaines réservations"), BorderLayout.NORTH);
        modeleReservations = new DefaultTableModel(new String[]{"Date", "Début", "Fin", "Salle", "Enseignant"}, 0);
        JTable tRes = new JTable(modeleReservations);
        tRes.setDefaultEditor(Object.class, null);
        pRes.add(new JScrollPane(tRes), BorderLayout.CENTER);
        listes.add(pRes);
        add(listes, BorderLayout.CENTER);

        Color fond = new Color(249, 246, 252);
        getContentPane().setBackground(fond);
        haut.setBackground(fond);
        compteurs.setBackground(new Color(239, 231, 248));
        recherche.setBackground(new Color(233, 243, 239));
        listes.setBackground(fond);
        pSalles.setBackground(Color.WHITE);
        pRes.setBackground(Color.WHITE);
        styliserCompteur(lblSalles, new Color(226, 243, 234));
        styliserCompteur(lblReservations, new Color(226, 238, 250));
        styliserCompteur(lblDisponibles, new Color(252, 239, 224));
        styliserTableau(tSalles);
        styliserTableau(tRes);
        styliserBouton(btnVerifier);

        btnVerifier.addActionListener(this);
        actualiser();
        setVisible(true);
    }

    private void styliserCompteur(JLabel compteur, Color couleur) {
        compteur.setOpaque(true);
        compteur.setBackground(couleur);
        compteur.setForeground(new Color(65, 58, 73));
        compteur.setFont(compteur.getFont().deriveFont(Font.BOLD));
        compteur.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 228)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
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
            Date date = Date.valueOf(LocalDate.parse(txtDate.getText().trim()));
            if (!txtDebut.getText().matches("[0-9]{2}:[0-9]{2}") ||
                !txtFin.getText().matches("[0-9]{2}:[0-9]{2}"))
                throw new IllegalArgumentException("Heures au format HH:MM.");
            Time debut = Time.valueOf(LocalTime.parse(txtDebut.getText()));
            Time fin = Time.valueOf(LocalTime.parse(txtFin.getText()));
            if (!fin.after(debut)) throw new IllegalArgumentException("L'heure de fin doit être après le début.");

            List<Salle> salles = dao.sallesDisponibles(date, debut, fin);
            lblSalles.setText("Salles : " + dao.nombreSalles());
            lblReservations.setText("Réservations du jour : " + dao.reservationsDuJour());
            lblDisponibles.setText("Salles disponibles : " + salles.size());

            modeleSalles.setRowCount(0);
            for (Salle s : salles)
                modeleSalles.addRow(new Object[]{s.getCode(), s.getBatiment().getNom(), s.getCapacite(), s.getType().getNom()});

            modeleReservations.setRowCount(0);
            for (Reservation r : new ReservationDAO().prochaines())
                modeleReservations.addRow(new Object[]{r.getDate(), r.getHeureDebut(), r.getHeureFin(),
                        r.getSalle().getCode(), r.getEnseignant().getNom()});
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnVerifier) actualiser();
    }
}
